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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CoffeeShopApp {
    public static void main(String[] args) {
        DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
        Menu menu = new Menu(menuListModel);
        menu.loadMenuItems("./data/menu.csv");

        Log eventLog = Log.getInstance();

        SharedOrderQueue so = new SharedOrderQueue(10);
        List<CustomerSelectedItems> guiBuffer = new ArrayList<>();
        Object bufferLock = new Object(); // could be used later

        OrderManager orderManager = new OrderManager(so);
        orderManager.loadOrdersAndReturnBatches(); // orderManager.loadOrdersFromFileAndQueue, gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders())

        ServerThread serverThread1 = new ServerThread(1, so);
        ServerThread serverThread2 = new ServerThread(2, so);

        OrderThread orderThread = new OrderThread(guiBuffer, orderManager);

        CoffeeShopGUI gui = new CoffeeShopGUI(menuListModel, orderManager, serverThread1, serverThread2);
        gui.setVisible(true);

        serverThread1.start();
        serverThread2.start();
        orderThread.start();

        CoffeeShopController controller = new CoffeeShopController(menu, orderManager, gui, guiBuffer);

        //generate report on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap(), orderManager.calculateTotalIncome());
            eventLog.writeEventLogToFile();
        }));
    }
}
