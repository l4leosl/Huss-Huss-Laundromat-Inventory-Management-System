import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/*
 * ====================================================================
 *  INVENTORYMANAGER.JAVA  -  ang "utak" ng system
 * ====================================================================
 *
 * Dito nakalagay ang lahat ng LOGIC ng inventory: pag-add, paghanap,
 * pag-update, pag-delete, stock in/out, sorting, reports, at history.
 *
 * SEPARATION OF RESPONSIBILITIES: walang System.out.println na pang-menu
 * at walang pagbasa ng input dito. Ang trabaho lang ng class na ito ay
 * mag-imbak ng data at sundin ang mga rules. Ang InventoryApp ang bahala
 * sa pakikipag-usap sa user.
 *
 * POLYMORPHISM: ang lahat ng produkto ay naka-store sa iisang list na
 * List<Product>. Tinatawag natin ang getCategoryName(), isLowStock(), etc.
 * nang hindi tinitingnan kung Detergent o Softener o iba pa ang product.
 * Ang bawat object na mismo ang sumasagot ayon sa klase niya. Kaya wala
 * tayong "instanceof" kahit saan.
 */
public class InventoryManager {

    // Mga numero para sa sorting. Ginagamit ng menu para sabihin kung anong field ang isosort.
    public static final int SORT_BY_NAME = 1;
    public static final int SORT_BY_PRICE = 2;
    public static final int SORT_BY_QUANTITY = 3;

    // Dalawang ArrayList: isa para sa mga produkto at isa para sa history.
    // "List" ang type ng variable (hindi ArrayList) para pwede nating palitan ang uri ng list balang araw.
    private final List<Product> products = new ArrayList<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private int nextSequenceNumber = 1;   // para tuloy-tuloy ang numero ng transactions

    // ---------------------------------------------------------------
    // ADD / FIND / DELETE
    // ---------------------------------------------------------------

    // Nagdadagdag ng bagong product. Bawal ang duplicate na ID.
    public void addProduct(Product product) throws DuplicateProductException {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        // Tinitingnan muna kung meron nang gumagamit ng ID na ito
        if (findIndexOfId(product.getId()) != -1) {
            throw new DuplicateProductException(product.getId());
        }
        products.add(product);
        // Itinatala sa history na may nadagdag na product
        recordTransaction(StockTransaction.ADD, product.getId(), product.getQuantity(),
                "Added " + product.getName());
    }

    /** Hinahanap ang product gamit ang ID. Ibinabalik ang product, o null kung wala. */
    public Product findById(String id) {
        int index = findIndexOfId(id);
        if (index == -1) {
            return null;
        }
        return products.get(index);
    }

    /** Parang findById, pero nagte-throw ng ProductNotFoundException kapag walang nakita. */
    public Product requireProduct(String id) throws ProductNotFoundException {
        Product product = findById(id);
        if (product == null) {
            throw new ProductNotFoundException(id.trim().toUpperCase());
        }
        return product;
    }

    /** Paghahanap gamit ang pangalan. Partial match ito at hindi nakadepende sa laki o liit ng letters. */
    public List<Product> searchByName(String keyword) {
        List<Product> matches = new ArrayList<>();
        String lowerKeyword = keyword.trim().toLowerCase();   // ginagawang lowercase ang dalawa para pantay ang paghahambing
        for (Product product : products) {
            if (product.getName().toLowerCase().contains(lowerKeyword)) {
                matches.add(product);
            }
        }
        return matches;
    }

    /** Nagde-delete ng product. Kusang nagsasara ang butas sa list, kaya walang gaps o null na natitira. */
    public Product deleteProduct(String id) throws ProductNotFoundException {
        Product product = requireProduct(id);
        products.remove(product);
        recordTransaction(StockTransaction.DELETE, product.getId(), product.getQuantity(),
                "Deleted " + product.getName());
        return product;
    }

    // ---------------------------------------------------------------
    // UPDATES - bawat pagbabago ay itinatala sa history
    // Ang pattern ng lahat: kunin ang product, tandaan ang lumang value,
    // i-set ang bago (dadaan sa validation), tapos itala sa history.
    // ---------------------------------------------------------------

    public void updateName(String id, String newName) throws ProductNotFoundException {
        Product product = requireProduct(id);
        String oldName = product.getName();
        product.setName(newName);   // mag-throw ng IllegalArgumentException kung hindi valid
        recordTransaction(StockTransaction.UPDATE, product.getId(), 0,
                "Name: " + oldName + " -> " + product.getName());
    }

