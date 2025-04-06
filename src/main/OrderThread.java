package main;


import main.model.CustomerSelectedItems;
import main.model.Order;
import main.model.OrderBatch;
import main.model.OrderManager;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OrderThread extends Thread {
    private final List<CustomerSelectedItems> guiBuffer;
    private final OrderManager orderManager;
    private OrderModel orderModel;
    private SharedOrderQueue so; // shared object

    public OrderThread(List<CustomerSelectedItems> guiBuffer, OrderManager orderManager, OrderModel orderModel, SharedOrderQueue so) {
        this.guiBuffer = guiBuffer;
        this.orderManager = orderManager;
        this.orderModel = orderModel;
        this.so = so;
    }

    @Override
    public void run() {
        try {
            // load
            List<OrderBatch> batches = this.orderManager.loadOrdersAndReturnBatches();
            for (OrderBatch batch: batches) {
                this.so.addOrder(batch);
                this.orderModel.addOrder(batch);
                TimeUnit.SECONDS.sleep(2);  // simulating gradual selectedItems arrival
            }
            while (true) {
                CustomerSelectedItems customerSelectedItems = null;
                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        customerSelectedItems = guiBuffer.remove(0);
                    }
                }
                if (customerSelectedItems != null) {
                    OrderBatch orderBatch = orderManager.placeOrder(customerSelectedItems.getCustomerID(), customerSelectedItems.getItems(), false);  // Manager handles saving + queuing
                    this.so.addOrder(orderBatch);
                    this.orderModel.addOrder(orderBatch);
                } // else
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
