package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class CurrentAccountTest {

    @Test
    void startsAtAndMaintainsZeroMinimumBalance() {
        CurrentAccount account = new CurrentAccount(23456L, 8, LocalDate.of(2025, 1, 15));

        assertEquals(new BigDecimal("0.00"), account.getAccountBalanceDecimal());
        assertEquals(new BigDecimal("0.00"), account.getMinimumBalance());
    }

    @Test
    void retainsStoredBalanceWithoutFloatingPointConversion() {
        CurrentAccount account = new CurrentAccount(
                23456L, 8, new BigDecimal("12.34"), LocalDate.of(2025, 1, 15));

        assertEquals(new BigDecimal("12.34"), account.getAccountBalanceDecimal());
    }
}
