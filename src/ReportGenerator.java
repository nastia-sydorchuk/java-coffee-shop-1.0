import java.io.FileWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportGenerator {

    public static String generateSummaryReport(Map<String, MenuItem> items, Map<String, Order> orders) {
        StringBuilder report = new StringBuilder();
        Map<MenuItem, Integer> itemsCounts = countMenuItemOccurrences(orders);

        for (Map.Entry<String, MenuItem> entry : items.entrySet()) {
            MenuItem menuItem = entry.getValue();
        }

        return report.toString();
    }

    public static Map<MenuItem, Integer> countMenuItemOccurrences(Map<String, Order> orders) {
        Map<MenuItem, Integer> itemCounts = new HashMap<>();

        for (Order order : orders.values()) {
            MenuItem item = order.getItem(); // extract MenuItem from Order
            itemCounts.put(item, itemCounts.getOrDefault(item, 0) + 1); // update count in the map
        }

        return itemCounts;
    }
}
// items in the menu, number of times, total income