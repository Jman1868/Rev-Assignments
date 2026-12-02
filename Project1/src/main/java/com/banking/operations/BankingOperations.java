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

public class BankingOperations implements BankOperations {

    private final List<Customer> customers = new ArrayList<>();
    private final List<Account> accounts = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private int nextCustomerId = 1;
    private int nextTransactionId = 1;
    private int nextReferenceId = 1;

    @Override
    public void createCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer details are required.");
        }
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer email is required.");
        }

        String email = customer.getEmail().trim();
        for (Customer existingCustomer : customers) {
            if (existingCustomer.getEmail().trim().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("A customer with that email already exists.");
            }
        }

        customer.setCustomerId(nextCustomerId++);
        customers.add(customer);
    }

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

    @Override
    public void deposit(long accountNumber, double amount) throws InvalidAccountException {
        validateAmount(amount);
        Account account = findAccount(accountNumber);
        double newBalance = account.getAccountBalance() + amount;
        if (Double.isInfinite(newBalance)) {
            throw new IllegalArgumentException("Deposit would exceed the supported balance.");
        }
        account.setAccountBalance(newBalance);
        addTransaction(accountNumber, "DEPOSIT", amount, nextReference("DEP"));
    }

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

    @Override
    public double checkBalance(long accountNumber) throws InvalidAccountException {
        return findAccount(accountNumber).getAccountBalance();
    }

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

        String reference = nextReference("TRF");
        sender.setAccountBalance(sender.getAccountBalance() - amount);
        receiver.setAccountBalance(receiverBalance);
        addTransaction(senderAccount, "TRANSFER_DEBIT", amount, reference);
        addTransaction(receiverAccount, "TRANSFER_CREDIT", amount, reference);
    }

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
        } while (findAccountOrNull(accountNumber) != null);
        return accountNumber;
    }

    private void validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private String nextReference(String prefix) {
        return prefix + "-" + nextReferenceId++;
    }

    private void addTransaction(long accountNumber, String type, double amount, String reference) {
        transactions.add(new Transaction(nextTransactionId++, accountNumber, type, amount,
                reference, LocalDateTime.now()));
    }
}
