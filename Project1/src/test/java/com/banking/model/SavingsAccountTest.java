package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Tests that SavingsAccount retains its constructor values and accepts a zero opening balance.
 * These cases check that account details and the supported initial balance are represented correctly.
 */
class SavingsAccountTest {

    @Test
    void createsAccountWithGivenValues() {
        LocalDate date = LocalDate.of(2025, 1, 15);
        SavingsAccount account = new SavingsAccount(12345L, 7, 800.00, date);

        assertEquals(12345L, account.getAccountNumber());
        assertEquals(7, account.getCustomerId());
        assertEquals(800.00, account.getAccountBalance(), 0.001);
        assertEquals(date, account.getCreatedDate());
    }

    @Test
    void allowsZeroOpeningBalance() {
        SavingsAccount account = new SavingsAccount(12345L, 7, 0.0, LocalDate.of(2025, 1, 15));

        assertEquals(0.0, account.getAccountBalance(), 0.001);
    }
}
