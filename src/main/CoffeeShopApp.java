package main;
import main.controllers.CoffeeShopController;
import main.helpers.ReportGenerator;
import main.helpers.Log;
import main.model.*;
import main.views.CoffeeShopGUI;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class CoffeeShopApp {
    public static void main(String[] args) {
        DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
        Menu menu = new Menu(menuListModel);
        menu.loadMenuItems("./data/menu.csv");

        Log eventLog = Log.getInstance();

        SharedOrderQueue so = new SharedOrderQueue(100, 2);
        List<CustomerSelectedItems> guiBuffer = new ArrayList<>();
        Object bufferLock = new Object(); // could be used later
        OrderModel orderModel = new OrderModel();

        OrderManager orderManager = new OrderManager(so);

        ServerThread serverThread1 = new ServerThread(1, so, orderModel);
        ServerThread serverThread2 = new ServerThread(2, so, orderModel);

        OrderThread orderThread = new OrderThread(guiBuffer, orderManager, orderModel, so);

        CoffeeShopGUI gui = new CoffeeShopGUI(menuListModel, orderManager, serverThread1, serverThread2, orderThread, orderModel);
        gui.setVisible(true);

//        orderManager.loadOrdersAndReturnBatches(); // orderManager.loadOrdersFromFileAndQueue, gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders())

        serverThread1.start();
        serverThread2.start();
        orderThread.start();

        CoffeeShopController controller = new CoffeeShopController(menu, orderManager, gui, guiBuffer);

        try {
            orderThread.join();
            serverThread1.interrupt();
            serverThread2.interrupt();
        } catch (InterruptedException e) { }
        //generate report on shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap(), orderManager.calculateTotalIncome());
            eventLog.writeEventLogToFile();
        }));
    }
}
