package com.reclaim.ui;

import com.reclaim.model.*;
import com.reclaim.service.*;
import com.reclaim.util.InputHandler;
import java.util.ArrayList;
import java.util.Scanner;

public class AdminMenu {

    public static void show(User admin, AdminService adminService, AuthService authService,
                            VerificationService verificationService, NotificationService notificationService,
                            Scanner scanner) {
        InputHandler input = new InputHandler(scanner);
        boolean running = true;

        while (running) {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("Logged in as: " + admin.getName() + " [Admin]");
            System.out.println("1. View All Users");
            System.out.println("2. View All Items");
            System.out.println("3. View All Claims");
            System.out.println("4. View All Handovers");
            System.out.println("5. Remove a User");
            System.out.println("6. View System Statistics");
            System.out.println("7. View Audit Logs");
            System.out.println("8. Logout");
            System.out.println("=================================");

            int choice = input.readIntInRange("Enter choice: ", 1, 8);

            switch (choice) {
                case 1: {
                    System.out.println("\n--- All Users ---");
                    ArrayList<User> users = adminService.getAllUsers();
                    if (users.isEmpty()) System.out.println("No users registered.");
                    else for (User u : users)
                        System.out.println("  [" + u.getUserId() + "] " + u.getName()
                                + " | " + u.getUserType() + " | " + u.getEmail());
                    break;
                }
                case 2: {
                    System.out.println("\n--- All Items ---");
                    ArrayList<Item> items = adminService.getAllItems();
                    if (items.isEmpty()) System.out.println("No items recorded.");
                    else for (Item item : items)
                        System.out.println("  [" + item.getItemId() + "] " + item.getName()
                                + " | " + item.getStatus() + " | " + item.getFoundLocation());
                    break;
                }
                case 3: {
                    System.out.println("\n--- All Claims ---");
                    ArrayList<Claim> claims = adminService.getAllClaims();
                    if (claims.isEmpty()) System.out.println("No claims recorded.");
                    else for (Claim c : claims) c.displayClaimDetails();
                    break;
                }
                case 4: {
                    System.out.println("\n--- All Handovers ---");
                    ArrayList<Handover> handovers = adminService.getAllHandovers();
                    if (handovers.isEmpty()) System.out.println("No handovers recorded.");
                    else for (Handover h : handovers) System.out.println(h);
                    break;
                }
                case 5: {
                    int userId = input.readInt("Enter User ID to remove: ");
                    if (adminService.removeUser(userId))
                        adminService.logAction(admin.getUserId(), "REMOVE_USER", "Removed user ID " + userId);
                    break;
                }
                case 6:
                    adminService.printSystemStats();
                    break;
                case 7: {
                    System.out.println("\n--- Audit Logs ---");
                    ArrayList<AuditLog> logs = adminService.getAuditLogs();
                    if (logs.isEmpty()) System.out.println("No audit logs yet.");
                    else for (AuditLog log : logs) System.out.println(log);
                    break;
                }
                case 8:
                    System.out.println("Logging out... Goodbye, " + admin.getName() + "!");
                    running = false;
                    break;
            }
        }
    }
}
