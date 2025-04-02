package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.helpers.CustomerIDsGenerator;
import main.model.Order;
import main.exceptions.InvalidCustomerException;

class CustomerIDsGeneratorTest {
	
	private CustomerIDsGenerator idGenerator;
	
	@BeforeEach
	public void setUp() {
		Set<String> customerIDsEmpty = new TreeSet<>();
		
		idGenerator = new CustomerIDsGenerator(customerIDsEmpty);
	}

	@Test
	void generateCustomerIdTest() {
		
		String customerId = "";
		String ordID = "ord0001";
		
		// generate ID for MenuItem
		try {
			customerId = idGenerator.generateCustomerID();
		} catch (Exception e) {
			fail(e.getMessage());
		}
		
		// create Order using the generated Customer ID
		// catch exception if customer ID is invalid
		try {
			Order testOrder = new Order(ordID, customerId, null, null);
		} catch (InvalidCustomerException e){
			fail(e.getMessage());
		}
		
	}
	
	@Test
	void generateIdLimitTest() {
		
		int maxIterations = 100000;
		int i = 0;
		boolean reachedMax = false;
		
		// generate IDs until maximum capacity is reached 
		do {
			
			try {
				String id = idGenerator.generateCustomerID();
				
			} catch(Exception e) {
				reachedMax = true;
				break;
				
			}
			i++;
		} while(i < maxIterations);
		
		if (!reachedMax) {
			fail("max iterations reached without throwing exception");
		}
	}

}
