package main;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class CoffeeShopGUI extends JFrame {

    private JList<MenuItem> menuList;
    private JButton orderButton;
    private DefaultListModel<MenuItem> menuListModel;
    private OrderManager orderManager;
    private CustomerIDsGenerator customerIDsGenerator;
    private DefaultListModel<String> orderQueueModel;
    private JList<String> orderQueueList;
    private JPanel serverPanel1, serverPanel2;

    public CoffeeShopGUI(DefaultListModel<MenuItem> menuListModel, OrderManager orderManager) {
        this.menuListModel = menuListModel;
        this.orderManager = orderManager;
        this.customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());

        setTitle("Watt a Brew! Order System");
        setSize(800, 600);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
        
        // Start server threads when GUI is launched
        startServerThreads();
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(7, 23, 55));
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        headerPanel.setBackground(new Color(7, 23, 55));

        ImageIcon logoIcon = new ImageIcon("./data/wattabrew.png");
        Image scaledLogo = logoIcon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));

        JLabel titleLabel = new JLabel("Watt a Brew! Order System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        headerPanel.add(logoLabel);
        headerPanel.add(titleLabel);

        menuList = new JList<>(menuListModel);
        menuList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        menuList.setCellRenderer(new MenuItemRenderer());

        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder("Menu Items"));

        JPanel customerOrderPanel = new JPanel();
        customerOrderPanel.setBackground(Color.WHITE);
        orderButton = new JButton("Place Order");
        orderButton.setFont(new Font("Arial", Font.BOLD, 16));
        orderButton.setBackground(Color.WHITE);
        orderButton.setForeground(new Color(7, 23, 55));
        orderButton.setOpaque(true);
        orderButton.setBorder(BorderFactory.createLineBorder(new Color(7, 23, 55), 2));
        orderButton.setFocusPainted(false);
        orderButton.setPreferredSize(new Dimension(200, 40));

        orderButton.addActionListener(this::placeOrder);

        customerOrderPanel.add(orderButton);

        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setBackground(Color.WHITE);
        descriptionPanel.setLayout(new BorderLayout());
        descriptionPanel.setBorder(BorderFactory.createTitledBorder("Item Description"));

        JLabel itemDescriptionLabel = new JLabel("Select an item to see details.");
        itemDescriptionLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        itemDescriptionLabel.setForeground(new Color(50, 50, 50));
        itemDescriptionLabel.setHorizontalAlignment(JLabel.CENTER);

        descriptionPanel.add(itemDescriptionLabel, BorderLayout.CENTER);

        orderQueueModel = new DefaultListModel<>();
        orderQueueList = new JList<>(orderQueueModel);
        JScrollPane orderQueueScrollPane = new JScrollPane(orderQueueList);
        orderQueueScrollPane.setBorder(BorderFactory.createTitledBorder("Order Queue"));

        serverPanel1 = createServerPanel("Server 1");
        serverPanel2 = createServerPanel("Server 2");

        JPanel serversPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        serversPanel.add(serverPanel1);
        serversPanel.add(serverPanel2);
        serversPanel.setBackground(new Color(7, 23, 55));

        // MAIN PANEL LAYOUT
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(7, 23, 55));

        centerPanel.add(menuScrollPane);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(customerOrderPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(descriptionPanel);
        centerPanel.add(Box.createVerticalStrut(10));

        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(orderQueueScrollPane, BorderLayout.SOUTH);
        getContentPane().add(serversPanel, BorderLayout.EAST);
    }

    // Helper method to create a styled server panel
    private JPanel createServerPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(7, 23, 55)), title));
        panel.setPreferredSize(new Dimension(200, 100));
        panel.add(new JLabel("Idle", SwingConstants.CENTER));
        return panel;
    }

    // Starts two server threads to process orders
    private void startServerThreads() {
        new ServerThread(1, orderManager, serverPanel1, this).start();
        new ServerThread(2, orderManager, serverPanel2, this).start();
    }

    // Function to handle placing an order (Uses OrderManager)
    private void placeOrder(ActionEvent e) {
        String customerID = customerIDsGenerator.generateCustomerID();
        List<MenuItem> selectedItems = new ArrayList<>(menuList.getSelectedValuesList());

        if (selectedItems.isEmpty()) {
            displayError("Please select at least one menu item.");
            return;
        }

        orderManager.placeOrder(customerID, selectedItems, false);
        updateOrderQueue(customerID, selectedItems);
    }

    private void updateOrderQueue(String customerID, List<MenuItem> orderedItems) {
        for (MenuItem item : orderedItems) {
            String orderText = customerID + " - " + item.getName() + " (£" + String.format("%.2f", item.getPrice()) + ")";
            orderQueueModel.addElement(orderText);  // Add new order to the queue list
        }
    }

    public void removeProcessedOrder(String customerID) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < orderQueueModel.size(); i++) {
                if (orderQueueModel.get(i).startsWith(customerID)) {
                    orderQueueModel.remove(i);
                    i--; // Adjust index after removal
                }
            }
        });
    }

    private void displayError(String errorMessage) {
        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }
}