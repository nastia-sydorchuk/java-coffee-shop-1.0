package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import main.enums.Category;
import main.model.MenuItem;
import main.exceptions.InvalidMenuItemException;

class MenuItemTest {

	@Test
	void testIdValidation() {
		// valid ID
		String validId = "A001";
		// invalid IDs
		String itemId4Digits = "A0001";
		String itemId2Digits = "A01";
		String itemId2Leters = "AA001";
		
		String name = "name";
		String description = "description";
		
		MenuItem testItem;
		
		try {
			testItem = new MenuItem(validId, name, Category.BEVERAGE, 1.00, description);
		} catch (Exception e) {
			fail(e.getMessage());
		}
		
		try {
			testItem = new MenuItem(itemId4Digits, name, Category.BEVERAGE, 1.00, description);
			fail("no exception thrown");
		} catch (InvalidMenuItemException e) {
			
		}
		
		try {
			testItem = new MenuItem(itemId2Digits, name, Category.BEVERAGE, 1.00, description);
			fail("no exception thrown");
		} catch (InvalidMenuItemException e) {
			
		}
		
		try {
			testItem = new MenuItem(itemId2Leters, name, Category.BEVERAGE, 1.00, description);
			fail("no exception thrown");
		} catch (InvalidMenuItemException e) {
			
		}
		
		
	}
	
	@Test
	void testGetAndSetMethods() {
		
		MenuItem testItem = new MenuItem("A001", null, Category.BEVERAGE, 0.00, null);
		
		String setID = "A002";
		String setName = "Name";
		Category setCategory = Category.FOOD;
		double setPrice = 1.00;
		String setDescription = "description";
		
		testItem.setId(setID);
		testItem.setName(setName);
		testItem.setCategory(setCategory);
		testItem.setPrice(setPrice);
		testItem.setDescription(setDescription);
		
		assertEquals(testItem.getId(), setID);
		assertEquals(testItem.getName(), setName);
		assertEquals(testItem.getCategory(), setCategory);
		assertEquals(testItem.getPrice(), setPrice);
		assertEquals(testItem.getDescription(), setDescription);
		
	}
	
	@Test
	void testToString() {
		
		MenuItem testItem = new MenuItem("A001", "name", Category.BEVERAGE, 1.00, null);
		
		String itemToString = testItem.toString();
		String itemString = "name (£1.00)";
		
		assertEquals(itemToString, itemString);	
	}

}
