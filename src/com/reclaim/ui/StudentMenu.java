package com.reclaim.ui;

import com.reclaim.model.*;
import com.reclaim.service.*;
import com.reclaim.util.InputHandler;
import java.util.ArrayList;
import java.util.Scanner;

public class StudentMenu {

    public static void show(User student, ItemService itemService, ClaimService claimService,
                            LostReportService lostReportService, NotificationService notificationService,
                            Scanner scanner) {
        InputHandler input = new InputHandler(scanner);
        boolean running = true;

        while (running) {
            int unread = notificationService.getUnreadCount(student.getUserId());
            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("Logged in as: " + student.getName());
            if (unread > 0) System.out.println("  [" + unread + " unread notification(s)]");
            System.out.println("1. Browse Available Items");
            System.out.println("2. Search Items");
            System.out.println("3. Submit a Claim");
            System.out.println("4. View My Claims");
            System.out.println("5. Report a Lost Item");
            System.out.println("6. View My Lost Reports");
            System.out.println("7. View Notifications");
            System.out.println("8. Mark Notification as Read");
            System.out.println("9. Logout");
            System.out.println("===================================");

            int choice = input.readIntInRange("Enter choice: ", 1, 9);

            switch (choice) {
                case 1: {
                    System.out.println("\n--- Available Found Items ---");
                    ArrayList<Item> available = itemService.getAvailableItems();
                    if (available.isEmpty()) System.out.println("No items available right now.");
                    else for (Item item : available)
                        System.out.println("  [" + item.getItemId() + "] " + item.getName()
                                + " (" + item.getItemType() + ") - " + item.getFoundLocation());
                    break;
                }
                case 2: {
                    String keyword = input.readString("Enter search keyword: ");
                    ArrayList<Item> results = itemService.searchItems(keyword);
                    if (results.isEmpty()) System.out.println("No items matched your search.");
                    else for (Item item : results)
                        System.out.println("  [" + item.getItemId() + "] " + item.getName()
                                + " - " + item.getDescription());
                    break;
                }
                case 3: {
                    System.out.println("\n--- Submit Item Claim ---");
                    int itemId = input.readInt("Enter Item ID to claim: ");
                    String colour = input.readString("Item colour: ");
                    String brand  = input.readString("Brand (or N/A): ");
                    String desc   = input.readString("Identifying description (scratches, stickers, marks): ");
                    String extra  = input.readOptionalString("Additional proof (receipt, roll no.) [optional]: ");
                    OwnershipProof proof = new OwnershipProof(colour, brand, desc, extra);
                    try {
                        Claim claim = claimService.submitClaim(itemId, student.getUserId(), proof);
                        System.out.println("Claim #" + claim.getClaimId() + " submitted successfully!");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 4: {
                    System.out.println("\n--- My Claims ---");
                    ArrayList<Claim> myClaims = claimService.viewStudentClaims(student.getUserId());
                    if (myClaims.isEmpty()) System.out.println("You have not submitted any claims yet.");
                    else for (Claim c : myClaims) c.displayClaimDetails();
                    break;
                }
                case 5: {
                    System.out.println("\n--- Report Lost Item ---");
                    int itemId = input.readInt("Item ID (if known, else enter 0): ");
                    String desc = input.readString("Description of lost item: ");
                    lostReportService.reportLostItem(student.getUserId(), itemId, desc);
                    break;
                }
                case 6: {
                    System.out.println("\n--- My Lost Reports ---");
                    ArrayList<LostReport> reports = lostReportService.getReportsByFinderId(student.getUserId());
                    if (reports.isEmpty()) System.out.println("No lost reports submitted.");
                    else for (LostReport r : reports) System.out.println(r);
                    break;
                }
                case 7:
                    notificationService.displayNotifications(student.getUserId());
                    break;
                case 8: {
                    int notifId = input.readInt("Enter Notification ID to mark as read: ");
                    if (notificationService.markNotificationAsRead(notifId))
                        System.out.println("Notification #" + notifId + " marked as read.");
                    else
                        System.out.println("Notification #" + notifId + " not found.");
                    break;
                }
                case 9:
                    System.out.println("Logging out... Goodbye, " + student.getName() + "!");
                    running = false;
                    break;
            }
        }
    }
}
