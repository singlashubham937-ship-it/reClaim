package com.reclaim.repository;

import com.reclaim.model.LostReport;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class LostReportRepository {
    public boolean addReport(LostReport report) {
        if (report == null) return false;
        String sql = "INSERT INTO lost_reports (item_id, finder_id, date_reported, report_description) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, report.getItemId());
            statement.setInt(2, report.getFinderId());
            statement.setDate(3, Date.valueOf(report.getDateReported()));
            statement.setString(4, report.getReportDescription());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) report.setReportId(keys.getInt(1));
            }
            return true;
        } catch (Exception e) {
            System.err.println("Database error while adding lost report: " + e.getMessage());
            return false;
        }
    }

    public LostReport getReportById(int reportId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM lost_reports WHERE report_id = ?")) {
            statement.setInt(1, reportId);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? mapReport(result) : null; }
        } catch (Exception e) { System.err.println("Database error while finding lost report: " + e.getMessage()); return null; }
    }

    public ArrayList<LostReport> getAllReports() {
        ArrayList<LostReport> reports = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM lost_reports");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) reports.add(mapReport(result));
        } catch (Exception e) { System.err.println("Database error while listing lost reports: " + e.getMessage()); }
        return reports;
    }

    public ArrayList<LostReport> getReportsByFinderId(int finderId) {
        ArrayList<LostReport> reports = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM lost_reports WHERE finder_id = ?")) {
            statement.setInt(1, finderId);
            try (ResultSet result = statement.executeQuery()) { while (result.next()) reports.add(mapReport(result)); }
        } catch (Exception e) { System.err.println("Database error while listing finder reports: " + e.getMessage()); }
        return reports;
    }

    public boolean removeReport(int reportId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM lost_reports WHERE report_id = ?")) {
            statement.setInt(1, reportId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) { System.err.println("Database error while removing lost report: " + e.getMessage()); return false; }
    }

    private LostReport mapReport(ResultSet result) throws Exception {
        return new LostReport(result.getInt("report_id"), result.getInt("item_id"), result.getInt("finder_id"),
                result.getDate("date_reported").toLocalDate(), result.getString("report_description"));
    }
}
