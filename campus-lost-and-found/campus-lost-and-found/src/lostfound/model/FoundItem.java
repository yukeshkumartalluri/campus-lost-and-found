package lostfound.model;

import java.time.LocalDate;

/** An item a student has FOUND and handed in somewhere on campus. */
public class FoundItem extends Item {

    private String keptAt;   // e.g. "Security Office", "Library Desk"

    public FoundItem(String id, String name, Category category, String description,
                     String location, LocalDate date, String reporterId,
                     ItemStatus status, String keptAt) {
        super(id, name, category, description, location, date, reporterId, status);
        this.keptAt = keptAt;
    }

    @Override
    public String getType() {
        return "FOUND";
    }

    @Override
    public String getExtraDetail() {
        return "Kept at: " + keptAt;
    }

    /** A found item can be claimed only while it is still open. */
    @Override
    public boolean isClaimable() {
        return getStatus() != ItemStatus.RETURNED;
    }

    public String getKeptAt() { return keptAt; }
    public void setKeptAt(String keptAt) { this.keptAt = keptAt; }
}
