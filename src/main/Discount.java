package main;

import java.util.List;
import java.util.Map;

public class Discount {
    //Apply discount
    public static double applyDiscount(Map<Category, Integer> categoryCount, double totalAmount) {
        double discount = 0.0;
        if (categoryCount.getOrDefault(Category.FOOD, 0) >= 1
                && categoryCount.getOrDefault(Category.BEVERAGE, 0) >= 1
                && categoryCount.getOrDefault(Category.SNACK, 0) >= 1
        ) {
            discount = 0.2;
        }
        return Math.round(totalAmount * (1 - discount) * 100.0) / 100.0;
    }
}