package com.reclaim.service;

import com.reclaim.model.Item;
import com.reclaim.repository.ItemRepository;
import java.util.ArrayList;

public class SearchService {
    private ItemRepository itemRepository;

    public SearchService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public ArrayList<Item> searchByKeyword(String keyword) {
        ArrayList<Item> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return results;
        String lower = keyword.toLowerCase();
        for (Item item : itemRepository.getAllItems()) {
            if (item.getName().toLowerCase().contains(lower)
                    || item.getDescription().toLowerCase().contains(lower)
                    || item.getCategory().name().toLowerCase().contains(lower)
                    || item.getFoundLocation().toLowerCase().contains(lower)) {
                results.add(item);
            }
        }
        return results;
    }

    public void displaySearchResults(Item item) {
        System.out.println("  ID: " + item.getItemId()
                + " | " + item.getName()
                + " [" + item.getItemType() + "]"
                + " | Status: " + item.getStatus()
                + " | Found at: " + item.getFoundLocation()
                + " | Desc: " + item.getDescription());
    }

    public void displayAllResults(ArrayList<Item> items) {
        if (items.isEmpty()) { System.out.println("No items found."); return; }
        System.out.println("\n--- Search Results (" + items.size() + ") ---");
        for (Item item : items) displaySearchResults(item);
    }
}
