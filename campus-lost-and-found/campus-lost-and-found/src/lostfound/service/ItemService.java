package lostfound.service;

import lostfound.db.DataStore;
import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.interfaces.Manageable;
import lostfound.model.Category;
import lostfound.model.FoundItem;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.model.LostItem;
import lostfound.model.User;
import lostfound.util.ActivityLogger;
import lostfound.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Business logic for reporting, searching and managing items. */
public class ItemService {

    /** Common words ignored by the matching algorithm. */
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "and", "or", "with", "of", "in", "on", "at", "my", "near",
            "has", "is", "it", "to", "for", "from", "black", "blue", "small", "big"));

    private final DataStore store;

    public ItemService(DataStore store) {
        this.store = store;
    }

    /**
     * Creates a LostItem or FoundItem after validating every field.
     * extra = reward (for lost) or "kept at" place (for found).
     */
    public Item reportItem(User reporter, boolean lost, String name, Category category,
                           String description, String location, String date, String extra)
            throws InvalidInputException, DatabaseException {
        String n = Validator.requireText("Item name", name, 2, 40);
        if (category == null) {
            throw new InvalidInputException("Category", "please choose a category");
        }
        String d = Validator.requireText("Description", description, 10, 300);
        String loc = Validator.requireText("Location", location, 3, 60);
        LocalDate when = Validator.requirePastDate(date);
        String id = IdGenerator.next("ITM", store.findAllItems());

        Item item;
        if (lost) {
            double reward = Validator.requireAmount("Reward", extra);
            item = new LostItem(id, n, category, d, loc, when, reporter.getId(), ItemStatus.OPEN, reward);
        } else {
            String keptAt = Validator.requireText("Kept at", extra, 3, 40);
            item = new FoundItem(id, n, category, d, loc, when, reporter.getId(), ItemStatus.OPEN, keptAt);
        }
        store.insertItem(item);
        ActivityLogger.get().log(reporter.getEmail(),
                "Reported " + item.getType() + " item " + id + " (" + n + ")");
        return item;
    }

    /** Filters items by keyword, type, category and status (null = any). */
    public List<Item> search(String keyword, String type, Category category, ItemStatus status)
            throws DatabaseException {
        return store.findAllItems().stream()
                .filter(i -> i.matchesOrBlank(keyword))
                .filter(i -> type == null || i.getType().equals(type))
                .filter(i -> category == null || i.getCategory() == category)
                .filter(i -> status == null || i.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Item> getItemsReportedBy(String userId) throws DatabaseException {
        return store.findAllItems().stream()
                .filter(i -> i.getReporterId().equals(userId))
                .collect(Collectors.toList());
    }

    public Item getItem(String id) throws DatabaseException {
        return store.findItemById(id);
    }

    /** Owner marks their own LOST item as recovered (e.g. found it themselves). */
    public void markRecovered(User user, Item item)
            throws ItemNotAvailableException, DatabaseException {
        if (!item.getReporterId().equals(user.getId()) && !(user instanceof Manageable)) {
            throw new ItemNotAvailableException("You can only update your own reports.");
        }
        if (item.getStatus() == ItemStatus.RETURNED) {
            throw new ItemNotAvailableException("This item is already marked as returned.");
        }
        store.updateItemStatus(item.getId(), ItemStatus.RETURNED);
        ActivityLogger.get().log(user.getEmail(), "Marked " + item.getId() + " as returned");
    }

    /** Only users that implement Manageable (admins) may delete reports. */
    public void deleteItem(User user, Item item) throws ItemNotAvailableException, DatabaseException {
        if (!(user instanceof Manageable) || !((Manageable) user).canDeleteItems()) {
            throw new ItemNotAvailableException("Only an administrator can delete reports.");
        }
        store.deleteItem(item.getId());
        ActivityLogger.get().log(user.getEmail(), "Deleted item " + item.getId());
    }

    public void changeStatus(User admin, Item item, ItemStatus status) throws DatabaseException {
        store.updateItemStatus(item.getId(), status);
        ActivityLogger.get().log(admin.getEmail(),
                "Changed status of " + item.getId() + " to " + status);
    }

    /**
     * Smart matching: for a lost item, suggests open FOUND items in the same
     * category that share at least one meaningful keyword (and vice versa).
     * Results are sorted by number of shared words (best match first).
     */
    public List<Item> findPossibleMatches(Item target) throws DatabaseException {
        Set<String> targetWords = keywords(target);
        List<Item> result = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();
        for (Item other : store.findAllItems()) {
            boolean oppositeType = !other.getType().equals(target.getType());
            if (!oppositeType || other.getCategory() != target.getCategory()
                    || other.getStatus() == ItemStatus.RETURNED) {
                continue;
            }
            Set<String> common = keywords(other);
            common.retainAll(targetWords);
            if (!common.isEmpty()) {
                int pos = 0;
                while (pos < scores.size() && scores.get(pos) >= common.size()) {
                    pos++;
                }
                result.add(pos, other);
                scores.add(pos, common.size());
            }
        }
        return result;
    }

    private Set<String> keywords(Item item) {
        String text = (item.getName() + " " + item.getDescription()).toLowerCase(Locale.ROOT);
        Set<String> words = new HashSet<>();
        for (String w : text.split("[^a-z0-9]+")) {
            if (w.length() > 2 && !STOP_WORDS.contains(w)) {
                words.add(w);
            }
        }
        return words;
    }

    /** Count of items per category - used by the dashboard chart. */
    public Map<Category, Integer> countByCategory() throws DatabaseException {
        Map<Category, Integer> map = new EnumMap<>(Category.class);
        for (Item i : store.findAllItems()) {
            map.merge(i.getCategory(), 1, Integer::sum);
        }
        return map;
    }
}
