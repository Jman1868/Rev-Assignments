package com.banking.model;

import java.time.LocalDate;

public class SavingsAccount extends Account{

    public SavingsAccount(long accountNumber, int customerId, double accountBalance, LocalDate createdDate) {
        super(accountNumber, customerId, accountBalance, createdDate);
    }

}
