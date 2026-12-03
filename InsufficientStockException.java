/*
 * CUSTOM EXCEPTION #1: InsufficientStockException
 *
 * Gumawa tayo ng sarili nating exception para sa sitwasyong kulang ang stock.
 * "extends Exception" ito, kaya CHECKED exception: pinipilit tayo ng Java na
 * i-handle ito (try-catch) o i-declare (throws). Magandang gamitin ang checked
 * exception dito kasi inaasahan natin na pwedeng mangyari ito at kaya itong
 * i-recover: sasabihin lang natin sa user na kulang ang stock.
 *
 * Hinahagis (thrown) ito ng removeStock() sa Product, at sinasalo (caught)
 * ng menu sa InventoryApp.
 */
public class InsufficientStockException extends Exception {

    private final int available;   // ilan ang meron talaga
    private final int requested;   // ilan ang hiningi

    public InsufficientStockException(String productName, int available, int requested) {
        // Ipinapasa ang message sa parent class (Exception) gamit ang super
        super("Not enough stock for " + productName + ": requested " + requested
                + ", but only " + available + " available.");
        this.available = available;
        this.requested = requested;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}
