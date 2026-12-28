package com.cts.beans;

public class Employee {

    private int id;
    private String name;
    private double salary;
    private Address address;   // <-- injected via SETTER

    public Employee() {
        super();
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public void display() {
        System.out.println("Employee [id=" + id + ", name=" + name
                + ", salary=" + salary + ", address=" + address + "]");
    }
}