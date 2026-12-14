package com.reclaim.ui;

import com.reclaim.enums.ItemCategory;
import com.reclaim.model.*;
import com.reclaim.service.*;
import com.reclaim.util.InputHandler;
import java.util.ArrayList;
import java.util.Scanner;

public class FinderMenu {

    public static void show(User finder, ItemService itemService, ClaimService claimService,
                            HandoverService handoverService, LostReportService lostReportService,
                            VerificationService verificationService, NotificationService notificationService,
                            Scanner scanner) {
        InputHandler input = new InputHandler(scanner);
        boolean running = true;

        while (running) {
            int unread = notificationService.getUnreadCount(finder.getUserId());
            System.out.println("\n========== FINDER MENU ==========");
            System.out.println("Logged in as: " + finder.getName());
            if (unread > 0) System.out.println("  [" + unread + " unread notification(s)]");
            System.out.println("1.  Report a Found Item");
            System.out.println("2.  View My Reported Items");
            System.out.println("3.  View Claims on My Items");
            System.out.println("4.  View Claim Ownership Proof");
            System.out.println("5.  Approve a Claim");
            System.out.println("6.  Reject a Claim");
            System.out.println("7.  Start Handover (after claim approved)");
            System.out.println("8.  Confirm Physical Handover");
            System.out.println("9.  View My Handovers");
            System.out.println("10. View Notifications");
            System.out.println("11. Logout");
            System.out.println("==================================");

            int choice = input.readIntInRange("Enter choice: ", 1, 11);

            switch (choice) {
                case 1: {
                    System.out.println("\n--- Report Found Item ---");
                    String name  = input.readString("Item name: ");
                    String desc  = input.readString("Description: ");
                    System.out.println("Category: 1=Electronics, 2=Document, 3=Accessory, 4=PersonalBelonging, 5=Other");
                    int catChoice = input.readIntInRange("Category: ", 1, 5);
                    ItemCategory cat;
                    switch (catChoice) {
                        case 1: cat = ItemCategory.ELECTRONICS; break;
                        case 2: cat = ItemCategory.DOCUMENT; break;
                        case 3: cat = ItemCategory.ACCESSORY; break;
                        case 4: cat = ItemCategory.PERSONAL_BELONGING; break;
                        default: cat = ItemCategory.OTHER; break;
                    }
                    String foundLoc   = input.readString("Where was it found?: ");
                    String currentLoc = input.readString("Current storage location: ");
                    itemService.reportFoundItem(name, desc, cat, foundLoc, currentLoc, finder.getUserId());
                    break;
                }
                case 2: {
                    System.out.println("\n--- My Reported Items ---");
                    ArrayList<Item> myItems = itemService.getItemsByFinder(finder.getUserId());
                    if (myItems.isEmpty()) System.out.println("You haven't reported any items yet.");
                    else for (Item item : myItems)
                        System.out.println("  [" + item.getItemId() + "] " + item.getName()
                                + " | " + item.getStatus() + " | Found at: " + item.getFoundLocation());
                    break;
                }
                case 3: {
                    System.out.println("\n--- Claims on My Items ---");
                    ArrayList<Claim> claims = claimService.getClaimsForFinder(finder.getUserId());
                    if (claims.isEmpty()) System.out.println("No claims on your items.");
                    else for (Claim c : claims) c.displayClaimDetails();
                    break;
                }
                case 4: {
                    int claimId = input.readInt("Enter Claim ID to view proof: ");
                    verificationService.displayOwnershipProof(claimId);
                    break;
                }
                case 5: {
                    int claimId = input.readInt("Enter Claim ID to approve: ");
                    String remarks = input.readOptionalString("Approval remarks [optional]: ");
                    try {
                        claimService.approveClaim(claimId, finder.getUserId(), remarks.isEmpty() ? "Approved by finder" : remarks);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 6: {
                    int claimId = input.readInt("Enter Claim ID to reject: ");
                    String remarks = input.readString("Rejection reason: ");
                    try {
                        claimService.rejectClaim(claimId, finder.getUserId(), remarks);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 7: {
                    int claimId  = input.readInt("Enter Claim ID to start handover: ");
                    String loc   = input.readString("Handover location: ");
                    String rem   = input.readOptionalString("Remarks [optional]: ");
                    try {
                        Handover ho = handoverService.startHandover(claimId, loc, rem);
                        System.out.println("Handover #" + ho.getHandoverId() + " created.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 8: {
                    int hoId = input.readInt("Enter Handover ID to confirm: ");
                    try {
                        handoverService.confirmHandover(hoId, finder.getUserId());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 9: {
                    System.out.println("\n--- My Handovers ---");
                    ArrayList<Handover> handovers = handoverService.getHandoversByFinder(finder.getUserId());
                    if (handovers.isEmpty()) System.out.println("No handovers found.");
                    else for (Handover h : handovers) System.out.println(h);
                    break;
                }
                case 10:
                    notificationService.displayNotifications(finder.getUserId());
                    break;
                case 11:
                    System.out.println("Logging out... Goodbye, " + finder.getName() + "!");
                    running = false;
                    break;
            }
        }
    }
}
