package lostfound.db;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Claim;
import lostfound.model.ClaimStatus;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.model.User;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of DataStore using an SQLite database file.
 * Uses PreparedStatements (safe from SQL injection), try-with-resources,
 * and manual commit/rollback for multi-step operations.
 */
public class SqliteDataStore implements DataStore {

    public static final String DRIVER_CLASS = "org.sqlite.JDBC";

    private final String url;
    private Connection connection;

    public SqliteDataStore(String dbFilePath) {
        this.url = "jdbc:sqlite:" + dbFilePath;
    }

    @Override
    public String getStorageName() {
        return "SQLite database (JDBC)";
    }

    @Override
    public void initialise() throws DatabaseException {
        try {
            Class.forName(DRIVER_CLASS);
            connection = DriverManager.getConnection(url);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                st.execute("CREATE TABLE IF NOT EXISTS users ("
                        + "id TEXT PRIMARY KEY,"
                        + "role TEXT NOT NULL CHECK (role IN ('STUDENT','ADMIN')),"
                        + "name TEXT NOT NULL,"
                        + "email TEXT NOT NULL UNIQUE,"
                        + "password_hash TEXT NOT NULL,"
                        + "phone TEXT,"
                        + "extra TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS items ("
                        + "id TEXT PRIMARY KEY,"
                        + "type TEXT NOT NULL CHECK (type IN ('LOST','FOUND')),"
                        + "name TEXT NOT NULL,"
                        + "category TEXT NOT NULL,"
                        + "description TEXT,"
                        + "location TEXT NOT NULL,"
                        + "item_date TEXT NOT NULL,"
                        + "reporter_id TEXT NOT NULL REFERENCES users(id),"
                        + "status TEXT NOT NULL,"
                        + "reward REAL DEFAULT 0,"
                        + "kept_at TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS claims ("
                        + "id TEXT PRIMARY KEY,"
                        + "item_id TEXT NOT NULL REFERENCES items(id) ON DELETE CASCADE,"
                        + "claimant_id TEXT NOT NULL REFERENCES users(id),"
                        + "proof TEXT NOT NULL,"
                        + "status TEXT NOT NULL,"
                        + "claim_date TEXT NOT NULL,"
                        + "admin_remark TEXT)");
            }
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("SQLite JDBC driver not found on classpath", e);
        } catch (SQLException e) {
            throw new DatabaseException("Could not open database: " + e.getMessage(), e);
        }
    }

    // =====================================================================
    // USERS
    // =====================================================================

    @Override
    public void insertUser(User u) throws DatabaseException {
        String sql = "INSERT INTO users (id, role, name, email, password_hash, phone, extra) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getRole());
            ps.setString(3, u.getName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPasswordHash());
            ps.setString(6, u.getPhone());
            ps.setString(7, u.getExtraInfo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save user", e);
        }
    }

    @Override
    public User findUserByEmail(String email) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read user", e);
        }
    }

    @Override
    public List<User> findAllUsers() throws DatabaseException {
        List<User> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY id")) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read users", e);
        }
        return list;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return RecordMapper.toUser(rs.getString("id"), rs.getString("role"),
                rs.getString("name"), rs.getString("email"), rs.getString("password_hash"),
                rs.getString("phone"), rs.getString("extra"));
    }

    // =====================================================================
    // ITEMS
    // =====================================================================

    @Override
    public void insertItem(Item it) throws DatabaseException {
        String sql = "INSERT INTO items (id, type, name, category, description, location, "
                + "item_date, reporter_id, status, reward, kept_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, it.getId());
            ps.setString(2, it.getType());
            ps.setString(3, it.getName());
            ps.setString(4, it.getCategory().name());
            ps.setString(5, it.getDescription());
            ps.setString(6, it.getLocation());
            ps.setString(7, it.getDate().toString());
            ps.setString(8, it.getReporterId());
            ps.setString(9, it.getStatus().name());
            ps.setDouble(10, RecordMapper.rewardOf(it));
            ps.setString(11, RecordMapper.keptAtOf(it));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save item", e);
        }
    }

    @Override
    public void updateItemStatus(String itemId, ItemStatus status) throws DatabaseException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE items SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setString(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update item", e);
        }
    }

    @Override
    public void deleteItem(String itemId) throws DatabaseException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM items WHERE id = ?")) {
            ps.setString(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete item", e);
        }
    }

    @Override
    public Item findItemById(String itemId) throws DatabaseException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM items WHERE id = ?")) {
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapItem(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read item", e);
        }
    }

    @Override
    public List<Item> findAllItems() throws DatabaseException {
        List<Item> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM items ORDER BY item_date DESC, id DESC")) {
            while (rs.next()) {
                list.add(mapItem(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read items", e);
        }
        return list;
    }

    private Item mapItem(ResultSet rs) throws SQLException {
        return RecordMapper.toItem(rs.getString("id"), rs.getString("type"),
                rs.getString("name"), rs.getString("category"), rs.getString("description"),
                rs.getString("location"), rs.getString("item_date"), rs.getString("reporter_id"),
                rs.getString("status"), rs.getDouble("reward"), rs.getString("kept_at"));
    }

    // =====================================================================
    // CLAIMS
    // =====================================================================

    @Override
    public List<Claim> findAllClaims() throws DatabaseException {
        List<Claim> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM claims ORDER BY claim_date DESC, id DESC")) {
            while (rs.next()) {
                list.add(new Claim(rs.getString("id"), rs.getString("item_id"),
                        rs.getString("claimant_id"), rs.getString("proof"),
                        ClaimStatus.valueOf(rs.getString("status")),
                        LocalDate.parse(rs.getString("claim_date")),
                        rs.getString("admin_remark")));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read claims", e);
        }
        return list;
    }

    @Override
    public void submitClaim(Claim c) throws DatabaseException {
        runInTransaction(() -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO claims (id, item_id, claimant_id, proof, status, claim_date, admin_remark) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, c.getId());
                ps.setString(2, c.getItemId());
                ps.setString(3, c.getClaimantId());
                ps.setString(4, c.getProof());
                ps.setString(5, c.getStatus().name());
                ps.setString(6, c.getClaimDate().toString());
                ps.setString(7, c.getAdminRemark());
                ps.executeUpdate();
            }
            execUpdate("UPDATE items SET status = 'CLAIM_PENDING' WHERE id = ?", c.getItemId());
        });
    }

    @Override
    public void approveClaim(String claimId, String itemId, String remark) throws DatabaseException {
        runInTransaction(() -> {
            execUpdate("UPDATE claims SET status = 'APPROVED', admin_remark = ? WHERE id = ?",
                    remark, claimId);
            execUpdate("UPDATE claims SET status = 'REJECTED', "
                            + "admin_remark = 'Another claim for this item was approved' "
                            + "WHERE item_id = ? AND id <> ? AND status = 'PENDING'",
                    itemId, claimId);
            execUpdate("UPDATE items SET status = 'RETURNED' WHERE id = ?", itemId);
        });
    }

    @Override
    public void rejectClaim(String claimId, String itemId, String remark) throws DatabaseException {
        runInTransaction(() -> {
            execUpdate("UPDATE claims SET status = 'REJECTED', admin_remark = ? WHERE id = ?",
                    remark, claimId);
            execUpdate("UPDATE items SET status = 'OPEN' WHERE id = ? AND status = 'CLAIM_PENDING' "
                            + "AND NOT EXISTS (SELECT 1 FROM claims WHERE item_id = ? AND status = 'PENDING')",
                    itemId, itemId);
        });
    }

    // =====================================================================
    // helpers
    // =====================================================================

    /** Functional interface for a block of SQL work that may throw SQLException. */
    @FunctionalInterface
    private interface SqlWork {
        void run() throws SQLException;
    }

    /** Runs several statements as ONE transaction: all succeed or all are rolled back. */
    private void runInTransaction(SqlWork work) throws DatabaseException {
        try {
            connection.setAutoCommit(false);
            work.run();
            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                // nothing more we can do
            }
            throw new DatabaseException("Transaction failed and was rolled back", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }

    private void execUpdate(String sql, String... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {
            // closing quietly
        }
    }
}
