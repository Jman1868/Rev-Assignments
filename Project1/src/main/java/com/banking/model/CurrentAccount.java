package com.banking.model;

import java.time.LocalDate;

/**
 * Represents a current account.
 * It inherits all common account fields and behavior from Account.
 */
public class CurrentAccount extends Account{

    public CurrentAccount(long accountNumber, int customerId, double accountBalance, LocalDate createdDate){
        super(accountNumber,customerId,accountBalance,createdDate);
    }
    
}
