package main.model;

import java.util.List;

public class OrderBatch {
    private final String customerID;
    private final List<Order> orders;

    public OrderBatch(String customerID, List<Order> orders) {
        this.customerID = customerID;
        this.orders = orders;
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
        double total = 0;
        for (Order order : orders) {
            sb.append(order.getItem().getName()).append(", ");
            total += order.getItem().getPrice();
        }
        sb.append("Total: £").append(total).append(" (discount: )");
        return sb.toString().replaceAll(", $", ""); // Remove trailing comma
    }

    @Override
    public String toString() {
        return "OrderBatch{Customer=" + customerID + ", Orders=" + getOrderDetails() + "}";
    }
}