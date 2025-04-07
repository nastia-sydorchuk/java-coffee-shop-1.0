package main;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import main.controllers.CoffeeShopController;
import main.helpers.Log;
import main.helpers.ReportGenerator;
import main.threads.SharedOrderQueue;
import main.model.*;
import main.threads.OrderThread;
import main.threads.ServerThread;
import main.views.CoffeeShopGUI;

public class CoffeeShopApp {
    public static void main(String[] args) {
        DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
        Menu menu = new Menu(menuListModel);
        menu.loadMenuItems("./data/menu.csv");

        Log eventLog = Log.getInstance();
        SharedOrderQueue so = new SharedOrderQueue(8);
        List<CustomerSelectedItems> guiBuffer = new ArrayList<>();
        OrderModel orderModel = new OrderModel();
        OrderManager orderManager = new OrderManager(so);

        ServerThread serverThread1 = new ServerThread(1, so, orderModel);
        ServerThread serverThread2 = new ServerThread(2, so, orderModel);
        OrderThread orderThread = new OrderThread(guiBuffer, orderManager, orderModel, so);

        CoffeeShopGUI gui = new CoffeeShopGUI(menuListModel, orderManager, serverThread1, serverThread2, orderThread, orderModel);
        gui.setVisible(true);

        CoffeeShopController controller = new CoffeeShopController(menu, orderManager, gui, guiBuffer);
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(
                menu.getMenuMap(),
                orderManager.getOrdersMap(),
                orderManager.calculateTotalIncome()
            );
            eventLog.writeEventLogToFile();
        }));

        serverThread1.start();
        serverThread2.start();
        orderThread.start();

        try {
            orderThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}