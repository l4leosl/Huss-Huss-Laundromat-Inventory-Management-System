/*
 * ====================================================================
 *  FABRICSOFTENER.JAVA  -  isa pang SUBCLASS ng Product
 * ====================================================================
 *
 * Katulad ng Detergent, namana rin nito ang lahat mula sa Product.
 * Ang sarili niyang field ay volumeMl: ilang milliliters ang laman ng
 * isang bote.
 *
 * Pansinin na iba ang formula niya sa Detergent, kahit pareho silang
 * "loads" ang binibilang. Ito ang POLYMORPHISM: pareho ang pangalan ng
 * method (estimateServiceCapacity), pero magkaiba ang sagot ng bawat class.
 */
public class FabricSoftener extends Product {

    public static final int MAX_VOLUME_ML = 10000;
    private static final int ML_PER_LOAD = 30;   // 30 ml na softener ang nagagamit sa isang wash load

    private int volumeMl;   // laman ng isang bote, sa milliliters (sariling field ng FabricSoftener)

    public FabricSoftener(String id, String name, double unitPrice, int quantity,
                          int reorderLevel, int volumeMl) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setVolumeMl(volumeMl);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    // Setter na may validation: 1 hanggang 10,000 ml lang
    public void setVolumeMl(int volumeMl) {
        if (volumeMl < 1 || volumeMl > MAX_VOLUME_ML) {
            throw new IllegalArgumentException("Volume must be from 1 to " + MAX_VOLUME_ML + " ml.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public String getCategoryName() {
        return "Fabric Softener";
    }

    @Override
    public String getCategoryDetails() {
        return "Volume: " + volumeMl + " ml";
    }

    // Formula ng Softener: kunin muna ang kabuuang ml ng lahat ng bote (quantity x volumeMl),
    // tapos hatiin sa ml na nagagamit sa isang load.
    // Halimbawa: 25 bottles x 1000 ml = 25,000 ml, hatiin sa 30 = 833 loads.
    @Override
    public long estimateServiceCapacity() {
        return (long) getQuantity() * volumeMl / ML_PER_LOAD;
    }

    @Override
    public String getCapacityUnit() {
        return "loads";
    }

    @Override
    public String getSpecificFieldLabel() {
        return "Volume per bottle (ml)";
    }

    @Override
    public void setSpecificField(String value) {
        setVolumeMl(parseWholeNumber(value, getSpecificFieldLabel()));
    }
}
