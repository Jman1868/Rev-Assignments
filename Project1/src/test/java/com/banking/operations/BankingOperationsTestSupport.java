package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.repository.AccountRepository;
import com.banking.repository.BankRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.TransactionRepository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Supplies fresh mocked repositories and in-memory records for BankingOperations tests.
 * Shared sample customers and accounts let each test focus on its own behavior
 * without requiring a database connection.
 */
abstract class BankingOperationsTestSupport {

    BankingOperations operations;
    BankRepository bankRepository;
    CustomerRepository customerRepository;
    AccountRepository accountRepository;
    TransactionRepository transactionRepository;
    Connection connection;
    Customer customer;
    Account firstAccount;
    Account secondAccount;
    private Map<Integer, Customer> customers;
    private Map<String, Integer> customerIdsByEmail;
    private Map<Long, Account> accounts;
    private Map<Long, List<Transaction>> transactions;
    private AtomicInteger nextCustomerId;
    private AtomicInteger nextTransactionId;

    @BeforeEach
    void setUp() throws SQLException {
        bankRepository = mock(BankRepository.class);
        customerRepository = mock(CustomerRepository.class);
        accountRepository = mock(AccountRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        connection = mock(Connection.class);

        customers = new HashMap<>();
        customerIdsByEmail = new HashMap<>();
        accounts = new HashMap<>();
        transactions = new HashMap<>();
        nextCustomerId = new AtomicInteger(1);
        nextTransactionId = new AtomicInteger(1);

        when(bankRepository.getConnection()).thenReturn(connection);
        when(customerRepository.emailExists(eq(connection), anyString())).thenAnswer(invocation -> {
            String email = (String) invocation.getArgument(1);
            return customerIdsByEmail.containsKey(email.trim().toLowerCase(Locale.ROOT));
        });
        when(customerRepository.insert(eq(connection), anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    int customerId = nextCustomerId.getAndIncrement();
                    String name = (String) invocation.getArgument(1);
                    String email = (String) invocation.getArgument(2);
                    String phone = (String) invocation.getArgument(3);
                    customers.put(customerId, new Customer(customerId, name, email, phone));
                    customerIdsByEmail.put(email.trim().toLowerCase(Locale.ROOT), customerId);
                    return customerId;
                });
        when(customerRepository.findById(eq(connection), anyInt())).thenAnswer(invocation ->
                customers.get((Integer) invocation.getArgument(1)));

        doAnswer(invocation -> {
            Account account = (Account) invocation.getArgument(1);
            accounts.put(account.getAccountNumber(), account);
            return null;
        }).when(accountRepository).insert(eq(connection), any(Account.class));
        when(accountRepository.findByNumber(eq(connection), anyLong())).thenAnswer(invocation ->
                accounts.get((Long) invocation.getArgument(1)));
        when(accountRepository.findByCustomerId(eq(connection), anyInt())).thenAnswer(invocation -> {
            int customerId = (Integer) invocation.getArgument(1);
            List<Account> customerAccounts = new ArrayList<>();
            for (Account account : accounts.values()) {
                if (account.getCustomerId() == customerId) {
                    customerAccounts.add(account);
                }
            }
            return customerAccounts;
        });
        doAnswer(invocation -> {
            long accountNumber = (Long) invocation.getArgument(1);
            BigDecimal balance = (BigDecimal) invocation.getArgument(2);
            Account account = accounts.get(accountNumber);
            if (account != null) {
                account.setAccountBalance(balance.doubleValue());
            }
            return null;
        }).when(accountRepository).updateBalance(eq(connection), anyLong(), any(BigDecimal.class));

        doAnswer(invocation -> {
            long accountNumber = (Long) invocation.getArgument(1);
            String type = (String) invocation.getArgument(2);
            double amount = (Double) invocation.getArgument(3);
            String reference = (String) invocation.getArgument(4);
            String direction = (String) invocation.getArgument(5);
            if ("TRANSFER".equals(type) && direction != null) {
                type = "TRANSFER_" + direction;
            }
            List<Transaction> accountTransactions = transactions.get(accountNumber);
            if (accountTransactions == null) {
                accountTransactions = new ArrayList<>();
                transactions.put(accountNumber, accountTransactions);
            }
            accountTransactions.add(new Transaction(
                    nextTransactionId.getAndIncrement(),
                    accountNumber,
                    type,
                    amount,
                    reference,
                    LocalDateTime.now()));
            return null;
        }).when(transactionRepository).insert(
                eq(connection), anyLong(), anyString(), anyDouble(),
                nullable(String.class), nullable(String.class));
        when(transactionRepository.findByAccountNumber(eq(connection), anyLong())).thenAnswer(invocation -> {
            long accountNumber = (Long) invocation.getArgument(1);
            List<Transaction> history = transactions.get(accountNumber);
            if (history == null) {
                history = Collections.emptyList();
            }
            return Collections.unmodifiableList(new ArrayList<>(history));
        });

        operations = new BankingOperations(
                bankRepository, customerRepository, accountRepository, transactionRepository);
        customer = new Customer("Test Customer", uniqueEmail("test"), "5550101000");
        operations.createCustomer(customer);
        firstAccount = operations.createAccount(customer.getCustomerId(), "Savings");
        secondAccount = operations.createAccount(customer.getCustomerId(), "Current");
    }

    static String repeatCharacter(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    static String uniqueEmail(String prefix) {
        return prefix + "+" + UUID.randomUUID() + "@example.com";
    }
}
