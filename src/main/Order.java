package main;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

import main.exceptions.InvalidCustomerException;
import main.exceptions.InvalidMenuItemException;
import main.exceptions.InvalidOrderException;

public class Order{
    private String orderID;
    private String customerID;
    private MenuItem item;
    private LocalDateTime timestamp;

    public Order(String orderID, String customerID, MenuItem item, LocalDateTime timestamp) throws InvalidOrderException, InvalidCustomerException {
        this.orderID = orderID;
        this.customerID = customerID;
        this.item = item;
        this.timestamp = timestamp;
        this.validateCustomerID();
        this.validateOrderID();
    }

    public String getOrderID(){
        return orderID;
    }

    public void setOrderID(String orderID){
        this.orderID = orderID;
    }

    public String getCustomerID(){
        return customerID;
    }

    public void setCustomerID(String customerID){
        this.customerID = customerID;
    }

    public MenuItem getItem() {
        return item;
    }

    public void setItems(MenuItem item){
        this.item = item;
    }

    public LocalDateTime getTimestamp(){
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp){
        this.timestamp = timestamp;
    }

    public void validateCustomerID() {
        if (this.customerID == null){
            throw new InvalidCustomerException("Customer ID is null");
        }
        else if (!this.customerID.matches("((^(?i)\\bCUST\\d{4}$)).*")){
            throw new InvalidCustomerException("Customer ID does not follow expected format of 'CUST' followed by four digits (CUST####)");
        }
    }

    public void validateOrderID() {
        if (this.orderID == null){
            throw new InvalidOrderException("Order ID is null");
        }
        else if (!this.orderID.matches("((^(?i)\\bORD\\d{4}$)).*")){
            throw new InvalidOrderException("Order ID does not follow expected format of 'ORD' followed by four digits (ORD####)");
        }
    }

    public static Order parseOrderFromLine(String line) {
        String[] parts = line.split(",");
        if (line.trim().isEmpty()) {
            throw new InvalidOrderException("Empty line found in file.");
        }
        if (parts.length != 4) {
            throw new InvalidOrderException("Skipping invalid order: not enough fields: " + line);
        }

        String orderID = parts[0].trim();
        String customerID = parts[1].trim();

        if (orderID.isEmpty()) {
            throw new InvalidOrderException("Skipping invalid order: missing order ID: " + line);
        }
        if (customerID.isEmpty()) {
            throw new InvalidOrderException("Skipping invalid order: missing customer ID: " + line);
        }

        LocalDateTime timestamp;
        try {
            timestamp = LocalDateTime.parse(parts[2]);
        } catch (DateTimeParseException e) {
            throw new InvalidOrderException("Skipping invalid order: invalid date format: " + e.getMessage());
        }

        MenuItem menuItem;
        try {
            menuItem = Menu.getMenuItem(parts[3]);
        } catch (InvalidMenuItemException e) {
            throw new InvalidOrderException("Skipping invalid order: invalid menu item: " + e.getMessage());
        }

        Order order;
        try {
            order = new Order(
                    orderID,
                    customerID,
                    menuItem,
                    timestamp
            );
        } catch (InvalidOrderException invalidOrderException) {
            throw new InvalidOrderException("Skipping invalid order: invalid order ID: " + invalidOrderException.getMessage());

        } catch (InvalidCustomerException invalidCustomerException) {
            throw new InvalidOrderException("Skipping invalid order: invalid customer ID: " + invalidCustomerException.getMessage());
        }
        return order;
    }

    //Return general CSV properties of an order
    public String toCSV() {
        return String.format("%s,%s,%s,%s", orderID, customerID, timestamp, item.getId());
    }

    // Method for printing order details
    @Override
    public String toString() {
           return String.format("Order{id='%s', customerId='%s', timestamp='%s', item=%s}",
                  this.orderID, this.customerID, this.timestamp, this.item);
    }
}
