package tests;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Locale.Category;

import org.junit.jupiter.api.Test;

import main.MenuItem;
import main.Order;
import main.exceptions.InvalidCustomerException;
import main.exceptions.InvalidOrderException;

class OrderTest {

	@Test
	public void testCustomerIdValidation() {
		
		String validOrdID = "ord4444";
		
		String customerId3Digits = "cust100";
		String customerIdCaseSensitivity = "cUsT1000";
		String customerIDWordLength = "CcUsT1000";
		
		//LocalDateTime timestamp = LocalDateTime.now();
		
		
		// try initialising Order objects with invalid Customer IDs, pass if correct exception is thrown
		try {
			Order testOrder = new Order(validOrdID, customerId3Digits, null, null);
			fail("did not throw exception for invalid Customer ID 'customerId3Digits'");
		} catch (InvalidCustomerException e) {
			
		}
		
		try {
			Order testOrder = new Order(validOrdID, customerIdCaseSensitivity, null, null);
			
		} catch (Exception e) {
			fail("unexpected exception thrown for 'customerIdCaseSensitivity'");
		}
		
		try {
			Order testOrder = new Order(validOrdID, customerIDWordLength, null, null);
			fail("did not throw exception for invalid Customer ID 'customerIDWordLength'");
		} catch (InvalidCustomerException e) {
			
		}
		

		//assertFalse(orderID3Digits.matches("((^(?i)\\bORD\\d{4}$)).*"));
		//assertTrue(orderID4Digits.matches("((^(?i)\\bORD\\d{4}$)).*"));
		//assertTrue(orderIDCaseSensitivity.matches("((^(?i)\\bORD\\d{4}$)).*"));
		//assertFalse(orderIDWordLength.matches("((^(?i)\\bORD\\d{4}$)).*"));

		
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

}
