package com.reclaim.ui;

import com.reclaim.model.*;
import com.reclaim.repository.*;
import com.reclaim.service.*;
import com.reclaim.util.InputHandler;
import java.util.Scanner;

public class MainMenu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputHandler input = new InputHandler(scanner);

        // Initialize repositories
        UserRepository userRepository = new UserRepository();
        ItemRepository itemRepository = new ItemRepository();
        LostReportRepository lostReportRepository = new LostReportRepository();
        ClaimRepository claimRepository = new ClaimRepository();
        HandoverRepository handoverRepository = new HandoverRepository();

        // Initialize services
        NotificationService notificationService = new NotificationService();
        UserService userService = new UserService(userRepository);
        ItemService itemService = new ItemService(itemRepository);
        LostReportService lostReportService = new LostReportService(lostReportRepository);
        ClaimService claimService = new ClaimService(claimRepository, itemRepository, notificationService);
        HandoverService handoverService = new HandoverService(handoverRepository, claimService, notificationService);
        AdminService adminService = new AdminService(userService, itemService, claimService, handoverService, lostReportService);
        AuthService authService = new AuthService(userRepository);
        VerificationService verificationService = new VerificationService(claimService);
        SearchService searchService = new SearchService(itemRepository);

        // Seed admin account
        authService.seedAdmin(userRepository);

        System.out.println("========================================");
        System.out.println("      reClaim - Lost & Found");
        System.out.println("    University Management System");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Register as Student");
            System.out.println("2. Register as Finder");
            System.out.println("3. Login");
            System.out.println("4. Exit");
            System.out.println("================================");

            int choice = input.readIntInRange("Enter choice: ", 1, 4);

            switch (choice) {
                case 1: {
                    System.out.println("\n--- Student Registration ---");
                    String name  = input.readString("Full Name: ");
                    String email = input.readString("Email: ");
                    String phone = input.readString("Phone: ");
                    String pass  = input.readString("Password: ");
                    authService.registerStudent(name, email, phone, pass);
                    break;
                }
                case 2: {
                    System.out.println("\n--- Finder Registration ---");
                    String name  = input.readString("Full Name: ");
                    String email = input.readString("Email: ");
                    String phone = input.readString("Phone: ");
                    String pass  = input.readString("Password: ");
                    authService.registerFinder(name, email, phone, pass);
                    break;
                }
                case 3: {
                    System.out.println("\n--- Login ---");
                    String email = input.readString("Email: ");
                    String pass  = input.readString("Password: ");
                    User user = authService.login(email, pass);
                    if (user != null) {
                        switch (user.getRole()) {
                            case STUDENT:
                                StudentMenu.show(user, itemService, claimService, lostReportService, notificationService, scanner);
                                break;
                            case FINDER:
                                FinderMenu.show(user, itemService, claimService, handoverService, lostReportService, verificationService, notificationService, scanner);
                                break;
                            case ADMIN:
                                AdminMenu.show(user, adminService, authService, verificationService, notificationService, scanner);
                                break;
                        }
                    }
                    break;
                }
                case 4:
                    System.out.println("Thank you for using reClaim. Goodbye!");
                    running = false;
                    break;
            }
        }
        notificationService.close();
        scanner.close();
    }
}
