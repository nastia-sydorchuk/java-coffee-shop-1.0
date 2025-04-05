package main.threads;

import main.SimulationSettings;
import main.helpers.Log;
import main.interfaces.Observer;
import main.interfaces.Subject;
import main.model.*;
import main.views.CoffeeShopGUI;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;


public class ServerThread extends Thread implements Subject {
    private int serverId;
    private OrderManager orderManager;
    private CoffeeShopGUI gui;
    private Log eventLog;
    private String status;
    private List<Observer> registeredObservers = new LinkedList<Observer>();

    public ServerThread(int id, OrderManager manager, CoffeeShopGUI gui) {
        this.serverId = id;
        this.orderManager = manager;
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

                logAndUpdate("Processing customer: " + customerID);

                // Simulate processing time for each item in the order
                for (Order order : orderBatch.getOrders()) {
                    String itemName = order.getItem().getName();
                    String queueText = customerID + " - " + itemName + " (£" +
                            String.format("%.2f", order.getItem().getPrice()) + ")";

                    // Highlight the item in the GUI queue
                    gui.highlightQueueItem(queueText, serverId);

                    logAndUpdate("Processing item: " + itemName);
                    int speed = SimulationSettings.getSpeed();
                    TimeUnit.SECONDS.sleep(speed);
                    System.out.println(speed);

                    gui.markItemCompleted(queueText);
                }

                logAndUpdate("Completed order for: " + customerID);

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
    
    public List<Observer> getObserver() {
		
		return registeredObservers;
		
	}

	@Override
	public void notifyObservers() {
		
		for (Observer observer : registeredObservers){
			
			observer.update();
			
		}
		
	}

    private void logAndUpdate(String message) {
        String formattedHtml = "<html><div style='text-align:center; font-size:14px;'>"
                + "<b style='font-size:16px;'>Server " + serverId + "</b><br/>"
                + "<span>" + message + "</span>"
                + "</div></html>";

        setStatus(formattedHtml);
        notifyObservers();

        String consoleMessage = "Server " + serverId + ": " + message;
        eventLog.addEventToLog(consoleMessage);
        System.out.println(consoleMessage);
    }
	
	private void setStatus(String newStatus) {
		
		status = newStatus;
		
	}
	
	public String getStatus() {
		
		return status;
		
	}

}