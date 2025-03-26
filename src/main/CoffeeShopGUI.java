package main;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class CoffeeShopGUI extends JFrame {

    private JList<MenuItem> menuList;
    private JButton orderButton;
    private DefaultListModel<MenuItem> menuListModel;
    private OrderManager orderManager;
    private CustomerIDsGenerator customerIDsGenerator;
    private DefaultListModel<String> orderQueueModel;
    private JList<String> orderQueueList;

    private JTextArea serverTextArea1, serverTextArea2;
    private JLabel itemDescriptionLabel;

    private final java.util.Map<String, Integer> highlightedItems = new java.util.concurrent.ConcurrentHashMap<>();
    private final Color SERVER1_COLOR = new Color(255, 255, 153); // pale yellow
    private final Color SERVER2_COLOR = new Color(204, 255, 229); // mint green

    public CoffeeShopGUI(DefaultListModel<MenuItem> menuListModel, OrderManager orderManager) {
        this.menuListModel = menuListModel;
        this.orderManager = orderManager;
        this.customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());

        setTitle("Watt a Brew! Order System");
        setIconImage(new ImageIcon("./data/icons/coffee-shop.png").getImage());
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

        menuList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    MenuItem selectedItem = menuList.getSelectedValue();
                    if (selectedItem != null) {
                        displayItemDescription(selectedItem);
                    }
                }
            }
        });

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

        itemDescriptionLabel = new JLabel("Select an item to see details.");
        itemDescriptionLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        itemDescriptionLabel.setForeground(new Color(50, 50, 50));
        itemDescriptionLabel.setHorizontalAlignment(JLabel.CENTER);

        descriptionPanel.add(itemDescriptionLabel, BorderLayout.CENTER);

        orderQueueModel = new DefaultListModel<>();
        orderQueueList = new JList<>(orderQueueModel);
        orderQueueList.setCellRenderer(new OrderQueueRenderer());
        JScrollPane orderQueueScrollPane = new JScrollPane(orderQueueList);
        orderQueueScrollPane.setBorder(BorderFactory.createTitledBorder("Order Queue"));

        serverTextArea1 = createServerTextArea();
        serverTextArea2 = createServerTextArea();
        JPanel serverPanel1 = createServerPanel("Server 1", serverTextArea1, SERVER1_COLOR);
        JPanel serverPanel2 = createServerPanel("Server 2", serverTextArea2, SERVER2_COLOR);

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

    private JTextArea createServerTextArea() {
        JTextArea textArea = new JTextArea(6, 20);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        return textArea;
    }

    private JPanel createServerPanel(String title, JTextArea textArea, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(7, 23, 55)), title));
        panel.setPreferredSize(new Dimension(200, 150));
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        return panel;
    }

    // Starts two server threads to process orders
    private void startServerThreads() {
        new ServerThread(1, orderManager, serverTextArea1, this).start();
        new ServerThread(2, orderManager, serverTextArea2, this).start();
    }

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
            orderQueueModel.addElement(orderText);
        }
    }

    public void removeProcessedOrder(String customerID) {
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < orderQueueModel.size(); i++) {
                if (orderQueueModel.get(i).startsWith(customerID)) {
                    orderQueueModel.remove(i);
                    i--;
                }
            }
        });
    }

    private void displayItemDescription(MenuItem item) {
        itemDescriptionLabel.setText("<html><b>" + item.getName() + ":</b> " + item.getDescription() + "</html>");
    }

    private void displayError(String errorMessage) {
        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void addOrdersToQueue(String customerID, List<Order> orderedItems) {
        for (Order order : orderedItems) {
            String text = customerID + " - " + order.getItem().getName() + " (£"
                    + String.format("%.2f", order.getItem().getPrice()) + ")";
            orderQueueModel.addElement(text);
        }
    }

    public void highlightQueueItem(String itemText, int serverId) {
        highlightedItems.put(itemText, serverId);
        SwingUtilities.invokeLater(orderQueueList::repaint);
    }

    public void removeHighlight(String itemText) {
        highlightedItems.remove(itemText);
        SwingUtilities.invokeLater(orderQueueList::repaint);
    }

    private class OrderQueueRenderer extends DefaultListCellRenderer {
        private final Color DEFAULT_COLOR = Color.WHITE;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);

            String itemText = value.toString();

            if (highlightedItems.containsKey(itemText)) {
                int serverId = highlightedItems.get(itemText);
                label.setBackground(serverId == 1 ? SERVER1_COLOR : SERVER2_COLOR);
            } else {
                label.setBackground(DEFAULT_COLOR);
            }

            label.setOpaque(true);
            label.setForeground(Color.BLACK);

            return label;
        }
    }

}