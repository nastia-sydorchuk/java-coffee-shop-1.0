import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class OrderManager{
    private Map<Integer, Order> orders;

    public OrderManager() {
        this.orders = new HashMap<>();
    }

    public Map<String, Order> getOrdersMap() {
        return orders;
    }

    public void setOrdersMap(Map<String, Order> orders) {
        this.orders = orders;
    }

    public void placeOrder(String customerId, List<MenuItem> selectedItems) {
        
    }
}
