package main;

import java.util.Map;

public class Discount {
    private static double totalDiscount = 0; // total in discounts

    public static double getTotalDiscount() {
        return totalDiscount;
    }

    //Apply discount
    public static double applyDiscount(Map<Category, Integer> categoryCount, double totalAmount) {
        double discount = 0.0;
        
        if (categoryCount.getOrDefault(Category.BEVERAGE, 0) >= 1
                && categoryCount.getOrDefault(Category.SNACK, 0) >= 1
        ) {
            discount = 0.25;
        }
        
        if (categoryCount.getOrDefault(Category.FOOD, 0) >= 2
                && categoryCount.getOrDefault(Category.SNACK, 0) >= 2
        ) {
            discount = 0.1;
        }
        
        if (categoryCount.getOrDefault(Category.FOOD, 0) >= 1
                && categoryCount.getOrDefault(Category.BEVERAGE, 0) >= 1
                && categoryCount.getOrDefault(Category.SNACK, 0) >= 1
        ) {
            discount = 0.2;
        }
        
        

        double discountAmount = totalAmount * discount;
        totalDiscount += discountAmount;

        return Math.round((totalAmount - discountAmount) * 100.0) / 100.0;
    }
}