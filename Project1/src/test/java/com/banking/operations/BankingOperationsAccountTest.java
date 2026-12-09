package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.banking.exception.InvalidAccountException;

/**
 * Tests account creation through BankingOperations.
 * The cases verify that valid accounts start with type-specific balances and unique numbers,
 * and that account creation fails when the customer does not exist.
 */
class BankingOperationsAccountTest extends BankingOperationsTestSupport {

    @Test
    void createsAccountsWithTypeSpecificInitialBalancesAndUniqueNumbers()
            throws InvalidAccountException, SQLException {
        assertEquals(new BigDecimal("100.00"), firstAccount.getAccountBalanceDecimal());
        assertEquals(new BigDecimal("0.00"), secondAccount.getAccountBalanceDecimal());
        assertEquals(100.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        assertNotEquals(firstAccount.getAccountNumber(), secondAccount.getAccountNumber());
        assertThrows(IllegalArgumentException.class,
                () -> operations.createAccount(999, "Savings"));
    }
}
