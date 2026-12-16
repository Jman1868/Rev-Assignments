package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.banking.model.Customer;

/**
 * Tests customer creation, lookup, and validation through BankingOperations.
 * These cases protect customer data by checking normalization, duplicate handling,
 * and rejection of invalid details before repository methods are called.
 */
class BankingOperationsCustomerTest extends BankingOperationsTestSupport {

    @Test
    void createsCustomersWithUniqueIdsAndRejectsDuplicateEmailIgnoringCase() throws SQLException {
        Customer secondCustomer = new Customer("Second Customer", uniqueEmail("second"), "5550101002");
        operations.createCustomer(secondCustomer);

        assertNotEquals(customer.getCustomerId(), secondCustomer.getCustomerId());

        Customer duplicate = new Customer("Other Customer", " " + customer.getEmail().toUpperCase(Locale.ROOT) + " ",
                "5550101001");
        assertThrows(IllegalArgumentException.class, () -> operations.createCustomer(duplicate));
    }

    @Test
    void normalizesCustomerNameAndEmailBeforeStoring() throws SQLException {
        Customer normalized = new Customer("  Mary   Jane  ", "  Mary.Jane+Test@Example.COM  ", "5550101099");

        operations.createCustomer(normalized);

        assertEquals("mary jane", normalized.getCustomerName());
        assertEquals("mary.jane+test@example.com", normalized.getEmail());
        assertEquals("5550101099", normalized.getPhone());
        verify(customerRepository).insert(
                eq(connection), eq("mary jane"), eq("mary.jane+test@example.com"), eq("5550101099"));
    }

    @Test
    void retrievesCustomerByIdFromDatabase() throws SQLException {
        Customer retrieved = operations.getCustomerById(customer.getCustomerId());

        assertEquals(customer.getCustomerId(), retrieved.getCustomerId());
        assertEquals(customer.getCustomerName(), retrieved.getCustomerName());
        assertEquals(customer.getEmail(), retrieved.getEmail());
        assertEquals(customer.getPhone(), retrieved.getPhone());
        assertThrows(IllegalArgumentException.class, () -> operations.getCustomerById(-1));
    }

    @Test
    void displaysFormattedCustomerDetailsAndAccountTypes() throws SQLException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));

            operations.viewCustomerDetails(customer.getCustomerId());
        } finally {
            System.setOut(originalOut);
        }

        String details = new String(output.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(details.contains("CUSTOMER DETAILS"));
        assertTrue(details.contains("Customer ID : " + customer.getCustomerId()));
        assertTrue(details.contains("Name        : " + customer.getCustomerName()));
        assertTrue(details.contains("Email       : " + customer.getEmail()));
        assertTrue(details.contains("Phone       : " + customer.getPhone()));
        assertTrue(details.contains("Account Type   : Savings"));
        assertTrue(details.contains("Account Type   : Current"));
        assertTrue(details.contains("Balance        : $100.00"));
        assertTrue(details.contains("Balance        : $0.00"));
    }

    @Test
    void rejectsCustomersWithInvalidNames() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("", "one@example.com", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("   ", "two@example.com", "5550101002")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("12345 Customer", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("J@hn D#e", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("John123 Doe", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("$John Doe", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("John", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Doe John Smith", "three@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer(
                        repeatCharacter('A', 97) + " Doe", "four@example.com", "5550101004")));
    }

    @Test
    void rejectsCustomersWithInvalidEmails() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Zero Customer", "", "5550101000")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One Customer", "not-an-email", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Two Customer", " ", "5550101002")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Three Customer", "a..b@example.com", "5550101003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Four Customer", "person@example..com", "5550101004")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Five Customer",
                        repeatCharacter('a', 89) + "@example.com", "5550101003")));
    }

    @Test
    void rejectsCustomersWithInvalidPhoneNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One Customer", "one@example.com", "")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Two Customer", "two@example.com", "555010100")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Three Customer", "three@example.com", "55501010011")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Four Customer", "four@example.com", "555-010-1003")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Five Customer", "five@example.com", "555010100A")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Six Customer", "six@example.com", " 5550101005")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Seven Customer", "seven@example.com", "          ")));
    }

    @Test
    void rejectsInvalidCustomerDetailsBeforeCallingRepositories() throws SQLException {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("J@hn Doe", "valid@example.com", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Jane Doe", "invalid-email", "5550101002")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("Jane Doe", "valid@example.com", "555010100A")));

        verify(customerRepository, times(1)).emailExists(eq(connection), anyString());
        verify(customerRepository, times(1)).insert(
                eq(connection), anyString(), anyString(), anyString());
    }

    @Test
    void rejectsCustomersWithNullValues() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(null));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer(null, "one@example.com", "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One Customer", null, "5550101001")));
        assertThrows(IllegalArgumentException.class,
                () -> operations.createCustomer(new Customer("One Customer", "one@example.com", null)));
    }
}
