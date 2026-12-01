import customer.Customer;

import java.util.LinkedList;
import java.util.Queue;

public class Main {
    public static void main(String[] args) {
        // A queue processes customers in FIFO order: first in, first out.
        Queue<Customer> customers = new LinkedList<>();

        // offer() adds each customer to the back of the queue.
        customers.offer(new Customer(1, "Ava Smith", "555-0101", "12 Oak Street", 1001));
        customers.offer(new Customer(2, "Ben Jones", "555-0102", "34 Pine Avenue", 1002));
        customers.offer(new Customer(3, "Cara Lee", "555-0103", "56 Maple Road", 1003));
        customers.offer(new Customer(4, "Dan Brown", "555-0104", "78 Cedar Lane", 1004));
        customers.offer(new Customer(5, "Eli Davis", "555-0105", "90 Birch Drive", 1005));

        System.out.println("Customers waiting: " + customers.size());
        processCustomers(customers);
        System.out.println("All customer requests have been processed.");
    }

    private static void processCustomers(Queue<Customer> customers) {
        while (!customers.isEmpty()) {
            // peek() gets the customer at the front without removing them.
            Customer customer = customers.peek();

            System.out.println("\nProcessing customer request:");
            customer.printDetails();

            System.out.println("Request " + customer.getRequestNumber() + " complete.");

            // poll() removes the front customer after processing is complete.
            customers.poll();
            System.out.println("Customer removed from queue.");
            System.out.println("Customers remaining: " + customers.size());
        }
    }
}


