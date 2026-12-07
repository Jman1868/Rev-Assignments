package com.banking.operations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.math.BigDecimal;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;

/**
 * Implements banking operations.
 * Customers and accounts are stored in MySQL; transaction operations remain in memory
 * until their later JDBC migration stages.
 */
public class BankingOperations implements BankOperations {

    private int nextReferenceId = 1;

    /**
     * Creates a customer and assigns the next unique customer ID.
     * The email is trimmed and compared without regard to letter case.
     *
     * @param customer the customer details to validate and store
     * @throws IllegalArgumentException if the customer details are invalid or the email is duplicated
     * @throws SQLException if the database cannot store the customer
     */
    @Override
    public void createCustomer(Customer customer) throws SQLException {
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

        String duplicateEmailQuery =
                "SELECT customer_id FROM customers WHERE LOWER(TRIM(email)) = LOWER(?)";
        String insertCustomerQuery =
                "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(duplicateEmailQuery)) {
                statement.setString(1, email);
                try (ResultSet results = statement.executeQuery()) {
                    if (results.next()) {
                        throw new IllegalArgumentException("A customer with that email already exists.");
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    insertCustomerQuery, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, name);
                statement.setString(2, email);
                statement.setString(3, phone);

                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Customer insert did not create exactly one row.");
                }

                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Customer insert did not return a generated ID.");
                    }
                    customer.setCustomerName(name);
                    customer.setEmail(email);
                    customer.setPhone(phone);
                    customer.setCustomerId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            // The unique index also protects against duplicate emails inserted concurrently.
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("A customer with that email already exists.", e);
            }
            throw e;
        }
    }

    /**
     * Adds a supplied account after validating that its owner exists and its number is unique.
     * A supplied account is forced to a zero opening balance and gets today's date if needed.
     */
    @Override
    public void createAccount(Account account) throws SQLException {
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
        insertAccount(account);
    }

    /**
     * Creates a new SavingsAccount or CurrentAccount for an existing customer.
     * Account type matching is case-insensitive and starts with a zero balance.
     *
     * @param customerId ID of an existing customer
     * @param accountType "Savings" or "Current"
     * @return the newly created account
     * @throws IllegalArgumentException if the customer or account type is invalid
     * @throws SQLException if the customer lookup fails
     */
    @Override
    public Account createAccount(int customerId, String accountType) throws SQLException {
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
        insertAccount(account);
        return account;
    }

    /**
     * Prints a customer's details and the accounts belonging to that customer.
     *
     * @param customerId ID of the customer to display
     * @throws IllegalArgumentException if the customer cannot be found
     * @throws SQLException if the customer lookup fails
     */
    @Override
    public void viewCustomerDetails(int customerId) throws SQLException {
        Customer customer = getCustomerById(customerId);
        System.out.println(customer);
        System.out.println("Accounts:");
        boolean hasAccounts = false;
        String query =
                "SELECT account_number, customer_id, account_type, balance, created_date "
                + "FROM accounts WHERE customer_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, customerId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    System.out.println(mapAccount(results));
                    hasAccounts = true;
                }
            }
        }
        if (!hasAccounts) {
            System.out.println("No accounts found.");
        }
    }

    /**
     * Retrieves one customer from MySQL and maps the row to a Customer object.
     *
     * @param customerId ID of the customer to retrieve
     * @return the matching customer
     * @throws IllegalArgumentException if no customer has that ID
     * @throws SQLException if the database lookup fails
     */
    @Override
    public Customer getCustomerById(int customerId) throws SQLException {
        String query = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, customerId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new IllegalArgumentException("Customer not found.");
                }
                return new Customer(
                        results.getInt("customer_id"),
                        results.getString("customer_name"),
                        results.getString("email"),
                        results.getString("phone"));
            }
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
    public void deposit(long accountNumber, double amount)
            throws InvalidAccountException, SQLException {
        validateAmount(amount);
        Account account = findAccount(accountNumber);
        double newBalance = account.getAccountBalance() + amount;
        // Prevent a deposit that would produce an infinite balance value.
        if (Double.isInfinite(newBalance)) {
            throw new IllegalArgumentException("Deposit would exceed the supported balance.");
        }

        String reference = nextReference("DEP");
        Connection connection = DBConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            updateBalance(connection, accountNumber, BigDecimal.valueOf(newBalance).setScale(2));
            insertTransaction(connection, accountNumber, "DEPOSIT", amount,
                    reference, null);
            connection.commit();
            account.setAccountBalance(newBalance);
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.close();
        }
    }

    /**
     * Withdraws a positive amount when the account exists and has sufficient funds.
     * No balance or transaction changes occur when validation fails.
     */
    @Override
    public void withdraw(long accountNumber, double amount)
            throws InsufficientBalanceException, InvalidAccountException, SQLException {
        validateAmount(amount);
        Account account = findAccount(accountNumber);
        if (amount > account.getAccountBalance()) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }

        double newBalance = account.getAccountBalance() - amount;
        String reference = nextReference("WDR");
        Connection connection = DBConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            updateBalance(connection, accountNumber, BigDecimal.valueOf(newBalance).setScale(2));
            insertTransaction(connection, accountNumber, "WITHDRAWAL", amount, reference, null);
            connection.commit();
            account.setAccountBalance(newBalance);
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.close();
        }
    }

    /**
     * Finds an account and returns its current balance.
     *
     * @param accountNumber account to inspect
     * @return the account's stored balance
     * @throws InvalidAccountException if the account does not exist
     */
    @Override
    public double checkBalance(long accountNumber)
            throws InvalidAccountException, SQLException {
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
            throws InsufficientBalanceException, InvalidAccountException, SQLException {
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
        double senderBalance = sender.getAccountBalance() - amount;
        Connection connection = DBConnection.getConnection();
        try {
            connection.setAutoCommit(false);
            updateBalance(connection, senderAccount,
                    BigDecimal.valueOf(senderBalance).setScale(2));
            updateBalance(connection, receiverAccount,
                    BigDecimal.valueOf(receiverBalance).setScale(2));
            insertTransaction(connection, senderAccount, "TRANSFER", amount, reference, "DEBIT");
            insertTransaction(connection, receiverAccount, "TRANSFER", amount, reference, "CREDIT");
            connection.commit();

            sender.setAccountBalance(senderBalance);
            receiver.setAccountBalance(receiverBalance);
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.close();
        }
    }

    /**
     * Prints all transactions associated with an account.
     *
     * @param accountNumber account whose history should be displayed
     * @throws InvalidAccountException if the account does not exist
     */
    @Override
    public void viewTransactionHistory(long accountNumber)
            throws InvalidAccountException, SQLException {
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
    public List<Transaction> getTransactionsForAccount(long accountNumber)
            throws InvalidAccountException, SQLException {
        findAccount(accountNumber);
        List<Transaction> accountTransactions = new ArrayList<>();
        String query =
                "SELECT transaction_id, account_number, transaction_type, amount, "
                + "transaction_reference, transfer_direction, transaction_date "
                + "FROM transactions WHERE account_number = ? "
                + "ORDER BY transaction_date ASC, transaction_id ASC";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, accountNumber);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    String type = results.getString("transaction_type");
                    String direction = results.getString("transfer_direction");
                    if ("TRANSFER".equals(type) && direction != null) {
                        type = "TRANSFER_" + direction;
                    }
                    accountTransactions.add(new Transaction(
                            results.getInt("transaction_id"),
                            results.getLong("account_number"),
                            type,
                            results.getBigDecimal("amount").doubleValue(),
                            results.getString("transaction_reference"),
                            results.getTimestamp("transaction_date").toLocalDateTime()));
                }
            }
        }
        return Collections.unmodifiableList(accountTransactions);
    }

    private void requireCustomer(int customerId) throws SQLException {
        getCustomerById(customerId);
    }

    // This custom checked exception reports that the account cannot be found.
    private Account findAccount(long accountNumber) throws InvalidAccountException, SQLException {
        Account account = findAccountOrNull(accountNumber);
        if (account == null) {
            throw new InvalidAccountException("Account not found.");
        }
        return account;
    }

    private Account findAccountOrNull(long accountNumber) throws SQLException {
        String query =
                "SELECT account_number, customer_id, account_type, balance, created_date "
                + "FROM accounts WHERE account_number = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, accountNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return mapAccount(results);
                }
            }
        }
        return null;
    }

    private void insertAccount(Account account) throws SQLException {
        String query =
                "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, account.getAccountNumber());
            statement.setInt(2, account.getCustomerId());
            statement.setString(3, account instanceof SavingsAccount ? "Savings" : "Current");
            statement.setBigDecimal(4, BigDecimal.valueOf(account.getAccountBalance()).setScale(2));
            statement.setDate(5, java.sql.Date.valueOf(account.getCreatedDate()));

            try {
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Account insert did not create exactly one row.");
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException("Account number must be positive and unique.");
                }
                throw e;
            }
        }
    }

    private Account mapAccount(ResultSet results) throws SQLException {
        long accountNumber = results.getLong("account_number");
        int customerId = results.getInt("customer_id");
        String accountType = results.getString("account_type");
        double balance = results.getBigDecimal("balance").doubleValue();
        LocalDate createdDate = results.getDate("created_date").toLocalDate();

        if ("Savings".equalsIgnoreCase(accountType)) {
            return new SavingsAccount(accountNumber, customerId, balance, createdDate);
        }
        return new CurrentAccount(accountNumber, customerId, balance, createdDate);
    }

    private long generateUniqueAccountNumber() throws SQLException {
        long accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
            // Generate again if a previous account has the same number.
        } while (findAccountOrNull(accountNumber) != null);
        return accountNumber;
    }

    private void updateBalance(Connection connection, long accountNumber, BigDecimal balance)
            throws SQLException {
        String query = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setBigDecimal(1, balance);
            statement.setLong(2, accountNumber);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Account balance update did not update exactly one row.");
            }
        }
    }

    private void insertTransaction(Connection connection, long accountNumber, String type,
            double amount, String reference, String direction) throws SQLException {
        String query =
                "INSERT INTO transactions "
                + "(account_number, transaction_type, amount, transaction_reference, transfer_direction) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, accountNumber);
            statement.setString(2, type);
            statement.setBigDecimal(3, BigDecimal.valueOf(amount).setScale(2));
            statement.setString(4, reference);
            if (direction == null) {
                statement.setNull(5, Types.VARCHAR);
            } else {
                statement.setString(5, direction);
            }
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Transaction insert did not create exactly one row.");
            }
        }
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

}
