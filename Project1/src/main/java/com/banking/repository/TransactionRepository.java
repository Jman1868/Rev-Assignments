package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.banking.model.Transaction;

public interface TransactionRepository {

    /**
     * Inserts a transaction record for an account.
     *
     * @param connection connection used for the insert
     * @param accountNumber account affected by the transaction
     * @param type transaction type, such as deposit, withdrawal, or transfer
     * @param amount transaction amount
     * @param reference reference shared by related transaction records
     * @param direction transfer direction, or {@code null} for non-transfer records
     * @throws SQLException if the insert fails
     */
    void insert(Connection connection, long accountNumber, String type, double amount,
            String reference, String direction) throws SQLException;

    /**
     * Retrieves an account's transactions in date and ID order.
     *
     * @param connection connection used for the lookup
     * @param accountNumber account whose history is requested
     * @return the account's transaction history
     * @throws SQLException if the lookup fails
     */
    List<Transaction> findByAccountNumber(Connection connection, long accountNumber) throws SQLException;
}
