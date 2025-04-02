package main.controllers;

import main.model.Menu;
import main.model.OrderManager;
import main.model.MenuItem;
import main.views.CoffeeShopGUI;

import javax.swing.*;
import java.util.List;

public class CoffeeShopController {
    private final Menu menu;
    private final OrderManager orderManager;
    private final CoffeeShopGUI gui;

    public CoffeeShopController(Menu menu, OrderManager orderManager, CoffeeShopGUI gui) {
        this.menu = menu;
        this.orderManager = orderManager;
        this.gui = gui;

        // Intialise GUI with menu items
        gui.setMenuItems(menu.getMenuMap().values());

        // Load orders into the queue
        new Thread(() -> {
            orderManager.loadOrdersFromFileAndQueue(batch -> {
                SwingUtilities.invokeLater(() -> gui.addOrdersToQueue(batch.getCustomerID(), batch.getOrders()));
            });
        }).start();
    }

    public void placeOrder(String customerID, List<MenuItem> selectedItems) {
        if (selectedItems.isEmpty()) {
            gui.displayError("Please select at least one menu item.");
            return;
        }

        orderManager.placeOrder(customerID, selectedItems, false);
        gui.updateOrderQueue(customerID, selectedItems);
    }
}
