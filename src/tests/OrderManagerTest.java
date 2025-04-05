package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import main.SharedOrderQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.model.MenuItem;
import main.model.Order;
import main.model.OrderManager;

class OrderManagerTest {

	
	private OrderManager orderManager;
	
	@BeforeEach
	public void setUp() {
		orderManager = new OrderManager(new SharedOrderQueue(10, 2));
		
	}
	
	@Test
	void putAndGetTest() {
		
		LocalDateTime timeStamp = LocalDateTime.now();
		MenuItem menuItem = new MenuItem("A100", null, null, 9.99, null); 
		
		Order testOrder = new Order("ord1000", "cust1000", menuItem, timeStamp);
		orderManager.putOrder(testOrder);
		
		Order returnedOrder = orderManager.getOrder("ord1000");
		
		assertTrue(returnedOrder.getOrderID().equals(testOrder.getOrderID()));
		
	}
	
	@Test
	void placeOrderTest() {
		
		List<MenuItem> selectedItems = new ArrayList<>();
		
		MenuItem menuItem1 = new MenuItem("A100", null, null, 9.99, null); 
		MenuItem menuItem2 = new MenuItem("A101", null, null, 7.79, null); 
		MenuItem menuItem3 = new MenuItem("A102", null, null, 1.49, null); 
		
		selectedItems.add(menuItem1);
		selectedItems.add(menuItem2);
		selectedItems.add(menuItem3);
		
		boolean sequentialIdGeneration = true;
		
		orderManager.placeOrder("cust1000", selectedItems, sequentialIdGeneration);
		
		Map<String, Order> ordersMap = orderManager.getOrdersMap();
		
		
		
		assertTrue(ordersMap.size() == 3);
		
		assertTrue(ordersMap.get("ord0000").getItem().getId() == menuItem1.getId());
		assertTrue(ordersMap.get("ord0001").getItem().getId() == menuItem2.getId());
		assertTrue(ordersMap.get("ord0002").getItem().getId() == menuItem3.getId());
		
	}
	
	
	@Test
	void addOrderTest() {
		
		LocalDateTime timeStamp = LocalDateTime.now();
		MenuItem menuItem = new MenuItem("A100", null, null, 9.99, null); 
		
		Order testOrder = new Order("ord1000", "cust1000", menuItem, timeStamp);
		String orderID = testOrder.getOrderID();
		
		orderManager.addOrder(testOrder);
		
		assertEquals(orderManager.getOrder(orderID), testOrder);
		
		
		orderManager.addOrder(testOrder);
		assertEquals(orderManager.getOrdersMap().size(), 1);
		
	}

}
