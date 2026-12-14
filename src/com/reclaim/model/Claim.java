package com.reclaim.model;

import com.reclaim.enums.ClaimStatus;
import java.time.LocalDateTime;

public class Claim {
    private int claimId;
    private int itemId;
    private int studentId;
    private int finderId;
    private OwnershipProof ownershipProof;
    private ClaimStatus claimStatus;
    private LocalDateTime claimDate;
    private String verificationRemarks;

    public Claim() {
        this.claimStatus = ClaimStatus.PENDING;
        this.claimDate = LocalDateTime.now();
        this.verificationRemarks = "Pending verification";
    }

    public Claim(int claimId, int itemId, int studentId, OwnershipProof ownershipProof) {
        if (ownershipProof == null) throw new IllegalArgumentException("Ownership proof cannot be null.");
        this.claimId = claimId;
        this.itemId = itemId;
        this.studentId = studentId;
        this.finderId = 0;
        this.ownershipProof = ownershipProof;
        this.claimStatus = ClaimStatus.PENDING;
        this.claimDate = LocalDateTime.now();
        this.verificationRemarks = "Pending verification";
    }

    public Claim(int claimId, int itemId, int studentId, int finderId, OwnershipProof ownershipProof) {
        this(claimId, itemId, studentId, ownershipProof);
        this.finderId = finderId;
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getOwnerId() { return studentId; }
    public void setOwnerId(int ownerId) { this.studentId = ownerId; }

    public int getFinderId() { return finderId; }
    public void setFinderId(int finderId) { this.finderId = finderId; }

    public OwnershipProof getOwnershipProof() { return ownershipProof; }
    public void setOwnershipProof(OwnershipProof ownershipProof) {
        if (ownershipProof == null) throw new IllegalArgumentException("Ownership proof cannot be null.");
        this.ownershipProof = ownershipProof;
    }

    public ClaimStatus getClaimStatus() { return claimStatus; }
    public void setClaimStatus(ClaimStatus claimStatus) { this.claimStatus = claimStatus; }

    public LocalDateTime getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDateTime claimDate) { this.claimDate = claimDate; }

    public String getVerificationRemarks() { return verificationRemarks; }
    public void setVerificationRemarks(String verificationRemarks) { this.verificationRemarks = verificationRemarks; }

    public void updateClaimStatus(ClaimStatus newStatus, String remarks) {
        if (newStatus == null) throw new IllegalArgumentException("New claim status cannot be null.");
        if ((newStatus == ClaimStatus.APPROVED || newStatus == ClaimStatus.REJECTED)
                && this.claimStatus != ClaimStatus.PENDING) {
            throw new IllegalStateException("Only PENDING claims can be approved or rejected. Current: " + this.claimStatus);
        }
        if (newStatus == ClaimStatus.COMPLETED && this.claimStatus != ClaimStatus.APPROVED) {
            throw new IllegalStateException("Only APPROVED claims can be completed. Current: " + this.claimStatus);
        }
        this.claimStatus = newStatus;
        this.verificationRemarks = remarks != null ? remarks : this.verificationRemarks;
    }

    public void displayClaimDetails() {
        System.out.println("  Claim #" + claimId + " | Item ID: " + itemId
                + " | Status: " + claimStatus + " | Date: " + claimDate);
        System.out.println("  Remarks: " + verificationRemarks);
        if (ownershipProof != null) ownershipProof.displayProof();
    }

    @Override
    public String toString() {
        return "Claim [claimId=" + claimId + ", itemId=" + itemId
                + ", studentId=" + studentId + ", status=" + claimStatus + "]";
    }
}
