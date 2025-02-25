package main;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import main.exceptions.InvalidMenuItemException;

public class OrderManager{
    private Map<String, Order> orders;
    private static final String fileName = "./data/orders.csv";

    public OrderManager() {
        this.orders = new HashMap<>();
    }
    
    public OrderManager(String filepath) {
        this.orders = new HashMap<>();
        loadOrdersFromFile(filepath);
    }

    public Map<String, Order> getOrdersMap() {
        return orders;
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
            String orderID = generateOrderID(sequentialIdFlag);
            LocalDateTime timestamp = LocalDateTime.now();

            Order order = new Order(
                    orderID,
                    customerId,
                    item,
                    timestamp
            );
            this.putOrder(order);
            saveOrdersToFile();
        }
    }

    private void saveOrdersToFile() {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Order o : orders.values()) {
                writer.write(o.toCSV());
                writer.newLine();
            }
        } catch (FileNotFoundException e) {
            System.out.println(fileName + " not found");
            System.exit(0);
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    // populate orders with data from the file
    public void loadOrdersFromFile(String filename) {
        File file = new File(filename);
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String inputLine = scanner.nextLine();
                if (inputLine.trim().isEmpty()) continue;
                try {
                    Order order = parseOrderFromLine(inputLine);
                    // only add if the order is valid
                    if (order != null) {
                        this.addOrder(order);
                    } else {
                        System.out.println("Skipping invalid order line: " + inputLine);
                    }
                } catch (InvalidMenuItemException e) {
                    System.out.println("Skipping line (menu item not found): " + inputLine);
                } catch (Exception e) {
                    System.out.println("Skipping invalid order line: " + inputLine);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println(filename + " not found.");
            System.exit(0);
        } catch (IOException ioe) {
            System.out.println("Error reading orders file: " + ioe.getMessage());
            System.exit(1);
        }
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

    public static Order parseOrderFromLine(String line) {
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
}
