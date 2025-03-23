package main;

import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class ServerThread extends Thread {
    private int serverId;
    private OrderManager orderManager;
    private JLabel serverStatusLabel;
    private CoffeeShopGUI gui;
    private Log eventLog;

    public ServerThread(int id, OrderManager manager, JLabel statusLabel, CoffeeShopGUI gui) {
        this.serverId = id;
        this.orderManager = manager;
        this.serverStatusLabel = statusLabel;
        this.gui = gui;
        this.eventLog = Log.getInstance();
    }

    @Override
    public void run() {
        while (true) {
            try {
                // Retrieve next full customer order batch
                OrderBatch orderBatch = orderManager.getNextOrderBatch();
                String customerID = orderBatch.getCustomerID();

                logAndUpdate("Processing customer: " + customerID);

                // Simulate processing time for each item in the order
                for (Order order : orderBatch.getOrders()) {
                    String itemName = order.getItem().getName();
                    String queueText = customerID + " - " + itemName + " (£" +
                            String.format("%.2f", order.getItem().getPrice()) + ")";

                    // Highlight the item in the GUI queue
                    gui.highlightQueueItem(queueText, serverId);

                    logAndUpdate("Processing item: " + itemName);
                    TimeUnit.SECONDS.sleep(6);

                    gui.markItemCompleted(queueText);
                }

                logAndUpdate("Completed order for: " + customerID);

                gui.removeProcessedOrder(customerID);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logAndUpdate("Server " + serverId + " was interrupted!");
                System.err.println("Server " + serverId + " was interrupted.");
            }
        }
    }

    private void logAndUpdate(String message) {
        String formattedHtml = "<html><div style='text-align:center; font-size:14px;'>"
                + "<b style='font-size:16px;'>Server " + serverId + "</b><br/>"
                + "<span>" + message + "</span>"
                + "</div></html>";

        SwingUtilities.invokeLater(() -> {
            serverStatusLabel.setText(formattedHtml);
        });
        
        eventLog.addEventToLog(status);

        String consoleMessage = "Server " + serverId + ": " + message;
        eventLog.addEventToLog(consoleMessage);
        System.out.println(consoleMessage);
    }
}