package main;
import javax.swing.*;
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
    private JButton orderButton;
    private JTextArea orderSummaryArea;
    
    public CoffeeShopApp() {
        
    	menu = new Menu();
        String ordersFilePath = "./data/orders.csv";
        orderManager = new OrderManager(ordersFilePath);
    	
        setTitle("Watt a Brew! Order System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        initComponents();
        
    }
    
    private void initComponents() {
        menuListModel = new DefaultListModel<>();
        loadMenuItemsFromFile();

        menuList = new JList<>(menuListModel);
        menuList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        orderButton = new JButton("Place Order");
        orderButton.addActionListener((ActionEvent e) -> {
            List<MenuItem> selectedValues = new ArrayList<MenuItem>();
            selectedValues.add(menuList.getSelectedValue());
            orderManager.placeOrder("CUST0001", selectedValues, false);
            placeOrder();
        });
        
        orderSummaryArea = new JTextArea(8, 40);
        orderSummaryArea.setEditable(false);
        JScrollPane orderScrollPane = new JScrollPane(orderSummaryArea);
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("Order Summary"));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(menuScrollPane, BorderLayout.CENTER);
        panel.add(orderButton, BorderLayout.SOUTH);
        
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(orderScrollPane, BorderLayout.SOUTH);
    }
    
    private void loadMenuItemsFromFile() {
        String filePath = "./data/menu.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 5) {
                    System.err.println("Skipping invalid line: " + line);
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                String categoryStr = parts[2].trim();
                Category category = Category.fromString(categoryStr);
                double price;
                try {
                    price = Double.parseDouble(parts[3].trim());
                } catch (NumberFormatException e) {
                    System.err.println("Invalid price for MenuItem with id " + id + ": " + parts[3]);
                    continue;
                }
                String description = parts[4].trim();
                MenuItem menuItem = new MenuItem(id, name, category, price, description);
                menuListModel.addElement(menuItem);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void placeOrder() {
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
        
        orderDetails.append("Total: £")
                    .append(String.format("%.2f", total));
        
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