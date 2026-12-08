package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.banking.model.Transaction;

public interface TransactionRepository {

    void insert(Connection connection, long accountNumber, String type, double amount,
            String reference, String direction) throws SQLException;

    List<Transaction> findByAccountNumber(Connection connection, long accountNumber) throws SQLException;
}
