
package com.reclaim.repository;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.model.Claim;

import java.util.ArrayList;

/**
 * Repository holding in-memory Claim records.
 * Provides CRUD operations for claims.
 */
public class ClaimRepository {

    private final ArrayList<Claim> claims;

    public ClaimRepository() {
        this.claims = new ArrayList<>();
    }

    // CREATE: Add a new claim
    public boolean addClaim(Claim claim) {
        if (claim == null) {
            return false;
        }

        if (findClaimById(claim.getClaimId()) != null) {
            return false;
        }

        return claims.add(claim);
    }

    // READ: Get all claims
    public ArrayList<Claim> getAllClaims() {
        return new ArrayList<>(claims);
    }

    // READ: Find claim by ID
    public Claim findClaimById(int claimId) {
        for (Claim claim : claims) {
            if (claim.getClaimId() == claimId) {
                return claim;
            }
        }
        return null;
    }

    public Claim getClaimById(int claimId) {
        return findClaimById(claimId);
    }

    // READ: Find claims by student ID
    public ArrayList<Claim> findClaimsByStudentId(int studentId) {
        ArrayList<Claim> result = new ArrayList<>();

        for (Claim claim : claims) {
            if (claim.getStudentId() == studentId) {
                result.add(claim);
            }
        }

        return result;
    }

    public ArrayList<Claim> getClaimsByStudentId(int studentId) {
        return findClaimsByStudentId(studentId);
    }

    // READ: Find claims by item ID
    public ArrayList<Claim> findClaimsByItemId(int itemId) {
        ArrayList<Claim> result = new ArrayList<>();

        for (Claim claim : claims) {
            if (claim.getItemId() == itemId) {
                result.add(claim);
            }
        }

        return result;
    }

    public ArrayList<Claim> getClaimsByItemId(int itemId) {
        return findClaimsByItemId(itemId);
    }

    // READ: Get claims by status
    public ArrayList<Claim> getClaimsByStatus(ClaimStatus status) {
        ArrayList<Claim> result = new ArrayList<>();

        if (status == null) {
            return result;
        }

        for (Claim claim : claims) {
            if (claim.getClaimStatus() == status) {
                result.add(claim);
            }
        }

        return result;
    }

    // UPDATE: Update an existing claim
    public boolean updateClaim(Claim updatedClaim) {
        if (updatedClaim == null) {
            return false;
        }

        for (int i = 0; i < claims.size(); i++) {
            if (claims.get(i).getClaimId() == updatedClaim.getClaimId()) {
                claims.set(i, updatedClaim);
                return true;
            }
        }

        return false;
    }

    // UPDATE: Update claim status using claim ID
    public boolean updateClaimStatus(
            int claimId, ClaimStatus newStatus, String remarks) {

        Claim claim = findClaimById(claimId);

        if (claim == null || newStatus == null) {
            return false;
        }

        claim.updateClaimStatus(newStatus, remarks);
        return true;
    }

    // DELETE: Delete claim by ID
    public boolean deleteClaim(int claimId) {
        Claim claim = findClaimById(claimId);

        if (claim == null) {
            return false;
        }

        return claims.remove(claim);
    }

    // READ: Get all pending claims
    public ArrayList<Claim> getPendingClaims() {
        return getClaimsByStatus(ClaimStatus.PENDING);
    }

    // READ: Get total number of claims
    public int size() {
        return claims.size();
    }
}
