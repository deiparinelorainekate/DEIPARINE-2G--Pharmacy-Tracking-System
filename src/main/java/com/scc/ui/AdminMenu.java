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
            System.out.println("\n==============================================");
            System.out.println("  ADMINISTRATOR MENU (" + currentUser.username() + ")");
            System.out.println("==============================================");
            System.out.println("1. View All System Users");
            System.out.println("2. View Pending Registrations");
            System.out.println("3. Approve User Account");
            System.out.println("4. Manage Medicine Inventory");
            System.out.println("5. Logout");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> viewAllSystemUsers();
                case "2" -> viewPendingRegistrations();
                case "3" -> approveUserAccount();
                case "4" -> System.out.println("[Info] Medicine Inventory module ready.");
                case "5" -> {
                    System.out.println("Logging out of Administrator session...");
                    return;
                }
                default -> System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }

    private void viewAllSystemUsers() {
        System.out.println("\n--- ALL REGISTERED SYSTEM USERS ---");
        List<User> allUsers = userDao.getAllUsers();
        printUserTable(allUsers);
    }

    private void viewPendingRegistrations() {
        System.out.println("\n--- PENDING USER REGISTRATIONS ---");
        List<User> pendingUsers = userDao.getPendingUsers();
        printUserTable(pendingUsers);
    }

    private void approveUserAccount() {
        System.out.println("\n--- APPROVE USER ACCOUNT ---");
        List<User> pendingUsers = userDao.getPendingUsers();

        if (pendingUsers.isEmpty()) {
            System.out.println("No pending registrations awaiting approval.");
            return;
        }

        printUserTable(pendingUsers);
        System.out.print("Enter Target User ID to approve (or 0 to cancel): ");
        String input = scanner.nextLine().trim();

        int targetId;
        try {
            targetId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid numeric User ID.");
            return;
        }

        if (targetId == 0) {
            System.out.println("Approval action cancelled.");
            return;
        }

        // Verify the ID exists in the pending list
        boolean isPendingUser = pendingUsers.stream()
                .anyMatch(user -> user.id() == targetId);

        if (!isPendingUser) {
            System.out.println("Error: User ID " + targetId + " is not in the pending approval list.");
            return;
        }

        if (userDao.approveUser(targetId)) {
            System.out.println("Success: User ID " + targetId + " has been APPROVED.");
        } else {
            System.out.println("Error: Could not update user status in the database.");
        }
    }

    private void printUserTable(List<User> users) {
        if (users.isEmpty()) {
            System.out.println("No user records found.");
            return;
        }

        String border = "+-------+-----------------+--------------+------------+";
        String format = "| %-5s | %-15s | %-12s | %-10s |%n";

        System.out.println(border);
        System.out.printf(format, "ID", "USERNAME", "ROLE", "STATUS");
        System.out.println(border);

        for (User user : users) {
            System.out.printf(format,
                    user.id(),
                    user.username(),
                    user.role(),
                    user.status());
        }

        System.out.println(border);
    }
}