package main.controllers;

import main.CustomerSelectedItems;
import main.model.*;
import main.helpers.CustomerIDsGenerator;
import main.views.CoffeeShopGUI;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoffeeShopController {
    private final Menu menu;
    private final OrderManager orderManager;
    private final CoffeeShopGUI gui;

    private final List<CustomerSelectedItems> guiBuffer;

    private CustomerIDsGenerator customerIDsGenerator;

    public CoffeeShopController(Menu menu, OrderManager orderManager, CoffeeShopGUI gui, List<CustomerSelectedItems> guiBuffer) {
        this.menu = menu;
        this.orderManager = orderManager;
        this.gui = gui;
        this.customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());
        this.guiBuffer = guiBuffer;

        // specify listeners for the view
        gui.addOrderListener(new OrderListener());
        gui.addSpeedListener(new SpeedListener());
    }

    public class OrderListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String customerID = customerIDsGenerator.generateCustomerID();
            List<MenuItem> selectedItems = gui.getMenuList().getSelectedValuesList();
            CustomerSelectedItems order = new CustomerSelectedItems(customerID, selectedItems);
            synchronized (guiBuffer) {
                guiBuffer.add(order);
                System.out.println("[GUI] New order created: ");
            }
//            orderManager.placeOrder(customerID, selectedItems, false);
//            gui.updateOrderQueue(customerID, selectedItems); // to be removed
        }
    }

    public class SpeedListener implements ChangeListener {
        public void stateChanged(ChangeEvent e) {
            int newSpeed = gui.getSpeedValue();
            SimulationSettings.setSpeed(newSpeed);
        }
    }
}
