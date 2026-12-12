package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.MedicineDao;
import com.scc.dao.UserDao;
import com.scc.model.ActivityLog;
import com.scc.model.User;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final User currentUser;
    private final UserDao userDao;
    private final Scanner scanner;
    private final ActivityLogDao activityLogDao = new ActivityLogDao();
    private final MedicineDao medicineDao = new MedicineDao();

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
            System.out.println("5. Add Medicine Batch");
            System.out.println("6. Update Medicine Batch Status");
            System.out.println("7. View System Audit Logs");
            System.out.println("8. Logout");

            int choice = readIntInput("Select an option: ");
            switch (choice) {
                case 1 -> viewAllSystemUsers();
                case 2 -> viewPendingRegistrations();
                case 3 -> approveUserAccount();
                case 4 -> updateUserAccount();
                case 5 -> handleAddMedicine();
                case 6 -> handleUpdateMedicineStatus();
                case 7 -> viewSystemAuditLogs();
                case 8 -> {
                    activityLogDao.logAction(
                            currentUser.id(),
                            "USER_LOGOUT",
                            "User " + currentUser.username() + " (ID: " + currentUser.id() + ") logged out."
                    );
                    System.out.println("Logging out of Administrator session...");
                    return;
                }
                default -> System.out.println("Invalid option. Please choose 1-8.");
            }
        }
    }

    private void viewAllSystemUsers() {
        System.out.println("\n--- ALL REGISTERED SYSTEM USERS ---");
        printUserTable(userDao.getAllUsers());
    }

    private void viewPendingRegistrations() {
        System.out.println("\n--- PENDING USER REGISTRATIONS ---");
        printUserTable(userDao.getPendingUsers());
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

        if (userDao.approveUser(currentUser.id(), targetId)) {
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

        if (userDao.updateUserRoleAndStatus(currentUser.id(), targetUserId, newRole, newStatus)) {
            System.out.println("Success: User ID " + targetUserId + " updated to Role = "
                    + newRole + ", Status = " + newStatus + ".");
        } else {
            System.out.println("Error: Failed to update user in the database.");
        }
    }

    private void handleAddMedicine() {
        System.out.println("\n--- ADD MEDICINE BATCH ---");
        System.out.print("Enter Batch Number (e.g., BATCH-101): ");
        String batch = scanner.nextLine().trim();
        System.out.print("Enter Medicine Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Category: ");
        String category = scanner.nextLine().trim();
        int quantity = readIntInput("Enter Quantity: ");
        System.out.print("Enter Expiration Date (YYYY-MM-DD): ");
        String expDate = scanner.nextLine().trim();

        if (medicineDao.addMedicine(currentUser.id(), batch, name, category, quantity, expDate)) {
            System.out.println("Success: Batch " + batch + " added and logged.");
        } else {
            System.out.println("Error: Could not add medicine batch.");
        }
    }

    private void handleUpdateMedicineStatus() {
        System.out.println("\n--- UPDATE MEDICINE BATCH STATUS ---");
        System.out.print("Enter Batch Number: ");
        String batch = scanner.nextLine().trim();
        System.out.print("Enter New Status (AVAILABLE / EXPIRED / DISPOSED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        if (medicineDao.updateMedicineStatus(currentUser.id(), batch, status)) {
            System.out.println("Success: Batch " + batch + " updated to " + status + " and logged.");
        } else {
            System.out.println("Error: Batch not found or update failed.");
        }
    }

    private void viewSystemAuditLogs() {
        while (true) {
            System.out.println("\n--- SYSTEM AUDIT LOGS ---");
            System.out.println("1. View All System Logs");
            System.out.println("2. Filter Logs by User ID");
            System.out.println("3. Back to Admin Menu");

            int choice = readIntInput("Select log view option: ");
            switch (choice) {
                case 1 -> printAuditLogTable(activityLogDao.getAllLogs());
                case 2 -> {
                    int filterUserId = readIntInput("Enter User ID to filter (or 0 to cancel): ");
                    if (filterUserId == 0) {
                        System.out.println("Filter cancelled.");
                    } else {
                        printAuditLogTable(activityLogDao.getLogsByUserId(filterUserId));
                    }
                }
                case 3 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please choose 1-3.");
            }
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

    // --- Formatted Table Helpers ---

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

    private void printAuditLogTable(List<ActivityLog> logs) {
        if (logs.isEmpty()) {
            System.out.println("No activity log records found.");
            return;
        }

        String border = "+-------+----------+--------------------+-------------------------------------+----------------------+";
        String format = "| %-5s | %-8s | %-18s | %-35s | %-20s |%n";

        System.out.println(border);
        System.out.printf(format, "ID", "USER ID", "ACTION TYPE", "DESCRIPTION", "TIMESTAMP");
        System.out.println(border);

        for (ActivityLog log : logs) {
            String desc = log.description().length() > 35
                    ? log.description().substring(0, 32) + "..."
                    : log.description();

            System.out.printf(format,
                    log.id(),
                    log.userId(),
                    log.actionType(),
                    desc,
                    log.timestamp());
        }

        System.out.println(border);
    }
}