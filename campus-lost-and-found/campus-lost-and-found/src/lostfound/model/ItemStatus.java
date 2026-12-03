package lostfound.model;

public enum ItemStatus {
    OPEN("Open"),
    CLAIM_PENDING("Claim Pending"),
    RETURNED("Returned");

    private final String label;

    ItemStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
