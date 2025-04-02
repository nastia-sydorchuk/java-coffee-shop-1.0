package tests;

import static org.junit.jupiter.api.Assertions.*;

import javax.swing.DefaultListModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.enums.Category;
import main.model.Menu;
import main.model.MenuItem;
import main.exceptions.InvalidMenuItemException;

class MenuTest {
	
	private Menu menu;
	private DefaultListModel<MenuItem> listModel;
	
	@BeforeEach
	public void setUp() {
		listModel = new DefaultListModel<>();
		try {
			menu = new Menu(listModel);
		} catch (Exception e) {
            fail("Error loading menu: " + e.getMessage());
		}
		
	}
	
	@Test
	void addRemoveAndGetItemTest() {
		
		String itemID = "A001";
		String itemName = "Test Item Name";
		double itemPrice = 9.99;
		String itemDescription = "Test Description";
		
		MenuItem testItem = null;
		
		try {
			testItem = new MenuItem(itemID, itemName, Category.BEVERAGE, itemPrice, itemDescription);
		} catch (IllegalArgumentException e) {
			fail(e.getMessage());
		}
		
		// add valid item
		try {
			menu.addMenuItem(testItem);
		} catch (Exception e) {
			fail("Test Failed Error thrown on valid menu item " + e.getMessage());
		}
		
		// get valid item
		try {
			assertEquals(menu.getMenuItem(itemID), testItem);
		} catch (InvalidMenuItemException e) {
			fail("Exception thrown for getting item that was added to the menu "+ e.getMessage());
		}
		
		// catch exception for getting item with null ID
		try {
			menu.getMenuItem(null);
			fail("Failed: Exception was not thrown for calling getMenuItem with null value");
		} catch (InvalidMenuItemException e) {
			
		}
		
		// remove added item and catch exception for item not existing in the menu
		menu.removeMenuItem(itemID);
		try {
			menu.getMenuItem(itemID);
			fail("Exception was not thrown for item not existing in hashmap of menu object");
		} catch(InvalidMenuItemException e) {
			
		}
		
		// catch exception for null MenuItem object
		try {
			MenuItem nullItem = null;
			menu.addMenuItem(nullItem);
			fail("Expected InvalidMenuItemException Exception was not thrown for null item");
		} catch (InvalidMenuItemException e) {

		}
		
		// catch exception for adding an already existing MenuItem into the menu
		try{
			menu.addMenuItem(testItem);
			menu.addMenuItem(testItem);
			fail("Expected InvalidMenuItemException Exception was not thrown for adding multiple items with the same ID");
		} catch (InvalidMenuItemException e) {
			
		}
	}
	
	@Test
	void loadMenuItemsFromCsvTest() {
		String filePath = "data/menu.CSV";
		try {
			menu.loadMenuItems(filePath);
		} catch (Exception e) {
			fail(e.getMessage());
		}
		
	}
	
	@Test
	void loadMenuItemsFromCsvWithInvalidItemsTest() {
		String filePath = "data/menu-with-errors.CSV";
		try {
			menu.loadMenuItems(filePath);
		} catch (Exception e) {
			fail(e.getMessage());
		}
		
	}

}
