package com.banking.model;

import java.time.LocalDate;

/**
 * Represents a savings account.
 * It inherits all common account fields and behavior from Account.
 */
public class SavingsAccount extends Account{

    public SavingsAccount(long accountNumber, int customerId, double accountBalance, LocalDate createdDate) {
        super(accountNumber, customerId, accountBalance, createdDate);
    }

}
