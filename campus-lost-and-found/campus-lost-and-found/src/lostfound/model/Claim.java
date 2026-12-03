package lostfound.model;

import lostfound.interfaces.Identifiable;
import lostfound.interfaces.Reportable;

import java.time.LocalDate;

/**
 * A request by a student to collect a found item.
 * The admin approves or rejects it after checking the proof.
 */
public class Claim implements Identifiable, Reportable {

    private final String id;
    private final String itemId;
    private final String claimantId;
    private String proof;          // description only the owner would know
    private ClaimStatus status;
    private LocalDate claimDate;
    private String adminRemark;

    public Claim(String id, String itemId, String claimantId, String proof,
                 ClaimStatus status, LocalDate claimDate, String adminRemark) {
        this.id = id;
        this.itemId = itemId;
        this.claimantId = claimantId;
        this.proof = proof;
        this.status = status;
        this.claimDate = claimDate;
        this.adminRemark = adminRemark == null ? "" : adminRemark;
    }

    @Override
    public String toReportLine() {
        return String.format("%-8s item=%-8s by=%-8s %-9s %s  %s",
                id, itemId, claimantId, status, claimDate, adminRemark);
    }

    @Override
    public String[] toReportColumns() {
        return new String[]{id, itemId, claimantId, proof, status.name(),
                claimDate.toString(), adminRemark};
    }

    @Override
    public String getId() { return id; }

    public String getItemId() { return itemId; }
    public String getClaimantId() { return claimantId; }

    public String getProof() { return proof; }
    public void setProof(String proof) { this.proof = proof; }

    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }

    public LocalDate getClaimDate() { return claimDate; }

    public String getAdminRemark() { return adminRemark; }
    public void setAdminRemark(String adminRemark) { this.adminRemark = adminRemark; }
}
