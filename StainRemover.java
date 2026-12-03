/*
 * ====================================================================
 *  STAINREMOVER.JAVA  -  ikaapat na SUBCLASS ng Product
 * ====================================================================
 *
 * Para ito sa mga stain remover at bleach. Ang sarili niyang field ay
 * stainType: anong klaseng mantsa ang kaya nitong tanggalin
 * (halimbawa "Grease" o "General").
 *
 * Pansinin na TEXT (String) ang field niya, hindi number tulad ng iba.
 * Ito ang dahilan kung bakit may kanya-kanyang setSpecificField ang bawat
 * subclass: sila lang ang nakakaalam kung anong klase ng value ang tanggap.
 */
public class StainRemover extends Product {

    public static final int MAX_STAIN_TYPE_LENGTH = 15;
    private static final int TREATMENTS_PER_UNIT = 20;   // isang bottle/pack ay pang-20 na mantsa (humigit-kumulang)

    private String stainType;   // anong mantsa ang tinatanggal nito (sariling field ng StainRemover)

    public StainRemover(String id, String name, double unitPrice, int quantity,
                        int reorderLevel, String stainType) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setStainType(stainType);
    }

    public String getStainType() {
        return stainType;
    }

    // Setter na may validation: bawal ang walang laman at bawal ang sobrang haba
    public void setStainType(String stainType) {
        if (stainType == null || stainType.trim().isEmpty()) {
            throw new IllegalArgumentException("Stain type cannot be empty.");
        }
        if (stainType.trim().length() > MAX_STAIN_TYPE_LENGTH) {
            throw new IllegalArgumentException("Stain type cannot be longer than " + MAX_STAIN_TYPE_LENGTH + " characters.");
        }
        this.stainType = stainType.trim();
    }

    @Override
    public String getCategoryName() {
        return "Stain Remover";
    }

    @Override
    public String getCategoryDetails() {
        return "Stain: " + stainType;
    }

    // Formula ng Stain Remover: bawat unit ay pang-20 treatments.
    // Halimbawa: 9 units x 20 = 180 treatments.
    @Override
    public long estimateServiceCapacity() {
        return (long) getQuantity() * TREATMENTS_PER_UNIT;
    }

    @Override
    public String getCapacityUnit() {
        return "treatments";
    }

    @Override
    public String getSpecificFieldLabel() {
        return "Stain type";
    }

    @Override
    public void setSpecificField(String value) {
        setStainType(value);   // text na ang field, kaya hindi na kailangang gawing number
    }
}
