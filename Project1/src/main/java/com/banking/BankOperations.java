package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;

/**
 * Defines the banking operations shared by the console application and its implementation.
 * An interface lets the application depend on a common set of methods without depending
 * directly on the in-memory implementation details.
 */
public interface BankOperations {

    /** Creates a customer and assigns its generated ID. */
    void createCustomer(Customer customer);

    /** Validates and stores an account supplied as an object. */
    void createAccount(Account account);

    /**
     * Creates a Savings or Current account for an existing customer.
     *
     * @param customerId ID of the customer who owns the account
     * @param accountType account type: "Savings" or "Current"
     * @return the newly created account
     */
    Account createAccount(int customerId, String accountType);

    /** Displays details for a customer and the customer's accounts. */
    void viewCustomerDetails(int customerId);

    /**
     * Adds money to an account and records a deposit transaction.
     * @param accountNumber account receiving the deposit
     * @param amount positive deposit amount
     * @throws InvalidAccountException if the account does not exist
     */
    void deposit(long accountNumber, double amount) throws InvalidAccountException;
    
    /**
     * Removes money from an account when funds are available.
     * @throws InsufficientBalanceException if the amount exceeds the balance
     * @throws InvalidAccountException if the account does not exist
     */
    void withdraw(long accountNumber, double amount) throws InsufficientBalanceException, InvalidAccountException;
    
    /**
     * Returns the current balance for an account.
     * @throws InvalidAccountException if the account does not exist
     */
    double checkBalance(long accountNumber) throws InvalidAccountException;
    
    /**
     * Transfers a positive amount between two different accounts.
     * @throws InsufficientBalanceException if the sender does not have enough funds
     * @throws InvalidAccountException if either account does not exist
     */
    void transferMoney(long senderAccount, long receiverAccount, double amount) throws InsufficientBalanceException, InvalidAccountException;
    
    /**
     * Prints the transaction history for an account.
     * @throws InvalidAccountException if the account does not exist
     */
    void viewTransactionHistory(long accountNumber) throws InvalidAccountException;

}
