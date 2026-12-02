package com.banking.utility;

import java.util.Random;

public class AccountNumberGenerator {

    private static final Random RANDOM = new Random();

    public static long generateAccountNumber() {
        return 1000000000L + RANDOM.nextInt(900000000);
    }

}
