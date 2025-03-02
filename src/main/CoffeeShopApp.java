package main;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.text.*;
import main.exceptions.InvalidCustomerException;


public class CoffeeShopApp extends JFrame {

    private static OrderManager orderManager;
    private static Menu menu;
    private static CustomerIDsGenerator customerIDsGenerator;

    private JList<MenuItem> menuList;
    private DefaultListModel<MenuItem> menuListModel;
    private JTextField customerIdField; 
    private JButton orderButton;
    private JTextArea orderSummaryArea;
    
    public CoffeeShopApp() {
        menuListModel = new DefaultListModel<>(); 
        
        try{
            menu = new Menu(menuListModel);
        } catch (Exception e) {
            displayError("Error loading menu: " + e.getMessage());
        }
        
        orderManager = new OrderManager();
        try{
            orderManager.loadOrdersFromFile();
        } catch (Exception e) {
            displayError("Error loading orders: " + e.getMessage());
        }
        
        customerIDsGenerator = new CustomerIDsGenerator(orderManager.getCustomerIDs());

        setTitle("Watt a Brew! Order System");
        setSize(800, 600); 
        // this will prevent the window from being resized and being to small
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
    
        JLabel customerIdLabel = new JLabel("Enter Customer ID: CUST");
        customerIdLabel.setFont(new Font("Arial", Font.BOLD, 16));
        customerIdLabel.setForeground(new Color(7, 23, 55));
    
        customerIdField = new JTextField();
        customerIdField.setFont(new Font("Arial", Font.PLAIN, 16));
        customerIdField.setPreferredSize(new Dimension(180, 40));
        customerIdField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(7, 23, 55), 2),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    
        ((AbstractDocument) customerIdField.getDocument()).setDocumentFilter(new NumericFilter());
    
        customerIdField.setText("CUST");
    
        customerIdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (customerIdField.getText().equals("CUST")) {
                    customerIdField.setText("");
                }
            }
    
            @Override
            public void focusLost(FocusEvent e) {
                if (customerIdField.getText().trim().isEmpty()) {
                    customerIdField.setText("CUST");
                }
            }
        });
    
        orderButton = new JButton("Place Order");
        orderButton.setFont(new Font("Arial", Font.BOLD, 16));
        orderButton.setBackground(Color.WHITE);
        orderButton.setForeground(new Color(7, 23, 55));
        orderButton.setOpaque(true);
        orderButton.setBorder(BorderFactory.createLineBorder(new Color(7, 23, 55), 2));
        orderButton.setFocusPainted(false);
        orderButton.setPreferredSize(new Dimension(200, 40));
    
        orderButton.addActionListener((ActionEvent e) -> {
            try {
                String customerID = readCustomerID();
                List<MenuItem> selectedValues = new ArrayList<>(menuList.getSelectedValuesList());

                if (selectedValues.isEmpty()) {
                    displayError("Please select at least one menu item.");
                    return;
                }
        
                for (MenuItem item : selectedValues) {
                    List<MenuItem> singleItemOrder = new ArrayList<>();
                    singleItemOrder.add(item);
                    orderManager.placeOrder(customerID, singleItemOrder, false);
                }
                displayOrder(selectedValues, customerID);
                
            } catch (InvalidCustomerException ex) {
                System.err.println("InvalidCustomerException: " + ex.getMessage());
                displayError(ex.getMessage());
            } catch (Exception ex) {
                System.err.println("Unexpected error: " + ex.getMessage());
                ex.printStackTrace();
                displayError("An unexpected error occurred. Please try again.");
            }
        });
        customerOrderPanel.add(customerIdLabel);
        customerOrderPanel.add(customerIdField);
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
    
    private String readCustomerID() throws InvalidCustomerException {

        String numberPart = customerIdField.getText().trim();
    
        if (numberPart.isEmpty() || numberPart.equals("CUST")) {
            throw new InvalidCustomerException("No Customer ID entered");
        }
    
        return "CUST" + numberPart;
    }
    
    private void displayOrder(List<MenuItem> selectedItems, String customerID) {
        if (selectedItems.isEmpty()) {
            displayError("Please select at least one item.");
            return;
        }
    
        double total = 0.0;
        StringBuilder orderDetails = new StringBuilder("Order Details:\n");
        orderDetails.append("Customer ID: ").append(customerID).append("\n");
    
        for (MenuItem item : selectedItems) {
            total += item.getPrice();
            orderDetails.append(item.getName())
                        .append(" - £")
                        .append(String.format("%.2f", item.getPrice()))
                        .append("\n");
        }

        try{
            double totalAfterDiscount = Discount.applyDiscount(orderManager.getCategoryCount(), total);
            orderDetails.append("Total before discount: £")
                    .append(String.format("%.2f", total))
                    .append("\n");
        orderDetails.append("Total after discount: £")
                .append(String.format("%.2f", totalAfterDiscount));
        
        orderSummaryArea.setText(orderDetails.toString());
        } catch (Exception e) {
            displayError("Error calculating discount: " + e.getMessage());
            return;
        }
    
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
    
    public static void main(String[] args) {
        try {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    new CoffeeShopApp().setVisible(true);
                }
            });
    
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Generating report...");
                ReportGenerator.generateSummaryReport(menu.getMenuMap(), orderManager.getOrdersMap());
            }));
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}