package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;

import com.banking.database.DBConnection;

/**
 * Provides database connections using the application's JDBC configuration.
 */
public class JdbcBankRepository implements BankRepository {

    /** {@inheritDoc} */
    @Override
    public Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }
}
