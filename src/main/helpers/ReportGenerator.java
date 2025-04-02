package main.helpers;
import main.model.MenuItem;
import main.model.Order;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ReportGenerator {

    public static void generateSummaryReport(Map<String, MenuItem> items, Map<String, Order> orders, double totalIncome) {
        StringBuilder report = new StringBuilder();
        Map<MenuItem, Integer> itemsCounts = countMenuItemOccurrences(orders);

        for (MenuItem menuItem : items.values()) {
            int itemCount = 0;
            if (itemsCounts.containsKey(menuItem)) {
                itemCount = itemsCounts.get(menuItem);
            }

            report.append(menuItem.getId()).append(" ").append(menuItem.getName()).append(" - Ordered ").append(itemCount).append(" times").append("\n");
        }

        report.append("\nTotal Income: £").append(String.format("%.2f", totalIncome)).append("\n");

        writeReportToFile(report.toString());
    }

    private static Map<MenuItem, Integer> countMenuItemOccurrences(Map<String, Order> orders) {
        Map<MenuItem, Integer> itemCounts = new HashMap<>();

        for (Order order : orders.values()) {
            MenuItem item = order.getItem(); // extract MenuItem from Order
            itemCounts.put(item, itemCounts.getOrDefault(item, 0) + 1); // update count in the map
        }

        return itemCounts;
    }

    private static void writeReportToFile(String report) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("./data/summary.csv"))) {
            writer.write(report);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
