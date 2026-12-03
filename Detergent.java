/*
 * ====================================================================
 *  DETERGENT.JAVA  -  isang SUBCLASS ng Product
 * ====================================================================
 *
 * INHERITANCE: ang "extends Product" ay nagsasabing ang Detergent ay isang
 * klase ng Product. Namana na niya lahat ng fields at methods ng Product
 * (id, name, price, quantity, reorder level, addStock, removeStock, etc.),
 * kaya hindi na natin sila uulitin dito.
 *
 * Ang dagdag lang dito ay ang sarili niyang field: loadsPerUnit, o kung
 * ilang wash loads ang kaya ng isang pack o bottle ng detergent.
 *
 * POLYMORPHISM: ang mga @Override methods sa baba ay may sariling sagot
 * para sa Detergent. Halimbawa, ang capacity niya ay quantity x loadsPerUnit.
 */
public class Detergent extends Product {

    public static final int MAX_LOADS_PER_UNIT = 500;

    private int loadsPerUnit;   // ilang wash loads ang kaya ng isang pack/bottle (sariling field ng Detergent)

    public Detergent(String id, String name, double unitPrice, int quantity,
                     int reorderLevel, int loadsPerUnit) {
        super(id, name, unitPrice, quantity, reorderLevel);   // tinatawag ang constructor ng Product para siya ang mag-validate ng shared fields
        setLoadsPerUnit(loadsPerUnit);
    }

    public int getLoadsPerUnit() {
        return loadsPerUnit;
    }

    // Setter na may validation: kailangang 1 hanggang 500 lang
    public void setLoadsPerUnit(int loadsPerUnit) {
        if (loadsPerUnit < 1 || loadsPerUnit > MAX_LOADS_PER_UNIT) {
            throw new IllegalArgumentException("Loads per unit must be from 1 to " + MAX_LOADS_PER_UNIT + ".");
        }
        this.loadsPerUnit = loadsPerUnit;
    }

    // Ang @Override ay nagsasabing ito ang sarili nating version ng abstract method ng Product.

    @Override
    public String getCategoryName() {
        return "Detergent";
    }

    @Override
    public String getCategoryDetails() {
        return "Loads/unit: " + loadsPerUnit;
    }

    // Formula ng Detergent: bawat pack ay may loadsPerUnit na loads.
    // Halimbawa: 25 packs x 32 loads = 800 loads.
    // Naka-cast sa long para hindi mag-overflow kapag malaki ang numbers.
    @Override
    public long estimateServiceCapacity() {
        return (long) getQuantity() * loadsPerUnit;
    }

    @Override
    public String getCapacityUnit() {
        return "loads";
    }

    @Override
    public String getSpecificFieldLabel() {
        return "Loads per unit";
    }

    // Number ang field ng Detergent, kaya ginagawa muna nating number ang text
    // bago i-set. Kapag hindi number, may error message.
    @Override
    public void setSpecificField(String value) {
        setLoadsPerUnit(parseWholeNumber(value, getSpecificFieldLabel()));
    }
}
