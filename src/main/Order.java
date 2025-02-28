package main;
import java.time.LocalDateTime;
import java.util.List;

import main.exceptions.InvalidCustomerException;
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
    item.validateID();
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
		throw new InvalidCustomerException("Customer ID does not follow expected format of cust followed by four digits");
	}
}

public void validateOrderID() {
	if (this.orderID == null){
		throw new InvalidOrderException("Order ID is null");
	}
	else if (!this.orderID.matches("((^(?i)\\bORD\\d{4}$)).*")){
		throw new InvalidOrderException("Order ID does not follow expected format of ord followed by four digits (ord####)");
	}
}

public static Order parseOrderFromLine(String line) throws InvalidOrderException {
    String[] parts = line.split(",");

    try {
        String orderID = parts[0].trim();
        String customerID = parts[1].trim();
        LocalDateTime timestamp = null;
        try {
            timestamp = LocalDateTime.parse(parts[2]);
        } catch (Exception e) {
            System.out.println("Invalid date format: " + e.getMessage());
        }
        MenuItem menuItem = Menu.getMenuItem(parts[3]);

        return new Order(
                orderID,
                customerID,
                menuItem,
                timestamp
        );
    } catch (ArrayIndexOutOfBoundsException e) {
        System.out.println("Not enough fields in line");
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
