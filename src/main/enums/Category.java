package main.enums;
public enum Category {
    BEVERAGE,
    FOOD,
    DESSERT,
    SNACK;

    public static Category fromString(String category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        try {
            return Category.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid category: " + category);
        }
    }
}