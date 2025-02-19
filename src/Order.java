import java.time.LocalDateTime;
import java.util.List;

public class Order{
    private String orderID;
    private String customerID;
    private LocalDateTime timestamp;
    private List<MenuItem> items;

public Order(String orderID, String customerID, List<MenuItem> items, LocalDateTime timestamp) {
    this.orderID = orderID;
    this.customerID = customerID;
    this.items = items;
    this.timestamp = timestamp;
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

public List<MenuItem> getItem() {
    return items;
}

public void setItems(List<MenuItem> items){
    this.items = items;
}

public LocalDateTime getTimestamp(){
    return timestamp;
}

public void setTimestamp(LocalDateTime timestamp){
    this.timestamp = timestamp;
}

 // Method for printing order details
    @Override
    public String toString() {
        return String.format("Order{id='%s', customerId='%s', timestamp='%s', total=%.2f, items=%s}",
                orderId, customerId, timestamp, calculateTotal(), items);
}

}
