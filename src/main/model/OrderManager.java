package main.model;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

import main.enums.Category;
import main.exceptions.InvalidCustomerException;
import main.exceptions.InvalidOrderException;
import main.helpers.Discount;
import main.threads.SharedOrderQueue;

public class OrderManager {
    private final Map<String, Order> orders; // Stores OrderID and Order
    private final Set<String> customerIDs; // Stores sorted unique existing IDs
    private final Map<String, List<MenuItem>> customerOrders; // Stores CustomerID and list of ordered items

    private final String filename = "./data/orders.csv";

    public OrderManager(SharedOrderQueue so) {
        this.orders = new HashMap<>();
        this.customerOrders = new HashMap<>();
        this.customerIDs = new TreeSet<>();
    }

    public Map<String, Order> getOrdersMap() {
        return orders;
    }

    public Set<String> getCustomerIDs() {
        return customerIDs;
    }

    public List<MenuItem> getCustomerOrder(String customerID) {
        return customerOrders.get(customerID);
    }

    public void setOrdersMap(Map<String, Order> orders) {
        this.orders.clear();
        this.orders.putAll(orders);
    }

    public Order getOrder(String ID) {
        return this.orders.get(ID);
    }

    public String generateOrderID(boolean idGenerationFlag) {
        Random rand = new Random();
        String ordID;
        int idNum = 0;

        if (this.getOrdersMap().size() >= 10000) {
            throw new IllegalStateException("Cannot generate new ID, limit exceeded.");
        }

        do {
            if (idGenerationFlag) {
                ordID = String.format("ord%04d", idNum++);
            } else {
                idNum = rand.nextInt(10000);
                ordID = String.format("ord%04d", idNum);
            }
        } while (this.orders.containsKey(ordID));

        return ordID;
    }

     // places full customer orders into the queue instead of individual items
    public OrderBatch placeOrder(String customerId, List<MenuItem> selectedItems, boolean sequentialIdFlag) {
        List<Order> orderList = new ArrayList<>();
        double total = 0;

        try {
            for (MenuItem item : selectedItems) {
                String orderID = generateOrderID(sequentialIdFlag);
                LocalDateTime timestamp = LocalDateTime.now();

                Order order = new Order(orderID, customerId, item, timestamp);
                this.addOrder(order); // add order to orders map
                updateCustomerOrders(order); // store ordered items per customer
                saveOrderToFile(order); // append new order to file
                orderList.add(order);
                total += order.getItem().getPrice();
            }
        } catch (InvalidOrderException | InvalidCustomerException e) {
            System.err.println("Order not placed: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
        double totalAfterDiscount = Discount.applyDiscount(getCategoryCountForCustomer(customerId), total);
        return new OrderBatch(customerId, orderList, totalAfterDiscount, total - totalAfterDiscount);
    }

    public Map<Category, Integer> getCategoryCountForCustomer(String customerId) {
        Map<Category, Integer> categoryCount = new HashMap<>();
        List<MenuItem> items = customerOrders.getOrDefault(customerId, new ArrayList<>());

        for (MenuItem item : items) {
            categoryCount.put(item.getCategory(), categoryCount.getOrDefault(item.getCategory(), 0) + 1);
        }

        return categoryCount;
    }

    private void saveOrderToFile(Order o) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(o.toCSV());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }
    }

    public List<OrderBatch> loadOrdersAndReturnBatches() {
        File file = new File(filename);
        Map<String, List<Order>> batchMap = new LinkedHashMap<>();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String inputLine = scanner.nextLine();
                try {
                    Order order = Order.parseOrderFromLine(inputLine);
                    this.addOrder(order);
                    this.extractCustomerID(order);
                    this.updateCustomerOrders(order);

                    batchMap.putIfAbsent(order.getCustomerID(), new ArrayList<>());
                    batchMap.get(order.getCustomerID()).add(order);
                } catch (InvalidOrderException e) {
                    System.err.println("Failed to parse order: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("File not found: " + filename); //
        }

        return generateBatches(batchMap);
    }

    public List<OrderBatch> generateBatches(Map<String, List<Order>> batchMap) {
        List<OrderBatch> orderList = new ArrayList<>();
        for (Map.Entry<String, List<Order>> entry: batchMap.entrySet()) {
            double total = 0;
            for (Order order: entry.getValue()) {
                total += order.getItem().getPrice();
            }
            double totalAfterDiscount = Discount.applyDiscount(getCategoryCountForCustomer(entry.getKey()), total);

            OrderBatch batch = new OrderBatch(entry.getKey(), entry.getValue(), totalAfterDiscount, total - totalAfterDiscount);
            orderList.add(batch);
        }

        return orderList;
    }

    public void loadOrdersFromFileAndQueue(Consumer<OrderBatch> guiUpdater) {
        File file = new File(filename);
        Map<String, List<Order>> batchMap = new LinkedHashMap<>();

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String inputLine = scanner.nextLine();
                try {
                    Order order = Order.parseOrderFromLine(inputLine);
                    this.addOrder(order);
                    this.extractCustomerID(order);
                    this.updateCustomerOrders(order);

                    batchMap.putIfAbsent(order.getCustomerID(), new ArrayList<>());
                    batchMap.get(order.getCustomerID()).add(order);

                } catch (InvalidOrderException e) {
                    System.err.println("Failed to parse order: " + e.getMessage());
                }
            }

            for (Map.Entry<String, List<Order>> entry : batchMap.entrySet()) {
//                OrderBatch batch = new OrderBatch(entry.getKey(), entry.getValue());
//                this.so.addOrder(batch);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateCustomerOrders(Order order) {
        customerOrders.putIfAbsent(order.getCustomerID(), new ArrayList<>());
        customerOrders.get(order.getCustomerID()).add(order.getItem());
    }

    public void extractCustomerID(Order order) {
        customerIDs.add(order.getCustomerID());
    }

    public void addOrder(Order o) {
        if (!orders.containsKey(o.getOrderID())) {
            orders.put(o.getOrderID(), o);
        } else {
            System.out.println("Order with ID " + o.getOrderID() + " already exists.");
        }
    }

    public double calculateTotalIncome() {
        double totalIncome = 0.0;

        for (List<MenuItem> orderedItems : customerOrders.values()) {
            Map<Category, Integer> categoryCount = new HashMap<>();
            double totalAmount = 0.0;

            for (MenuItem item : orderedItems) {
                categoryCount.put(item.getCategory(), categoryCount.getOrDefault(item.getCategory(), 0) + 1);
                totalAmount += item.getPrice();
            }

            totalIncome += Discount.applyDiscount(categoryCount, totalAmount);
        }
        return totalIncome;
    }
}