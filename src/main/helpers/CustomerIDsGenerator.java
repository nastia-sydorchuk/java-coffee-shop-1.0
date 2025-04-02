package main.helpers;

import java.util.Set;

public class CustomerIDsGenerator {
    private int lastCustomerID = 0; // Start from 0 to make sure there are no missing values
    private final Set<String> customerIDs; // Stores sorted unique existing IDs

    public CustomerIDsGenerator(Set<String> customerIDs) {
        this.customerIDs = customerIDs;
    }

    public String generateCustomerID() {
        int maxID = 9999; // Limit to CUST9999
        if (customerIDs.size() >= maxID) {
            throw new IllegalStateException("Cannot generate new Customer ID, all IDs up to CUST9999 are used.");
        }

        String customerID;
        // Find the next available ID
        do {
            lastCustomerID++;
            customerID = "CUST" + String.format("%04d", lastCustomerID);
        } while (customerIDs.contains(customerID)); // Ensure uniqueness

        // Store the new ID in the TreeSet
        customerIDs.add(customerID);
        return customerID;
    }
}
