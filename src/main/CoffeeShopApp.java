package main;
import javax.swing.*;

import main.exceptions.InvalidCustomerException;

import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CoffeeShopApp extends JFrame {

    private static OrderManager orderManager;
    private static Menu menu;

    private JList<MenuItem> menuList;
    private DefaultListModel<MenuItem> menuListModel;
    private JTextField customerIdField;
    private JButton orderButton;
    private JTextArea orderSummaryArea;
    
    public CoffeeShopApp() {
        menuListModel = new DefaultListModel<>(); 
        menu = new Menu(menuListModel);            
    
        String ordersFilePath = "./data/orders.csv";
        orderManager = new OrderManager();
        orderManager.loadOrdersFromFile(ordersFilePath);
    
        setTitle("Watt a Brew! Order System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        initComponents();                         
    }
    
    private void initComponents() {
        menuList = new JList<>(menuListModel); 
        menuList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        customerIdField = new JTextField();
        customerIdField.setEditable(true);
        //JScrollPane customerIdScrollPane = new JScrollPane(customerIdField);
        
        customerIdField.setBorder(BorderFactory.createTitledBorder("Enter Customer ID"));
    
        orderButton = new JButton("Place Order");
        orderButton.addActionListener((ActionEvent e) -> {
        	String customerID = readCustomerID();
            List<MenuItem> selectedValues = new ArrayList<>(menuList.getSelectedValuesList());
            if (!selectedValues.isEmpty()) {
            	try {
            		orderManager.placeOrder(customerID, selectedValues, false);
            		displayOrder();
            		
            	} catch(Exception exception) {
            		System.err.println("Error: " + exception.getMessage());
            	}
            	
            }
        });
    
        orderSummaryArea = new JTextArea(8, 40);
        orderSummaryArea.setEditable(false);
        JScrollPane orderScrollPane = new JScrollPane(orderSummaryArea);
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("Order Summary"));
    
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(menuScrollPane, BorderLayout.NORTH);
        panel.add(customerIdField, BorderLayout.CENTER);
        panel.add(orderButton, BorderLayout.SOUTH);
    
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(orderScrollPane, BorderLayout.SOUTH);
    }
    
    private String readCustomerID() throws InvalidCustomerException {
		
    	String customerID = customerIdField.getText();
    	
    	if (customerID == null) {
    		throw new InvalidCustomerException("no customerID entered");
    		
    	}
    	
    	return customerID;
    }
    
    private void displayOrder() {
        List<MenuItem> selectedItems = menuList.getSelectedValuesList();
        if (selectedItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one item.", "No Items Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double total = 0.0;
        StringBuilder orderDetails = new StringBuilder("Order Details:\n");
        
        for (MenuItem item : selectedItems) {
            total += item.getPrice();
            orderDetails.append(item.getName())
                        .append(" - £")
                        .append(String.format("%.2f", item.getPrice()))
                        .append("\n");
        }
        double totalAfterDiscount = Discount.applyDiscount(orderManager.getCategoryCount(), total);
        
        orderDetails.append("Total before discount: £")
                    .append(String.format("%.2f", total))
                    .append("\n");
        orderDetails.append("Total after discount: £")
                .append(String.format("%.2f", totalAfterDiscount));
        
        orderSummaryArea.setText(orderDetails.toString());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable(){
            public void run() {
                new CoffeeShopApp().setVisible(true);
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Generating report...");
            ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap());
        }));
    }
}