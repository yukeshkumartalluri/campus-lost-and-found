package lostfound.service;

import lostfound.db.DataStore;
import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.interfaces.Manageable;
import lostfound.model.Claim;
import lostfound.model.ClaimStatus;
import lostfound.model.Item;
import lostfound.model.User;
import lostfound.util.ActivityLogger;
import lostfound.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Business rules for claiming found items and verifying claims. */
public class ClaimService {

    private final DataStore store;

    public ClaimService(DataStore store) {
        this.store = store;
    }

    public Claim submitClaim(User student, Item item, String proof)
            throws ItemNotAvailableException, InvalidInputException, DatabaseException {
        // business rules -> custom exceptions
        if (!item.isClaimable()) {   // polymorphic call: LostItem always false
            throw new ItemNotAvailableException(
                    "LOST".equals(item.getType())
                            ? "This is a LOST report. Only FOUND items can be claimed."
                            : "This item has already been returned to its owner.");
        }
        if (item.getReporterId().equals(student.getId())) {
            throw new ItemNotAvailableException("You cannot claim an item you reported yourself.");
        }
        boolean alreadyClaimed = store.findAllClaims().stream().anyMatch(c ->
                c.getItemId().equals(item.getId())
                        && c.getClaimantId().equals(student.getId())
                        && c.getStatus() == ClaimStatus.PENDING);
        if (alreadyClaimed) {
            throw new ItemNotAvailableException("You already have a pending claim for this item.");
        }
        String p = Validator.requireText("Proof of ownership", proof, 15, 300);

        Claim claim = new Claim(IdGenerator.next("CLM", store.findAllClaims()), item.getId(),
                student.getId(), p, ClaimStatus.PENDING, LocalDate.now(), "");
        store.submitClaim(claim);
        ActivityLogger.get().log(student.getEmail(),
                "Submitted claim " + claim.getId() + " for " + item.getId());
        return claim;
    }

    public void approve(User admin, Claim claim, String remark)
            throws ItemNotAvailableException, DatabaseException {
        checkAdmin(admin, claim);
        String r = remark == null || remark.trim().isEmpty()
                ? "Verified - collect from the security office with your ID card" : remark.trim();
        store.approveClaim(claim.getId(), claim.getItemId(), r);
        ActivityLogger.get().log(admin.getEmail(), "APPROVED claim " + claim.getId());
    }

    public void reject(User admin, Claim claim, String remark)
            throws ItemNotAvailableException, InvalidInputException, DatabaseException {
        checkAdmin(admin, claim);
        String r = Validator.requireText("Reason for rejection", remark, 5, 150);
        store.rejectClaim(claim.getId(), claim.getItemId(), r);
        ActivityLogger.get().log(admin.getEmail(), "REJECTED claim " + claim.getId());
    }

    private void checkAdmin(User admin, Claim claim) throws ItemNotAvailableException {
        if (!(admin instanceof Manageable) || !((Manageable) admin).canVerifyClaims()) {
            throw new ItemNotAvailableException("Only administrators can verify claims.");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new ItemNotAvailableException("This claim has already been " +
                    claim.getStatus().name().toLowerCase() + ".");
        }
    }

    public List<Claim> getAllClaims() throws DatabaseException {
        return store.findAllClaims();
    }

    public List<Claim> getClaimsBy(String userId) throws DatabaseException {
        return store.findAllClaims().stream()
                .filter(c -> c.getClaimantId().equals(userId))
                .collect(Collectors.toList());
    }

    public long countPending() throws DatabaseException {
        return store.findAllClaims().stream()
                .filter(c -> c.getStatus() == ClaimStatus.PENDING).count();
    }
}
