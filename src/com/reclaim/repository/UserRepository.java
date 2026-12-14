package com.reclaim.repository;

import com.reclaim.enums.UserRole;
import com.reclaim.model.Admin;
import com.reclaim.model.Finder;
import com.reclaim.model.Student;
import com.reclaim.model.User;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class UserRepository {

    public boolean addUser(User user) {
        if (user == null) return false;
        if (findUserByEmail(user.getEmail()) != null) return false;

        String sql = "INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            statement.setString(4, user.getPassword());
            statement.setString(5, user.getRole().name());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) user.setUserId(keys.getInt(1));
            }
            return true;
        } catch (Exception e) {
            System.err.println("Database error while adding user: " + e.getMessage());
            return false;
        }
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapUser(result) : null;
            }
        } catch (Exception e) {
            System.err.println("Database error while finding user: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) users.add(mapUser(result));
        } catch (Exception e) {
            System.err.println("Database error while listing users: " + e.getMessage());
        }
        return users;
    }

    public User findUserByEmail(String email) {
        if (email == null) return null;
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapUser(result) : null;
            }
        } catch (Exception e) {
            System.err.println("Database error while finding email: " + e.getMessage());
            return null;
        }
    }

    public boolean removeUser(int userId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
            statement.setInt(1, userId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Database error while removing user: " + e.getMessage());
            return false;
        }
    }

    private User mapUser(ResultSet result) throws Exception {
        int id = result.getInt("user_id");
        String name = result.getString("name");
        String email = result.getString("email");
        String phone = result.getString("phone");
        String password = result.getString("password");
        UserRole role = UserRole.valueOf(result.getString("role"));

        switch (role) {
            case ADMIN: return new Admin(id, name, email, phone, password);
            case FINDER: return new Finder(id, name, email, phone, password);
            default: return new Student(id, name, email, phone, password);
        }
    }
}
