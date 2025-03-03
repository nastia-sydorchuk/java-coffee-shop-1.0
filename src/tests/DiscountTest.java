package tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import main.Category;
import main.Discount;

class DiscountTest {

	@Test
	void discountTest() {
		
		Discount testDiscount = new Discount();
		
		double orderTotal = 10.0; 
		
		Map<Category, Integer> categoryCount = new HashMap<>();
		
		categoryCount.put(Category.FOOD, 1);
		categoryCount.put(Category.BEVERAGE, 1);
		categoryCount.put(Category.SNACK, 1);
		
		double discountedValue = testDiscount.applyDiscount(categoryCount, orderTotal);
		
		// check discount has been applied
		assertEquals(discountedValue, orderTotal*0.8);
		
		
		Map<Category, Integer> categoryCountNoDiscount = new HashMap<>();
		
		categoryCount.put(Category.BEVERAGE, 1);
		
		discountedValue = testDiscount.applyDiscount(categoryCountNoDiscount, orderTotal);
		
		// check discount has not been applied to a single beverage
		assertEquals(discountedValue, orderTotal);
		
	}

}
