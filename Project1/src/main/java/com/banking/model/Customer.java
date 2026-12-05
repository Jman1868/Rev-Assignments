package com.banking.model;

/**
 * Represents a bank customer.
 * Encapsulation keeps the fields private and allows controlled access through getters and setters.
 */
public class Customer {
    private int customerId;
    private String customerName;
    private String email;
    private String phone;

    /**
     * Creates a customer before an ID has been assigned.
     * The banking implementation assigns and stores the generated ID.
     */
    public Customer(String customerName, String email, String phone) {
        this(0, customerName, email, phone);
    }

    /**
     * Creates a customer with an explicitly supplied ID.
     */
    public Customer(int customerId, String customerName, String email, String phone) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Customer{customerId=" + customerId
                + ", customerName='" + customerName + '\''
                + ", email='" + email + '\''
                + ", phone='" + phone + "'}";
    }
}
