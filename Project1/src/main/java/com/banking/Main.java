package com.banking;

import java.util.NoSuchElementException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

/**
 * Application entry point that connects the console menu to the banking operations.
 * It repeatedly accepts menu choices and prints the result or a user-readable error.
 */
public class Main {

    /**
     * Starts the banking application and keeps it running until the user exits or input ends.
     *
     * @param args command-line arguments; this application does not require any
     */
    public static void main(String[] args) {
        BankOperations bankingOperations = new BankingOperations();
        boolean running = true;

        try {
            while (running) {
                displayMenu();
                int choice = InputUtility.getInt("Enter your choice: ");

                try {
                    switch (choice) {
                        case 1:
                            createCustomer(bankingOperations);
                            break;
                        case 2:
                            createAccount(bankingOperations);
                            break;
                        case 3:
                            int customerId = InputUtility.getInt("Enter customer ID: ");
                            bankingOperations.viewCustomerDetails(customerId);
                            break;
                        case 4:
                            long depositAccount = InputUtility.getLong("Enter account number: ");
                            double depositAmount = InputUtility.getDouble("Enter deposit amount: ");
                            bankingOperations.deposit(depositAccount, depositAmount);
                            System.out.println("Deposit completed successfully.");
                            break;
                        case 5:
                            long withdrawalAccount = InputUtility.getLong("Enter account number: ");
                            double withdrawalAmount = InputUtility.getDouble("Enter withdrawal amount: ");
                            bankingOperations.withdraw(withdrawalAccount, withdrawalAmount);
                            System.out.println("Withdrawal completed successfully.");
                            break;
                        case 6:
                            long balanceAccount = InputUtility.getLong("Enter account number: ");
                            System.out.printf("Account balance: $%.2f%n",
                                    bankingOperations.checkBalance(balanceAccount));
                            break;
                        case 7:
                            long senderAccount = InputUtility.getLong("Enter sender account number: ");
                            long receiverAccount = InputUtility.getLong("Enter receiver account number: ");
                            double transferAmount = InputUtility.getDouble("Enter transfer amount: ");
                            bankingOperations.transferMoney(senderAccount, receiverAccount, transferAmount);
                            System.out.println("Transfer completed successfully.");
                            break;
                        case 8:
                            long historyAccount = InputUtility.getLong("Enter account number: ");
                            bankingOperations.viewTransactionHistory(historyAccount);
                            break;
                        case 9:
                            running = false;
                            System.out.println("Thank you for using our banking system.");
                            break;
                        default:
                            System.out.println("Invalid choice. Please choose a number from 1 to 9.");
                    }
                } catch (InsufficientBalanceException | InvalidAccountException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            // Scanner can report this when an input stream reaches EOF instead of receiving exit choice 9.
            System.out.println("\nInput ended. Thank you for using our banking system.");
        }
    }

    /**
     * Prints the options available to the user.
     */
    private static void displayMenu() {
        System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
        System.out.println("1. Create Customer");
        System.out.println("2. Create Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit");
        System.out.println("5. Withdraw");
        System.out.println("6. Check Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. Transaction History");
        System.out.println("9. Exit");
    }

    /**
     * Reads customer details and adds the customer through the operations interface.
     *
     * @param bankingOperations the banking implementation used to create the customer
     */
    private static void createCustomer(BankOperations bankingOperations) {
        String name = InputUtility.getString("Enter customer name: ");
        String email = InputUtility.getString("Enter email: ");
        String phone = InputUtility.getString("Enter phone: ");
        Customer customer = new Customer(name, email, phone);
        bankingOperations.createCustomer(customer);
        System.out.println("Customer created successfully. Customer ID: " + customer.getCustomerId());
    }

    /**
     * Reads an existing customer ID and account type, then creates the requested account.
     *
     * @param bankingOperations the banking implementation used to create the account
     */
    private static void createAccount(BankOperations bankingOperations) {
        int customerId = InputUtility.getInt("Enter customer ID: ");
        String accountType = InputUtility.getString("Enter account type (Savings or Current): ");
        Account account = bankingOperations.createAccount(customerId, accountType);
        System.out.println("Account created successfully. Account number: " + account.getAccountNumber());
    }
}
