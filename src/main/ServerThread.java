package main;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

public class ServerThread extends Thread implements Subject {
    private int serverId;
    private OrderManager orderManager;
    private JTextArea serverTextArea;
    private CoffeeShopGUI gui;
    private Log eventLog;
    private String status;
    private List<Observer> registeredObservers = new LinkedList<Observer>();

    public ServerThread(int id, OrderManager manager, JTextArea textArea, CoffeeShopGUI gui) {
        this.serverId = id;
        this.orderManager = manager;
        this.serverTextArea = textArea;
        this.gui = gui;
        this.eventLog = Log.getInstance();
        this.registeredObservers.add(gui);
        
    }

    @Override
    public void run() {
    	
    	logAndUpdate("ServerThread running with id " + serverId);
    	
        while (true) {
            try {
                // Retrieve next full customer order batch
                OrderBatch orderBatch = orderManager.getNextOrderBatch();
                String customerID = orderBatch.getCustomerID();

                logAndUpdate("Server " + serverId + " processing Customer: " + customerID);

                StringBuilder preparedItems = new StringBuilder("Completed Items:\n");

                // Simulate processing time for each item in the order
                for (Order order : orderBatch.getOrders()) {
                    String itemName = order.getItem().getName();
                    logAndUpdate("Server " + serverId + " Processing Item: " + itemName);
                    TimeUnit.SECONDS.sleep(6);
                    preparedItems.append("Completed Item: ").append(itemName).append("\n");
                    logAndUpdate(preparedItems.toString());
                }

                // Mark batch as complete
                logAndUpdate("Server " + serverId + " completed order for Customer: " + customerID);

                // Remove processed customer order from the GUI queue
                gui.removeProcessedOrder(customerID);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logAndUpdate("Server " + serverId + " was interrupted!");
                System.err.println("Server " + serverId + " was interrupted.");
            }
        }
    }
    
    @Override
	public void registerObserver(Observer observer) {
    	
    	registeredObservers.add(observer);
		
	}

	@Override
	public void removeObserver(Observer observer) {
		
		registeredObservers.remove(observer);
		
	}

	@Override
	public void notifyObservers() {
		
		for (Observer observer : registeredObservers){
			
			observer.update();
			
		}
		
	}
	
	private void setStatus(String newStatus) {
		
		status = newStatus;
		
	}
	
	public String getStatus() {
		
		return status;
		
	}

    private void logAndUpdate(String newStatus) {
        
    	setStatus(newStatus);
    	notifyObservers();
    	
        eventLog.addEventToLog(status);
        System.out.println(status);
    }

}