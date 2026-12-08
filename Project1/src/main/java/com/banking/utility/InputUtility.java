package com.banking.utility;

import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Provides reusable console-input methods.
 * Invalid integer, long, or decimal input is repeated until valid input is entered.
 */
public class InputUtility {

    private static final Logger LOGGER = LoggerFactory.getLogger(InputUtility.class);
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Prints a prompt and reads one line of console text.
     *
     * @param prompt text displayed before the input
     * @return the line entered by the user
     */
    public static String getString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    /**
     * Repeatedly prompts until the user enters a valid integer.
     *
     * @param prompt text explaining the requested value
     * @return the parsed integer
     */
    public static int getInt(String prompt) {
        while (true) {
            String value = getString(prompt);
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                // Keep the menu usable instead of terminating when the input is not an integer.
                LOGGER.debug("Invalid integer input", e);
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    /**
     * Repeatedly prompts until the user enters a valid long integer.
     *
     * @param prompt text explaining the requested value
     * @return the parsed long integer
     */
    public static long getLong(String prompt) {
        while (true) {
            String value = getString(prompt);
            try {
                return Long.parseLong(value.trim());
            } catch (NumberFormatException e) {
                LOGGER.debug("Invalid long integer input", e);
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    /**
     * Repeatedly prompts until the user enters a valid decimal value.
     *
     * @param prompt text explaining the requested amount
     * @return the parsed double value
     */
    public static double getDouble(String prompt) {
        while (true) {
            String value = getString(prompt);
            try {
                return Double.parseDouble(value.trim());
            } catch (NumberFormatException e) {
                LOGGER.debug("Invalid decimal input", e);
                System.out.println("Please enter a valid amount.");
            }
        }
    }

}
