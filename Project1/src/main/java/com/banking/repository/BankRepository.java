package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Provides database connections to banking operations.
 */
public interface BankRepository {

    /**
     * Opens a database connection for repository operations.
     *
     * @return an open connection that the caller must close
     * @throws SQLException if a connection cannot be opened
     */
    Connection getConnection() throws SQLException;
}
