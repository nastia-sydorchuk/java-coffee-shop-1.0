package main.threads;

import java.awt.event.ActionEvent;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

import main.helpers.Log;
import main.model.CustomerSelectedItems;
import main.model.OrderBatch;
import main.model.OrderManager;
import main.model.OrderModel;

public class OrderThread extends Thread {
    private final List<CustomerSelectedItems> guiBuffer;
    private final OrderManager orderManager;
    private final OrderModel orderModel;
    private final SharedOrderQueue sharedQueue;

    private Timer closeProgramTimer = null;
    private final Log eventLog;

    public OrderThread(List<CustomerSelectedItems> guiBuffer, OrderManager orderManager, OrderModel orderModel, SharedOrderQueue sharedQueue) {
        this.guiBuffer = guiBuffer;
        this.orderManager = orderManager;
        this.orderModel = orderModel;
        this.sharedQueue = sharedQueue;
        this.eventLog = Log.getInstance();
    }

    @Override
    public void run() {
        try {
            // Load existing orders from file gradually
            List<OrderBatch> batches = orderManager.loadOrdersAndReturnBatches();
            for (OrderBatch batch : batches) {
                sharedQueue.addOrder(batch);
                orderModel.addOrder(batch);
                TimeUnit.SECONDS.sleep(2); // Simulate staggered arrival
            }

            // Continuous loop to handle GUI-placed orders
            while (true) {
                CustomerSelectedItems customerOrder = null;

                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        customerOrder = guiBuffer.remove(0);
                    }
                }

                if (customerOrder != null) {
                    OrderBatch batch = orderManager.placeOrder(
                            customerOrder.getCustomerID(),
                            customerOrder.getItems(),
                            false
                    );
                    sharedQueue.addOrder(batch);
                    orderModel.addOrder(batch);

                    // Cancel shutdown if a new order came in
                    cancelShutdownTimerIfNeeded();
                }

                // Check if system is idle and needs shutdown
                if (isSystemIdle() && closeProgramTimer == null) {
                    String message = "All currently made orders processed. Shutting down in 10 seconds if no new orders are made.";
                    System.out.println(message);
                    eventLog.addEventToLog(message);

                    closeProgramTimer = new Timer(10000, this::shutDownTask);
                    closeProgramTimer.setRepeats(false);
                    closeProgramTimer.start();
                }

                Thread.sleep(500);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean isSystemIdle() {
        return guiBuffer.isEmpty() && orderModel.isEmpty() && sharedQueue.isEmpty();
    }

    private void shutDownTask(ActionEvent e) {
        if (isSystemIdle()) {
            String message = "No new orders received. Closing application.";
            System.out.println(message);
            eventLog.addEventToLog(message);

            ShutdownThread.getInstance().start();
            this.interrupt();
        } else {
            String message = "Shutdown timer cancelled — new order detected.";
            System.out.println(message);
            eventLog.addEventToLog(message);
        }
        closeProgramTimer.stop();
        closeProgramTimer = null;
    }
    
    private void cancelShutdownTimerIfNeeded() {
        if (closeProgramTimer != null) {
            closeProgramTimer.stop();
            closeProgramTimer = null;

            String message = "Shutdown cancelled due to new incoming order.";
            System.out.println(message);
            eventLog.addEventToLog(message);
        }
    }
}