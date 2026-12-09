package com.banking;

import java.sql.SQLException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;

/**
 * Defines the banking operations shared by the console application and its implementation.
 * Callers depend on this contract rather than a particular banking service implementation.
 */
public interface BankOperations {

    /**
     * Validates and creates a customer, assigning the generated customer ID to the supplied object.
     *
     * @param customer customer details to validate and create
     * @throws IllegalArgumentException if the customer is null, its details are invalid, or its email
     *         is already registered
     * @throws SQLException if customer creation fails due to a database error
     */
    void createCustomer(Customer customer) throws SQLException;

    /**
     * Creates a Savings or Current account with its type-specific opening balance
     * for an existing customer.
     *
     * @param customerId ID of the customer who owns the account
     * @param accountType account type: "Savings" or "Current"
     * @return the newly created account
     * @throws IllegalArgumentException if the customer does not exist or the account type is invalid
     * @throws SQLException if a database operation fails
     */
    Account createAccount(int customerId, String accountType) throws SQLException;

    /**
     * Displays a customer's details and the accounts owned by that customer.
     *
     * @param customerId ID of the customer to display
     * @throws IllegalArgumentException if the customer does not exist
     * @throws SQLException if a database operation fails
     */
    void viewCustomerDetails(int customerId) throws SQLException;

    /**
     * Retrieves a customer by ID.
     *
     * @param customerId ID of the customer to retrieve
     * @return the matching customer
     * @throws IllegalArgumentException if the customer does not exist
     * @throws SQLException if the database lookup fails
     */
    Customer getCustomerById(int customerId) throws SQLException;

    /**
     * Adds money to an account and records a deposit transaction.
     *
     * @param accountNumber account receiving the deposit
     * @param amount positive, finite deposit amount
     * @throws InvalidAccountException if the account does not exist
     * @throws IllegalArgumentException if the amount is not positive and finite or would exceed
     *         the supported balance
     * @throws SQLException if a database operation fails
     */
    void deposit(long accountNumber, double amount) throws InvalidAccountException, SQLException;
    
    /**
     * Removes money from an account when funds are available.
     *
     * @param accountNumber account from which to withdraw
     * @param amount positive, finite withdrawal amount
     * @throws InsufficientBalanceException if the amount exceeds the balance
     * @throws InvalidAccountException if the account does not exist
     * @throws IllegalArgumentException if the amount is not positive and finite
     * @throws SQLException if a database operation fails
     */
    void withdraw(long accountNumber, double amount)
            throws InsufficientBalanceException, InvalidAccountException, SQLException;
    
    /**
     * Returns the current balance for an account.
     *
     * @param accountNumber account to inspect
     * @return the account's current balance
     * @throws InvalidAccountException if the account does not exist
     * @throws SQLException if a database operation fails
     */
    double checkBalance(long accountNumber) throws InvalidAccountException, SQLException;
    
    /**
     * Transfers a positive amount between two different accounts and records both sides
     * of the transfer.
     *
     * @param senderAccount account from which funds are withdrawn
     * @param receiverAccount account to which funds are deposited
     * @param amount positive, finite transfer amount
     * @throws InsufficientBalanceException if the sender does not have enough funds
     * @throws InvalidAccountException if either account does not exist
     * @throws IllegalArgumentException if the accounts are the same or the amount is invalid
     * @throws SQLException if a database operation fails
     */
    void transferMoney(long senderAccount, long receiverAccount, double amount)
            throws InsufficientBalanceException, InvalidAccountException, SQLException;
    
    /**
     * Prints the transaction history for an account.
     *
     * @param accountNumber account whose history should be displayed
     * @throws InvalidAccountException if the account does not exist
     * @throws SQLException if a database operation fails
     */
    void viewTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException;

}
