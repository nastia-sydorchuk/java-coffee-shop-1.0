package main;


import main.model.CustomerSelectedItems;
import main.model.Order;
import main.model.OrderBatch;
import main.model.OrderManager;

import java.util.List;
import java.util.Map;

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
        // load
        Map<String, List<Order>> orders = this.orderManager.loadOrdersAndReturnBatches();
        try {
            while (true) {
                CustomerSelectedItems customerSelectedItems = null;
                for (Map.Entry<String, List<Order>> entry: orders.entrySet()) {
                    OrderBatch batch = new OrderBatch(entry.getKey(), entry.getValue());
                    this.so.addOrder(batch);
                    this.orderModel.addOrder(batch);
                }
                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        customerSelectedItems = guiBuffer.removeFirst();
                    }
                }
                if (customerSelectedItems != null) {
                    OrderBatch orderBatch = orderManager.placeOrder(customerSelectedItems.getCustomerID(), customerSelectedItems.getItems(), false);  // Manager handles saving + queuing
                    this.so.addOrder(orderBatch);
//                    TimeUnit.SECONDS.sleep(2);  // simulating gradual selectedItems arrival
                    this.orderModel.addOrder(orderBatch);
//                    notifyObservers();
                } else {
                    Thread.sleep(1); // avoid busy waiting
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
