package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Provides database connections to banking operations.
 */
public interface BankRepository {

    Connection getConnection() throws SQLException;
}
