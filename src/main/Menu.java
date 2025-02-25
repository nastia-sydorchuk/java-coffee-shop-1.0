package main;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import main.exceptions.InvalidMenuItemException;

public class Menu {
    private final static Map<String, MenuItem> items = new HashMap<>();

    public Menu() {
        loadMenuItems();
    }

    public Map<String, MenuItem> getMenuMap() {
        return items;
    }

    private void loadMenuItems() {
        String filePath = "data/menu.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    processMenuLine(line);
                } catch (InvalidMenuItemException e) {
                    System.err.println("Skipping invalid menu item:" + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading menu file: " + e.getMessage());
        }
    }

    private void processMenuLine(String line) throws InvalidMenuItemException {
        if (line.trim().isEmpty()) {
            throw new InvalidMenuItemException("Empty line found in file.");
        }

        String[] parts = line.split(",");
        if (parts.length != 5) {
            throw new InvalidMenuItemException("Skipping invalid line (expected 5 fields): " + line);
        }

        String id = parts[0].trim();
        String name = parts[1].trim();
        String categoryStr = parts[2].trim();
        String priceStr = parts[3].trim();
        String description = parts[4].trim();

        try{
            double price = Double.parseDouble(priceStr);
            Category category = Category.fromString(categoryStr);
                
                    MenuItem menuItem = new MenuItem(id, name, category, price, description);
                    items.put(id, menuItem);

            } catch (NumberFormatException e) {
                throw new InvalidMenuItemException("Invalid price format for menu item ID " + id + ": " + priceStr);
            } catch (IllegalArgumentException e) {
                throw new InvalidMenuItemException("Invalid category for menu item ID " + id + ": " + categoryStr);
            }
        }
        
    public static MenuItem getMenuItem(String id) {
        if (id == null || id.isEmpty()) {
            throw new InvalidMenuItemException("ID cannot be null or empty.");
        }

        MenuItem menuItem = items.get(id);
        if (menuItem == null) {
            throw new InvalidMenuItemException("Menu item with ID " + id + " does not exist.");
        }

        return items.get(id);
    }

    public void addMenuItem(MenuItem menuItem) {
        if (menuItem == null) {
            throw new InvalidMenuItemException("Menu Item cannot be null.");
        }

        String id = menuItem.getId();
        if (id == null || id.isEmpty()) {
            throw new InvalidMenuItemException("ID cannot be null or empty.");
        }
        if (!items.containsKey(id)) {
            items.put(id, menuItem);
        } else {
            throw new InvalidMenuItemException("Menu item with ID " + id + " already exists."); 
        }
    }

    public void removeMenuItem(String id) {
        if (id == null || id.isEmpty()) {
            throw new InvalidMenuItemException("ID cannot be null or empty.");
        }
        
        if (!items.containsKey(id)) {
             throw new InvalidMenuItemException("Menu item with ID " + id + " does not exist.");
        }

        items.remove(id);
    }

    //Added main method to start the program and create menu object
    public static void main(String[] args) {
        System.out.println("Menu running...");

        Menu menu = new Menu();

        menu.getMenuMap().forEach((id, item) ->
        System.out.println("ID: " + id + ", Name: " + item.getName())
    );
    }
}
