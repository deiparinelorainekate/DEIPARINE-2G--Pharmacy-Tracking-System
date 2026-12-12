package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.MedicineDao;
import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.Scanner;

public class PharmacistMenu {
    private final User currentUser;
    private final UserDao userDao;
    private final Scanner scanner;
    private final MedicineDao medicineDao = new MedicineDao();
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public PharmacistMenu(User currentUser, UserDao userDao, Scanner scanner) {
        this.currentUser = currentUser;
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== PHARMACIST MENU (" + currentUser.username() + ") ===");
            System.out.println("1. Add Medicine Batch");
            System.out.println("2. Update Medicine Batch Status");
            System.out.println("3. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("Batch Number: ");
                    String batch = scanner.nextLine().trim();
                    System.out.print("Medicine Name: ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Category: ");
                    String category = scanner.nextLine().trim();
                    System.out.print("Quantity: ");
                    int qty = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Expiration Date (YYYY-MM-DD): ");
                    String exp = scanner.nextLine().trim();
                    if (medicineDao.addMedicine(currentUser.id(), batch, name, category, qty, exp)) {
                        System.out.println("Medicine batch recorded.");
                    }
                }
                case "2" -> {
                    System.out.print("Batch Number: ");
                    String batch = scanner.nextLine().trim();
                    System.out.print("New Status (AVAILABLE / EXPIRED / DISPOSED): ");
                    String status = scanner.nextLine().trim().toUpperCase();
                    if (medicineDao.updateMedicineStatus(currentUser.id(), batch, status)) {
                        System.out.println("Batch status updated.");
                    }
                }
                case "3" -> {
                    activityLogDao.logAction(
                            currentUser.id(),
                            "USER_LOGOUT",
                            "User " + currentUser.username() + " (ID: " + currentUser.id() + ") logged out."
                    );
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}