    public void updatePrice(String id, double newPrice) throws ProductNotFoundException {
        Product product = requireProduct(id);
        double oldPrice = product.getUnitPrice();
        product.setUnitPrice(newPrice);
        recordTransaction(StockTransaction.UPDATE, product.getId(), 0,
                String.format("Price: %.2f -> %.2f", oldPrice, newPrice));
    }

    public void updateReorderLevel(String id, int newLevel) throws ProductNotFoundException {
        Product product = requireProduct(id);
        int oldLevel = product.getReorderLevel();
        product.setReorderLevel(newLevel);
        recordTransaction(StockTransaction.UPDATE, product.getId(), 0,
                "Reorder level: " + oldLevel + " -> " + newLevel);
    }

    // Ito ang POLYMORPHISM sa aksyon: hindi natin alam kung Detergent o Softener ito,
    // pero tinatawag lang natin ang setSpecificField at ang tamang klase ang bahala.
    public void updateSpecificField(String id, String newValue) throws ProductNotFoundException {
        Product product = requireProduct(id);
        String oldDetails = product.getCategoryDetails();
        product.setSpecificField(newValue);   // bawat category ang nagpa-parse at nagva-validate ng sarili niyang field
        recordTransaction(StockTransaction.UPDATE, product.getId(), 0,
                oldDetails + " -> " + product.getCategoryDetails());
    }

    // ---------------------------------------------------------------
    // STOCK MOVEMENTS
    // ---------------------------------------------------------------

    // Stock IN: dumating ang delivery, nadagdagan ang stock
    public Product stockIn(String id, int amount) throws ProductNotFoundException {
        Product product = requireProduct(id);
        product.addStock(amount);
        recordTransaction(StockTransaction.STOCK_IN, product.getId(), amount,
                "Stock added, now " + product.getQuantity());
        return product;
    }

    // Stock OUT: nagamit o naibenta, nabawasan ang stock
    public Product stockOut(String id, int amount)
            throws ProductNotFoundException, InsufficientStockException {
        Product product = requireProduct(id);
        product.removeStock(amount);   // tatanggi ito kapag mas marami ang hinihingi kaysa sa meron
        recordTransaction(StockTransaction.STOCK_OUT, product.getId(), amount,
                "Stock removed, now " + product.getQuantity());
        return product;
    }

    // ---------------------------------------------------------------
    // LISTING, ALERTS AT SORTING
    // ---------------------------------------------------------------

