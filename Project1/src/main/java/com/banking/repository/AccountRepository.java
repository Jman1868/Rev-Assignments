package com.banking.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.banking.model.Account;

public interface AccountRepository {

    void insert(Connection connection, Account account) throws SQLException;

    Account findByNumber(Connection connection, long accountNumber) throws SQLException;

    List<Account> findByCustomerId(Connection connection, int customerId) throws SQLException;

    void updateBalance(Connection connection, long accountNumber, BigDecimal balance) throws SQLException;
}
