package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.BankOperations;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.repository.AccountRepository;
import com.banking.repository.BankRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.TransactionRepository;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.CustomerValidator;

/**
 * Coordinates banking operations and delegates persistence to repositories.
 */
public class BankingOperations implements BankOperations {

    private static final Logger LOGGER = LoggerFactory.getLogger(BankingOperations.class);
    private static final DateTimeFormatter TRANSACTION_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BankRepository bankRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private int nextReferenceId = 1;

    public BankingOperations(BankRepository bankRepository, CustomerRepository customerRepository,
            AccountRepository accountRepository, TransactionRepository transactionRepository) {
        if (bankRepository == null || customerRepository == null
                || accountRepository == null || transactionRepository == null) {
            throw new IllegalArgumentException("Bank repositories are required.");
        }
        this.bankRepository = bankRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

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

        LOGGER.debug("Validating customer creation request");
        String name = customer.getCustomerName();
        CustomerValidator.validateName(name);
        name = name.trim().replaceAll(" +", " ").toLowerCase(Locale.ROOT);

        String email = customer.getEmail();
        CustomerValidator.validateEmail(email);
        email = email.trim().toLowerCase(Locale.ROOT);

        String phone = customer.getPhone();
        CustomerValidator.validatePhone(phone);

        try (Connection connection = bankRepository.getConnection()) {
            if (customerRepository.emailExists(connection, email)) {
                throw new IllegalArgumentException("A customer with that email already exists.");
            }
            int customerId = customerRepository.insert(connection, name, email, phone);
            customer.setCustomerName(name);
            customer.setEmail(email);
            customer.setPhone(phone);
            customer.setCustomerId(customerId);
            LOGGER.info("Created customer id={}", customerId);
        } catch (SQLException e) {
            // The unique index also protects against duplicate emails inserted concurrently.
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("A customer with that email already exists.", e);
            }
            throw e;
        }
    }

    /**
     * Creates a new SavingsAccount or CurrentAccount for an existing customer.
     * Account type matching is case-insensitive. Savings accounts start at $100.00
     * and current accounts start at $0.00.
     *
     * @param customerId ID of an existing customer
     * @param accountType "Savings" or "Current"
     * @return the newly created account
     * @throws IllegalArgumentException if the customer or account type is invalid
     * @throws SQLException if the customer lookup fails
     */
    @Override
    public Account createAccount(int customerId, String accountType) throws SQLException {
        LOGGER.debug("Creating account for customer id={} with type={}", customerId, accountType);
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
            account = new SavingsAccount(accountNumber, customerId, LocalDate.now());
        } else {
            account = new CurrentAccount(accountNumber, customerId, LocalDate.now());
        }
        insertAccount(account);
        LOGGER.info("Created {} account for customer id={}", normalizedType, customerId);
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
        System.out.println("\n========== CUSTOMER DETAILS ==========");
        System.out.printf("Customer ID : %d%n", customer.getCustomerId());
        System.out.printf("Name        : %s%n", customer.getCustomerName());
        System.out.printf("Email       : %s%n", customer.getEmail());
        System.out.printf("Phone       : %s%n", customer.getPhone());
        System.out.println("\n=============== ACCOUNTS ===============");
        try (Connection connection = bankRepository.getConnection()) {
            List<Account> accounts = accountRepository.findByCustomerId(connection, customerId);
            LOGGER.info("Displaying customer id={} with {} account(s)", customerId, accounts.size());
            if (accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }
            for (Account account : accounts) {
                String accountType;
                if (account instanceof SavingsAccount) {
                    accountType = "Savings";
                } else if (account instanceof CurrentAccount) {
                    accountType = "Current";
                } else {
                    throw new IllegalStateException(
                            "Unsupported account type: " + account.getClass().getName());
                }
                System.out.println("-----------------------------------------");
                System.out.printf("Account Number : %d%n", account.getAccountNumber());
                System.out.printf("Account Type   : %s%n", accountType);
                System.out.printf(Locale.US, "Balance        : $%,.2f%n",
                        account.getAccountBalanceDecimal());
                System.out.printf("Opened         : %s%n", account.getCreatedDate());
            }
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
        try (Connection connection = bankRepository.getConnection()) {
            Customer customer = customerRepository.findById(connection, customerId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found.");
            }
            LOGGER.debug("Retrieved customer id={}", customerId);
            return customer;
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
        BigDecimal depositAmount = validateAmount(amount);
        Account account = findAccount(accountNumber);
        BigDecimal newBalance = account.getAccountBalanceDecimal().add(depositAmount);
        if (Double.isInfinite(newBalance.doubleValue())) {
            throw new IllegalArgumentException("Deposit would exceed the supported balance.");
        }

        String reference = nextReference("DEP");
        Connection connection = bankRepository.getConnection();
        try {
            connection.setAutoCommit(false);
            accountRepository.updateBalance(connection, accountNumber,
                    newBalance.setScale(2));
            transactionRepository.insert(connection, accountNumber, "DEPOSIT", amount,
                    reference, null);
            connection.commit();
            account.setAccountBalance(newBalance);
            LOGGER.info("Deposit completed successfully");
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
        BigDecimal withdrawalAmount = validateAmount(amount);
        Account account = findAccount(accountNumber);
        BigDecimal newBalance = account.getAccountBalanceDecimal().subtract(withdrawalAmount);
        if (newBalance.compareTo(account.getMinimumBalance()) < 0) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }
        String reference = nextReference("WDR");
        Connection connection = bankRepository.getConnection();
        try {
            connection.setAutoCommit(false);
            accountRepository.updateBalance(connection, accountNumber,
                    newBalance.setScale(2));
            transactionRepository.insert(connection, accountNumber, "WITHDRAWAL", amount, reference, null);
            connection.commit();
            account.setAccountBalance(newBalance);
            LOGGER.info("Withdrawal completed successfully");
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
        BigDecimal transferAmount = validateAmount(amount);
        if (senderAccount == receiverAccount) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }
        Account sender = findAccount(senderAccount);
        Account receiver = findAccount(receiverAccount);
        BigDecimal senderBalance = sender.getAccountBalanceDecimal().subtract(transferAmount);
        if (senderBalance.compareTo(sender.getMinimumBalance()) < 0) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }
        BigDecimal receiverBalance = receiver.getAccountBalanceDecimal().add(transferAmount);
        if (Double.isInfinite(receiverBalance.doubleValue())) {
            throw new IllegalArgumentException("Transfer would exceed the supported balance.");
        }

        // The same reference links the sender debit and receiver credit as one transfer.
        String reference = nextReference("TRF");
        Connection connection = bankRepository.getConnection();
        try {
            connection.setAutoCommit(false);
            accountRepository.updateBalance(connection, senderAccount,
                    senderBalance.setScale(2));
            accountRepository.updateBalance(connection, receiverAccount,
                    receiverBalance.setScale(2));
            transactionRepository.insert(connection, senderAccount, "TRANSFER", amount, reference, "DEBIT");
            transactionRepository.insert(connection, receiverAccount, "TRANSFER", amount, reference, "CREDIT");
            connection.commit();

            sender.setAccountBalance(senderBalance);
            receiver.setAccountBalance(receiverBalance);
            LOGGER.info("Transfer completed successfully");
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
        LOGGER.info("Displaying transaction history with {} entr{}",
                accountTransactions.size(), accountTransactions.size() == 1 ? "y" : "ies");
        System.out.println("\n========== TRANSACTION HISTORY ==========");
        System.out.println("Account Number: " + accountNumber);
        if (accountTransactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("\n");
        System.out.printf("%-5s | %-19s | %-18s | %14s | %s%n",
                "TRAN_ID", "DATE / TIME", "TYPE", "AMOUNT", "REFERENCE");
        System.out.println("------+---------------------+--------------------+----------------+------------------------");
        for (Transaction transaction : accountTransactions) {
            String type = transaction.getTransactionType().replace('_', ' ');
            String reference = transaction.getTransactionReference() == null
                    ? "N/A" : transaction.getTransactionReference();
            System.out.printf(Locale.US, "%-5d | %-19s | %-18s | $%,12.2f | %s%n",
                    transaction.getTransactionId(),
                    transaction.getTransactionDate().format(TRANSACTION_DATE_FORMAT),
                    type,
                    transaction.getAmount(),
                    reference);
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
        try (Connection connection = bankRepository.getConnection()) {
            List<Transaction> transactions = transactionRepository.findByAccountNumber(connection, accountNumber);
            LOGGER.trace("Retrieved {} transaction record(s)", transactions.size());
            return transactions;
        }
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
        try (Connection connection = bankRepository.getConnection()) {
            return accountRepository.findByNumber(connection, accountNumber);
        }
    }

    private void insertAccount(Account account) throws SQLException {
        try (Connection connection = bankRepository.getConnection()) {
            accountRepository.insert(connection, account);
        }
    }

    private long generateUniqueAccountNumber() throws SQLException {
        long accountNumber;
        do {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
            // Generate again if a previous account has the same number.
        } while (findAccountOrNull(accountNumber) != null);
        return accountNumber;
    }

    // All money operations require a finite amount that is greater than zero.
    private BigDecimal validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        BigDecimal decimalAmount = BigDecimal.valueOf(amount);
        if (decimalAmount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (decimalAmount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places.");
        }
        return decimalAmount;
    }

    private String nextReference(String prefix) {
        return prefix + "-" + nextReferenceId++;
    }

}
