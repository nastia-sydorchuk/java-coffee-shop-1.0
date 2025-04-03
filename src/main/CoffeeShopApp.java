package main;
import main.controllers.CoffeeShopController;
import main.helpers.ReportGenerator;
import main.helpers.Log;
import main.model.Menu;
import main.model.MenuItem;
import main.model.OrderManager;
import main.model.ServerThread;
import main.views.CoffeeShopGUI;

import javax.swing.*;

public class CoffeeShopApp {
    public static void main(String[] args) {
        DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
        Menu menu = new Menu(menuListModel);
        menu.loadMenuItems("./data/menu.csv");

        Log eventLog = Log.getInstance();

        OrderManager orderManager = new OrderManager();

        SharedOrderQueue so = new SharedOrderQueue(10);

        ServerThread serverThread1 = new ServerThread(1, orderManager, so);
        ServerThread serverThread2 = new ServerThread(2, orderManager, so);

        CoffeeShopGUI gui = new CoffeeShopGUI(menuListModel, orderManager, serverThread1, serverThread2);
        gui.setVisible(true);

        serverThread1.start();
        serverThread2.start();

        // Load orders into the queue
        new Thread(() -> {
            orderManager.loadOrdersFromFileAndQueue(batch -> {
                SwingUtilities.invokeLater(() -> gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders()));
            });
        }).start();

        CoffeeShopController controller = new CoffeeShopController(menu, orderManager, gui);

        //generate report on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap(), orderManager.calculateTotalIncome());
            eventLog.writeEventLogToFile();
        }));
    }
}
