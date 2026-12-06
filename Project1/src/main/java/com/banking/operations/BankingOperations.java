package com.banking.operations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.banking.BankOperations;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;

/**
 * In-memory implementation of the banking operations.
 * It stores customers, accounts, and transactions in Lists and demonstrates
 * validation, collections, inheritance, and custom exception handling.
 */
public class BankingOperations implements BankOperations {

    // Lists act as in-memory storage until JDBC/database persistence is added.
    private final List<Customer> customers = new ArrayList<>();
    private final List<Account> accounts = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private int nextCustomerId = 1;
    private int nextTransactionId = 1;
    private int nextReferenceId = 1;

    /**
     * Creates a customer and assigns the next unique customer ID.
     * The email is trimmed and compared without regard to letter case.
     *
     * @param customer the customer details to validate and store
     * @throws IllegalArgumentException if the customer or email is missing, or email is duplicated
     */
    @Override
    public void createCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer details are required.");
        }

        String name = customer.getCustomerName();
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank.");
        }
        name = name.trim();
        if (name.matches("\\d+")) {
            throw new IllegalArgumentException("Customer name must not contain only numbers.");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Customer name must not exceed 100 characters.");
        }

        String email = customer.getEmail();
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer email must not be blank.");
        }
        email = email.trim();
        if (email.length() > 100) {
            throw new IllegalArgumentException("Customer email must not exceed 100 characters.");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Customer email format is invalid.");
        }

        String phone = customer.getPhone();
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer phone number must not be blank.");
        }
        phone = phone.trim();
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Customer phone number must contain exactly 10 digits.");
        }

        for (Customer existingCustomer : customers) {
            if (existingCustomer.getEmail().trim().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("A customer with that email already exists.");
            }
        }

        customer.setCustomerName(name);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setCustomerId(nextCustomerId++);
        customers.add(customer);
    }

    /**
     * Adds a supplied account after validating that its owner exists and its number is unique.
     * A supplied account is forced to a zero opening balance and gets today's date if needed.
     */
    @Override
    public void createAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account details are required.");
        }
        requireCustomer(account.getCustomerId());
        if (account.getAccountNumber() <= 0 || findAccountOrNull(account.getAccountNumber()) != null) {
            throw new IllegalArgumentException("Account number must be positive and unique.");
        }
        account.setAccountBalance(0.0);
        if (account.getCreatedDate() == null) {
            account.setCreatedDate(LocalDate.now());
        }
        accounts.add(account);
    }

    /**
     * Creates a new SavingsAccount or CurrentAccount for an existing customer.
     * Account type matching is case-insensitive and starts with a zero balance.
     *
     * @param customerId ID of an existing customer
     * @param accountType "Savings" or "Current"
     * @return the newly created account
     * @throws IllegalArgumentException if the customer or account type is invalid
     */
    @Override
    public Account createAccount(int customerId, String accountType) {
        requireCustomer(customerId);
        if (accountType == null) {
            throw new IllegalArgumentException("Choose Savings or Current account.");
        }

        String normalizedType = accountType.trim().toLowerCase(Locale.ROOT);
        if (!"savings".equals(normalizedType) && !"current".equals(normalizedType)) {
            throw new IllegalArgumentException("Account type must be Savings or Current.");
        }

        Account account;
        long accountNumber = generateUniqueAccountNumber();
        if ("savings".equals(normalizedType)) {
            account = new SavingsAccount(accountNumber, customerId, 0.0, LocalDate.now());
        } else {
            account = new CurrentAccount(accountNumber, customerId, 0.0, LocalDate.now());
        }
        accounts.add(account);
        return account;
    }

    /**
     * Prints a customer's details and the accounts belonging to that customer.
     *
     * @param customerId ID of the customer to display
     * @throws IllegalArgumentException if the customer cannot be found
     */
    @Override
    public void viewCustomerDetails(int customerId) {
        Customer customer = findCustomer(customerId);
        System.out.println(customer);
        System.out.println("Accounts:");
        boolean hasAccounts = false;
        for (Account account : accounts) {
            if (account.getCustomerId() == customerId) {
                System.out.println(account);
                hasAccounts = true;
            }
        }
        if (!hasAccounts) {
            System.out.println("No accounts found.");
        }
    }

    /**
     * Deposits a positive amount into an existing account.
     * Validation happens before the balance or transaction list is changed.
     *
     * @param accountNumber account that receives the amount
     * @param amount positive, finite deposit amount
     * @throws InvalidAccountException if the account does not exist
     * @throws IllegalArgumentException if the amount is invalid or too large
     */
    @Override
    public void deposit(long accountNumber, double amount) throws InvalidAccountException {
        validateAmount(amount);
        Account account = findAccount(accountNumber);
        double newBalance = account.getAccountBalance() + amount;
        // Prevent a deposit that would produce an infinite balance value.
        if (Double.isInfinite(newBalance)) {
            throw new IllegalArgumentException("Deposit would exceed the supported balance.");
        }
        account.setAccountBalance(newBalance);
        addTransaction(accountNumber, "DEPOSIT", amount, nextReference("DEP"));
    }

    /**
     * Withdraws a positive amount when the account exists and has sufficient funds.
     * No balance or transaction changes occur when validation fails.
     */
    @Override
    public void withdraw(long accountNumber, double amount)
            throws InsufficientBalanceException, InvalidAccountException {
        validateAmount(amount);
        Account account = findAccount(accountNumber);
        if (amount > account.getAccountBalance()) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }
        account.setAccountBalance(account.getAccountBalance() - amount);
        addTransaction(accountNumber, "WITHDRAWAL", amount, nextReference("WDR"));
    }

    /**
     * Finds an account and returns its current balance.
     *
     * @param accountNumber account to inspect
     * @return the account's stored balance
     * @throws InvalidAccountException if the account does not exist
     */
    @Override
    public double checkBalance(long accountNumber) throws InvalidAccountException {
        return findAccount(accountNumber).getAccountBalance();
    }

    /**
     * Moves an amount from a sender account to a receiver account.
     * Both balance changes and both transaction records are completed before the method returns.
     *
     * @param senderAccount account from which the amount is deducted
     * @param receiverAccount account that receives the amount
     * @param amount positive, finite transfer amount
     * @throws InsufficientBalanceException if the sender lacks sufficient funds
     * @throws InvalidAccountException if either account is missing
     * @throws IllegalArgumentException if the accounts are the same or the amount is invalid
     */
    @Override
    public void transferMoney(long senderAccount, long receiverAccount, double amount)
            throws InsufficientBalanceException, InvalidAccountException {
        validateAmount(amount);
        if (senderAccount == receiverAccount) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }
        Account sender = findAccount(senderAccount);
        Account receiver = findAccount(receiverAccount);
        if (amount > sender.getAccountBalance()) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }
        double receiverBalance = receiver.getAccountBalance() + amount;
        if (Double.isInfinite(receiverBalance)) {
            throw new IllegalArgumentException("Transfer would exceed the supported balance.");
        }

        // The same reference links the sender debit and receiver credit as one transfer.
        String reference = nextReference("TRF");
        sender.setAccountBalance(sender.getAccountBalance() - amount);
        receiver.setAccountBalance(receiverBalance);
        addTransaction(senderAccount, "TRANSFER_DEBIT", amount, reference);
        addTransaction(receiverAccount, "TRANSFER_CREDIT", amount, reference);
    }

    /**
     * Prints all transactions associated with an account.
     *
     * @param accountNumber account whose history should be displayed
     * @throws InvalidAccountException if the account does not exist
     */
    @Override
    public void viewTransactionHistory(long accountNumber) throws InvalidAccountException {
        List<Transaction> accountTransactions = getTransactionsForAccount(accountNumber);
        System.out.println("Transaction history for account " + accountNumber + ":");
        if (accountTransactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction transaction : accountTransactions) {
            System.out.println(transaction);
        }
    }

    /**
     * Gets a read-only copy of an account's transaction history.
     *
     * @param accountNumber account whose transactions are requested
     * @return an unmodifiable list of matching transactions
     * @throws InvalidAccountException if the account does not exist
     */
    public List<Transaction> getTransactionsForAccount(long accountNumber) throws InvalidAccountException {
        findAccount(accountNumber);
        List<Transaction> accountTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction.getAccountNumber() == accountNumber) {
                accountTransactions.add(transaction);
            }
        }
        return Collections.unmodifiableList(accountTransactions);
    }

    // Searches the customer collection and raises an ordinary Java exception if no match exists.
    private Customer findCustomer(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }
        throw new IllegalArgumentException("Customer not found.");
    }

    private void requireCustomer(int customerId) {
        findCustomer(customerId);
    }

    // This custom checked exception reports that the account cannot be found.
    private Account findAccount(long accountNumber) throws InvalidAccountException {
        Account account = findAccountOrNull(accountNumber);
        if (account == null) {
            throw new InvalidAccountException("Account not found.");
        }
        return account;
    }

    private Account findAccountOrNull(long accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return account;
            }
        }
        return null;
    }

    private long generateUniqueAccountNumber() {
        long accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
            // Generate again if a previous account has the same number.
        } while (findAccountOrNull(accountNumber) != null);
        return accountNumber;
    }

    // All money operations require a finite amount that is greater than zero.
    private void validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private String nextReference(String prefix) {
        return prefix + "-" + nextReferenceId++;
    }

    /**
     * Creates a transaction object and adds it to the in-memory transaction collection.
     * The generated ID and current date/time record the operation when it is successful.
     */
    private void addTransaction(long accountNumber, String type, double amount, String reference) {
        transactions.add(new Transaction(nextTransactionId++, accountNumber, type, amount,
                reference, LocalDateTime.now()));
    }
}
