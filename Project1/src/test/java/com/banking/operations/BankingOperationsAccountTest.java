package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.banking.exception.InvalidAccountException;

/**
 * Tests account creation through BankingOperations.
 * The cases verify that valid accounts start at zero with unique numbers,
 * and that account creation fails when the customer does not exist.
 */
class BankingOperationsAccountTest extends BankingOperationsTestSupport {

    @Test
    void createsZeroBalanceAccountsForExistingCustomersWithUniqueNumbers()
            throws InvalidAccountException, SQLException {
        assertEquals(0.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertNotEquals(firstAccount.getAccountNumber(), secondAccount.getAccountNumber());
        assertThrows(IllegalArgumentException.class,
                () -> operations.createAccount(999, "Savings"));
    }
}
