package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.UserDao;
import com.scc.model.User;
import java.util.Scanner;

public class Authentication {
    private final UserDao userDao;
    private final Scanner scanner;
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public Authentication(UserDao userDao, Scanner scanner) {
        this.userDao = userDao;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n==========================================");
            System.out.println("  MEDICINE DISTRIBUTION & EXPIRATION CLI  ");
            System.out.println("==========================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleLogin();
                case "2" -> handleRegistration();
                case "3" -> {
                    System.out.println("Shutting down application. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option. Please enter 1, 2, or 3.");
            }
        }
    }

    private void handleRegistration() {
        System.out.println("\n--- Account Registration ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        System.out.println("Select System Role:");
        System.out.println("1. ADMINISTRATOR");
        System.out.println("2. PHARMACIST");
        System.out.print("Enter role choice (1-2): ");
        String roleChoice = scanner.nextLine().trim();

        String selectedRole = switch (roleChoice) {
            case "1" -> "ADMINISTRATOR";
            case "2" -> "PHARMACIST";
            default -> null;
        };

        if (selectedRole == null) {
            System.out.println("Invalid role selection. Registration cancelled.");
            return;
        }

        boolean isRegistered = userDao.registerUser(username, password, selectedRole);
        if (isRegistered) {
            System.out.println("Registration successful! Account created with status: PENDING.");
        } else {
            System.out.println("Registration failed. Username '" + username + "' may already exist.");
        }
    }

    private void handleLogin() {
        System.out.println("\n--- User Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User user = userDao.authenticate(username, password);
        if (user == null) {
            System.out.println("Login failed: Invalid username or password.");
            return;
        }

        if ("PENDING".equalsIgnoreCase(user.status())) {
            System.out.println("Access denied: Your account is currently PENDING administrator approval.");
            return;
        }

        activityLogDao.logAction(
                user.id(),
                "USER_LOGIN",
                "User " + user.username() + " (ID: " + user.id() + ") logged in."
        );

        routeByRole(user);
    }

    private void routeByRole(User user) {
        switch (user.role().toUpperCase()) {
            case "ADMINISTRATOR" -> new AdminMenu(user, userDao, scanner).start();
            case "PHARMACIST" -> new PharmacistMenu(user, userDao, scanner).start();
            default -> System.out.println("Error: Unrecognized system role (" + user.role() + ").");
        }
    }
}