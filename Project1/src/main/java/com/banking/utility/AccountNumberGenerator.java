package com.banking.utility;

import java.util.Random;

/**
 * Generates 10-digit-style account numbers using the Java Random class.
 * The BankingOperations class verifies uniqueness before using a generated number.
 */
public class AccountNumberGenerator {

    private static final Random RANDOM = new Random();

    /**
     * Generates a random account number in the range 1,000,000,000 through 1,899,999,999.
     * The caller is responsible for ensuring that the generated number is not already used.
     *
     * @return a randomly generated long account number
     */
    public static long generateAccountNumber() {
        return 1000000000L + RANDOM.nextInt(900000000);
    }

}
