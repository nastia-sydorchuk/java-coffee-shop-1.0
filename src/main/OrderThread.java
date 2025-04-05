package main;


import main.model.MenuItem;
import main.model.OrderManager;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class OrderThread extends Thread {
    private final List<List<MenuItem>> guiBuffer;
    private final OrderManager orderManager;

    public OrderThread(List<List<MenuItem>> guiBuffer, OrderManager orderManager) {
        this.guiBuffer = guiBuffer;
        this.orderManager = orderManager;
    }

    @Override
    public void run() {
        try {
            while (true) {
                List<MenuItem> selectedItems = null;
                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        selectedItems = guiBuffer.removeFirst();
                    }
                }
                if (selectedItems != null) {
                    orderManager.placeOrder("1",selectedItems, false);  // Manager handles saving + queuing
                    TimeUnit.SECONDS.sleep(2);  // Simulate gradual selectedItems arrival
                } else {
                    Thread.sleep(1); // avoid busy waiting
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
