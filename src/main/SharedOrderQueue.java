package main;

import main.model.OrderBatch;

import java.util.ArrayList;
import java.util.List;

public class SharedOrderQueue {
    private final List<OrderBatch> orderList = new ArrayList<>();
    private final int capacity;
    private boolean done;

    public SharedOrderQueue(int capacity) {
        this.capacity = capacity;
        done = false;
    }

    // Producer adds orders
    public synchronized void addOrder(OrderBatch order) throws InterruptedException {
        while (orderList.size() == capacity) {
            try {
                System.out.println("Queue full! Producer is waiting.");
                wait();  // Wait if queue is full
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        orderList.add(order);
        notifyAll();  // Notify consumers
    }

    // Consumer takes orders
    public synchronized OrderBatch takeOrder() throws InterruptedException {
        while (orderList.isEmpty()) {
            try {
                System.out.println("Queue empty! Consumer is waiting.");
                wait();  // Wait if queue is empty
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        OrderBatch order = orderList.removeFirst();
        notifyAll();  // Notify producer (in case it's waiting)
        return order;
    }

    public boolean getDone() {
        return done;
    }
}
