package com.reclaim.model;

import com.reclaim.enums.ClaimStatus;
import java.time.LocalDateTime;

public class VerificationResult {
    private int resultId;
    private int claimId;
    private int verifiedByUserId;
    private ClaimStatus decision;
    private String remarks;
    private LocalDateTime verificationDate;

    public VerificationResult(int resultId, int claimId, int verifiedByUserId,
                               ClaimStatus decision, String remarks) {
        this.resultId = resultId;
        this.claimId = claimId;
        this.verifiedByUserId = verifiedByUserId;
        this.decision = decision;
        this.remarks = remarks;
        this.verificationDate = LocalDateTime.now();
    }

    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getVerifiedByUserId() { return verifiedByUserId; }
    public void setVerifiedByUserId(int verifiedByUserId) { this.verifiedByUserId = verifiedByUserId; }

    public ClaimStatus getDecision() { return decision; }
    public void setDecision(ClaimStatus decision) { this.decision = decision; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDateTime verificationDate) { this.verificationDate = verificationDate; }

    @Override
    public String toString() {
        return "VerificationResult [claimId=" + claimId + ", decision=" + decision
                + ", remarks=" + remarks + ", date=" + verificationDate + "]";
    }
}
