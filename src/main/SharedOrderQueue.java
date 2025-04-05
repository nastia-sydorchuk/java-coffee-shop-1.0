package main;

import main.interfaces.Observer;
import main.interfaces.Subject;
import main.model.Order;
import main.model.OrderBatch;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SharedOrderQueue implements Subject {
    private final List<OrderBatch> orderList = new ArrayList<>();
    private final int capacity;
    private boolean done;

    private List<Observer> registeredObservers = new LinkedList<Observer>();

    public SharedOrderQueue(int capacity) {
        this.capacity = capacity;
        done = false;
    }

    public List<OrderBatch> getOrderList() {
        return orderList;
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
        notifyObservers();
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
        notifyObservers();
        return order;
    }

    public boolean getDone() {
        return done;
    }

    @Override
    public void registerObserver(Observer obs) {
        registeredObservers.add(obs);
    }

    @Override
    public void removeObserver(Observer obs) {
        registeredObservers.remove(obs);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : registeredObservers){
            observer.update();
        }
    }
}
