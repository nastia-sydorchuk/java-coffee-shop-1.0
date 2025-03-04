package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import javax.swing.DefaultListModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Category;
import main.Discount;
import main.Menu;
import main.MenuItem;

class DiscountTest {
	
	private Discount testDiscount;
	private Map<Category, Integer> categoryCount;
	
	@BeforeEach
	public void setUp() {
		
		testDiscount = new Discount();
		categoryCount = new HashMap<>();
		
	}

	@Test
	void applyDiscountTest() {
		
		double orderTotal = 10.0; 
		double discountRate = 0.8;
		
		categoryCount.put(Category.FOOD, 1);
		categoryCount.put(Category.BEVERAGE, 1);
		categoryCount.put(Category.SNACK, 1);
		
		double discountedValue = testDiscount.applyDiscount(categoryCount, orderTotal);
		
		// check discount has been applied
		assertEquals(discountedValue, Math.round(orderTotal*discountRate));
		
	}
	
	@Test
	void singleBeverageTest() {
		
		double orderTotal = 2.99;
		
		categoryCount.put(Category.BEVERAGE, 1);
		
		double discountedValue = testDiscount.applyDiscount(categoryCount, orderTotal);
		
		// check discount has not been applied to a single beverage
		assertEquals(discountedValue, orderTotal);
	}
	
	@Test
	void largeOrder() {
		
		double orderTotal = 39.79;
		double discountRate = 0.8;
		
		categoryCount.put(Category.BEVERAGE, 4);
		categoryCount.put(Category.FOOD, 4);
		categoryCount.put(Category.SNACK, 3);
		categoryCount.put(Category.DESSERT, 2);
		
		double discountedValue = testDiscount.applyDiscount(categoryCount, orderTotal);
		
		// check discount has been applied to a large order
		assertEquals(discountedValue, (Math.round(orderTotal*discountRate*100)/100.0));
		
	}
	
	@Test
	void nonDiscountedOrder() {
		
		double orderTotal = 12.49;
		
		categoryCount.put(Category.FOOD, 1);
		categoryCount.put(Category.SNACK, 1);
		categoryCount.put(Category.DESSERT, 1);
		
		double discountedValue = testDiscount.applyDiscount(categoryCount, orderTotal);
		
		assertEquals(discountedValue, orderTotal);
		
	}
	

}
