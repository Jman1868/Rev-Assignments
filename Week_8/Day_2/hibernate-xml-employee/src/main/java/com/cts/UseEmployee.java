package com.cts;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.cts.persistence.HibernateUtil;

public final class UseEmployee {

    private UseEmployee() {
    }

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        try {
            createEmployee();
            getAllEmployees();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    public static void createEmployee() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Employee employee = new Employee("First Name", "Last Name", 90000.00);
                session.persist(employee);
                transaction.commit();
                System.out.printf("Saved employee with id %d.%n", employee.getId());
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public static void getAllEmployees() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Employee> employees = session
                    .createQuery("from Employee", Employee.class)
                    .getResultList();

            if (employees.isEmpty()) {
                System.out.println("No employees found.");
                return;
            }

            for (Employee employee : employees) {
                System.out.printf(
                        "%d: %s %s, salary %.2f%n",
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName(),
                        employee.getSalary());
            }
        }
    }
}
