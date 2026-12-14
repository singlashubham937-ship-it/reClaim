package com.reclaim.repository;

import com.reclaim.enums.ItemCategory;
import com.reclaim.enums.ItemStatus;
import com.reclaim.model.AccessoryItem;
import com.reclaim.model.DocumentItem;
import com.reclaim.model.ElectronicsItem;
import com.reclaim.model.Item;
import com.reclaim.model.PersonalBelongingItem;
import com.reclaim.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class ItemRepository {

    public boolean addItem(Item item) {
        if (item == null) return false;
        String sql = "INSERT INTO items (name, description, category, status, found_location, current_location, finder_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getDescription());
            statement.setString(3, item.getCategory().name());
            statement.setString(4, item.getStatus().name());
            statement.setString(5, item.getFoundLocation());
            statement.setString(6, item.getCurrentLocation());
            statement.setInt(7, item.getFinderId());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) item.setItemId(keys.getInt(1));
            }
            return true;
        } catch (Exception e) {
            System.err.println("Database error while adding item: " + e.getMessage());
            return false;
        }
    }

    public Item getItemById(int itemId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM items WHERE item_id = ?")) {
            statement.setInt(1, itemId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapItem(result) : null;
            }
        } catch (Exception e) {
            System.err.println("Database error while finding item: " + e.getMessage());
            return null;
        }
    }

    public ArrayList<Item> getAllItems() {
        ArrayList<Item> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM items");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) items.add(mapItem(result));
        } catch (Exception e) {
            System.err.println("Database error while listing items: " + e.getMessage());
        }
        return items;
    }

    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM items WHERE status = 'AVAILABLE'");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) items.add(mapItem(result));
        } catch (Exception e) {
            System.err.println("Database error while listing available items: " + e.getMessage());
        }
        return items;
    }

    public boolean updateItemStatus(int itemId, ItemStatus status) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE items SET status = ? WHERE item_id = ?")) {
            statement.setString(1, status.name());
            statement.setInt(2, itemId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Database error while updating item status: " + e.getMessage());
            return false;
        }
    }

    public boolean removeItem(int itemId) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM items WHERE item_id = ?")) {
            statement.setInt(1, itemId);
            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Database error while removing item: " + e.getMessage());
            return false;
        }
    }

    private Item mapItem(ResultSet result) throws Exception {
        int id = result.getInt("item_id");
        String name = result.getString("name");
        String description = result.getString("description");
        ItemCategory category = ItemCategory.valueOf(result.getString("category"));
        String foundLocation = result.getString("found_location");
        String currentLocation = result.getString("current_location");
        int finderId = result.getInt("finder_id");

        Item item;
        switch (category) {
            case ELECTRONICS: item = new ElectronicsItem(id, name, description, foundLocation, currentLocation, finderId); break;
            case DOCUMENT: item = new DocumentItem(id, name, description, foundLocation, currentLocation, finderId); break;
            case PERSONAL_BELONGING: item = new PersonalBelongingItem(id, name, description, foundLocation, currentLocation, finderId); break;
            default: item = new AccessoryItem(id, name, description, foundLocation, currentLocation, finderId); break;
        }
        item.setStatus(ItemStatus.valueOf(result.getString("status")));
        return item;
    }
}
