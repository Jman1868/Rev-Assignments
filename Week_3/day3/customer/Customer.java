package customer;

public class Customer {
    private final int id;
    private final String name;
    private final String phoneNumber;
    private final String address;
    private final int requestNumber;

    public Customer(int id, String name, String phoneNumber, String address, int requestNumber) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.requestNumber = requestNumber;
    }

    public int getRequestNumber() {
        return requestNumber;
    }

    // Prints the information needed to process this customer's request.
    public void printDetails() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phoneNumber);
        System.out.println("Address: " + address);
        System.out.println("Request number: " + requestNumber);
    }
}