package main;
import javax.swing.*;

public class CoffeeShopApp {
    public static void main(String[] args) {
        DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
        Menu menu = new Menu(menuListModel);
        menu.loadMenuItems("./data/menu.csv");
        
        Log eventLog = Log.getInstance();

        Log eventLog = Log.getInstance();

        OrderManager orderManager = new OrderManager();

        CoffeeShopGUI gui = new CoffeeShopGUI(menuListModel, orderManager);
        gui.setVisible(true);

        new Thread(() -> {
            orderManager.loadOrdersFromFileAndQueue(batch -> {
                SwingUtilities.invokeLater(() -> {
                    gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders());
                });
            });
        }).start();

        //generate report on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap(), orderManager.calculateTotalIncome());
            eventLog.writeEventLogToFile();
        }));
    }
}
