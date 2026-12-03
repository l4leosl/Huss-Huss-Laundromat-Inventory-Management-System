/*
 * ====================================================================
 *  PACKAGING.JAVA  -  ikatlong SUBCLASS ng Product
 * ====================================================================
 *
 * Para ito sa mga supplies na pang-balot gaya ng plastic bags, hangers
 * at tags. Ang sarili niyang field ay piecesPerPack: ilang piraso ang
 * laman ng isang pack o roll.
 *
 * Ang capacity niya ay hindi "loads" kundi "pieces", ibig sabihin ilang
 * items ang kaya nating i-pack o i-tag gamit ang stock natin.
 */
public class Packaging extends Product {

    public static final int MAX_PIECES_PER_PACK = 10000;

    private int piecesPerPack;   // ilang piraso ang laman ng isang pack/roll (sariling field ng Packaging)

    public Packaging(String id, String name, double unitPrice, int quantity,
                     int reorderLevel, int piecesPerPack) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setPiecesPerPack(piecesPerPack);
    }

    public int getPiecesPerPack() {
        return piecesPerPack;
    }

    // Setter na may validation: 1 hanggang 10,000 lang
    public void setPiecesPerPack(int piecesPerPack) {
        if (piecesPerPack < 1 || piecesPerPack > MAX_PIECES_PER_PACK) {
            throw new IllegalArgumentException("Pieces per pack must be from 1 to " + MAX_PIECES_PER_PACK + ".");
        }
        this.piecesPerPack = piecesPerPack;
    }

    @Override
    public String getCategoryName() {
        return "Packaging";
    }

    @Override
    public String getCategoryDetails() {
        return "Pieces/pack: " + piecesPerPack;
    }

    // Formula ng Packaging: ang isang piraso ay pang-balot o pang-tag ng isang item.
    // Halimbawa: 12 packs x 100 pieces = 1,200 pieces.
    @Override
    public long estimateServiceCapacity() {
        return (long) getQuantity() * piecesPerPack;
    }

    @Override
    public String getCapacityUnit() {
        return "pieces";
    }

    @Override
    public String getSpecificFieldLabel() {
        return "Pieces per pack";
    }

    @Override
    public void setSpecificField(String value) {
        setPiecesPerPack(parseWholeNumber(value, getSpecificFieldLabel()));
    }
}
