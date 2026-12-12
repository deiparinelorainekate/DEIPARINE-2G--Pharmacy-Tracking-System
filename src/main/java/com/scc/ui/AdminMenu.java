package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final User currentUser;
    private final UserDao userDao;
    private final Scanner scanner;

    public AdminMenu(User currentUser, UserDao userDao, Scanner scanner) {
        this.currentUser = currentUser;
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== ADMINISTRATOR MENU (" + currentUser.username() + ") ===");
            System.out.println("1. View & Approve Pending Accounts");
            System.out.println("2. Manage Medicine Inventory");
            System.out.println("3. View Expiration & Distribution Reports");
            System.out.println("4. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> approvePendingAccounts();
                case "2" -> System.out.println("[Info] Inventory management module ready.");
                case "3" -> System.out.println("[Info] Reports module ready.");
                case "4" -> {
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void approvePendingAccounts() {
        List<User> pending = userDao.getPendingUsers();
        if (pending.isEmpty()) {
            System.out.println("No pending accounts found.");
            return;
        }

        System.out.println("\n--- Pending User Registrations ---");
        for (User u : pending) {
            System.out.printf("ID: %d | Username: %s | Role: %s | Status: %s%n",
                    u.id(), u.username(), u.role(), u.status());
        }

        System.out.print("Enter User ID to approve (or 0 to cancel): ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (id == 0) return;
            if (userDao.approveUser(id)) {
                System.out.println("User ID " + id + " has been APPROVED.");
            } else {
                System.out.println("User ID not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric ID.");
        }
    }
}