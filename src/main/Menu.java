package main;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.DefaultListModel;
import main.exceptions.InvalidMenuItemException;

public class Menu {
    private final static Map<String, MenuItem> items = new HashMap<>();
    private final DefaultListModel<MenuItem> menuListModel;

    public Menu(DefaultListModel<MenuItem> menuListModel) {
        this.menuListModel = menuListModel;  
    }

    public Map<String, MenuItem> getMenuMap() {
        return items;
    }
    
    public static MenuItem getMenuItem(String id) {
        if (id == null || id.isEmpty()) {
            throw new InvalidMenuItemException("ID cannot be null or empty.");
        }

        MenuItem menuItem = items.get(id);
        if (menuItem == null) {
            throw new InvalidMenuItemException("Menu item with ID " + id + " does not exist.");
        }

        return menuItem;
    }

    public void loadMenuItems(String filePath) {
        //String filePath = "data/menu-with-errors.csv";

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
            throw new InvalidMenuItemException("Skipping invalid menu item: Expected 5 fields but found " + parts.length + " → " + line);
        }

        String id = parts[0].trim();
        String name = parts[1].trim();
        String categoryStr = parts[2].trim();
        String priceStr = parts[3].trim();
        String description = parts[4].trim();

        if (id.isEmpty()) throw new InvalidMenuItemException("Skipping invalid menu item: Missing menu item ID → " + line);
        if (name.isEmpty()) throw new InvalidMenuItemException("Skipping invalid menu item: Missing menu item name for ID " + id + " → " + line);
        if (categoryStr.isEmpty()) throw new InvalidMenuItemException("Skipping invalid menu item: Missing category for menu item ID " + id + " → " + line);
        if (priceStr.isEmpty()) throw new InvalidMenuItemException("Skipping invalid menu item: Missing price for menu item ID " + id + " → " + line);

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            throw new InvalidMenuItemException("Skipping invalid menu item: Invalid price format for menu item ID " + id + ": " + priceStr);
        }

        Category category = Category.fromString(categoryStr);

        if (items.containsKey(id)) {
            throw new InvalidMenuItemException("Skipping invalid menu item: Duplicate MenuItem ID (" + id + ") found.");
        }

        try {
        	MenuItem menuItem = new MenuItem(id, name, category, price, description);
        	addMenuItem(menuItem);
        } catch (IllegalArgumentException e) {
        	System.err.println("Error ID Validation Failed: " + e.getMessage());
        } catch (InvalidMenuItemException e) {
        	System.err.println("Error adding MenuItem to Menu: " + e.getMessage());
        }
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
            menuListModel.addElement(menuItem);  
        } else {
            throw new InvalidMenuItemException("Menu item with ID " + id + " already exists.");
        }
    }

    public void removeMenuItem(String id) {
        if (id == null || id.isEmpty()) {
            throw new InvalidMenuItemException("ID cannot be null or empty.");
        }

        MenuItem removed = items.remove(id);     
        if (removed != null) {
            menuListModel.removeElement(removed); 
        } else {
            throw new InvalidMenuItemException("Menu item with ID " + id + " does not exist.");
        }

    }
}
