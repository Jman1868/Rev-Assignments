package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Tests that SavingsAccount retains stored balances and applies its minimum balance.
 */
class SavingsAccountTest {

    @Test
    void createsAccountWithGivenValues() {
        LocalDate date = LocalDate.of(2025, 1, 15);
        SavingsAccount account = new SavingsAccount(12345L, 7, new BigDecimal("800.25"), date);

        assertEquals(12345L, account.getAccountNumber());
        assertEquals(7, account.getCustomerId());
        assertEquals(new BigDecimal("800.25"), account.getAccountBalanceDecimal());
        assertEquals(date, account.getCreatedDate());
    }

    @Test
    void startsAtAndMaintainsMinimumBalance() {
        SavingsAccount account = new SavingsAccount(12345L, 7, LocalDate.of(2025, 1, 15));

        assertEquals(new BigDecimal("100.00"), account.getAccountBalanceDecimal());
        assertEquals(new BigDecimal("100.00"), account.getMinimumBalance());
    }
}
