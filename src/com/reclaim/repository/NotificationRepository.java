package com.reclaim.repository;

import com.reclaim.model.Notification;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

public class NotificationRepository {

    public boolean addNotification(Notification notification) {
        if (notification == null) return false;

        String sql = "INSERT INTO notifications (recipient_id, message, created_at, is_read) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, notification.getRecipientId());
            statement.setString(2, notification.getMessage());
            statement.setTimestamp(3, Timestamp.valueOf(notification.getDate()));
            statement.setBoolean(4, notification.isRead());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) notification.setNotificationId(keys.getInt(1));
            }
            return true;
        } catch (Exception e) {
            System.err.println("Database error while adding notification: " + e.getMessage());
            return false;
        }
    }

    public Notification getNotificationById(int notificationId) {
        String sql = "SELECT * FROM notifications WHERE notification_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notificationId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapNotification(result) : null;
            }
        } catch (Exception e) {
            System.err.println("Database error while finding notification: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Notification> getNotificationsByRecipient(int recipientId) {
        ArrayList<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE recipient_id = ? ORDER BY created_at DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, recipientId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) notifications.add(mapNotification(result));
            }
        } catch (Exception e) {
            System.err.println("Database error while listing notifications: " + e.getMessage());
        }
        return notifications;
    }

    public ArrayList<Notification> getAllNotifications() {
        ArrayList<Notification> notifications = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM notifications ORDER BY created_at DESC");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) notifications.add(mapNotification(result));
        } catch (Exception e) {
            System.err.println("Database error while listing all notifications: " + e.getMessage());
        }
        return notifications;
    }

    public boolean markNotificationAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notificationId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Database error while updating notification: " + e.getMessage());
            return false;
        }
    }

    public boolean removeNotification(int notificationId) {
        String sql = "DELETE FROM notifications WHERE notification_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, notificationId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Database error while removing notification: " + e.getMessage());
            return false;
        }
    }

    private Notification mapNotification(ResultSet result) throws Exception {
        int id = result.getInt("notification_id");
        int recipientId = result.getInt("recipient_id");
        String message = result.getString("message");
        java.time.LocalDateTime date = result.getTimestamp("created_at").toLocalDateTime();
        boolean isRead = result.getBoolean("is_read");
        return new Notification(id, recipientId, message, date, isRead);
    }
}
