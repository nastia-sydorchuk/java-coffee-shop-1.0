package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Locale.Category;

import javax.swing.DefaultListModel;

import org.junit.jupiter.api.Test;

import main.Menu;
import main.MenuItem;
import main.Order;
import main.exceptions.InvalidCustomerException;
import main.exceptions.InvalidOrderException;

class OrderTest {
	
	@Test
	public void testSetAndGetOrdID() {
		
		String validOrdID = "ord1000";
		String validCustID = "cust1000";
		
		String setID = "Ord0001";
		
		Order testOrder = new Order(validOrdID, validCustID, null, null);
		
		testOrder.setOrderID(setID);
		
		assertEquals(testOrder.getOrderID(), setID);
		
	}
	
	@Test
	public void testSetAndGetCustID() {
		
		String validOrdID = "ord1000";
		String validCustID = "cust1000";
		
		String setID = "cust0001";
		
		Order testOrder = new Order(validOrdID, validCustID, null, null);
		
		testOrder.setCustomerID(setID);
		
		assertEquals(testOrder.getCustomerID(), setID);
		
	}
	

	@Test
	public void testCustomerIdValidation() {
		
		String validOrdID = "ord4444";
		
		String customerId3Digits = "cust100";
		String customerIdCaseSensitivity = "cUsT1000";
		String customerIDWordLength = "CcUsT1000";
		
		Order testOrder;
		
		// try initialising Order objects with invalid Customer IDs, pass if correct exception is thrown
		try {
			testOrder = new Order(validOrdID, customerId3Digits, null, null);
			fail("did not throw exception for invalid Customer ID 'customerId3Digits'");
		} catch (InvalidCustomerException e) {
			
		}
		
		try {
			testOrder = new Order(validOrdID, customerIdCaseSensitivity, null, null);
			
		} catch (Exception e) {
			fail("unexpected exception thrown for 'customerIdCaseSensitivity'");
		}
		
		try {
			testOrder = new Order(validOrdID, customerIDWordLength, null, null);
			fail("did not throw exception for invalid Customer ID 'customerIDWordLength'");
		} catch (InvalidCustomerException e) {
			
		}

		
	}
	
	@Test
	public void testOrderIdValidation() {
		
		String validCustID = "cust1000";
		
		String orderID3Digits = "ord333";
		String orderIDCaseSensitivity = "ORd4444";
		String orderIDWordLength = "oord4444";
		
		Order testOrder;
	
	
		// try initialising Order objects with invalid Order IDs, pass if correct exception is thrown
		try {
			testOrder = new Order(orderID3Digits, validCustID, null, null);
			fail("did not throw exception for invalid Customer ID 'ord333'");
		} catch (InvalidOrderException e) {
					
		}
				
		try {
			testOrder = new Order(orderIDCaseSensitivity, validCustID, null, null);
			
		} catch (Exception e) {
			fail("unexpected exception thrown for 'orderIDCaseSensitivity'");
		}
		
		try {
			testOrder = new Order(orderIDWordLength, validCustID, null, null);
			fail("did not throw exception for invalid Customer ID 'oord4444'");
		} catch (InvalidOrderException e) {
				
		}
	}
	
	
	@Test
	public void testOrdToCSV() {
		
		String validOrdID = "ord1000";
		String validCustID = "cust1000";
		
		String validItemID = "I001";
		
		MenuItem testItem = new MenuItem(validItemID, null, null, 0.0, null);
		
		LocalDateTime timestamp = LocalDateTime.now();
		
		
		Order testOrder = new Order(validOrdID, validCustID, testItem, timestamp);
		
		String ordAsCsvLine = testOrder.toCSV();
		
		
		assertEquals(ordAsCsvLine, testOrder.getOrderID() + "," + testOrder.getCustomerID() + "," + testOrder.getTimestamp() + "," + testOrder.getItem().getId());
		
		
	}
	
	
	@Test
	public void testParseOrderFromLine() {
		
		String validOrdID = "ord1000";
		String validCustID = "cust1000";
		String validItemID = "F001";
		
		DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>(); ; 
		Menu menu = new Menu(menuListModel);
		menu.loadMenuItems("data/menu.CSV");

		MenuItem testItem = null;
		
		try {
			testItem = menu.getMenuItem(validItemID);
		} catch (Exception e){
			fail(e.getMessage());
		}
		LocalDateTime timestamp = LocalDateTime.now();	
		
		Order testOrder = new Order(validOrdID, validCustID, testItem, timestamp);
		
		String ordAsCsvLine = testOrder.toCSV();
		
		Order orderFromLine = Order.parseOrderFromLine(ordAsCsvLine);
		
		
		assertEquals(testOrder.getOrderID(), orderFromLine.getOrderID());
		assertEquals(testOrder.getCustomerID(), orderFromLine.getCustomerID());
		assertEquals(testOrder.getItem(), orderFromLine.getItem());
		assertEquals(testOrder.getTimestamp(), orderFromLine.getTimestamp());
		
		
	}
	
	
}
