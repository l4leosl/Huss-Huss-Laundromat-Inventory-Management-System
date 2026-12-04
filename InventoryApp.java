import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/*
 * ====================================================================
 *  INVENTORYAPP.JAVA  -  ang USER INTERFACE (menu) ng system
 * ====================================================================
 *
 * Ito ang class na nakikita at ginagamit mismo ng user. Siya ang:
 *   - nagpapakita ng menu
 *   - nagbabasa ng tinype ng user
 *   - nagche-check kung tama ang input
 *   - nagpi-print ng resulta
 *
 * SEPARATION OF RESPONSIBILITIES: walang business rules dito. Hindi niya
 * binabago ang stock at hindi siya ang nagdedesisyon kung valid ang isang
 * galaw. Humihingi lang siya ng tulong sa InventoryManager, tapos ipapakita
 * niya ang resulta o ang error. Kaya kung gusto nating palitan ang menu ng
 * GUI balang araw, hindi na kailangang galawin ang InventoryManager.
 *
 * PAANO GAMITIN: patakbuhin ang main(), mag-type ng number sa menu, at
 * pindutin ang Enter.
 */
public class InventoryApp {

    // Format ng petsa at oras sa Transaction History, halimbawa: 2026-11-25 14:30:00
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // LAYOUT NG TABLE: ang "%-8s" ay nangangahulugang text na naka-left align at 8 characters ang lapad.
    // Ang "%9.2f" naman ay number na may 2 decimal places at 9 characters ang lapad.
    // Fixed ang lapad ng bawat column kaya tuwid at magkakahanay ang table.
    private static final String TABLE_HEADER =
            String.format("%-8s %-28s %-15s %9s %6s %-18s %-18s %-6s",
                    "ID", "Name", "Category", "Price", "Qty", "Details", "Est. Capacity", "Status");
    private static final String TABLE_ROW_FORMAT = "%-8s %-28.28s %-15s %9.2f %6d %-18.18s %-18s %-6s%n";

    // Scanner: ito ang pambasa ng tinype ng user sa keyboard.
    private final Scanner scanner = new Scanner(System.in);
    // Ang manager ang gumagawa ng lahat ng trabaho sa inventory.
    // Ang class na ito ay nagpapakita lang ng menu at humihingi ng tulong sa kanya.
    private final InventoryManager manager = new InventoryManager();

    // Dito nagsisimula ang buong program. Gumagawa lang tayo ng InventoryApp object
    // at pinapatakbo ang run(). Walang ibang logic sa main kaya malinis siya.
    public static void main(String[] args) {
        InventoryApp app = new InventoryApp();
        app.run();
    }

