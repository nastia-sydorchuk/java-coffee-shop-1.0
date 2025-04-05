package main;


import main.model.MenuItem;
import main.model.OrderManager;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OrderThread extends Thread {
    private final List<CustomerSelectedItems> guiBuffer;
    private final OrderManager orderManager;

    public OrderThread(List<CustomerSelectedItems> guiBuffer, OrderManager orderManager) {
        this.guiBuffer = guiBuffer;
        this.orderManager = orderManager;
    }

    @Override
    public void run() {
        try {
            while (true) {
                CustomerSelectedItems customerSelectedItems = null;
                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        customerSelectedItems = guiBuffer.remove(0);
                    }
                }
                if (customerSelectedItems != null) {
                    orderManager.placeOrder(customerSelectedItems.getCustomerID(), customerSelectedItems.getItems(), false);  // Manager handles saving + queuing
                    TimeUnit.SECONDS.sleep(2);  // simulating gradual selectedItems arrival
                } else {
                    Thread.sleep(1); // avoid busy waiting
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
