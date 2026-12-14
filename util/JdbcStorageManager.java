package util;

import model.Item;
import model.ItemStatus;
import model.User;
import model.UserRole;
import repository.ItemRepository;
import repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcStorageManager {
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    public JdbcStorageManager(UserRepository userRepository, ItemRepository itemRepository) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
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
        String sql = "INSERT INTO users (user_id, name, email, password, role) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name=VALUES(name), email=VALUES(email), "
                + "password=VALUES(password), role=VALUES(role)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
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
        String sql = "INSERT INTO items (item_id, title, description, finder_id, location, status, found_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE title=VALUES(title), "
                + "description=VALUES(description), finder_id=VALUES(finder_id), location=VALUES(location), "
                + "status=VALUES(status), found_date=VALUES(found_date)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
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
}
