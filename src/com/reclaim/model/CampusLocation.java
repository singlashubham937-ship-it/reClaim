package com.reclaim.model;

public class CampusLocation {
    private int locationId;
    private String buildingName;
    private String roomNumber;
    private String floor;
    private String description;

    public CampusLocation(int locationId, String buildingName, String roomNumber, String floor, String description) {
        this.locationId = locationId;
        this.buildingName = buildingName;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.description = description;
    }

    public int getLocationId() { return locationId; }
    public void setLocationId(int locationId) { this.locationId = locationId; }

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return buildingName + ", Floor " + floor + ", Room " + roomNumber
                + (description != null && !description.isEmpty() ? " (" + description + ")" : "");
    }
}
