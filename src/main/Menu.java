package main;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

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
                // skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                // if a line is smaller then the minimum number of fields, skip it
                if (parts.length < 5) {
                    System.err.println("Skipping invalid line (expected 5 fields): " + line);
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                String categoryStr = parts[2].trim();
                Category category = Category.fromString(categoryStr);
                double price;
                // checking for price correct format
                try {
                    price = Double.parseDouble(parts[3].trim());
                } catch (NumberFormatException e) {
                    System.err.println("Invalid price for MenuItem with ID " + id + ": " + parts[3]);
                    continue;
                }
                String description = parts[4].trim();
                MenuItem menuItem = new MenuItem(id, name, category, price, description);
                                
                // checking for id already existing or not
                if (!items.containsKey(id)) {
                    items.put(id, menuItem);
                } else {
                    System.err.println("Duplicate MenuItem ID found (" + id + "). Skipping duplicate.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static MenuItem getMenuItem(String id) {
        return items.get(id);
    }

    public void addMenuItem(MenuItem menuItem) {
        if (menuItem == null) {
            return;
        }
        String id = menuItem.getId();
        if (!items.containsKey(id)) {
            items.put(id, menuItem);
        } else {
            System.err.println("MenuItem with ID " + id + " already exists. Cannot add duplicate.");
        }
    }

    public void removeMenuItem(String id) {
        if (items.containsKey(id)) {
            items.remove(id);
        } else {
            System.err.println("MenuItem with ID " + id + " does not exist.");
        }
    }
}