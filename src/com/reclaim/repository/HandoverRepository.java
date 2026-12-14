package com.reclaim.repository;

import com.reclaim.model.Handover;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Statement;
import java.util.ArrayList;

public class HandoverRepository {
    public boolean addHandover(Handover handover) {
        if (handover == null) return false;
        String sql = "INSERT INTO handovers (item_id, claim_id, finder_id, owner_id, handover_date, handover_location, remarks, confirmed) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, handover.getItemId());
            statement.setInt(2, handover.getClaimId());
            statement.setInt(3, handover.getFinderId());
            statement.setInt(4, handover.getOwnerId());
            statement.setTimestamp(5, Timestamp.valueOf(handover.getHandoverDate()));
            statement.setString(6, handover.getHandoverLocation());
            statement.setString(7, handover.getRemarks());
            statement.setBoolean(8, handover.isConfirmed());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) { if (keys.next()) handover.setHandoverId(keys.getInt(1)); }
            return true;
        } catch (Exception e) { System.err.println("Database error while adding handover: " + e.getMessage()); return false; }
    }

    public Handover getHandoverById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM handovers WHERE handover_id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? mapHandover(result) : null; }
        } catch (Exception e) { return null; }
    }

    public Handover getHandoverByClaimId(int claimId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM handovers WHERE claim_id = ? LIMIT 1")) {
            statement.setInt(1, claimId);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? mapHandover(result) : null; }
        } catch (Exception e) { return null; }
    }

    public ArrayList<Handover> getAllHandovers() { return findByQuery("SELECT * FROM handovers", null); }
    public ArrayList<Handover> getHandoversByFinderId(int finderId) { return findByQuery("SELECT * FROM handovers WHERE finder_id = ?", finderId); }
    public ArrayList<Handover> getHandoversByOwnerId(int ownerId) { return findByQuery("SELECT * FROM handovers WHERE owner_id = ?", ownerId); }

    private ArrayList<Handover> findByQuery(String sql, Integer id) {
        ArrayList<Handover> handovers = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (id != null) statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { while (result.next()) handovers.add(mapHandover(result)); }
        } catch (Exception e) { System.err.println("Database error while listing handovers: " + e.getMessage()); }
        return handovers;
    }

    private Handover mapHandover(ResultSet result) throws Exception {
        return new Handover(result.getInt("handover_id"), result.getInt("item_id"), result.getInt("claim_id"),
                result.getInt("finder_id"), result.getInt("owner_id"),
                result.getTimestamp("handover_date").toLocalDateTime(), result.getString("handover_location"),
                result.getString("remarks"), result.getBoolean("confirmed"));
    }
}
