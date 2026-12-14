package com.reclaim.service;

import com.reclaim.enums.ItemCategory;
import com.reclaim.enums.ItemStatus;
import com.reclaim.model.*;
import com.reclaim.repository.ItemRepository;
import com.reclaim.util.IdGenerator;
import java.util.ArrayList;

public class ItemService {
    private ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Item reportFoundItem(String name, String description, ItemCategory category,
                                String foundLocation, String currentLocation, int finderId) {
        if (name == null || name.trim().isEmpty()) { System.out.println("Item name cannot be empty."); return null; }
        if (description == null || description.trim().isEmpty()) { System.out.println("Description cannot be empty."); return null; }

        int itemId = IdGenerator.nextItemId();
        Item item;
        switch (category) {
            case ELECTRONICS: item = new ElectronicsItem(itemId, name, description, foundLocation, currentLocation, finderId); break;
            case DOCUMENT:    item = new DocumentItem(itemId, name, description, foundLocation, currentLocation, finderId); break;
            case ACCESSORY:   item = new AccessoryItem(itemId, name, description, foundLocation, currentLocation, finderId); break;
            case PERSONAL_BELONGING: item = new PersonalBelongingItem(itemId, name, description, foundLocation, currentLocation, finderId); break;
            default:          item = new AccessoryItem(itemId, name, description, foundLocation, currentLocation, finderId); break;
        }
        itemRepository.addItem(item);
        System.out.println("Item reported successfully! Item ID: " + item.getItemId());
        return item;
    }

    public ArrayList<Item> getAvailableItems() { return itemRepository.getAvailableItems(); }
    public ArrayList<Item> getAllItems() { return itemRepository.getAllItems(); }

    public ArrayList<Item> getItemsByFinder(int finderId) {
        ArrayList<Item> result = new ArrayList<>();
        for (Item item : itemRepository.getAllItems()) {
            if (item.getFinderId() == finderId) result.add(item);
        }
        return result;
    }

    public ArrayList<Item> searchItems(String keyword) {
        ArrayList<Item> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return result;
        String lower = keyword.toLowerCase();
        for (Item item : itemRepository.getAllItems()) {
            if (item.getName().toLowerCase().contains(lower)
                    || item.getDescription().toLowerCase().contains(lower)
                    || item.getCategory().name().toLowerCase().contains(lower)) {
                result.add(item);
            }
        }
        return result;
    }

    public Item getItemById(int itemId) { return itemRepository.getItemById(itemId); }

    public boolean updateItemStatus(int itemId, ItemStatus newStatus) {
        Item item = itemRepository.getItemById(itemId);
        if (item == null) return false;
        boolean updated = itemRepository.updateItemStatus(itemId, newStatus);
        if (updated) item.setStatus(newStatus);
        return updated;
    }
}
