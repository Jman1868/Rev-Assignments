package com.banking.repository;

import java.sql.Connection;
import java.sql.SQLException;

import com.banking.model.Customer;

public interface CustomerRepository {

    boolean emailExists(Connection connection, String email) throws SQLException;

    int insert(Connection connection, String name, String email, String phone) throws SQLException;

    Customer findById(Connection connection, int customerId) throws SQLException;
}
