package lostfound.service;

import lostfound.db.DataStore;
import lostfound.exceptions.DatabaseException;
import lostfound.model.Admin;
import lostfound.model.Category;
import lostfound.model.Claim;
import lostfound.model.ClaimStatus;
import lostfound.model.FoundItem;
import lostfound.model.ItemStatus;
import lostfound.model.LostItem;
import lostfound.model.Student;
import lostfound.util.PasswordUtil;

import java.time.LocalDate;

/**
 * Fills an empty database with demo accounts and items so the
 * application can be demonstrated immediately.
 *
 * Demo logins:
 *   admin@campus.edu  / Admin@123
 *   rachit@campus.edu  / Student@123
 *   sara@campus.edu   / Student@123
 *   rohan@campus.edu  / Student@123
 */
public final class DemoDataSeeder {

    private DemoDataSeeder() { }

    public static boolean seedIfEmpty(DataStore store) throws DatabaseException {
        if (!store.findAllUsers().isEmpty()) {
            return false;
        }
        String studentPw = "Student@123";
        store.insertUser(new Admin("USR-0001", "Campus Security", "admin@campus.edu",
                PasswordUtil.hash("Admin@123"), "+971 4 123 4567", "Security Office"));
        store.insertUser(new Student("USR-0002", "Rachit Yelisetty", "rachit@campus.edu",
                PasswordUtil.hash(studentPw), "+971 50 111 2233", "2025A7PS0133U"));
        store.insertUser(new Student("USR-0003", "Sara Khan", "sara@campus.edu",
                PasswordUtil.hash(studentPw), "+971 55 222 3344", "2024A3PS0202U"));
        store.insertUser(new Student("USR-0004", "Rohan Iyer", "rohan@campus.edu",
                PasswordUtil.hash(studentPw), "+971 52 333 4455", "2023B4PS0303U"));

        LocalDate t = LocalDate.now();
        store.insertItem(new LostItem("ITM-0001", "Black leather wallet", Category.WALLET,
                "Black leather wallet with Emirates ID and a library card inside",
                "Main Library, 2nd floor", t.minusDays(6), "USR-0002", ItemStatus.OPEN, 100));
        store.insertItem(new FoundItem("ITM-0002", "Leather wallet", Category.WALLET,
                "Black wallet found under a study table, has some cards inside",
                "Main Library, 2nd floor", t.minusDays(5), "USR-0003", ItemStatus.OPEN,
                "Security Office"));
        store.insertItem(new FoundItem("ITM-0003", "AirPods Pro case", Category.ELECTRONICS,
                "White AirPods Pro charging case with a small scratch on the lid",
                "Cafeteria", t.minusDays(4), "USR-0004", ItemStatus.OPEN, "Security Office"));
        store.insertItem(new LostItem("ITM-0004", "Casio scientific calculator", Category.ELECTRONICS,
                "Casio fx-991ES calculator, name written on the back with marker",
                "Lecture Hall 3", t.minusDays(3), "USR-0004", ItemStatus.OPEN, 0));
        store.insertItem(new FoundItem("ITM-0005", "Hostel room keys", Category.KEYS,
                "Two keys on a red keychain with a football charm",
                "Sports Complex", t.minusDays(3), "USR-0002", ItemStatus.OPEN, "Hostel Warden"));
        store.insertItem(new LostItem("ITM-0006", "Blue Hydro Flask bottle", Category.BOTTLE,
                "Blue Hydro Flask water bottle with stickers", "Block C, Lab 204",
                t.minusDays(2), "USR-0003", ItemStatus.OPEN, 0));
        store.insertItem(new FoundItem("ITM-0007", "Student ID card", Category.ID_CARD,
                "BITS student ID card, photo of a female student",
                "Parking lot B", t.minusDays(2), "USR-0004", ItemStatus.OPEN, "Admin Block Reception"));
        store.insertItem(new LostItem("ITM-0008", "Data Structures notebook", Category.BOOKS,
                "Spiral notebook with handwritten DSA notes", "Library reading room",
                t.minusDays(1), "USR-0002", ItemStatus.RETURNED, 0));
        store.insertItem(new FoundItem("ITM-0009", "Laptop charger", Category.ELECTRONICS,
                "Dell 65W laptop charger, black cable", "Block A, Room 112",
                t.minusDays(1), "USR-0003", ItemStatus.OPEN, "Security Office"));

        store.submitClaim(new Claim("CLM-0001", "ITM-0002", "USR-0002",
                "It has my Emirates ID in the name Rachit Yelisetty and a Lulu loyalty card",
                ClaimStatus.PENDING, t.minusDays(1), ""));
        store.submitClaim(new Claim("CLM-0002", "ITM-0003", "USR-0003",
                "The case has a scratch on the lid and is paired to my iPhone named Sara's iPhone",
                ClaimStatus.PENDING, t, ""));
        return true;
    }
}
