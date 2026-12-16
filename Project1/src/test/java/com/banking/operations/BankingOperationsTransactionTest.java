package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Transaction;

/**
 * Tests deposits, withdrawals, transfers, and transaction history.
 * Successful cases check balances and recorded entries; failure cases ensure
 * invalid operations do not change balances or create misleading history.
 */
class BankingOperationsTransactionTest extends BankingOperationsTestSupport {

    @Test
    void depositsAndRecordsTransaction() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 125.50);

        assertEquals(225.50, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        List<Transaction> history = operations.getTransactionsForAccount(firstAccount.getAccountNumber());
        assertEquals(1, history.size());
        assertEquals("DEPOSIT", history.get(0).getTransactionType());
        assertEquals(125.50, history.get(0).getAmount(), 0.001);
    }

    @Test
    void rejectsInvalidDepositWithoutChangingBalanceOrHistory() throws Exception {
        assertThrows(IllegalArgumentException.class,
                () -> operations.deposit(firstAccount.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.deposit(firstAccount.getAccountNumber(), -25.0));

        assertEquals(100.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.deposit(-1, 10.0));
    }

    @Test
    void withdrawsOnlyWhenFundsAreAvailable() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 100.0);
        operations.withdraw(firstAccount.getAccountNumber(), 35.0);

        assertEquals(165.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(2, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        Transaction withdrawal = operations.getTransactionsForAccount(firstAccount.getAccountNumber()).get(1);
        assertEquals("WITHDRAWAL", withdrawal.getTransactionType());
        assertEquals(35.0, withdrawal.getAmount(), 0.001);
    }

    @Test
    void rejectsInsufficientWithdrawalWithoutRecordingIt() throws Exception {
        assertThrows(InsufficientBalanceException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), 1.0));

        assertEquals(0, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.checkBalance(-1));
    }

    @Test
    void rejectsNegativeAndZeroWithdrawalAmounts() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 100.0);

        assertThrows(IllegalArgumentException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), -25.0));

        assertEquals(200.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(1, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
    }

    @Test
    void rejectsWithdrawalFromNonexistentAccount() {
        assertThrows(InvalidAccountException.class,
                () -> operations.withdraw(-1, 25.0));
    }

    @Test
    void transfersBetweenAccountsAndRecordsBothSidesWithOneReference() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 200.0);
        operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), 75.0);

        assertEquals(225.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(75.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        List<Transaction> senderHistory = operations.getTransactionsForAccount(firstAccount.getAccountNumber());
        List<Transaction> receiverHistory = operations.getTransactionsForAccount(secondAccount.getAccountNumber());
        Transaction debit = senderHistory.get(1);
        Transaction credit = receiverHistory.get(0);
        assertEquals("TRANSFER_DEBIT", debit.getTransactionType());
        assertEquals("TRANSFER_CREDIT", credit.getTransactionType());
        assertEquals(debit.getTransactionReference(), credit.getTransactionReference());
    }

    @Test
    void rejectsInvalidTransfersWithoutChangingEitherBalance() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 50.0);

        assertThrows(IllegalArgumentException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), firstAccount.getAccountNumber(), 1.0));
        assertThrows(InsufficientBalanceException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), 51.0));
        assertThrows(InvalidAccountException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), -1, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> operations.transferMoney(firstAccount.getAccountNumber(), secondAccount.getAccountNumber(), -1.0));

        assertEquals(150.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        assertEquals(1, operations.getTransactionsForAccount(firstAccount.getAccountNumber()).size());
        assertThrows(InvalidAccountException.class, () -> operations.viewTransactionHistory(-1));
    }

    @Test
    void displaysFormattedTransactionHistory() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 1250.5);
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));

            operations.viewTransactionHistory(firstAccount.getAccountNumber());
        } finally {
            System.setOut(originalOut);
        }

        String history = new String(output.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(history.contains("TRANSACTION HISTORY"));
        assertTrue(history.contains("Account Number: " + firstAccount.getAccountNumber()));
        assertTrue(history.contains("DATE / TIME"));
        assertTrue(history.contains("DEPOSIT"));
        assertTrue(history.contains("$") && history.contains("1,250.50"));
        assertTrue(history.contains("DEP-"));
    }

    @Test
    void withdrawalsMayReachButNotCrossEachAccountMinimum() throws Exception {
        operations.deposit(firstAccount.getAccountNumber(), 25.0);
        operations.withdraw(firstAccount.getAccountNumber(), 25.0);
        operations.deposit(secondAccount.getAccountNumber(), 25.0);
        operations.withdraw(secondAccount.getAccountNumber(), 25.0);

        assertEquals(100.0, operations.checkBalance(firstAccount.getAccountNumber()), 0.001);
        assertEquals(0.0, operations.checkBalance(secondAccount.getAccountNumber()), 0.001);
        assertThrows(InsufficientBalanceException.class,
                () -> operations.withdraw(firstAccount.getAccountNumber(), 0.01));
        assertThrows(InsufficientBalanceException.class,
                () -> operations.withdraw(secondAccount.getAccountNumber(), 0.01));
    }
}
