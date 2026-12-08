package com.banking.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;

public class JdbcAccountRepository implements AccountRepository {

    /** {@inheritDoc} */
    @Override
    public void insert(Connection connection, Account account) throws SQLException {
        String query =
                "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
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

    /** {@inheritDoc} */
    @Override
    public Account findByNumber(Connection connection, long accountNumber) throws SQLException {
        String query =
                "SELECT account_number, customer_id, account_type, balance, created_date "
                + "FROM accounts WHERE account_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, accountNumber);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }
                return mapAccount(results);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Account> findByCustomerId(Connection connection, int customerId) throws SQLException {
        String query =
                "SELECT account_number, customer_id, account_type, balance, created_date "
                + "FROM accounts WHERE customer_id = ?";
        List<Account> accounts = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, customerId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    accounts.add(mapAccount(results));
                }
            }
        }
        return accounts;
    }

    /** {@inheritDoc} */
    @Override
    public void updateBalance(Connection connection, long accountNumber, BigDecimal balance)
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

    /**
     * Maps the current database row to its matching account model.
     *
     * @param results result set positioned on an account row
     * @return a savings or current account populated from the row
     * @throws SQLException if an account column cannot be read
     */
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
}
