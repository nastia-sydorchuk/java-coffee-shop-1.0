import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class CoffeeShopApp extends JFrame {

    private JList<MenuItem> menuList;
    private DefaultListModel<MenuItem> menuListModel;
    private JButton orderButton;
    private JTextArea orderSummaryArea;
    
    public CoffeeShopApp() {
        setTitle("Watt a Brew! Order System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        initComponents();
    }
    
    private void initComponents() {
        // PLACEHOLDER for MENU ITEMS FROM TEXT FILE
        // to be replaced by actual data from text file
        menuListModel = new DefaultListModel<>();
        menuListModel.addElement(new MenuItem("B001", "Soya Latte", "Beverage", 3.50));
        menuListModel.addElement(new MenuItem("B002", "Cappuccino", "Beverage", 3.00));
        menuListModel.addElement(new MenuItem("F001", "Herring Sandwich", "Food", 5.00));
        menuListModel.addElement(new MenuItem("F002", "Cheese Sandwich", "Food", 4.50));
        menuListModel.addElement(new MenuItem("F003", "Chocolate Muffin", "Food", 2.50));
        
        menuList = new JList<>(menuListModel);
        menuList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        orderButton = new JButton("Place Order");
        orderButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e) {
                placeOrder();
            }
        });
        
        // area to display the order summary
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
    }
}

// PLACEHOLDER CLASS FOR MENU ITEM
// this is meant to be replaced by the actual MenuItem class
class MenuItem {
    private String id;
    private String name;
    private String category;
    private double price;
    
    public MenuItem(String id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }
    
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    
    public String toString() {
        return name + " (£" + String.format("%.2f", price) + ")";
    }
}