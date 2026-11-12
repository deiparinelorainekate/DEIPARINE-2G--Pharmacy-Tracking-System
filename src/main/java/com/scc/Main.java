package com.scc;

import com.scc.dao.UserDao;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final UserDao userDao = new UserDao();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            System.out.println("\n===========================================");
            System.out.println(" MEDICINE DISTRIBUTION AND EXPIRATION TRACKING SYSTEM");
            System.out.println("===========================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter Username: ");
                    String loginUser = sc.nextLine();

                    System.out.print("Enter Password: ");
                    String loginPass = sc.nextLine();

                    String userRole = userDao.loginUser(loginUser, loginPass);

                    if (userRole != null) {
                        System.out.println("\nLogin successful! Welcome, " + loginUser + " (" + userRole + ")");
                        showDashboard(loginUser, userRole);
                    } else {
                        System.out.println("\nInvalid username or password!\n");
                    }
                    break;

                case "2":
                    System.out.print("Enter new Username: ");
                    String user = sc.nextLine();

                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();

                    System.out.print("Select Role [1] ADMINISTRATOR | [2] PHARMACIST: ");

                    int roleChoice;
                    try {
                        roleChoice = Integer.parseInt(sc.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid role selection!\n");
                        break;
                    }

                    String role;
                    switch (roleChoice) {
                        case 1:
                            role = "ADMINISTRATOR";
                            break;
                        case 2:
                            role = "PHARMACIST";
                            break;
                        default:
                            role = null;
                    }

                    if (role != null) {
                        boolean registered = userDao.registerUser(user, pass, role);

                        if (registered) {
                            System.out.println("Registration successful!\n");
                        } else {
                            System.out.println("Registration failed!\n");
                        }
                    } else {
                        System.out.println("Invalid role selection!\n");
                    }
                    break;

                case "3":
                    System.out.println("Thank you for using the system!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid menu choice!\n");
            }
        }

        sc.close();
    }

    private static void showDashboard(String username, String role) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n-------------------------------------------");
            System.out.println(" " + role + " DASHBOARD - User: " + username);
            System.out.println("-------------------------------------------");
            System.out.println("1. Manage Medicines");
            System.out.println("2. Record Distribution");
            System.out.println("3. View Expiration Reports");
            if (role.equals("ADMINISTRATOR")) {
                System.out.println("4. Manage Users");
            }
            System.out.println("0. Logout");
            System.out.print("Enter your choice: ");

            String dashChoice = sc.nextLine();

            switch (dashChoice) {
                case "1":
                    System.out.println("-> Opening Medicine Management...\n");
                    break;
                case "2":
                    System.out.println("-> Opening Distribution Records...\n");
                    break;
                case "3":
                    System.out.println("-> Generating Expiration Reports...\n");
                    break;
                case "4":
                    if (role.equals("ADMINISTRATOR")) {
                        System.out.println("-> Opening User Management...\n");
                    } else {
                        System.out.println("Invalid choice!\n");
                    }
                    break;
                case "0":
                    System.out.println("Logging out...\n");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid choice!\n");
            }
        }
    }
}