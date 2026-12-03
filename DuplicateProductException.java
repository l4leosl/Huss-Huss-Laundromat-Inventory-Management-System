/*
 * CUSTOM EXCEPTION #2: DuplicateProductException
 *
 * Hinahagis ito kapag may nag-add ng product na may ID na gamit na.
 * Dahil dito, sigurado tayong walang dalawang product na magkapareho ang ID.
 */
public class DuplicateProductException extends Exception {

    public DuplicateProductException(String id) {
        super("A product with ID " + id + " already exists.");
    }
}
