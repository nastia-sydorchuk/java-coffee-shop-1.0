package main.controllers;

import main.SimulationSettings;
import main.helpers.CustomerIDsGenerator;
import main.model.Menu;
import main.model.OrderManager;
import main.model.MenuItem;
import main.views.CoffeeShopGUI;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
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

        // specify listeners for the view
        gui.addOrderListener(new OrderListener());
        gui.addSpeedListener(new SpeedListener());
    }

    public class OrderListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String customerID = customerIDsGenerator.generateCustomerID();
            JList<MenuItem> menuList = gui.getMenuList();
            List<MenuItem> selectedItems = new ArrayList<>(menuList.getSelectedValuesList());
//            if (selectedItems.isEmpty()) {
//                displayError("Please select at least one menu item.");
//                return;
//            }
            orderManager.placeOrder(customerID, selectedItems, false);
            gui.updateOrderQueue(customerID, selectedItems);
        }
    }

    public class SpeedListener implements ChangeListener {
        public void stateChanged(ChangeEvent e) {
            int newSpeed = gui.getSpeedValue();
            SimulationSettings.setSpeed(newSpeed);
        }
    }
}
