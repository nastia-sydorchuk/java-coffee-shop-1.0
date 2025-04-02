package main.controllers;

import main.helpers.CustomerIDsGenerator;
import main.model.Menu;
import main.model.OrderManager;
import main.model.MenuItem;
import main.views.CoffeeShopGUI;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class CoffeeShopController {
    private final Menu menu;
    private final OrderManager orderManager;
    private final CoffeeShopGUI gui;

    private CustomerIDsGenerator customerIDsGenerator;

    public CoffeeShopController(Menu menu, OrderManager orderManager, CoffeeShopGUI gui) {
        this.menu = menu;
        this.orderManager = orderManager;
        this.gui = gui;
        this.customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());

        // specify the listener for the view
        gui.addOrderListener(new OrderListener());

        // Intialise GUI with menu items
        gui.setMenuItems(menu.getMenuMap().values());

        // Load orders into the queue
        new Thread(() -> {
            orderManager.loadOrdersFromFileAndQueue(batch -> {
                SwingUtilities.invokeLater(() -> gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders()));
            });
        }).start();
    }

    public class OrderListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String customerID = customerIDsGenerator.generateCustomerID();
            JList<MenuItem> menuList = gui.getMenuList();
            List<MenuItem> selectedItems = new ArrayList<>(menuList.getSelectedValuesList());
            orderManager.placeOrder(customerID, selectedItems, false);
            gui.updateOrderQueue(customerID, selectedItems);
        }
    }
}
