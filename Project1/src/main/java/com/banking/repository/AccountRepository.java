package com.banking.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.banking.model.Account;

public interface AccountRepository {

    /**
     * Inserts an account using the supplied connection.
     *
     * @param connection connection used for the insert; its lifecycle belongs to the caller
     * @param account account to persist
     * @throws SQLException if the insert fails
     */
    void insert(Connection connection, Account account) throws SQLException;

    /**
     * Finds an account by its account number.
     *
     * @param connection connection used for the lookup
     * @param accountNumber account number to search for
     * @return the matching account, or {@code null} if none exists
     * @throws SQLException if the lookup fails
     */
    Account findByNumber(Connection connection, long accountNumber) throws SQLException;

    /**
     * Retrieves all accounts owned by a customer.
     *
     * @param connection connection used for the lookup
     * @param customerId customer whose accounts are requested
     * @return the customer's accounts, or an empty list if there are none
     * @throws SQLException if the lookup fails
     */
    List<Account> findByCustomerId(Connection connection, int customerId) throws SQLException;

    /**
     * Updates the stored balance for an account.
     *
     * @param connection connection used for the update
     * @param accountNumber account whose balance is updated
     * @param balance new balance to store
     * @throws SQLException if the update fails or no matching account is updated
     */
    void updateBalance(Connection connection, long accountNumber, BigDecimal balance) throws SQLException;
}
