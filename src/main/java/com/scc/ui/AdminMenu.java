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
            System.out.println("4. Update User Role & Status");
            System.out.println("5. Manage Medicine Inventory");
            System.out.println("6. Logout");

            int choice = readIntInput("Select an option: ");
            switch (choice) {
                case 1 -> viewAllSystemUsers();
                case 2 -> viewPendingRegistrations();
                case 3 -> approveUserAccount();
                case 4 -> updateUserAccount();
                case 5 -> System.out.println("[Info] Medicine Inventory module ready.");
                case 6 -> {
                    System.out.println("Logging out of Administrator session...");
                    return;
                }
                default -> System.out.println("Invalid option. Please choose 1-6.");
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
        int targetId = readIntInput("Enter Target User ID to approve (or 0 to cancel): ");

        if (targetId == 0) {
            System.out.println("Approval action cancelled.");
            return;
        }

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

    private void updateUserAccount() {
        System.out.println("\n--- UPDATE USER ROLE & STATUS ---");
        List<User> allUsers = userDao.getAllUsers();

        if (allUsers.isEmpty()) {
            System.out.println("No registered users found.");
            return;
        }

        printUserTable(allUsers);

        int targetUserId = readIntInput("Enter Target User ID to update (or 0 to cancel): ");
        if (targetUserId == 0) {
            System.out.println("Update cancelled.");
            return;
        }

        // Self-Edit Restriction
        if (targetUserId == currentUser.id()) {
            System.out.println("WARNING: Modifying the currently active admin account is restricted.");
            return;
        }

        boolean userExists = allUsers.stream().anyMatch(u -> u.id() == targetUserId);
        if (!userExists) {
            System.out.println("Error: User ID " + targetUserId + " does not exist.");
            return;
        }

        String newRole = readValidRole();
        if (newRole == null) {
            System.out.println("Update cancelled.");
            return;
        }

        String newStatus = readValidStatus();
        if (newStatus == null) {
            System.out.println("Update cancelled.");
            return;
        }

        if (userDao.updateUserRoleAndStatus(targetUserId, newRole, newStatus)) {
            System.out.println("Success: User ID " + targetUserId + " updated to Role = "
                    + newRole + ", Status = " + newStatus + ".");
        } else {
            System.out.println("Error: Failed to update user in the database.");
        }
    }

    // --- Input Validation Wrappers ---

    private int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: '" + input + "' is not a valid number. Please try again.");
            }
        }
    }

    private String readValidRole() {
        while (true) {
            System.out.print("Enter new Role (ADMINISTRATOR / PHARMACIST, or 0 to cancel): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if ("0".equals(input)) {
                return null;
            }
            if ("ADMINISTRATOR".equals(input) || "PHARMACIST".equals(input)) {
                return input;
            }
            System.out.println("Invalid role: '" + input + "'. Allowed roles: ADMINISTRATOR, PHARMACIST.");
        }
    }

    private String readValidStatus() {
        while (true) {
            System.out.print("Enter new Status (APPROVED / PENDING, or 0 to cancel): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if ("0".equals(input)) {
                return null;
            }
            if ("APPROVED".equals(input) || "PENDING".equals(input)) {
                return input;
            }
            System.out.println("Invalid status: '" + input + "'. Allowed statuses: APPROVED, PENDING.");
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