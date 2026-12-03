/*
 * CUSTOM EXCEPTION #3: ProductNotFoundException
 *
 * Hinahagis ito kapag ang ID na tinype ng user ay wala sa inventory,
 * halimbawa sa update, delete, stock in o stock out.
 */
public class ProductNotFoundException extends Exception {

    public ProductNotFoundException(String id) {
        super("No product found with ID " + id + ".");
    }
}
