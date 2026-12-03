package lostfound.model;

import lostfound.interfaces.Identifiable;
import lostfound.interfaces.Reportable;
import lostfound.interfaces.Searchable;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Abstract parent of LostItem and FoundItem.
 * Implements three interfaces: Identifiable, Searchable and Reportable.
 */
public abstract class Item implements Identifiable, Searchable, Reportable {

    private final String id;
    private String name;
    private Category category;
    private String description;
    private String location;
    private LocalDate date;
    private String reporterId;
    private ItemStatus status;

    protected Item(String id, String name, Category category, String description,
                   String location, LocalDate date, String reporterId, ItemStatus status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.reporterId = reporterId;
        this.status = status;
    }

    /** "LOST" or "FOUND" - stored in the type column. */
    public abstract String getType();

    /** Type-specific detail: reward offered (lost) or where it is kept (found). */
    public abstract String getExtraDetail();

    /** Only found items can be claimed - each subclass decides. */
    public abstract boolean isClaimable();

    // ---------- Searchable ----------
    @Override
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase(Locale.ROOT);
        return name.toLowerCase(Locale.ROOT).contains(k)
                || description.toLowerCase(Locale.ROOT).contains(k)
                || location.toLowerCase(Locale.ROOT).contains(k)
                || category.toString().toLowerCase(Locale.ROOT).contains(k);
    }

    // ---------- Reportable ----------
    @Override
    public String toReportLine() {
        return String.format("%-8s %-6s %-26s %-22s %-24s %-11s %s",
                id, getType(), name, category, location, date, status);
    }

    @Override
    public String[] toReportColumns() {
        return new String[]{id, getType(), name, category.toString(), description,
                location, date.toString(), status.toString(), getExtraDetail()};
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }

    // ---------- getters / setters ----------
    @Override
    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getReporterId() { return reporterId; }

    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
}
