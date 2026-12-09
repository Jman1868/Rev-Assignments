package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a current account.
 * It inherits all common account fields and behavior from Account.
 */
public class CurrentAccount extends Account{

    private static final BigDecimal MINIMUM_BALANCE = BigDecimal.ZERO.setScale(2);

    public CurrentAccount(long accountNumber, int customerId, double accountBalance, LocalDate createdDate){
        super(accountNumber,customerId,accountBalance,createdDate);
    }

    public CurrentAccount(long accountNumber, int customerId, BigDecimal accountBalance, LocalDate createdDate) {
        super(accountNumber, customerId, accountBalance, createdDate);
    }

    public CurrentAccount(long accountNumber, int customerId, LocalDate createdDate) {
        this(accountNumber, customerId, MINIMUM_BALANCE, createdDate);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return MINIMUM_BALANCE;
    }
    
}
