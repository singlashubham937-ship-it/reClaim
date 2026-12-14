package com.reclaim.service;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.model.Claim;
import com.reclaim.model.OwnershipProof;
import com.reclaim.model.VerificationResult;
import java.util.ArrayList;

public class VerificationService {
    private ClaimService claimService;
    private ArrayList<VerificationResult> results;
    private int nextResultId = 1;

    public VerificationService(ClaimService claimService) {
        this.claimService = claimService;
        this.results = new ArrayList<>();
    }

    public VerificationResult verifyAndApprove(int claimId, int verifierId, String remarks) {
        claimService.approveClaim(claimId, verifierId, remarks);
        VerificationResult result = new VerificationResult(nextResultId++, claimId, verifierId, ClaimStatus.APPROVED, remarks);
        results.add(result);
        return result;
    }

    public VerificationResult verifyAndReject(int claimId, int verifierId, String remarks) {
        claimService.rejectClaim(claimId, verifierId, remarks);
        VerificationResult result = new VerificationResult(nextResultId++, claimId, verifierId, ClaimStatus.REJECTED, remarks);
        results.add(result);
        return result;
    }

    public void displayOwnershipProof(int claimId) {
        Claim claim = claimService.getClaimById(claimId);
        if (claim == null) { System.out.println("Claim #" + claimId + " not found."); return; }
        System.out.println("\n--- Ownership Proof for Claim #" + claimId + " ---");
        OwnershipProof proof = claim.getOwnershipProof();
        if (proof != null) proof.displayProof();
        else System.out.println("No proof available.");
    }

    public ArrayList<VerificationResult> getAllResults() { return results; }
}
