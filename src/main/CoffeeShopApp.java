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
        menuList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (value instanceof MenuItem) {
                    MenuItem item = (MenuItem) value;
                    label.setText(item.getName() + " - £" + String.format("%.2f", item.getPrice()));
    
                    String category = item.getCategory().toString().toLowerCase();
                    ImageIcon icon = getCategoryIcon(category);
                    label.setIcon(icon);
                    label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                }
                return label;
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
    
                orderManager.placeOrder(customerID, selectedValues, false);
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
        centerPanel.add(Box.createVerticalStrut(15));
    
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(orderScrollPane, BorderLayout.SOUTH);
    }

    private ImageIcon getCategoryIcon(String category) {
        String path = "./data/icons/" + category + ".png";
        ImageIcon icon = new ImageIcon(path);
        return new ImageIcon(icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
    }
    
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
        double totalAfterDiscount = Discount.applyDiscount(orderManager.getCategoryCount(), total);
        
        orderDetails.append("Total before discount: £")
                    .append(String.format("%.2f", total))
                    .append("\n");
        orderDetails.append("Total after discount: £")
                .append(String.format("%.2f", totalAfterDiscount));
        
        orderSummaryArea.setText(orderDetails.toString());
    
        orderSummaryArea.setForeground(Color.BLACK);
        orderSummaryArea.setText(orderDetails.toString());
    }

    private void displayError(String errorMessage) {
        orderSummaryArea.setForeground(Color.RED);
        orderSummaryArea.setText("⚠ ERROR: " + errorMessage);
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