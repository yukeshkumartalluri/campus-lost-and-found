package lostfound.model;

public enum Category {
    ELECTRONICS("Electronics"),
    ID_CARD("ID Card"),
    WALLET("Wallet / Purse"),
    KEYS("Keys"),
    BOOKS("Books / Notes"),
    BAGS("Bags"),
    CLOTHING("Clothing / Accessories"),
    BOTTLE("Water Bottle"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
