package com.reclaim.service;

import com.reclaim.model.AuditLog;
import com.reclaim.model.Claim;
import com.reclaim.model.Handover;
import com.reclaim.model.Item;
import com.reclaim.model.User;
import com.reclaim.util.IdGenerator;
import java.util.ArrayList;

public class AdminService {
    private UserService userService;
    private ItemService itemService;
    private ClaimService claimService;
    private HandoverService handoverService;
    private LostReportService lostReportService;
    private ArrayList<AuditLog> auditLogs;

    public AdminService(UserService userService, ItemService itemService, ClaimService claimService,
                        HandoverService handoverService, LostReportService lostReportService) {
        this.userService = userService;
        this.itemService = itemService;
        this.claimService = claimService;
        this.handoverService = handoverService;
        this.lostReportService = lostReportService;
        this.auditLogs = new ArrayList<>();
    }

    public ArrayList<User> getAllUsers() { return userService.getAllUsers(); }
    public ArrayList<Item> getAllItems() { return itemService.getAllItems(); }
    public ArrayList<Claim> getAllClaims() { return claimService.getAllClaims(); }
    public ArrayList<Handover> getAllHandovers() { return handoverService.getAllHandovers(); }

    public boolean removeUser(int userId) { return userService.removeUser(userId); }

    public void logAction(int adminId, String action, String description) {
        int logId = IdGenerator.nextAuditLogId();
        AuditLog log = new AuditLog(logId, adminId, action, description, java.time.LocalDateTime.now());
        auditLogs.add(log);
        System.out.println("[AUDIT] " + action + ": " + description);
    }

    public ArrayList<AuditLog> getAuditLogs() { return auditLogs; }

    public void printSystemStats() {
        System.out.println("\n========== SYSTEM STATISTICS ==========");
        System.out.println("Total Users  : " + getAllUsers().size());
        System.out.println("Total Items  : " + getAllItems().size());
        System.out.println("Total Claims : " + getAllClaims().size());
        System.out.println("Total Handovers: " + getAllHandovers().size());
        System.out.println("========================================");
    }
}
