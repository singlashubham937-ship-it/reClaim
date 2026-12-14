package util;

import model.Claim;
import model.ClaimStatus;
import model.Handover;
import model.Item;
import model.ItemStatus;
import model.LostReport;
import model.User;
import model.UserRole;
import repository.ClaimRepository;
import repository.HandoverRepository;
import repository.ItemRepository;
import repository.LostReportRepository;
import repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class JdbcStorageManager {
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final HandoverRepository handoverRepository;
    private final LostReportRepository lostReportRepository;

    public JdbcStorageManager(UserRepository userRepository,
                              ItemRepository itemRepository,
                              ClaimRepository claimRepository,
                              HandoverRepository handoverRepository,
                              LostReportRepository lostReportRepository) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.handoverRepository = handoverRepository;
        this.lostReportRepository = lostReportRepository;
    }

    public void loadAll() throws SQLException {
        loadUsers();
        loadItems();
        loadClaims();
        loadHandovers();
        loadLostReports();
    }

    public void saveAll() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                saveUsers(connection);
                saveItems(connection);
                saveClaims(connection);
                saveHandovers(connection);
                saveLostReports(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        }
    }

    public void loadUsers() throws SQLException {
        String sql = "SELECT user_id, name, email, password, role FROM users";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                userRepository.addUser(new User(
                        results.getString("user_id"),
                        results.getString("name"),
                        results.getString("email"),
                        results.getString("password"),
                        UserRole.valueOf(results.getString("role"))));
            }
        }
    }

    public void saveUsers() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            saveUsers(connection);
        }
    }

    private void saveUsers(Connection connection) throws SQLException {
        String sql = "INSERT INTO users (user_id, name, email, password, role) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name=VALUES(name), email=VALUES(email), "
                + "password=VALUES(password), role=VALUES(role)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (User user : userRepository.getAllUsers()) {
                statement.setString(1, user.getUserId());
                statement.setString(2, user.getName());
                statement.setString(3, user.getEmail());
                statement.setString(4, user.getPassword());
                statement.setString(5, user.getRole().name());
                statement.executeUpdate();
            }
        }
    }

    public void loadItems() throws SQLException {
        String sql = "SELECT item_id, title, description, finder_id, location, status, found_date FROM items";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                itemRepository.addItem(new Item(
                        results.getString("item_id"),
                        results.getString("title"),
                        results.getString("description"),
                        results.getString("finder_id"),
                        results.getString("location"),
                        ItemStatus.valueOf(results.getString("status")),
                        results.getString("found_date")));
            }
        }
    }

    public void saveItems() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            saveItems(connection);
        }
    }

    private void saveItems(Connection connection) throws SQLException {
        String sql = "INSERT INTO items (item_id, title, description, finder_id, location, status, found_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE title=VALUES(title), "
                + "description=VALUES(description), finder_id=VALUES(finder_id), location=VALUES(location), "
                + "status=VALUES(status), found_date=VALUES(found_date)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Item item : itemRepository.getAllItems()) {
                statement.setString(1, item.getItemId());
                statement.setString(2, item.getTitle());
                statement.setString(3, item.getDescription());
                statement.setString(4, item.getFinderId());
                statement.setString(5, item.getLocation());
                statement.setString(6, item.getStatus().name());
                statement.setString(7, item.getFoundDate());
                statement.executeUpdate();
            }
        }
    }

    public void loadClaims() throws SQLException {
        String sql = "SELECT claim_id, item_id, claimant_id, status, remarks FROM claims";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                claimRepository.addClaim(new Claim(
                        results.getString("claim_id"),
                        results.getString("item_id"),
                        results.getString("claimant_id"),
                        ClaimStatus.valueOf(results.getString("status")),
                        results.getString("remarks")));
            }
        }
    }

    public void saveClaims() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            saveClaims(connection);
        }
    }

    private void saveClaims(Connection connection) throws SQLException {
        String sql = "INSERT INTO claims (claim_id, item_id, claimant_id, status, remarks) "
                + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE item_id=VALUES(item_id), "
                + "claimant_id=VALUES(claimant_id), status=VALUES(status), remarks=VALUES(remarks)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Claim claim : claimRepository.getAllClaims()) {
                statement.setString(1, claim.getClaimId());
                statement.setString(2, claim.getItemId());
                statement.setString(3, claim.getClaimantId());
                statement.setString(4, claim.getStatus().name());
                statement.setString(5, claim.getRemarks());
                statement.executeUpdate();
            }
        }
    }

    public void loadHandovers() throws SQLException {
        String sql = "SELECT handover_id, item_id, claim_id, finder_id, owner_id, handover_date, "
                + "handover_location, remarks, confirmed FROM handovers";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                String date = results.getString("handover_date");
                handoverRepository.addHandover(new Handover(
                        results.getString("handover_id"),
                        results.getString("item_id"),
                        results.getString("claim_id"),
                        results.getString("finder_id"),
                        results.getString("owner_id"),
                        date == null || date.isBlank() ? null : LocalDateTime.parse(date),
                        results.getString("handover_location"),
                        results.getString("remarks"),
                        results.getBoolean("confirmed")));
            }
        }
    }

    public void saveHandovers() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            saveHandovers(connection);
        }
    }

    private void saveHandovers(Connection connection) throws SQLException {
        String sql = "INSERT INTO handovers (handover_id, item_id, claim_id, finder_id, owner_id, "
                + "handover_date, handover_location, remarks, confirmed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE item_id=VALUES(item_id), claim_id=VALUES(claim_id), "
                + "finder_id=VALUES(finder_id), owner_id=VALUES(owner_id), handover_date=VALUES(handover_date), "
                + "handover_location=VALUES(handover_location), remarks=VALUES(remarks), confirmed=VALUES(confirmed)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Handover handover : handoverRepository.getAllHandovers()) {
                statement.setString(1, handover.getHandoverId());
                statement.setString(2, handover.getItemId());
                statement.setString(3, handover.getClaimId());
                statement.setString(4, handover.getFinderId());
                statement.setString(5, handover.getOwnerId());
                statement.setString(6, handover.getHandoverDate() == null
                        ? null : handover.getHandoverDate().toString());
                statement.setString(7, handover.getHandoverLocation());
                statement.setString(8, handover.getRemarks());
                statement.setBoolean(9, handover.isConfirmed());
                statement.executeUpdate();
            }
        }
    }

    public void loadLostReports() throws SQLException {
        String sql = "SELECT report_id, reported_by_user_id, item_name, description, location, report_date "
                + "FROM lost_reports";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                lostReportRepository.addLostReport(new LostReport(
                        results.getString("report_id"),
                        results.getString("reported_by_user_id"),
                        results.getString("item_name"),
                        results.getString("description"),
                        results.getString("location"),
                        results.getString("report_date")));
            }
        }
    }

    public void saveLostReports() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            saveLostReports(connection);
        }
    }

    private void saveLostReports(Connection connection) throws SQLException {
        String sql = "INSERT INTO lost_reports (report_id, reported_by_user_id, item_name, description, "
                + "location, report_date) VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE reported_by_user_id=VALUES(reported_by_user_id), "
                + "item_name=VALUES(item_name), description=VALUES(description), location=VALUES(location), "
                + "report_date=VALUES(report_date)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (LostReport report : lostReportRepository.getAllLostReports()) {
                statement.setString(1, report.getReportId());
                statement.setString(2, report.getReportedByUserId());
                statement.setString(3, report.getItemName());
                statement.setString(4, report.getDescription());
                statement.setString(5, report.getLocation());
                statement.setString(6, report.getReportDate());
                statement.executeUpdate();
            }
        }
    }
}
