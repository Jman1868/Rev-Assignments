package com.cts;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class UseJDBC {

    public static void main(String[] args) {
        JavaUtil ju = new JavaUtil();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            listUsers(ju);
                            break;
                        case "2":
                            findUser(ju, scanner);
                            break;
                        case "3":
                            insertUser(ju, scanner);
                            break;
                        case "4":
                            updateUser(ju, scanner);
                            break;
                        case "5":
                            deleteUser(ju, scanner);
                            break;
                        case "6":
                            addNumbers(ju, scanner);
                            break;
                        case "0":
                            running = false;
                            System.out.println("Goodbye.");
                            break;
                        default:
                            System.out.println("Invalid option. Choose a number from 0 to 6.");
                    }
                } catch (SQLException e) {
                    System.err.println("Database operation failed: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== User Database Menu ===");
        System.out.println("1. List all users");
        System.out.println("2. Find user by ID");
        System.out.println("3. Add user");
        System.out.println("4. Update user");
        System.out.println("5. Delete user");
        System.out.println("6. Add two numbers");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void listUsers(JavaUtil ju) throws SQLException {
        List<UserDTO> users = ju.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (UserDTO user : users) {
            System.out.println(user);
        }
    }

    private static void findUser(JavaUtil ju, Scanner scanner) throws SQLException {
        long id = readLong(scanner, "Enter user ID: ");
        UserDTO user = ju.getUserbyID(id);
        System.out.println(user == null ? "User not found." : user);
    }

    private static void insertUser(JavaUtil ju, Scanner scanner) throws SQLException {
        UserDTO user = readUser(scanner, 0);
        ju.insertUser(user);
        System.out.println("User added.");
    }

    private static void updateUser(JavaUtil ju, Scanner scanner) throws SQLException {
        long id = readLong(scanner, "Enter the ID of the user to update: ");
        UserDTO user = readUser(scanner, id);
        ju.updateRecord(user);
        System.out.println("Update submitted.");
    }

    private static void deleteUser(JavaUtil ju, Scanner scanner) throws SQLException {
        long id = readLong(scanner, "Enter the ID of the user to delete: ");
        ju.deleteRecord(new UserDTO(id, null, null, null));
        System.out.println("Delete submitted.");
    }

    private static void addNumbers(JavaUtil ju, Scanner scanner) throws SQLException {
        int first = readInt(scanner, "Enter the first number: ");
        int second = readInt(scanner, "Enter the second number: ");
        int result = ju.addnumber(first, second);
        System.out.println("Result: " + result);
    }

    private static UserDTO readUser(Scanner scanner, long id) {
        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();
        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        return new UserDTO(id, firstName, lastName, email);
    }

    private static long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
}
