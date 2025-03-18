package main;

import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class ServerThread extends Thread {
    private int serverId;
    private OrderManager orderManager;
    private JPanel serverPanel;
    private CoffeeShopGUI gui;  // Reference to GUI to update order queue

    public ServerThread(int id, OrderManager manager, JPanel panel, CoffeeShopGUI gui) {
        this.serverId = id;
        this.orderManager = manager;
        this.serverPanel = panel;
        this.gui = gui; // Store reference to the GUI
    }

    @Override
    public void run() {
        while (true) {
            try {
                // Retrieve next full customer order batch
                OrderBatch orderBatch = orderManager.getNextOrderBatch();
                updateServerStatus("Processing: Customer " + orderBatch.getCustomerID());

                // Simulate processing time for each item in the order
                for (Order order : orderBatch.getOrders()) {
                    System.out.println("Server " + serverId + " preparing item: " + order.getItem().getName());
                    TimeUnit.SECONDS.sleep(7);
                }

                // Mark batch as complete
                updateServerStatus("Idle");
                System.out.println("Server " + serverId + " completed order for Customer: " + orderBatch.getCustomerID());

                // Remove processed customer order from the GUI queue
                gui.removeProcessedOrder(orderBatch.getCustomerID());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                updateServerStatus("Error");
                System.err.println("Server " + serverId + " was interrupted.");
            }
        }
    }

    /**
     * Updates the GUI with the server's current status.
     */
    private void updateServerStatus(String status) {
        SwingUtilities.invokeLater(() -> {
            serverPanel.removeAll();
            serverPanel.add(new JLabel(status, SwingConstants.CENTER));
            serverPanel.revalidate();
            serverPanel.repaint();
        });
    }
}