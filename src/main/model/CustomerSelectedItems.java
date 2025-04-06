package main.model;

import java.util.List;

public class CustomerSelectedItems {
    private String customerID;
    private List<MenuItem> items;

    public CustomerSelectedItems(String customerID, List<MenuItem> items) {
        this.customerID = customerID;
        this.items = items;
    }

    public String getCustomerID() { return customerID; }
    public List<MenuItem> getItems() { return items; }
}
