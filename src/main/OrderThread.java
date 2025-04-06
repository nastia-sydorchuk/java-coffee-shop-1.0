package main;


import main.helpers.Log;
import main.model.CustomerSelectedItems;
import main.model.Order;
import main.model.OrderBatch;
import main.model.OrderManager;
import main.model.ShutdownThread;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.Timer;
import java.util.TimerTask;

public class OrderThread extends Thread {
    private final List<CustomerSelectedItems> guiBuffer;
    private final OrderManager orderManager;
    private OrderModel orderModel;
    private SharedOrderQueue so; // shared object
    private Timer closeProgramTimer = null;
    private Log eventLog;

    public OrderThread(List<CustomerSelectedItems> guiBuffer, OrderManager orderManager, OrderModel orderModel, SharedOrderQueue so) {
        this.guiBuffer = guiBuffer;
        this.orderManager = orderManager;
        this.orderModel = orderModel;
        this.so = so;
        this.eventLog = Log.getInstance();
    }

    @Override
    public void run() {
        try {
            // load
            List<OrderBatch> batches = this.orderManager.loadOrdersAndReturnBatches();
            for (OrderBatch batch: batches) {
                this.so.addOrder(batch);
                this.orderModel.addOrder(batch);
                TimeUnit.SECONDS.sleep(2);  // simulating gradual selectedItems arrival
            }
            while (true) {
                CustomerSelectedItems customerSelectedItems = null;
                synchronized (guiBuffer) {
                    if (!guiBuffer.isEmpty()) {
                        customerSelectedItems = guiBuffer.remove(0);
                    }
                }
                if (customerSelectedItems != null) {
                    OrderBatch orderBatch = orderManager.placeOrder(customerSelectedItems.getCustomerID(), customerSelectedItems.getItems(), false);  // Manager handles saving + queuing
                    this.so.addOrder(orderBatch);
                    this.orderModel.addOrder(orderBatch);
                }
                
                // check is the OrderThread is empty 
                if (this.isEmpty()) {
                	
                	// only create new timer is no timer currently exists
                	if (closeProgramTimer == null) {
                		
                		String event = "All currently made orders processed shutting down "
                				+ "in 10 seconds if no new orders are made";
                		
                		System.out.println(event);
                		eventLog.addEventToLog(event);
                		
                		// defines java.util.Timer and shutDownTask to close the App 
                		// if the OrderThread is still empty after 10 seconds
                		closeProgramTimer = new Timer();
                		
                		OrderThread thisThread = this;
                		
                		TimerTask shutDownTask = new TimerTask() {
                			
                            @Override
                            public void run() {
                            	
                            	// if the OrderThread is still empty after 10 seconds
                            	if (thisThread.isEmpty()) {
                            		
                            		ShutdownThread shutDownThread = ShutdownThread.getInstance();
                            		
                            		
                            		shutDownThread.start();
                            		thisThread.interrupt();
                            		
                            	} else {
                            	
                            		String event = "Shutdown timer cancelled";
                        		
                            		System.out.println(event);
                            		eventLog.addEventToLog(event);

                            		// discard currently scheduled task and gracefully terminate Timer execution thread
                            		closeProgramTimer.cancel();
                            		// make closeProgramTimer ready for next timer to be made
                            		closeProgramTimer = null;
                            	}
                            }
                        };
                        
                        // schedule shutDownTask to occur after 10 seconds
                		closeProgramTimer.schedule(shutDownTask, 10000);
                	
                	}
                	
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public boolean isEmpty() {
    	
    	if (guiBuffer.isEmpty() && orderModel.isEmpty() && so.isEmpty()) {
    		return true;
    	} else {
    		return false;
    	}
    	
    }
    
}
