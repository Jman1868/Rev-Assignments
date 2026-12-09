package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a savings account.
 * It inherits all common account fields and behavior from Account.
 */
public class SavingsAccount extends Account{

    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100.00");

    public SavingsAccount(long accountNumber, int customerId, double accountBalance, LocalDate createdDate) {
        super(accountNumber, customerId, accountBalance, createdDate);
    }

    public SavingsAccount(long accountNumber, int customerId, BigDecimal accountBalance, LocalDate createdDate) {
        super(accountNumber, customerId, accountBalance, createdDate);
    }

    public SavingsAccount(long accountNumber, int customerId, LocalDate createdDate) {
        this(accountNumber, customerId, MINIMUM_BALANCE, createdDate);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

}
