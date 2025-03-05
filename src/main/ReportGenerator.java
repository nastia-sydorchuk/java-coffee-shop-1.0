package main;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportGenerator {

    public static void generateSummaryReport(Map<String, MenuItem> items, Map<String, Order> orders) {
        StringBuilder report = new StringBuilder();
        double totalIncome = 0;
        Map<MenuItem, Integer> itemsCounts = countMenuItemOccurrences(orders);

        for (MenuItem menuItem : items.values()) {
            int itemCount = 0;
            if (itemsCounts.containsKey(menuItem)) {
                itemCount = itemsCounts.get(menuItem);
            }
            totalIncome += menuItem.getPrice() * itemCount;

            report.append(menuItem.getId()).append(" ").append(menuItem.getName()).append(" - Ordered ").append(itemCount).append(" times").append("\n");
        }

        double totalDiscounts = Discount.getTotalDiscount();

        report.append("\nTotal Income Before Discounts: £")
                .append(String.format("%.2f", totalIncome)).append("\n")
                .append("\nTotal Discounts Given: £")
                .append(String.format("%.2f", totalDiscounts)).append("\n")
                .append("\nTotal Income After Discounts Given: £")
                .append(String.format("%.2f", totalIncome - totalDiscounts)).append("\n");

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
