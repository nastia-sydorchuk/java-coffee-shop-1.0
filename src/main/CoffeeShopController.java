package main;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class CoffeeShopController {
    private final Menu menu;
    private final OrderManager orderManager;
    private final CoffeeShopGUI gui;
    
    //Event log to keep track of events
    private final List<String> eventLog = new ArrayList<>();

    public CoffeeShopController(Menu menu, OrderManager orderManager, CoffeeShopGUI gui) {
        this.menu = menu;
        this.orderManager = orderManager;
        this.gui = gui;

        // Intialise GUI with menu items
        gui.setMenuItems(menu.getMenuMap().values());

        // Load orders into the queue
        new Thread(() -> {
            orderManager.loadOrdersFromFileAndQueue(batch -> {
                SwingUtilities.invokeLater(() -> gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders()));
            });
        }).start();
    }

    //Method for placing an order
    public void placeOrder(String customerID, List<MenuItem> selectedItems) {
        if (selectedItems.isEmpty()) {
            gui.displayError("Please select at least one menu item.");
            return;
        }

        orderManager.placeOrder(customerID, selectedItems, false);
        gui.updateOrderQueue(customerID, selectedItems);

        eventLog.add("Customer " + customerID +  " added to queue.");
    }

    public void logEvent(String event) {
        eventLog.add(event);
    }

    //Write the event log to a file
    public void writeLogToFile() {
        try (FileWriter writer = new FileWriter("eventLog.txt")) {
            for (String logEntry : eventLog) {
                writer.write(logEntry + System.lineSeparator());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
