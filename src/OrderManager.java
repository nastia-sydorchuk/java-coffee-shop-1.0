import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class OrderManager{
    private Map<String, Order> orders;
    private static final String fileName = "./data/orders.csv";

    public OrderManager() {
        this.orders = new HashMap<>();
        loadOrdersFromFile("./data/orders.csv");
    }

    public Map<String, Order> getOrdersMap() {
        return orders;
    }

    public void setOrdersMap(Map<String, Order> orders) {
        this.orders = orders;
    }

    public void placeOrder(String customerId, List<MenuItem> selectedItems) throws IOException {
        for (MenuItem item : selectedItems) {
            String orderID = generateOrderID();
            LocalDateTime timestamp = LocalDateTime.now();

            Order order = new Order(
                    orderID,
                    customerId,
                    item,
                    timestamp
            );
            orders.put(orderID, order);
            saveOrdersToFile();
        }
    }

    private void saveOrdersToFile() throws IOException {
        FileWriter f = new FileWriter(fileName);

        try(BufferedWriter writer = new BufferedWriter(f)) {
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

    private String generateOrderID() {
        int orderNumber = orders.size() + 1;
        return "ORD" + String.format("%04d", orderNumber);
    }

    // populate orders with data from the file
    public void loadOrdersFromFile(String filename) {
        File c = new File(filename);
        try (Scanner scanner = new Scanner(c)) {
            while (scanner.hasNextLine()) {
                String inputLine = scanner.nextLine();
                if (inputLine.trim().isEmpty()) continue;
                Order order = parseOrderFromLine(inputLine);
                if (order != null) {
                    this.addOrder(order);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println(filename + " not found");
            System.exit(0);
        } catch (IOException ioe) {
            ioe.printStackTrace();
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
