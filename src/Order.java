import java.time.LocalDateTime;
import java.util.List;

public class Order{
    private String orderID;
    private String customerID;
    private LocalDateTime timestamp;
    private MenuItem item;

public Order(String orderID, String customerID, MenuItem item, LocalDateTime timestamp) {
    this.orderID = orderID;
    this.customerID = customerID;
    this.item = item;
    this.timestamp = timestamp;
    item.validateID();
    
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

public void validateCutomerID() {
	if (this.customerID == null){
		throw new IllegalArgumentException("Customer ID is null");
	}
	else if (!this.customerID.matches("((^(?i)\\bCUST\\d{4}$)).*")){
		throw new IllegalArgumentException("Customer ID does not follow expected format of CUST followed by four digits");
	}
}

public void validateOrderID() {
	
}

// Method for printing order details
@Override
public String toString() {
       return String.format("Order{id='%s', customerId='%s', timestamp='%s', total=%.2f, item=%s}",
              this.orderID, this.customerID, this.timestamp, this.item);
}

}
