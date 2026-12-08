package com.banking.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.banking.model.Customer;

public class JdbcCustomerRepository implements CustomerRepository {

    /** {@inheritDoc} */
    @Override
    public boolean emailExists(Connection connection, String email) throws SQLException {
        String query = "SELECT customer_id FROM customers WHERE LOWER(TRIM(email)) = LOWER(?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public int insert(Connection connection, String name, String email, String phone) throws SQLException {
        String query = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(
                query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);

            if (statement.executeUpdate() != 1) {
                throw new SQLException("Customer insert did not create exactly one row.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Customer insert did not return a generated ID.");
                }
                return generatedKeys.getInt(1);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Customer findById(Connection connection, int customerId) throws SQLException {
        String query = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, customerId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }
                return new Customer(
                        results.getInt("customer_id"),
                        results.getString("customer_name"),
                        results.getString("email"),
                        results.getString("phone"));
            }
        }
    }
}
