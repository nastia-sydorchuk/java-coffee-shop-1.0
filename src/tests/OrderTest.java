package tests;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Locale.Category;

import org.junit.jupiter.api.Test;

class OrderTest {

	@Test
	public void testIdValidationRegex() {
		
		String customerId3Digits = "cust100";
		String customerId4Digits = "cust1000";
		String customerIdCaseSensitivity = "cUsT1000";
		String customerIDWordLength = "CcUsT1000";
		
		String orderID3Digits = "ord333";
		String orderID4Digits = "ord4444";
		String orderIDCaseSensitivity = "ORd4444";
		String orderIDWordLength = "oord4444";
		
		
		assertFalse(customerId3Digits.matches("((^(?i)\\bCUST\\d{4}$)).*"));
		assertTrue(customerId4Digits.matches("((^(?i)\\bCUST\\d{4}$)).*"));
		assertTrue(customerIdCaseSensitivity.matches("((^(?i)\\bCUST\\d{4}$)).*"));
		assertFalse(customerIDWordLength.matches("((^(?i)\\bCUST\\d{4}$)).*"));
		
		assertFalse(orderID3Digits.matches("((^(?i)\\bORD\\d{4}$)).*"));
		assertTrue(orderID4Digits.matches("((^(?i)\\bORD\\d{4}$)).*"));
		assertTrue(orderIDCaseSensitivity.matches("((^(?i)\\bORD\\d{4}$)).*"));
		assertFalse(orderIDWordLength.matches("((^(?i)\\bORD\\d{4}$)).*"));
		
		//fail("Not yet implemented");
		
	}

}
