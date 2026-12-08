package com.banking.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.banking.model.Transaction;

public class JdbcTransactionRepository implements TransactionRepository {

    /** {@inheritDoc} */
    @Override
    public void insert(Connection connection, long accountNumber, String type, double amount,
            String reference, String direction) throws SQLException {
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

    /** {@inheritDoc} */
    @Override
    public List<Transaction> findByAccountNumber(Connection connection, long accountNumber)
            throws SQLException {
        String query =
                "SELECT transaction_id, account_number, transaction_type, amount, "
                + "transaction_reference, transfer_direction, transaction_date "
                + "FROM transactions WHERE account_number = ? "
                + "ORDER BY transaction_date ASC, transaction_id ASC";
        List<Transaction> accountTransactions = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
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
}
