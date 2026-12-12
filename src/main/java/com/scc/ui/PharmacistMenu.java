package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.Scanner;

public class PharmacistMenu {
    private final User currentUser;
    private final UserDao userDao;
    private final Scanner scanner;

    public PharmacistMenu(User currentUser, UserDao userDao, Scanner scanner) {
        this.currentUser = currentUser;
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== PHARMACIST MENU (" + currentUser.username() + ") ===");
            System.out.println("1. Record Medicine Distribution");
            System.out.println("2. Check Expiring Medicines");
            System.out.println("3. View Current Stock");
            System.out.println("4. Logout");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> System.out.println("[Info] Medicine distribution module ready.");
                case "2" -> System.out.println("[Info] Expiration tracker module ready.");
                case "3" -> System.out.println("[Info] Stock viewer module ready.");
                case "4" -> {
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}