    /** Kopya ng listahan ang ibinabalik, para hindi makapag-add o remove ang ibang class nang direkta (Encapsulation). */
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    /** Ibinabalik ang mga produktong nasa reorder level na o mas mababa pa (low-stock alerts). */
    public List<Product> getLowStockProducts() {
        List<Product> lowStock = new ArrayList<>();
        for (Product product : products) {
            if (product.isLowStock()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    /*
     * SORTING gamit ang INSERTION SORT.
     * Isipin na parang nag-aayos ka ng baraha sa kamay: kukunin mo ang
     * susunod na baraha at ilalagay mo sa tamang pwesto sa mga naayos na.
     *
     * Kopya ng list ang sine-sort, kaya hindi nagagalaw ang orihinal na
     * pagkakasunod-sunod ng stored products. Stable din ito: kapag magkapareho
     * ang dalawang item, hindi nagpapalitan ang pwesto nila.
     */
    public List<Product> sortProducts(int sortField, boolean ascending) {
        List<Product> sorted = new ArrayList<>(products);
        for (int i = 1; i < sorted.size(); i++) {
            Product current = sorted.get(i);   // ang "baraha" na ilalagay natin sa tamang pwesto
            int j = i - 1;
            // Habang may nauuna pa sa current na dapat nasa likod niya, itulak sila pakanan
            while (j >= 0 && comesBefore(current, sorted.get(j), sortField, ascending)) {
                sorted.set(j + 1, sorted.get(j));   // itulak ang mas malaki ng isang pwesto pakanan
                j--;
            }
            sorted.set(j + 1, current);   // ilagay ang current sa tamang butas
        }
        return sorted;
    }

    // Sinasabi kung dapat bang mauna si "a" kay "b" depende sa ascending o descending
    private boolean comesBefore(Product a, Product b, int sortField, boolean ascending) {
        int result = compareBy(a, b, sortField);
        if (ascending) {
            return result < 0;
        }
        return result > 0;
    }

    // Naghahambing ng dalawang produkto gamit ang napiling field.
    // Negative ang sagot kapag mas maliit si a, positive kapag mas malaki, at 0 kapag pantay.
    private int compareBy(Product a, Product b, int sortField) {
        switch (sortField) {
            case SORT_BY_NAME:
                return a.getName().compareToIgnoreCase(b.getName());
            case SORT_BY_PRICE:
                return Double.compare(a.getUnitPrice(), b.getUnitPrice());
            case SORT_BY_QUANTITY:
                return Integer.compare(a.getQuantity(), b.getQuantity());
            default:
                throw new IllegalArgumentException("Unknown sort field: " + sortField);
        }
    }

    // ---------------------------------------------------------------
    // REPORTS
    // ---------------------------------------------------------------

    public int getProductCount() {
        return products.size();
    }

    // Public na method na tumatawag sa recursive na sumUnits, simula sa index 0
    public int getTotalUnits() {
        return sumUnits(0);
    }

    // Public na method na tumatawag sa recursive na sumValue, simula sa index 0
    public double getTotalInventoryValue() {
        return sumValue(0);
    }

    /** Ilang produkto ang nasa bawat category. TreeMap ang gamit kaya alphabetical ang pagkakasunod. */
    public Map<String, Integer> countByCategory() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Product product : products) {
            String category = product.getCategoryName();   // POLYMORPHISM: bawat produkto ang nagsasabi ng sarili niyang category
            counts.put(category, counts.getOrDefault(category, 0) + 1);   // kung wala pa ang category, magsisimula sa 0
        }
        return counts;
    }

    /** Kabuuang halaga ng stock sa bawat category. */
    public Map<String, Double> valueByCategory() {
        Map<String, Double> values = new TreeMap<>();
        for (Product product : products) {
            String category = product.getCategoryName();
            values.put(category, values.getOrDefault(category, 0.0) + product.getInventoryValue());
        }
        return values;
    }

    // ---------------------------------------------------------------
    // RECURSIVE METHODS
    // Ang recursion ay method na tumatawag sa sarili niya. Dalawa ang kailangan:
    //   1) BASE CASE - kung kailan titigil
    //   2) RECURSIVE CASE - ang bahagi na tumatawag ulit sa sarili, pero mas maliit na problema
    // ---------------------------------------------------------------

    /*
     * Nagsasama-sama ng units ng lahat ng produkto, mula sa pwesto na "index" hanggang dulo.
     *
     * BASE CASE: kapag lampas na sa huling produkto, wala nang idadagdag, kaya 0.
     * RECURSIVE CASE: quantity ng kasalukuyang produkto + total ng lahat ng kasunod niya.
     *
     * Halimbawa, kung 3 produkto ang quantity ay 10, 20 at 5:
     *   sumUnits(0) = 10 + sumUnits(1)
     *               = 10 + (20 + sumUnits(2))
     *               = 10 + (20 + (5 + sumUnits(3)))
     *               = 10 + (20 + (5 + 0))   <- dito huminto, base case
     *               = 35
     */
    private int sumUnits(int index) {
        if (index >= products.size()) {
            return 0;
        }
        return products.get(index).getQuantity() + sumUnits(index + 1);
    }

    /** Pareho ang idea ng sumUnits, pero ang pinagsasama ay ang halaga (pera) ng stock. */
    private double sumValue(int index) {
        if (index >= products.size()) {
            return 0;
        }
        return products.get(index).getInventoryValue() + sumValue(index + 1);
    }

    // ---------------------------------------------------------------
    // TRANSACTION HISTORY
    // ---------------------------------------------------------------

    /** Kopya rin ng history ang ibinabalik para hindi mabago ng ibang class ang talaan. */
    public List<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    // Gumagawa ng bagong StockTransaction at idinadagdag sa history. Private ito:
    // ang manager lang ang pwedeng magtala, kaya hindi mapeke ang history.
    private void recordTransaction(String type, String productId, int quantity, String note) {
        transactions.add(new StockTransaction(nextSequenceNumber, type, productId, quantity, note));
        nextSequenceNumber++;
    }

    // ---------------------------------------------------------------
    // INTERNAL LOOKUP
    // ---------------------------------------------------------------

    // Hinahanap ang pwesto (index) ng product sa list gamit ang ID. Ibinabalik ang -1 kung wala.
    // equalsIgnoreCase kaya pareho lang ang "det-001" at "DET-001".
    private int findIndexOfId(String id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equalsIgnoreCase(id.trim())) {
                return i;
            }
        }
        return -1;
    }
}
