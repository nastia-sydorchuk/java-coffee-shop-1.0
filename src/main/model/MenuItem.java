package main.model;

import main.enums.Category;
import main.exceptions.InvalidMenuItemException;

public final class MenuItem {
    private String id;
    private String name;
    private Category category;
    private double price;
    private String description;

    public MenuItem(String id, String name, Category category, double price, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        validateID();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        validateID();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void validateID() {
        if (this.id == null || !this.id.matches("^[A-Z]\\d{3}$")) {
            throw new InvalidMenuItemException("Invalid ID format.");
        }
    }

    @Override
    public String toString() {
        return this.name + " (£" + String.format("%.2f", this.price) + ")";
    }
}