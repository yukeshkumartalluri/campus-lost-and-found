package lostfound.db;

import lostfound.model.Admin;
import lostfound.model.Category;
import lostfound.model.FoundItem;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.model.LostItem;
import lostfound.model.Student;
import lostfound.model.User;

import java.time.LocalDate;

/**
 * Converts raw column values (from a ResultSet or a CSV line) into the
 * correct subclass object. Shared by both DataStore implementations.
 */
final class RecordMapper {

    private RecordMapper() { }

    static User toUser(String id, String role, String name, String email,
                       String hash, String phone, String extra) {
        if ("ADMIN".equals(role)) {
            return new Admin(id, name, email, hash, phone, extra);
        }
        return new Student(id, name, email, hash, phone, extra);
    }

    static Item toItem(String id, String type, String name, String category,
                       String description, String location, String date,
                       String reporterId, String status, double reward, String keptAt) {
        Category cat = Category.valueOf(category);
        ItemStatus st = ItemStatus.valueOf(status);
        LocalDate d = LocalDate.parse(date);
        if ("LOST".equals(type)) {
            return new LostItem(id, name, cat, description, location, d, reporterId, st, reward);
        }
        return new FoundItem(id, name, cat, description, location, d, reporterId, st,
                keptAt == null ? "" : keptAt);
    }

    static double rewardOf(Item item) {
        return item instanceof LostItem ? ((LostItem) item).getReward() : 0;
    }

    static String keptAtOf(Item item) {
        return item instanceof FoundItem ? ((FoundItem) item).getKeptAt() : "";
    }
}
