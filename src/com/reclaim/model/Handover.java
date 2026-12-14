package com.reclaim.model;

import java.time.LocalDateTime;

public class Handover {
    private int handoverId;
    private int itemId;
    private int claimId;
    private int finderId;
    private int ownerId;
    private LocalDateTime handoverDate;
    private String handoverLocation;
    private String remarks;
    private boolean confirmed;

    public Handover(int handoverId, int itemId, int claimId, int finderId, int ownerId,
                    LocalDateTime handoverDate, String handoverLocation, String remarks, boolean confirmed) {
        this.handoverId = handoverId;
        this.itemId = itemId;
        this.claimId = claimId;
        this.finderId = finderId;
        this.ownerId = ownerId;
        this.handoverDate = handoverDate != null ? handoverDate : LocalDateTime.now();
        this.handoverLocation = handoverLocation;
        this.remarks = remarks;
        this.confirmed = confirmed;
    }

    public int getHandoverId() { return handoverId; }
    public void setHandoverId(int handoverId) { this.handoverId = handoverId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getFinderId() { return finderId; }
    public void setFinderId(int finderId) { this.finderId = finderId; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public LocalDateTime getHandoverDate() { return handoverDate; }
    public void setHandoverDate(LocalDateTime handoverDate) { this.handoverDate = handoverDate; }

    public String getHandoverLocation() { return handoverLocation; }
    public void setHandoverLocation(String handoverLocation) { this.handoverLocation = handoverLocation; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    public void confirm() { this.confirmed = true; }

    @Override
    public String toString() {
        return "Handover [handoverId=" + handoverId + ", itemId=" + itemId
                + ", claimId=" + claimId + ", location=" + handoverLocation
                + ", confirmed=" + confirmed + "]";
    }
}
