package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class CoffeeShopGUI extends JFrame{

    private JList<MenuItem> menuList;
    private JButton orderButton;
    private JTextArea orderSummaryArea;
    private DefaultListModel<MenuItem> menuListModel;
    private OrderManager orderManager;
    private CustomerIDsGenerator customerIDsGenerator;

    public CoffeeShopGUI(DefaultListModel<MenuItem> menuListModel, OrderManager orderManager) {
        this.menuListModel = menuListModel;
        this.orderManager = orderManager;
        this.customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());

        setTitle("Watt a Brew! Order System");
        setSize(800, 600);
        // this will prevent the window from being resized and being too small
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        getContentPane().setBackground(new Color(7, 23, 55));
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
        menuList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int leadIndex = menuList.getLeadSelectionIndex();
                if (leadIndex >= 0) {
                    MenuItem selectedItem = menuList.getModel().getElementAt(leadIndex);
                    displayItemDescription(selectedItem);
                }
            }
        });

        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(7, 23, 55)), "Menu Items"));

        JPanel customerOrderPanel = new JPanel();
        customerOrderPanel.setBackground(Color.WHITE);
        customerOrderPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        orderButton = new JButton("Place Order");
        orderButton.setFont(new Font("Arial", Font.BOLD, 16));
        orderButton.setBackground(Color.WHITE);
        orderButton.setForeground(new Color(7, 23, 55));
        orderButton.setOpaque(true);
        orderButton.setBorder(BorderFactory.createLineBorder(new Color(7, 23, 55), 2));
        orderButton.setFocusPainted(false);
        orderButton.setPreferredSize(new Dimension(200, 40));

        orderButton.addActionListener((ActionEvent e) -> {
            String customerID = customerIDsGenerator.generateCustomerID();
            java.util.List<MenuItem> selectedValues = new ArrayList<>(menuList.getSelectedValuesList());

            if (selectedValues.isEmpty()) {
                displayError("Please select at least one menu item.");
                return;
            }
            orderManager.placeOrder(customerID, selectedValues, false);
            displayOrder(customerID);
        });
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

        orderSummaryArea = new JTextArea(8, 40);
        orderSummaryArea.setEditable(false);
        orderSummaryArea.setBackground(Color.WHITE);
        orderSummaryArea.setForeground(Color.BLACK);
        orderSummaryArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane orderScrollPane = new JScrollPane(orderSummaryArea);
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("Order Summary"));

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(7, 23, 55));

        centerPanel.add(menuScrollPane);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(customerOrderPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(descriptionPanel);
        centerPanel.add(Box.createVerticalStrut(10));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(orderScrollPane, BorderLayout.SOUTH);
    }

    private JLabel itemDescriptionLabel;

    private void displayOrder(String customerId) {
        List<MenuItem> orderedItems = orderManager.getCustomerOrder(customerId);

        if (orderedItems.isEmpty()) {
            displayError("Something is wrong with your order. Please select at least one item.");
            return;
        }

        double total = 0.0;
        StringBuilder orderDetails = new StringBuilder("Order Details:\n");

        for (MenuItem item : orderedItems) {
            total += item.getPrice();
            orderDetails.append(item.getName())
                    .append(" - £")
                    .append(String.format("%.2f", item.getPrice()))
                    .append("\n");
        }

        double totalAfterDiscount = Discount.applyDiscount(orderManager.getCategoryCountForCustomer(customerId), total);
        orderDetails.append("Total before discount: £")
                .append(String.format("%.2f", total))
                .append("\n")
                .append("Total after discount: £")
                .append(String.format("%.2f", totalAfterDiscount));

        orderSummaryArea.setText(orderDetails.toString());

        orderSummaryArea.setForeground(Color.BLACK);
        orderSummaryArea.setText(orderDetails.toString());
    }

    private void displayItemDescription(MenuItem item) {
        itemDescriptionLabel.setText("<html><b>" + item.getName() + ":</b> " + item.getDescription() + "</html>");
    }

    private void displayError(String errorMessage) {
        orderSummaryArea.setForeground(Color.RED);
        orderSummaryArea.setText("⚠ ERROR: " + errorMessage);
    }
}
