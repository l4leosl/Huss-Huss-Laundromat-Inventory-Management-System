import java.time.LocalDateTime;

/*
 * ====================================================================
 *  STOCKTRANSACTION.JAVA  -  ang "talaan" ng lahat ng nangyari
 * ====================================================================
 *
 * Bawat galaw sa inventory (add, update, delete, stock in, stock out) ay
 * may sariling StockTransaction object. Ito ang pinagkukunan ng
 * "Transaction History" sa menu.
 *
 * Naka-"final" ang lahat ng fields: kapag naitala na ang isang transaction,
 * hindi na ito pwedeng baguhin, parang resibo. Kaya walang setters dito.
 */
public class StockTransaction {

    // Ang mga klase ng transaction na itinatala ng system
    public static final String ADD = "ADD";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";
    public static final String STOCK_IN = "STOCK_IN";
    public static final String STOCK_OUT = "STOCK_OUT";

    private final int sequenceNumber;       // numero ng transaction (1, 2, 3, ...)
    private final String type;              // anong klase: ADD, UPDATE, DELETE, STOCK_IN, STOCK_OUT
    private final String productId;         // anong product ang nasangkot
    private final int quantity;             // ilan ang nadagdag o nabawas
    private final LocalDateTime timestamp;  // kailan nangyari
    private final String note;              // maikling paliwanag

    public StockTransaction(int sequenceNumber, String type, String productId, int quantity, String note) {
        this.sequenceNumber = sequenceNumber;
        this.type = type;
        this.productId = productId;
        this.quantity = quantity;
        this.note = note;
        this.timestamp = LocalDateTime.now();   // kinukuha ang oras sa mismong sandali na ginawa ang object
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getType() {
        return type;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }
}
