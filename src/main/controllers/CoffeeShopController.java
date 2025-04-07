package main.controllers;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import main.helpers.CustomerIDsGenerator;
import main.model.*;
import main.views.CoffeeShopGUI;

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
            List<MenuItem> selectedItems = gui.getMenuList().getSelectedValuesList();
            if (selectedItems.isEmpty()) {
                return;
            }
            // set button colour
            JButton source = (JButton) e.getSource();
            Color originalColor = source.getBackground();
            source.setBackground(new Color(200, 200, 200));

            new javax.swing.Timer(150, evt -> source.setBackground(originalColor)).start();

            // add order to the guiBuffer
            String customerID = customerIDsGenerator.generateCustomerID();
            CustomerSelectedItems order = new CustomerSelectedItems(customerID, selectedItems);
            synchronized (guiBuffer) {
                guiBuffer.add(order);
                System.out.println("[GUI] New order created for " + order.getCustomerID() + ":");
                for (MenuItem item : order.getItems()) {
                    System.out.println("   - " + item.getName() + " (£" + String.format("%.2f", item.getPrice()) + ")");
                }
            }
        }
    }

    public class SpeedListener implements ChangeListener {
        public void stateChanged(ChangeEvent e) {
            int newSpeed = gui.getSpeedValue();
            SimulationSettings.setSpeed(newSpeed);
        }
    }
}
