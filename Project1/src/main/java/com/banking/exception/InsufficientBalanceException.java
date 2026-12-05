package com.banking.exception;

/**
 * Signals that an account balance is too low for a withdrawal or transfer.
 */
public class InsufficientBalanceException extends Exception {
    
    public InsufficientBalanceException(String message) {
        super(message);
    }

}
