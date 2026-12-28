package com.cts.beans;

import org.springframework.beans.factory.annotation.Autowired;

public class Employee {

    private int id;
    private String name;
    private double salary;

    // FIELD INJECTION — @Autowired directly on the field
    @Autowired
    private Address address;

    public Employee() {
        super();
    }

    // Getters & Setters (only for the XML-configured properties)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public Address getAddress() { return address; }

    public void display() {
        System.out.println("Employee [id=" + id + ", name=" + name
                + ", salary=" + salary + ", address=" + address + "]");
    }
}