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

    public static Order parseOrderFromLine(String line) throws InvalidOrderException {
        String[] parts = line.split(",");

        try {
            String orderID = parts[0].trim();
            String customerID = parts[1].trim();
            LocalDateTime timestamp = LocalDateTime.parse(parts[2]);
            MenuItem menuItem = Menu.getMenuItem(parts[3]);

            return new Order(
                    orderID,
                    customerID,
                    menuItem,
                    timestamp
            );
        } catch (InvalidOrderException invalidOrderException) {
            System.err.println("InvalidOrderException: " + invalidOrderException.getMessage());
            return null;
        } catch (InvalidCustomerException invalidCustomerException) {
            System.err.println("InvalidCustomerException: " + invalidCustomerException.getMessage());
            return null;
        } catch (InvalidMenuItemException e) {
            System.err.println("Skipping order (menu item not found) " + parts[3] );
            return null;
        } catch (DateTimeParseException e) {
            System.err.println("Invalid date format: " + e.getMessage());
            return null;
        } catch (ArrayIndexOutOfBoundsException e) {
            System.err.println("Not enough fields in line " + Arrays.toString(parts));
            return null;
        }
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
