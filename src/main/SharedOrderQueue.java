package main;

import main.model.OrderBatch;

import java.util.ArrayList;
import java.util.List;

public class SharedOrderQueue {
    private final List<OrderBatch> orderList = new ArrayList<>();
    private final int capacity;

    public SharedOrderQueue(int capacity) {
        this.capacity = capacity;
    }

    // Producer adds orders
    public synchronized void addOrder(OrderBatch order) throws InterruptedException {
        while (orderList.size() == capacity) {
            System.out.println("Queue full! Producer is waiting.");
            wait();  // Wait if queue is full
        }

        orderList.add(order);
        notifyAll();  // Notify consumers
    }

    // Consumer takes orders
    public synchronized OrderBatch takeOrder() throws InterruptedException {
        while (orderList.isEmpty()) {
            System.out.println("Queue empty! Consumer is waiting.");
            wait();  // Wait if queue is empty
        }

        OrderBatch order = orderList.remove(0);
        notifyAll();  // Notify producer (in case it's waiting)
        return order;
    }
}
