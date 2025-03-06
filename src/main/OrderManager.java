package main;
import main.exceptions.InvalidCustomerException;
import main.exceptions.InvalidOrderException;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class OrderManager{
    private Map<String, Order> orders; // Stores OrderID and Order
    private final Set<String> customerIDs; // Stores sorted unique existing IDs
    private final Map<String, List<MenuItem>> customerOrders; // Stores CustomerID and list of ordered items

    private final String filename = "./data/orders.csv";

    public OrderManager() {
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
        this.orders = orders;
    }
    
    public Order getOrder(String ID) {
    	return this.orders.get(ID);
    }
    
    public void putOrder(Order order) {
    	
    	this.orders.put(order.getOrderID(), order);
    }

    public String generateOrderID(boolean idGenerationFlag) {
    	// creates order IDs 
    	// if idGenerationFlag is true order IDs are sequentially starting from ord0000
    	// until an unused ID is found
    	Random rand = new Random();
    	String ordID = "";
    	int idNum = 0;
    	
    	// throw exception if the hash map is at capacity for number of orders which can be stored within the ID format
    	if (this.getOrdersMap().size() >= 10000) {
    		throw new IllegalStateException("cannot generate new ID, ID number would exceed the amount that can be stored in the ID number format");
    	}

    	do {
    		if (idGenerationFlag) {
    			ordID = String.format("%04d", idNum);
        		ordID = "ord" +ordID;
        		idNum++; 
    		} else {
    			idNum = rand.nextInt(9999);
    			ordID = String.format("%04d", idNum);
        		ordID = "ord" +ordID;
    		}
    		
    	}
    	while (this.orders.get(ordID) != null);
    	
    	return ordID;
    }

    public void placeOrder(String customerId, List<MenuItem> selectedItems, boolean sequentialIdFlag) {
        for (MenuItem item : selectedItems) {
            try {
                String orderID = generateOrderID(sequentialIdFlag);
                LocalDateTime timestamp = LocalDateTime.now();

                Order order = new Order(
                        orderID,
                        customerId,
                        item,
                        timestamp
                );
                putOrder(order); // add order to orders map
                updateCustomerOrders(order); // store ordered items per customer
                saveOrderToFile(order); // append new order to file
            } catch (InvalidOrderException | InvalidCustomerException invalidOrderException) {
                System.err.println("Order not placed: " + invalidOrderException.getMessage());
            }
        }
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
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(o.toCSV());
            writer.newLine();
        } catch (FileNotFoundException e) {
            System.out.println(filename + " not found");
            System.exit(0);
        } catch (IOException e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    // populate orders with data from the file
    public void loadOrdersFromFile() {
        File file = new File(filename);
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String inputLine = scanner.nextLine();
                try {
                    Order order = Order.parseOrderFromLine(inputLine);
                    this.addOrder(order);
                    this.extractCustomerID(order);
                    this.updateCustomerOrders(order);
                } catch (InvalidOrderException invalidOrderException) {
                    System.err.println(invalidOrderException.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println(filename + " not found.");
            System.exit(0);
        } catch (IOException e) {
            System.err.println("Error reading order file: " + e.getMessage());
        }
    }

    public void updateCustomerOrders(Order order) {
        String customerId = order.getCustomerID();
        MenuItem menuItem = order.getItem();
        customerOrders.putIfAbsent(customerId, new ArrayList<>());
        customerOrders.get(customerId).add(menuItem);
    }

    // Extract customer ID from order
    public void extractCustomerID(Order order) {
        String customerID = order.getCustomerID();
        customerIDs.add(customerID);
    }

    public void addOrder(Order o) {
        String id = o.getOrderID();
        boolean inList = orders.containsKey(o.getOrderID());
        if (!inList) {
            this.orders.put(id, o);
        } else {
            System.out.println("Order with ID " + o.getOrderID() + " already exists.");
        }
    }

    public double calculateTotalIncome() {
        double totalIncome = 0.0;

        for (Map.Entry<String, List<MenuItem>> entry : customerOrders.entrySet()) {
            List<MenuItem> orderedItems = entry.getValue();

            // count categories for discount
            Map<Category, Integer> categoryCount = new HashMap<>();
            double totalAmount = 0.0;

            for (MenuItem item : orderedItems) {
                categoryCount.put(item.getCategory(), categoryCount.getOrDefault(item.getCategory(), 0) + 1);
                totalAmount += item.getPrice();
            }

            // apply discount to this customer's order
            double finalPrice = Discount.applyDiscount(categoryCount, totalAmount);
            totalIncome += finalPrice;
        }
        return totalIncome;
    }
}
