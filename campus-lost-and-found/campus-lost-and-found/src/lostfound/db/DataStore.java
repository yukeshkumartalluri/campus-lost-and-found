package lostfound.db;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Claim;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.model.User;

import java.util.List;

/**
 * Storage contract used by the service layer.
 * Two implementations exist:
 *   SqliteDataStore - JDBC + SQLite database (main mode)
 *   FileDataStore   - plain CSV files (fallback if the JDBC driver is missing)
 * The services only know this interface (abstraction / loose coupling).
 */
public interface DataStore extends AutoCloseable {

    String getStorageName();

    /** Creates tables / files if they do not exist yet. */
    void initialise() throws DatabaseException;

    // ---------- users ----------
    void insertUser(User user) throws DatabaseException;

    User findUserByEmail(String email) throws DatabaseException;

    List<User> findAllUsers() throws DatabaseException;

    // ---------- items ----------
    void insertItem(Item item) throws DatabaseException;

    void updateItemStatus(String itemId, ItemStatus status) throws DatabaseException;

    void deleteItem(String itemId) throws DatabaseException;

    Item findItemById(String itemId) throws DatabaseException;

    List<Item> findAllItems() throws DatabaseException;

    // ---------- claims ----------
    List<Claim> findAllClaims() throws DatabaseException;

    /** Saves the claim and sets the item to CLAIM_PENDING (one transaction). */
    void submitClaim(Claim claim) throws DatabaseException;

    /** Approves one claim, rejects the other pending claims, marks item RETURNED (one transaction). */
    void approveClaim(String claimId, String itemId, String remark) throws DatabaseException;

    /** Rejects a claim; re-opens the item if no other claim is pending (one transaction). */
    void rejectClaim(String claimId, String itemId, String remark) throws DatabaseException;

    @Override
    void close();
}
