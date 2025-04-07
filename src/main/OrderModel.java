package main;

import main.interfaces.Observer;
import main.interfaces.Subject;
import main.model.OrderBatch;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class OrderModel implements Subject {
    private final List<OrderBatch> orders = new ArrayList<>();
    private List<Observer> registeredObservers = new LinkedList<Observer>();

    public synchronized void addOrder(OrderBatch order) {
        orders.add(order);
        notifyObservers();
    }

    public synchronized void removeOrder(OrderBatch order) {
        orders.remove(order);
        notifyObservers();
    }

    public List<OrderBatch> getSnapshot() {
        return new ArrayList<>(orders); // returns a copy to avoid thread issues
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
    
    public boolean isEmpty() {
    	
    	return orders.isEmpty();
    }
}
