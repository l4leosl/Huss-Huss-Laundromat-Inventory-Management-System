/*
 * ====================================================================
 *  PRODUCT.JAVA  -  ang ABSTRACT BASE CLASS
 * ====================================================================
 *
 * Ito ang "ama" ng lahat ng produkto sa Huss Huss Laundrymat.
 * Lahat ng items natin (detergent, softener, packaging, stain remover)
 * ay may parehong basic na impormasyon, kaya dito natin nilagay ang mga
 * common na parts: ID, name, unit price, quantity, at reorder level.
 *
 * OOP CONCEPTS na makikita dito:
 *
 *  1) ABSTRACTION
 *     Abstract class ito, kaya hindi tayo pwedeng mag "new Product()".
 *     Kailangan muna nating pumili ng specific na category (Detergent,
 *     FabricSoftener, etc.). May 6 na abstract methods dito na ang bawat
 *     subclass ang magdedesisyon kung paano sila gagana.
 *
 *  2) ENCAPSULATION
 *     Private ang lahat ng fields, kaya hindi sila direktang mababago ng
 *     ibang class. Dadaan sila sa setters na nagche-check muna kung valid
 *     ang value. Kaya imposibleng maging negative ang stock natin.
 */
public abstract class Product {

    // Mga limit na pareho para sa lahat ng produkto. "public static final" sila
    // kasi constant (hindi nagbabago) at kailangan din silang basahin ng menu
    // para ma-check ang input ng user.
    public static final int MAX_NAME_LENGTH = 28;
    public static final int MAX_QUANTITY = 100000;
    public static final double MAX_UNIT_PRICE = 100000;

    // PRIVATE ang lahat ng fields (Encapsulation).
    // "final" ang id: kapag nagawa na ang product, hindi na pwedeng palitan ang
    // ID niya. Kaya wala tayong setId.
    private final String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    // CONSTRUCTOR. "protected" ito, ibig sabihin ang mga subclass lang ang
    // pwedeng tumawag nito gamit ang super(...).
    // Gumamit tayo ng setters dito para kahit sa simula pa lang, dumaan na sa
    // validation ang lahat ng values.
    protected Product(String id, String name, double unitPrice, int quantity, int reorderLevel) {
        this.id = validateId(id);
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
    }

    // ---------------------------------------------------------------
    // ABSTRACT METHODS
    // Walang laman ang mga ito dito. Ang bawat subclass ang magbibigay ng
    // sarili niyang version. Ito ang puso ng POLYMORPHISM natin.
    // ---------------------------------------------------------------

    /** Pangalan ng category, halimbawa "Detergent". */
    public abstract String getCategoryName();

    /** Yung special na field ng category na naka-text, halimbawa "Loads/unit: 14". */
    public abstract String getCategoryDetails();

    /** Ilang laundry work ang kayang suportahan ng stock natin ngayon (loads, pieces, etc.). */
    public abstract long estimateServiceCapacity();

    /** Ano ang binibilang ng estimateServiceCapacity: "loads", "pieces", "treatments". */
    public abstract String getCapacityUnit();

    /** Label ng special field na pwedeng i-edit, halimbawa "Loads per unit". */
    public abstract String getSpecificFieldLabel();

    /**
     * Binabago ang special field ng category gamit ang tinype ng user.
     * Mag-throw ng IllegalArgumentException kung hindi valid ang value.
     */
    public abstract void setSpecificField(String value);

    // ---------------------------------------------------------------
    // GETTERS - para mabasa ng ibang class ang private fields
    // ---------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    // ---------------------------------------------------------------
    // SETTERS - para mabago ang fields, pero may VALIDATION muna.
    // Kapag mali ang value, nagte-throw sila ng IllegalArgumentException
    // at hindi nababago ang data.
    // ---------------------------------------------------------------

    public void setName(String name) {
        // Bawal ang walang laman o puro space
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        // Bawal ang sobrang haba para hindi masira ang table sa screen
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Name cannot be longer than " + MAX_NAME_LENGTH + " characters.");
        }
        this.name = name.trim();
    }

    public void setUnitPrice(double unitPrice) {
        // Ganito isinulat ang condition para pati NaN (hindi valid na number) ay ma-reject
        if (!(unitPrice > 0 && unitPrice <= MAX_UNIT_PRICE)) {
            throw new IllegalArgumentException("Unit price must be more than 0 and at most "
                    + String.format("%.0f", MAX_UNIT_PRICE) + ".");
        }
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) {
        // Dito natin pinipigilan na maging negative ang stock
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be from 0 to " + MAX_QUANTITY + ".");
        }
        this.quantity = quantity;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0 || reorderLevel > MAX_QUANTITY) {
            throw new IllegalArgumentException("Reorder level must be from 0 to " + MAX_QUANTITY + ".");
        }
        this.reorderLevel = reorderLevel;
    }

    // ---------------------------------------------------------------
    // STOCK MOVEMENTS - pagdagdag at pagbawas ng stock
    // ---------------------------------------------------------------

    /** Dinadagdagan ang stock (dumating ang delivery o nag-restock). */
    public void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount to add must be more than 0.");
        }
        // Hindi pwedeng lumampas sa maximum na stock
        if (quantity + amount > MAX_QUANTITY) {
            throw new IllegalArgumentException("Stock cannot go above " + MAX_QUANTITY + " units.");
        }
        quantity += amount;
    }

    /**
     * Binabawasan ang stock (nagamit o naibenta).
     * Mag-throw ng InsufficientStockException kung mas marami ang hinihingi
     * kaysa sa meron tayo. Kaya hindi talaga pwedeng bumaba sa zero ang stock.
     */
    public void removeStock(int amount) throws InsufficientStockException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount to remove must be more than 0.");
        }
        if (amount > quantity) {
            throw new InsufficientStockException(name, quantity, amount);
        }
        quantity -= amount;
    }

    // ---------------------------------------------------------------
    // SHARED HELPERS - mga method na pareho para sa lahat ng category
    // ---------------------------------------------------------------

    /** Magkano ang pera na naka-tengga sa stock ng product na ito (price x quantity). */
    public double getInventoryValue() {
        return unitPrice * quantity;
    }

    /** True kapag ang stock ay nasa reorder level na o mas mababa pa. Ibig sabihin, kailangan nang mag-restock. */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    /** True kung ang ID ay 1 hanggang 12 na letters, digits o hyphen, at walang space. */
    public static boolean isValidId(String id) {
        return id != null && id.trim().matches("[A-Za-z0-9-]{1,12}");
    }

    private static String validateId(String id) {
        if (!isValidId(id)) {
            throw new IllegalArgumentException("ID must be 1 to 12 letters, digits or hyphens (no spaces).");
        }
        return id.trim().toUpperCase();   // Naka-capital ang ID para pareho ang DET-001 at det-001
    }

    /** Ginagamit ng mga subclass para gawing number ang tinype ng user, na may malinaw na error message. */
    protected static int parseWholeNumber(String text, String fieldLabel) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldLabel + " must be a whole number.");
        }
    }
}
