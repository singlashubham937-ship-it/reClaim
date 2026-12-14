package com.reclaim.repository;

import com.reclaim.enums.ClaimStatus;
import com.reclaim.model.Claim;
import com.reclaim.model.OwnershipProof;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Statement;
import java.util.ArrayList;

public class ClaimRepository {
    public boolean addClaim(Claim claim) {
        if (claim == null || claim.getOwnershipProof() == null) return false;
        String sql = "INSERT INTO claims (item_id, student_id, finder_id, claim_status, claim_date, verification_remarks, "
                + "proof_id, proof_item_id, proof_student_id, item_colour, brand, identifying_description, additional_details, submission_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            OwnershipProof proof = claim.getOwnershipProof();
            statement.setInt(1, claim.getItemId());
            statement.setInt(2, claim.getStudentId());
            statement.setInt(3, claim.getFinderId());
            statement.setString(4, claim.getClaimStatus().name());
            statement.setTimestamp(5, Timestamp.valueOf(claim.getClaimDate()));
            statement.setString(6, claim.getVerificationRemarks());
            statement.setInt(7, proof.getProofId());
            statement.setInt(8, proof.getItemId());
            statement.setInt(9, proof.getStudentId());
            statement.setString(10, proof.getItemColour());
            statement.setString(11, proof.getBrand());
            statement.setString(12, proof.getIdentifyingDescription());
            statement.setString(13, proof.getAdditionalOwnershipDetails());
            statement.setTimestamp(14, Timestamp.valueOf(proof.getSubmissionDate()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) { if (keys.next()) claim.setClaimId(keys.getInt(1)); }
            return true;
        } catch (Exception e) { System.err.println("Database error while adding claim: " + e.getMessage()); return false; }
    }

    public Claim getClaimById(int claimId) {
        return findOne("SELECT * FROM claims WHERE claim_id = ?", claimId);
    }

    public ArrayList<Claim> getAllClaims() { return findMany("SELECT * FROM claims", null); }
    public ArrayList<Claim> getClaimsByStudentId(int studentId) { return findMany("SELECT * FROM claims WHERE student_id = ?", studentId); }
    public ArrayList<Claim> getClaimsByItemId(int itemId) { return findMany("SELECT * FROM claims WHERE item_id = ?", itemId); }
    public ArrayList<Claim> getClaimsByFinderId(int finderId) { return findMany("SELECT * FROM claims WHERE finder_id = ?", finderId); }
    public ArrayList<Claim> getActiveClaims() { return findMany("SELECT * FROM claims WHERE claim_status IN ('PENDING', 'APPROVED')", null); }

    public boolean updateClaim(Claim claim) {
        String sql = "UPDATE claims SET claim_status = ?, verification_remarks = ?, finder_id = ? WHERE claim_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, claim.getClaimStatus().name());
            statement.setString(2, claim.getVerificationRemarks());
            statement.setInt(3, claim.getFinderId());
            statement.setInt(4, claim.getClaimId());
            return statement.executeUpdate() > 0;
        } catch (Exception e) { System.err.println("Database error while updating claim: " + e.getMessage()); return false; }
    }

    public boolean removeClaim(int claimId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM claims WHERE claim_id = ?")) {
            statement.setInt(1, claimId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    private Claim findOne(String sql, int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? mapClaim(result) : null; }
        } catch (Exception e) { return null; }
    }

    private ArrayList<Claim> findMany(String sql, Integer id) {
        ArrayList<Claim> claims = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (id != null) statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { while (result.next()) claims.add(mapClaim(result)); }
        } catch (Exception e) { System.err.println("Database error while listing claims: " + e.getMessage()); }
        return claims;
    }

    private Claim mapClaim(ResultSet result) throws Exception {
        OwnershipProof proof = new OwnershipProof(result.getInt("proof_id"), result.getInt("proof_item_id"),
                result.getInt("proof_student_id"), result.getString("item_colour"), result.getString("brand"),
                result.getString("identifying_description"), result.getString("additional_details"));
        if (result.getTimestamp("submission_date") != null) proof.setSubmissionDate(result.getTimestamp("submission_date").toLocalDateTime());

        Claim claim = new Claim(result.getInt("claim_id"), result.getInt("item_id"), result.getInt("student_id"),
                result.getInt("finder_id"), proof);
        claim.setClaimStatus(ClaimStatus.valueOf(result.getString("claim_status")));
        claim.setClaimDate(result.getTimestamp("claim_date").toLocalDateTime());
        claim.setVerificationRemarks(result.getString("verification_remarks"));
        return claim;
    }
}
