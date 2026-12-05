package com.banking.exception;

/**
 * Signals that an account number cannot be found or is invalid for an operation.
 */
public class InvalidAccountException extends Exception {

    public InvalidAccountException(String message) {
        super(message);
    }

    
}