    // ============================================================
    // MAIN LOOP
    // Ang run() ang puso ng program. Dito umiikot ang menu hanggang mag-exit ang user.
    // ============================================================
    private void run() {
        // I-lo-load muna ang 10 sample products para pwede agad i-demo ang system.
        loadSampleData();
        System.out.println("Welcome to Huss Huss Laundromat! " + manager.getProductCount()
                + " sample products have been loaded.");

        // DO-WHILE LOOP: ipapakita ang menu kahit isang beses, at uulit-ulitin hangga't
        // hindi pinipili ng user ang 0 (Exit). Nasa dulo ang condition ng do-while,
        // kaya sigurado na lalabas ang menu kahit isang beses man lang.
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice", 0, 11);
            handleChoice(choice);
        } while (choice != 0);
    }

    // Nagpi-print ng main menu.
    private void printMenu() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("           HUSS HUSS LAUNDROMAT");
        System.out.println("      INVENTORY MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        System.out.println("  1. Add product");
        System.out.println("  2. View all products");
        System.out.println("  3. Search product");
        System.out.println("  4. Update product");
        System.out.println("  5. Delete product");
        System.out.println("  6. Stock in (add stock)");
        System.out.println("  7. Stock out (remove stock)");
        System.out.println("  8. Low-stock alerts");
        System.out.println("  9. Sort products");
        System.out.println(" 10. Summary report");
        System.out.println(" 11. Transaction history");
        System.out.println("  0. Exit");
        System.out.println("----------------------------------------------");
    }

    // Pinapadala ang napiling numero sa tamang screen gamit ang SWITCH STATEMENT.
    // Dito rin sinasalo (try-catch) ang lahat ng error na galing sa InventoryManager,
    // kaya kahit may mali, hindi nagka-crash ang program. Mag-print lang ng error
    // message at babalik sa menu.
    private void handleChoice(int choice) {
        try {
            switch (choice) {
                case 1:
                    addProductScreen();
                    break;
                case 2:
                    viewAllScreen();
                    break;
                case 3:
                    searchScreen();
                    break;
                case 4:
                    updateScreen();
                    break;
                case 5:
                    deleteScreen();
                    break;
                case 6:
                    stockInScreen();
                    break;
                case 7:
                    stockOutScreen();
                    break;
                case 8:
                    lowStockScreen();
                    break;
                case 9:
                    sortScreen();
                    break;
                case 10:
                    summaryScreen();
                    break;
                case 11:
                    historyScreen();
                    break;
                case 0:
                    System.out.println("\nThank you for using the Huss Huss Laundromat Inventory System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid menu option.");
            }
        } catch (ProductNotFoundException | DuplicateProductException | InsufficientStockException e) {
            // Isang catch para sa tatlong custom exception natin (multi-catch), kasi pareho
            // lang ang gagawin: ipapakita ang message ng error.
            System.out.println("  Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // Ito naman ang sumasalo kapag may value na hindi pumasa sa validation ng setters
            // (halimbawa, lampas sa limit).
            System.out.println("  Error: " + e.getMessage());
        }
    }

    // ============================================================
    // MGA SCREEN (isa sa bawat menu option)
    // ============================================================
    //
    // OPTION 1 - ADD PRODUCT
    // Una, pipili ng category. Pagkatapos, hihingi ng mga detalye. Bawat input ay
    // dumadaan sa validation, at uulit-ulitin ang tanong hangga't hindi tama.
    // May "throws DuplicateProductException" dahil pwedeng tumanggi ang manager
    // kapag may kaparehong ID na.
    private void addProductScreen() throws DuplicateProductException {
        System.out.println("\n--- Add Product ---");
        System.out.println("  1) Detergent");
        System.out.println("  2) Fabric Softener");
        System.out.println("  3) Packaging");
        System.out.println("  4) Stain Remover");
        int category = readInt("Choose a category", 1, 4);

        // Hihingi muna ng mga detalyeng pareho sa lahat ng category.
        String id = readNewId();
        String name = readText("Product name", Product.MAX_NAME_LENGTH);
        double price = readPrice("Unit price");
        int quantity = readInt("Starting quantity", 0, Product.MAX_QUANTITY);
        int reorderLevel = readInt("Reorder level", 0, Product.MAX_QUANTITY);

        // Gagawa ng tamang klase ng product (Detergent, Softener, etc.) ayon sa piniling category.
        Product product = createProduct(category, id, name, price, quantity, reorderLevel);
        // Ipinapasa sa manager para i-save. Dito rin chine-check ulit kung duplicate ang ID.
        manager.addProduct(product);

        System.out.println("\nProduct added successfully:");
        printProductDetails(product);
    }

    // Ito lang ang lugar kung saan nagtatanong tayo ng detalye na specific sa category.
    // Pinipili ng switch kung anong subclass ang gagawin: Detergent, FabricSoftener,
    // Packaging o StainRemover. Pare-pareho silang Product kaya iisang uri ng
    // variable lang ang ibinabalik (POLYMORPHISM).
    private Product createProduct(int category, String id, String name,
                                  double price, int quantity, int reorderLevel) {
        switch (category) {
            case 1: {
                int loads = readInt("Loads per unit", 1, Detergent.MAX_LOADS_PER_UNIT);
                return new Detergent(id, name, price, quantity, reorderLevel, loads);
            }
            case 2: {
                int volume = readInt("Volume per bottle (ml)", 1, FabricSoftener.MAX_VOLUME_ML);
                return new FabricSoftener(id, name, price, quantity, reorderLevel, volume);
            }
            case 3: {
                int pieces = readInt("Pieces per pack", 1, Packaging.MAX_PIECES_PER_PACK);
                return new Packaging(id, name, price, quantity, reorderLevel, pieces);
            }
            default: {
                String stain = readText("Stain type (e.g. Grease, General)", StainRemover.MAX_STAIN_TYPE_LENGTH);
                return new StainRemover(id, name, price, quantity, reorderLevel, stain);
            }
        }
    }

    // OPTION 2 - VIEW ALL PRODUCTS
    // Kinukuha ang lahat ng produkto sa manager at ipinapakita sa table.
    private void viewAllScreen() {
        System.out.println("\n--- All Products ---");
        printProductTable(manager.getAllProducts());
    }

    // OPTION 3 - SEARCH
    // Dalawang paraan: by ID (eksakto ang hinahanap) o by name (partial match, at
    // hindi mahalaga ang laki o liit ng letters).
    private void searchScreen() {
        System.out.println("\n--- Search Products ---");
        System.out.println("  1) By ID (exact match)");
        System.out.println("  2) By name (partial match, any letter case)");
        int option = readInt("Choose a search type", 1, 2);

        if (option == 1) {
            String id = readNonEmpty("Enter product ID");
            Product product = manager.findById(id);
            if (product == null) {
                System.out.println("  No product found with ID " + id.toUpperCase() + ".");
            } else {
                System.out.println("\nFound:");
                printProductDetails(product);
            }
        } else {
            String keyword = readNonEmpty("Enter part of the product name");
            List<Product> matches = manager.searchByName(keyword);
            if (matches.isEmpty()) {
                System.out.println("  No product name contains \"" + keyword + "\".");
            } else {
                System.out.println("\n" + matches.size() + " match(es) for \"" + keyword + "\":");
                printProductTable(matches);
            }
        }
    }

    // OPTION 4 - UPDATE PRODUCT
    // Hahanapin muna ang product. Kapag wala, mag-throw ng ProductNotFoundException.
    // Kapag meron, may mini-menu kung ano ang gusto niyang baguhin. Uulit ito
    // hangga't hindi pinipili ang 0 (Done). Pagkatapos ng bawat pagbabago, ipinapakita
    // ulit ang bagong record para makita ng user ang resulta.
    private void updateScreen() throws ProductNotFoundException {
        System.out.println("\n--- Update Product ---");
        String id = readNonEmpty("Enter product ID to update");
        Product product = manager.requireProduct(id);

        int choice;
        do {
            System.out.println("\nCurrent record:");
            printProductDetails(product);
            System.out.println("\nWhat would you like to change?");
            System.out.println("  1) Name");
            System.out.println("  2) Unit price");
            System.out.println("  3) Reorder level");
            System.out.println("  4) " + product.getSpecificFieldLabel());
            System.out.println("  0) Done");
            choice = readInt("Your choice", 0, 4);
            applyUpdate(product, choice);
        } while (choice != 0);
        System.out.println("  Update finished.");
    }

    // Ginagawa ang napiling update. Switch ulit ang gamit para sa bawat field.
    private void applyUpdate(Product product, int choice) throws ProductNotFoundException {
        String id = product.getId();
        switch (choice) {
            case 1:
                manager.updateName(id, readText("New name", Product.MAX_NAME_LENGTH));
                System.out.println("  Name updated.");
                break;
            case 2:
                manager.updatePrice(id, readPrice("New unit price"));
                System.out.println("  Unit price updated.");
                break;
            case 3:
                manager.updateReorderLevel(id, readInt("New reorder level", 0, Product.MAX_QUANTITY));
                System.out.println("  Reorder level updated.");
                break;
            case 4:
                updateSpecificField(product);
                break;
            default:
                break;
        }
    }

    // Ang category mismo ang nagdedesisyon kung valid ang bagong value ng special
    // field niya (POLYMORPHISM). Kapag may error, ipapakita ang message at
    // magtatanong ulit. Ito ang dahilan ng "while (true)" at "try-catch" dito.
    private void updateSpecificField(Product product) throws ProductNotFoundException {
        while (true) {
            String value = readNonEmpty("New " + product.getSpecificFieldLabel());
            try {
                manager.updateSpecificField(product.getId(), value);
                System.out.println("  " + product.getSpecificFieldLabel() + " updated.");
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("  Error: " + e.getMessage() + " Please try again.");
            }
        }
    }

    // OPTION 5 - DELETE PRODUCT
    // Ipinapakita muna ang product, tapos hihingi ng kumpirmasyon (Y/N) bago i-delete,
    // para hindi madelete nang hindi sinasadya.
    private void deleteScreen() throws ProductNotFoundException {
        System.out.println("\n--- Delete Product ---");
        String id = readNonEmpty("Enter product ID to delete");
        Product product = manager.requireProduct(id);

        System.out.println("\nProduct to delete:");
        printProductDetails(product);
        if (readYesNo("Are you sure you want to delete " + product.getName() + "? (Y/N)")) {
            manager.deleteProduct(product.getId());
            System.out.println("  Product deleted.");
        } else {
            System.out.println("  Deletion cancelled. Nothing was changed.");
        }
    }

    // OPTION 6 - STOCK IN
    // Dinadagdagan ang stock kapag may dumating na delivery.
    private void stockInScreen() throws ProductNotFoundException {
        System.out.println("\n--- Stock In ---");
        String id = readNonEmpty("Enter product ID");
        Product product = manager.requireProduct(id);
        System.out.println("  " + product.getName() + " currently has " + product.getQuantity() + " in stock.");

        int amount = readInt("Quantity to add", 1, Product.MAX_QUANTITY);
        manager.stockIn(product.getId(), amount);
        System.out.println("  Stock updated. " + product.getName() + " now has " + product.getQuantity() + " in stock.");
    }

    // OPTION 7 - STOCK OUT
    // Binabawasan ang stock kapag may nagamit o naibenta. Kapag mas marami ang
    // hinihingi kaysa sa meron, mag-throw ng InsufficientStockException, kaya
    // hindi bumababa sa zero ang stock.
    private void stockOutScreen() throws ProductNotFoundException, InsufficientStockException {
        System.out.println("\n--- Stock Out ---");
        String id = readNonEmpty("Enter product ID");
        Product product = manager.requireProduct(id);
        System.out.println("  " + product.getName() + " currently has " + product.getQuantity() + " in stock.");

        int amount = readInt("Quantity to remove", 1, Product.MAX_QUANTITY);
        manager.stockOut(product.getId(), amount);
        System.out.println("  Stock updated. " + product.getName() + " now has " + product.getQuantity() + " in stock.");

        // Pagkatapos ng stock out, titingnan kung nasa reorder level na o ubos na.
        // Kung oo, may warning agad na lalabas para alam ng staff na kailangan nang mag-restock.
        if (product.getQuantity() == 0) {
            System.out.println("  *** WARNING: " + product.getName() + " is OUT OF STOCK! Reorder level is "
                    + product.getReorderLevel() + ". ***");
        } else if (product.isLowStock()) {
            System.out.println("  *** LOW STOCK WARNING: only " + product.getQuantity() + " left of "
                    + product.getName() + " (reorder level " + product.getReorderLevel() + "). ***");
        }
    }

    // OPTION 8 - LOW-STOCK ALERTS
    // Ipinapakita ang lahat ng produktong nasa reorder level na o mas mababa pa.
    private void lowStockScreen() {
        System.out.println("\n--- Low-Stock Alerts ---");
        printLowStockTable(manager.getLowStockProducts());
    }

    // OPTION 9 - SORT PRODUCTS
    // Pipili ng field (name, price o quantity) at ng direksyon (ascending o descending).
    // Ang manager ang nag-so-sort, at ang App ang nagpapakita ng resulta.
    private void sortScreen() {
        System.out.println("\n--- Sort Products ---");
        System.out.println("  " + InventoryManager.SORT_BY_NAME + ") Name");
        System.out.println("  " + InventoryManager.SORT_BY_PRICE + ") Unit price");
        System.out.println("  " + InventoryManager.SORT_BY_QUANTITY + ") Quantity");
        int field = readInt("Sort by", 1, 3);

        System.out.println("  1) Ascending (A-Z / lowest first)");
        System.out.println("  2) Descending (Z-A / highest first)");
        int direction = readInt("Order", 1, 2);

        List<Product> sorted = manager.sortProducts(field, direction == 1);
        System.out.println();
        printProductTable(sorted);
    }

    // OPTION 10 - SUMMARY REPORT
    // Ipinapakita ang kabuuang bilang ng produkto, total units, total value, ang
    // breakdown kada category, at ang listahan ng low-stock products.
    // Ang total units at total value ay kinukuha gamit ang RECURSIVE methods
    // sa InventoryManager.
    private void summaryScreen() {
        System.out.println("\n=== Inventory Summary Report ===");
        System.out.println("Total products      : " + manager.getProductCount());
        System.out.println("Total units in stock: " + manager.getTotalUnits());
        System.out.printf("Total stock value   : %.2f%n", manager.getTotalInventoryValue());

        System.out.println("\nBy category:");
        System.out.printf("  %-16s %9s %14s%n", "Category", "Products", "Stock value");
        Map<String, Integer> counts = manager.countByCategory();
        Map<String, Double> values = manager.valueByCategory();
        // Dinadaanan ang bawat category. Ang "entry" ay may key (pangalan ng category) at value (bilang).
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String category = entry.getKey();
            System.out.printf("  %-16s %9d %14.2f%n", category, entry.getValue(), values.get(category));
        }

        System.out.println("\nLow-stock products:");
        printLowStockTable(manager.getLowStockProducts());
    }

    // OPTION 11 - TRANSACTION HISTORY
    // Ipinapakita ang lahat ng naitalang galaw: add, update, delete, stock in at stock out,
    // kasama ang petsa at oras.
    private void historyScreen() {
        System.out.println("\n--- Transaction History ---");
        List<StockTransaction> history = manager.getTransactions();
        if (history.isEmpty()) {
            System.out.println("  No transactions recorded yet.");
            return;
        }

        String header = String.format("%-4s %-19s %-9s %-8s %6s  %s",
                "#", "Date/Time", "Type", "Product", "Qty", "Note");
        System.out.println(header);
        System.out.println(repeat('-', 80));
        for (StockTransaction t : history) {
            System.out.printf("%-4d %-19s %-9s %-8s %6d  %s%n",
                    t.getSequenceNumber(), t.getTimestamp().format(TIME_FORMAT), t.getType(),
                    t.getProductId(), t.getQuantity(), t.getNote());
        }
        System.out.println(repeat('-', 80));
        System.out.println(history.size() + " transaction(s) recorded.");
    }

    // ============================================================
    // PRINTING HELPERS
    // Mga method na pang-print lang. Walang binabago sa data.
    // ============================================================
    //
    // Nagpi-print ng table ng mga produkto. Ginagamit ito ng view all, search, sort at iba pa.
    private void printProductTable(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("  (no products to show)");
            return;
        }
        System.out.println(TABLE_HEADER);
        System.out.println(repeat('-', TABLE_HEADER.length()));
        for (Product product : list) {

            // Pareho ang tawag para sa lahat ng produkto, pero bawat category ay iba ang sagot.
            // Hindi na natin kailangang itanong kung anong klase ang product (POLYMORPHISM).
            String capacity = product.estimateServiceCapacity() + " " + product.getCapacityUnit();
            System.out.printf(TABLE_ROW_FORMAT,
                    product.getId(), product.getName(), product.getCategoryName(),
                    product.getUnitPrice(), product.getQuantity(), product.getCategoryDetails(),
                    capacity, statusOf(product));
        }
        System.out.println(repeat('-', TABLE_HEADER.length()));
        System.out.println(list.size() + " product(s) shown.");
    }

    // Mas maliit na table para sa low-stock list. May dagdag na column na Reorder level.
    private void printLowStockTable(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("  All products are above their reorder levels.");
            return;
        }
        String header = String.format("  %-8s %-28s %-15s %6s %8s %-6s",
                "ID", "Name", "Category", "Qty", "Reorder", "Status");
        System.out.println(header);
        System.out.println("  " + repeat('-', header.length() - 2));
        for (Product product : list) {
            System.out.printf("  %-8s %-28.28s %-15s %6d %8d %-6s%n",
                    product.getId(), product.getName(), product.getCategoryName(),
                    product.getQuantity(), product.getReorderLevel(), statusOf(product));
        }
        System.out.println("  " + list.size() + " product(s) need restocking.");
    }

    // Nagpi-print ng buong detalye ng isang product, isa-isang linya.
    private void printProductDetails(Product product) {
        printField("ID", product.getId());
        printField("Name", product.getName());
        printField("Category", product.getCategoryName());
        printField("Unit price", String.format("%.2f", product.getUnitPrice()));
        printField("Quantity", String.valueOf(product.getQuantity()));
        printField("Reorder level", String.valueOf(product.getReorderLevel()));
        printField("Status", statusOf(product));
        printField("Details", product.getCategoryDetails());
        printField("Est. capacity", product.estimateServiceCapacity() + " " + product.getCapacityUnit());
        printField("Stock value", String.format("%.2f", product.getInventoryValue()));
    }

    // Pang-align ng label at value para pantay-pantay ang hanay.
    private void printField(String label, String value) {
        System.out.printf("  %-24s: %s%n", label, value);
    }

    // Status ng stock: OUT kung 0 na, LOW kung nasa reorder level o mas mababa, at OK kung sapat pa.
    private String statusOf(Product product) {
        if (product.getQuantity() == 0) {
            return "OUT";
        }
        if (product.isLowStock()) {
            return "LOW";
        }
        return "OK";
    }

    // Gumagawa ng linya ng parehong character (halimbawa "-----") para sa mga hangganan ng table.
    private String repeat(char symbol, int times) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < times; i++) {
            line.append(symbol);
        }
        return line.toString();
    }

    // ============================================================
    // INPUT HELPERS
    // Bawat isa dito ay uulit-ulitin ang tanong hangga't hindi tama ang input. Dahil dito,
    // hindi nagka-crash ang program kahit mali ang tinype ng user (letters imbes na number,
    // negative, walang laman, atbp.).
    // ============================================================
    //
    // Nagbabasa ng isang linya. Kapag tapos na ang input stream, aalis nang maayos ang program
    // imbes na mag-crash.
    private String readLine() {
        if (!scanner.hasNextLine()) {
            System.out.println("\nNo more input. Exiting the program.");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    // Hindi tatanggapin ang walang laman o puro space. Uulit ang tanong.
    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String line = readLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  Error: this cannot be left empty. Please try again.");
        }
    }

    // Text na hindi lalampas sa maximum na haba.
    private String readText(String prompt, int maxLength) {
        while (true) {
            String line = readNonEmpty(prompt);
            if (line.length() <= maxLength) {
                return line;
            }
            System.out.println("  Error: please use at most " + maxLength + " characters.");
        }
    }

    // Nagbabasa ng whole number na nasa pagitan ng min at max.
    // Ang Integer.parseInt ay nagte-throw ng NumberFormatException kapag hindi number ang tinype
    // (halimbawa "abc"), kaya sinasalo natin ito ng try-catch at tinatanong ulit ang user.
    private int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readNonEmpty(prompt + " (" + min + "-" + max + ")");
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Error: enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a whole number.");
            }
        }
    }

    // Nagbabasa ng presyo: dapat number, mas malaki sa 0, at hindi lalampas sa limit.
    private double readPrice(String prompt) {
        while (true) {
            String line = readNonEmpty(prompt);
            try {
                double value = Double.parseDouble(line);
                if (value > 0 && value <= Product.MAX_UNIT_PRICE) {
                    return value;
                }
                System.out.println("  Error: price must be more than 0 and at most "
                        + String.format("%.0f", Product.MAX_UNIT_PRICE) + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a valid number.");
            }
        }
    }

    // Y o N lang ang tatanggapin. Ibinabalik ang true kung Yes at false kung No.
    private boolean readYesNo(String prompt) {
        while (true) {
            String line = readNonEmpty(prompt);
            if (line.equalsIgnoreCase("Y") || line.equalsIgnoreCase("YES")) {
                return true;
            }
            if (line.equalsIgnoreCase("N") || line.equalsIgnoreCase("NO")) {
                return false;
            }
            System.out.println("  Error: please type Y or N.");
        }
    }

    // Uulit hangga't hindi valid ang format ng ID at hangga't may gumagamit na nito.
    private String readNewId() {
        while (true) {
            String id = readNonEmpty("Product ID (e.g. DET-004)");
            if (!Product.isValidId(id)) {
                System.out.println("  Error: use 1 to 12 letters, digits or hyphens, with no spaces.");
            } else if (manager.findById(id) != null) {
                System.out.println("  Error: ID " + id.toUpperCase() + " is already used. Enter a different ID.");
            } else {
                return id;
            }
        }
    }

    // ============================================================
    // SAMPLE DATA
    // 10 na produkto sa 4 na category ang naka-load na pagsimula ng program, kaya
    // pwede agad i-demo ang lahat ng features. Dalawa dito (SOF-002 at PKG-003) ay
    // low stock na agad para makita ang alerts.
    // ============================================================
    private void loadSampleData() {
        try {
            manager.addProduct(new Detergent("DET-001", "Powder Detergent 1kg", 95.00, 40, 15, 14));
            manager.addProduct(new Detergent("DET-002", "Liquid Detergent 1L", 140.00, 30, 10, 20));
            manager.addProduct(new Detergent("DET-003", "Heavy-Duty Detergent 5kg", 420.00, 12, 5, 70));
            manager.addProduct(new FabricSoftener("SOF-001", "Floral Fabric Softener 1L", 120.00, 25, 10, 1000));
            manager.addProduct(new FabricSoftener("SOF-002", "Baby Fabric Softener 500ml", 85.00, 8, 10, 500));
            manager.addProduct(new Packaging("PKG-001", "Plastic Laundry Bags x100", 180.00, 12, 5, 100));
            manager.addProduct(new Packaging("PKG-002", "Garment Hangers x12", 95.00, 20, 8, 12));
            manager.addProduct(new Packaging("PKG-003", "Laundry Tags Roll x500", 60.00, 4, 5, 500));
            manager.addProduct(new StainRemover("STN-001", "Oxygen Bleach Powder 500g", 110.00, 18, 6, "General"));
            manager.addProduct(new StainRemover("STN-002", "Grease Stain Remover 250ml", 130.00, 9, 8, "Grease"));
        } catch (DuplicateProductException e) {
            System.out.println("Could not load sample data: " + e.getMessage());
        }
    }
}
