import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.repository.AccountRepository;
import com.banking.repository.BankRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.JdbcAccountRepository;
import com.banking.repository.JdbcBankRepository;
import com.banking.repository.JdbcCustomerRepository;
import com.banking.repository.JdbcTransactionRepository;
import com.banking.repository.TransactionRepository;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;

/**
 * JUnit tests for customer, account, deposit, withdrawal, transfer, and history behavior.
 * Each test gets a fresh operations instance; customer rows are stored in MySQL.
 */
class BankingOperationsTest {

    private BankingOperations operations;
    private Customer customer;
    private Account firstAccount;
    private Account secondAccount;

    @BeforeEach
    void setUp() throws SQLException {
        // A fresh operations instance and separate in-memory accounts are created for every test.
        BankRepository bankRepository = new JdbcBankRepository();
        CustomerRepository customerRepository = new JdbcCustomerRepository();
        AccountRepository accountRepository = new JdbcAccountRepository();
        TransactionRepository transactionRepository = new JdbcTransactionRepository();
        operations = new BankingOperations(
                bankRepository, customerRepository, accountRepository, transactionRepository);
        customer = new Customer("Test Customer", uniqueEmail("test"), "5550101000");
        operations.createCustomer(customer);
        firstAccount = operations.createAccount(customer.getCustomerId(), "Savings");
        secondAccount = operations.createAccount(customer.getCustomerId(), "Current");
    }

    @Test
    void createsCustomersWithUniqueIdsAndRejectsDuplicateEmailIgnoringCase() throws SQLException {
        Customer secondCustomer = new Customer("Second Customer", uniqueEmail("second"), "5550101002");
        operations.createCustomer(secondCustomer);

        assertNotEquals(customer.getCustomerId(), secondCustomer.getCustomerId());

        Customer duplicate = new Customer("Other Customer", " " + customer.getEmail().toUpperCase(Locale.ROOT) + " ",
                "5550101001");
        assertThrows(IllegalArgumentException.class, () -> operations.createCustomer(duplicate));
    }

    @Test
    void retrievesCustomerByIdFromDatabase() throws SQLException {
        Customer retrieved = operations.getCustomerById(customer.getCustomerId());

        assertEquals(customer.getCustomerId(), retrieved.getCustomerId());
        assertEquals(customer.getCustomerName(), retrieved.getCustomerName());
        assertEquals(customer.getEmail(), retrieved.getEmail());
        assertEquals(customer.getPhone(), retrieved.getPhone());
        assertThrows(IllegalArgumentException.class, () -> operations.getCustomerById(-1));
    }

    @Test
    void rejectsCustomersWithInvalidNames() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("", "one@example.com", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("   ", "two@example.com", "5550101002")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("12345", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer(repeatCharacter('A', 101), "four@example.com", "5550101004")));
    }

    @Test
    void rejectsCustomersWithInvalidEmails() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One", "not-an-email", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Two", " ", "5550101002")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Three",
                        repeatCharacter('a', 89) + "@example.com", "5550101003")));
    }

    @Test
    void rejectsCustomersWithInvalidPhoneNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One", "one@example.com", "")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Two", "two@example.com", "555010100")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Three", "three@example.com", "555-010-1003")));
    }

    @Test
    void rejectsCustomersWithNullValues() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(null));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer(null, "one@example.com", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One", null, "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One", "one@example.com", null)));
    }

    private static String repeatCharacter(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "+" + UUID.randomUUID() + "@example.com";
    }

    @Test
    void createsZeroBalanceAccountsForExistingCustomersWithUniqueNumbers()
            throws InvalidAccountException, SQLException {
        assertEquals(0.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertNotEquals(firstAccount.getAccountNumber(), secondAccount.getAccountNumber());
        assertThrows(IllegalArgumentException.class,
                () -> operations.createAccount(999, "Savings"));
    }

    @Test
    void depositsAndRecordsTransaction() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 125.50);

        assertEquals(125.50, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        List<Transaction> history = operations.getTransactionsForAccount(firstAccount.getAccountNumber());
        assertEquals(1, history.size());
        assertEquals("DEPOSIT", history.get(0).getTransactionType());
        assertEquals(125.50, history.get(0).getAmount(), 0.001);
    }

    @Test
    void rejectsInvalidDepositWithoutChangingBalanceOrHistory() throws Exception {
        assertThrows(IllegalArgumentException.class,
                () -> operations.deposit(firstAccount.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.deposit(firstAccount.getAccountNumber(), -25.0));

        assertEquals(0.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.deposit(-1, 10.0));
    }

    @Test
    void withdrawsOnlyWhenFundsAreAvailable() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 100.0);
        operations.withdraw(firstAccount.getAccountNumber(), 35.0);

        assertEquals(65.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(2, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        Transaction withdrawal = operations.getTransactionsForAccount(firstAccount.getAccountNumber()).get(1);
        assertEquals("WITHDRAWAL", withdrawal.getTransactionType());
        assertEquals(35.0, withdrawal.getAmount(), 0.001);
    }

    @Test
    void rejectsInsufficientWithdrawalWithoutRecordingIt() throws Exception {
        assertThrows(InsufficientBalanceException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), 1.0));

        assertEquals(0, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.checkBalance(-1));
    }

    @Test
    void rejectsNegativeAndZeroWithdrawalAmounts() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 100.0);

        assertThrows(IllegalArgumentException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), -25.0));

        assertEquals(100.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(1, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
    }

    @Test
    void rejectsWithdrawalFromNonexistentAccount() {
        assertThrows(InvalidAccountException.class,
                () -> operations.withdraw(-1, 25.0));
    }

    @Test
    void transfersBetweenAccountsAndRecordsBothSidesWithOneReference() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 200.0);
        operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), 75.0);

        assertEquals(125.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(75.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        List<Transaction> senderHistory = operations.getTransactionsForAccount(firstAccount.getAccountNumber());
        List<Transaction> receiverHistory = operations.getTransactionsForAccount(secondAccount.getAccountNumber());
        Transaction debit = senderHistory.get(1);
        Transaction credit = receiverHistory.get(0);
        assertEquals("TRANSFER_DEBIT", debit.getTransactionType());
        assertEquals("TRANSFER_CREDIT", credit.getTransactionType());
        assertEquals(debit.getTransactionReference(), credit.getTransactionReference());
    }

    @Test
    void rejectsInvalidTransfersWithoutChangingEitherBalance() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), firstAccount.getAccountNumber(), 1.0));
        assertThrows(InsufficientBalanceException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), 51.0));
        assertThrows(InvalidAccountException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), -1, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), -1.0));

        assertEquals(50.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        assertEquals(1, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.viewTransactionHistory(-1));
    }
}
