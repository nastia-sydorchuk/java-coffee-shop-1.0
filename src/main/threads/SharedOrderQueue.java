package main.threads;

import main.model.OrderBatch;

public class SharedOrderQueue {
    private boolean done;

    protected int numSlots; // Size of the bounded buffer (queue)
    private OrderBatch[] buffer; // Hold the circular queue
    private int takeOut = 0, putIn = 0; // Mark front and back of queue
    private int count = 0; // Number of items in the queue

    public SharedOrderQueue(int numSlots) {
        done = false;
        if(numSlots <= 0) {
            throw new IllegalArgumentException(
                    "numSlots <= 0");
        }
        this.numSlots = numSlots;
        this.buffer = new OrderBatch[numSlots];
    }

    // Producer adds orders
    public synchronized void addOrder(OrderBatch order) throws InterruptedException {
        while (count == numSlots) {
            try {
                System.out.println("Queue full! Producer is waiting.");
                wait();  // Wait if queue is full
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        buffer[putIn] = order;
        putIn = (putIn + 1) % numSlots;
        count++;
        notifyAll();
    }

    // Consumer takes orders
    public synchronized OrderBatch takeOrder() throws InterruptedException {
        while (count == 0) {
            try {
                System.out.println("Queue empty! Consumer is waiting.");
                wait();  // Wait if queue is empty
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        OrderBatch order = buffer[takeOut];
        takeOut = (takeOut + 1) % numSlots;
        count--;
        notifyAll();
        return order;
    }
    
    public boolean isEmpty() {
    	
    	if (count == 0) {
    		return true;
    	} else {
    		return false;
    	}
    }

    public boolean getDone() {
        return done;
    }
}
