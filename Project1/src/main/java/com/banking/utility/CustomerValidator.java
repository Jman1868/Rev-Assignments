package com.banking.utility;

/**
 * Validates customer details using the application's customer rules.
 */
public class CustomerValidator {

    private CustomerValidator() {
    }

    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be blank.");
        }
        String trimmedName = name.trim();
        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException("Customer name must not exceed 100 characters.");
        }
        if (!trimmedName.matches("[A-Za-z]+ +[A-Za-z]+")) {
            throw new IllegalArgumentException(
                    "Customer name must contain a first and last name using letters only.");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer email must not be blank.");
        }
        String trimmedEmail = email.trim();
        if (trimmedEmail.length() > 100) {
            throw new IllegalArgumentException("Customer email must not exceed 100 characters.");
        }
        if (!trimmedEmail.matches(
                "^[A-Za-z0-9+_-]+(?:\\.[A-Za-z0-9+_-]+)*@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?"
                        + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Customer email format is invalid.");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            throw new IllegalArgumentException("Customer phone number must not be blank.");
        }
        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Customer phone number must contain exactly 10 digits.");
        }
    }
}
