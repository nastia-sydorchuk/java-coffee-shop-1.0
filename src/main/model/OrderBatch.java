package main.model;

import java.util.List;

public class OrderBatch {
    private final String customerID;
    private final List<Order> orders;
    double total;
    double discount;

    public OrderBatch(String customerID, List<Order> orders, double total, double discount) {
        this.customerID = customerID;
        this.orders = orders;
        this.total = total;
        this.discount = discount;
    }

    public String getCustomerID() {
        return customerID;
    }

    public List<Order> getOrders() {
        return orders;
    }

    /**
     * Formats order details for logging and debugging.
     */
    public String getOrderDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("Customer ").append(customerID).append(": ");
        for (Order order : orders) {
            sb.append(order.getItem().getName()).append(", ");
        }
        // Format total and discount to two decimal places
        sb.append("Total: £").append(String.format("%.2f", total))
          .append(" (discount: ").append(String.format("%.2f", discount)).append(")");
        return sb.toString().replaceAll(", $", ""); // Remove trailing comma
    }
    
    @Override
    public String toString() {
        return "OrderBatch{Customer=" + customerID + ", Orders=" + getOrderDetails() + "}";
    }
}