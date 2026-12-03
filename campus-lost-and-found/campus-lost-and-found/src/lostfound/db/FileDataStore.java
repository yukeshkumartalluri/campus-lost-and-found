package lostfound.db;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Claim;
import lostfound.model.ClaimStatus;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.model.User;
import lostfound.util.CsvUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * File-handling implementation of DataStore.
 * Keeps records in generic Repository objects and saves them to CSV files
 * (users.csv, items.csv, claims.csv) using BufferedReader / BufferedWriter.
 * Used automatically when the SQLite JDBC driver is not available.
 */
public class FileDataStore implements DataStore {

    private final File usersFile;
    private final File itemsFile;
    private final File claimsFile;

    private final Repository<User> users = new Repository<>();
    private final Repository<Item> items = new Repository<>();
    private final Repository<Claim> claims = new Repository<>();

    public FileDataStore(File folder) {
        this.usersFile = new File(folder, "users.csv");
        this.itemsFile = new File(folder, "items.csv");
        this.claimsFile = new File(folder, "claims.csv");
    }

    @Override
    public String getStorageName() {
        return "CSV files (file handling)";
    }

    @Override
    public void initialise() throws DatabaseException {
        File folder = usersFile.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new DatabaseException("Could not create data folder " + folder);
        }
        try {
            for (String[] r : readAll(usersFile)) {
                users.add(RecordMapper.toUser(r[0], r[1], r[2], r[3], r[4], r[5], r[6]));
            }
            for (String[] r : readAll(itemsFile)) {
                items.add(RecordMapper.toItem(r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8],
                        Double.parseDouble(r[9]), r[10]));
            }
            for (String[] r : readAll(claimsFile)) {
                claims.add(new Claim(r[0], r[1], r[2], r[3], ClaimStatus.valueOf(r[4]),
                        LocalDate.parse(r[5]), r[6]));
            }
        } catch (IOException e) {
            throw new DatabaseException("Could not read data files", e);
        } catch (RuntimeException e) {   // ArrayIndexOutOfBounds, NumberFormat, DateTimeParse...
            throw new DatabaseException("Data file is corrupted: " + e.getMessage(), e);
        }
    }

    private List<String[]> readAll(File f) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (!f.exists()) {
            return rows;
        }
        try (BufferedReader br = Files.newBufferedReader(f.toPath(), StandardCharsets.UTF_8)) {
            String line = br.readLine();               // skip header
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(CsvUtil.parseLine(line));
                }
            }
        }
        return rows;
    }

    // ---------- saving ----------

    private void saveUsers() throws DatabaseException {
        List<String> lines = new ArrayList<>();
        lines.add("id,role,name,email,password_hash,phone,extra");
        for (User u : users.getAll()) {
            lines.add(CsvUtil.toLine(u.getId(), u.getRole(), u.getName(), u.getEmail(),
                    u.getPasswordHash(), u.getPhone(), u.getExtraInfo()));
        }
        write(usersFile, lines);
    }

    private void saveItems() throws DatabaseException {
        List<String> lines = new ArrayList<>();
        lines.add("id,type,name,category,description,location,item_date,reporter_id,status,reward,kept_at");
        for (Item i : items.getAll()) {
            lines.add(CsvUtil.toLine(i.getId(), i.getType(), i.getName(), i.getCategory().name(),
                    i.getDescription(), i.getLocation(), i.getDate().toString(), i.getReporterId(),
                    i.getStatus().name(), String.valueOf(RecordMapper.rewardOf(i)),
                    RecordMapper.keptAtOf(i)));
        }
        write(itemsFile, lines);
    }

    private void saveClaims() throws DatabaseException {
        List<String> lines = new ArrayList<>();
        lines.add("id,item_id,claimant_id,proof,status,claim_date,admin_remark");
        for (Claim c : claims.getAll()) {
            lines.add(CsvUtil.toLine(c.getId(), c.getItemId(), c.getClaimantId(), c.getProof(),
                    c.getStatus().name(), c.getClaimDate().toString(), c.getAdminRemark()));
        }
        write(claimsFile, lines);
    }

    private void write(File f, List<String> lines) throws DatabaseException {
        try (BufferedWriter bw = Files.newBufferedWriter(f.toPath(), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            throw new DatabaseException("Could not write " + f.getName(), e);
        }
    }

    // ---------- users ----------

    @Override
    public synchronized void insertUser(User user) throws DatabaseException {
        users.add(user);
        saveUsers();
    }

    @Override
    public synchronized User findUserByEmail(String email) {
        for (User u : users.getAll()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    @Override
    public synchronized List<User> findAllUsers() {
        return new ArrayList<>(users.getAll());
    }

    // ---------- items ----------

    @Override
    public synchronized void insertItem(Item item) throws DatabaseException {
        items.add(item);
        saveItems();
    }

    @Override
    public synchronized void updateItemStatus(String itemId, ItemStatus status) throws DatabaseException {
        Item it = items.findById(itemId)
                .orElseThrow(() -> new DatabaseException("Item " + itemId + " not found"));
        it.setStatus(status);
        saveItems();
    }

    @Override
    public synchronized void deleteItem(String itemId) throws DatabaseException {
        items.removeById(itemId);
        claims.getAll().stream()
                .filter(c -> c.getItemId().equals(itemId))
                .map(Claim::getId)
                .collect(java.util.stream.Collectors.toList())
                .forEach(claims::removeById);   // same as ON DELETE CASCADE
        saveItems();
        saveClaims();
    }

    @Override
    public synchronized Item findItemById(String itemId) {
        return items.findById(itemId).orElse(null);
    }

    @Override
    public synchronized List<Item> findAllItems() {
        List<Item> list = new ArrayList<>(items.getAll());
        list.sort(Comparator.comparing(Item::getDate).thenComparing(Item::getId).reversed());
        return list;
    }

    // ---------- claims ----------

    @Override
    public synchronized List<Claim> findAllClaims() {
        List<Claim> list = new ArrayList<>(claims.getAll());
        list.sort(Comparator.comparing(Claim::getClaimDate).thenComparing(Claim::getId).reversed());
        return list;
    }

    @Override
    public synchronized void submitClaim(Claim claim) throws DatabaseException {
        claims.add(claim);
        updateItemStatus(claim.getItemId(), ItemStatus.CLAIM_PENDING);
        saveClaims();
    }

    @Override
    public synchronized void approveClaim(String claimId, String itemId, String remark)
            throws DatabaseException {
        for (Claim c : claims.getAll()) {
            if (c.getId().equals(claimId)) {
                c.setStatus(ClaimStatus.APPROVED);
                c.setAdminRemark(remark);
            } else if (c.getItemId().equals(itemId) && c.getStatus() == ClaimStatus.PENDING) {
                c.setStatus(ClaimStatus.REJECTED);
                c.setAdminRemark("Another claim for this item was approved");
            }
        }
        updateItemStatus(itemId, ItemStatus.RETURNED);
        saveClaims();
    }

    @Override
    public synchronized void rejectClaim(String claimId, String itemId, String remark)
            throws DatabaseException {
        boolean otherPending = false;
        for (Claim c : claims.getAll()) {
            if (c.getId().equals(claimId)) {
                c.setStatus(ClaimStatus.REJECTED);
                c.setAdminRemark(remark);
            } else if (c.getItemId().equals(itemId) && c.getStatus() == ClaimStatus.PENDING) {
                otherPending = true;
            }
        }
        Item it = findItemById(itemId);
        if (!otherPending && it != null && it.getStatus() == ItemStatus.CLAIM_PENDING) {
            updateItemStatus(itemId, ItemStatus.OPEN);
        }
        saveClaims();
    }

    @Override
    public void close() {
        // nothing to close - every change is already written to disk
    }
}
