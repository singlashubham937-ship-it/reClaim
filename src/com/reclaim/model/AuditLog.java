package com.reclaim.model;

import java.time.LocalDateTime;

public class AuditLog {
    private int logId;
    private int userId;
    private String action;
    private String description;
    private LocalDateTime dateTime;

    public AuditLog(int logId, int userId, String action, String description, LocalDateTime dateTime) {
        this.logId = logId;
        this.userId = userId;
        this.action = action;
        this.description = description;
        this.dateTime = dateTime != null ? dateTime : LocalDateTime.now();
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    @Override
    public String toString() {
        return "AuditLog [logId=" + logId + ", userId=" + userId + ", action=" + action
                + ", description=" + description + ", dateTime=" + dateTime + "]";
    }
}
