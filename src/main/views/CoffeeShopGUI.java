package main.views;

import main.OrderModel;
import main.OrderThread;
import main.SharedOrderQueue;
import main.controllers.CoffeeShopController;
import main.model.*;
import main.interfaces.Observer;
import main.model.MenuItem;

import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.*;
import javax.swing.event.ChangeListener;

public class CoffeeShopGUI extends JFrame implements Observer {
    private JList<MenuItem> menuList;
    private JButton orderButton;
    private DefaultListModel<MenuItem> menuListModel;
    private OrderManager orderManager;
    private DefaultListModel<String> orderQueueModel;
    private JList<String> orderQueueList;
    
    private JLabel serverStatusLabel1, serverStatusLabel2;

    private ServerThread serverThread1, serverThread2;
    private OrderThread orderThread;
    private OrderModel orderModel;

    private final Map<String, HighlightState> highlightedItems = new ConcurrentHashMap<>();
    private final Color SERVER1_COLOR = new Color(255, 255, 153); // pale yellow
    private final Color SERVER2_COLOR = new Color(204, 255, 229); //mint green

    private JSlider speedSlider;

    public CoffeeShopGUI(DefaultListModel<MenuItem> menuListModel, OrderManager orderManager, ServerThread serverThread1, ServerThread serverThread2, OrderThread orderThread, OrderModel orderModel) {
        this.menuListModel = menuListModel;
        this.orderManager = orderManager;
        this.serverThread1 = serverThread1;
        this.serverThread2 = serverThread2;
        this.orderThread = orderThread;
        this.orderModel = orderModel;

        setTitle("Watt a Brew! Order System");
        setIconImage(new ImageIcon("./data/icons/coffee-shop.png").getImage());
        setSize(800, 600);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();

        // register observers
        this.serverThread1.registerObserver(this);
        this.serverThread2.registerObserver(this);
        this.orderModel.registerObserver(this);
    }

    public JList<MenuItem> getMenuList() {
        return menuList;
    }

    public int getSpeedValue() {
        return speedSlider.getValue();
    }

    @Override
	public void update() {
		   	
//    	synchronized(this) {
    		serverStatusLabel1.setText(serverThread1.getStatus());
    		serverStatusLabel2.setText(serverThread2.getStatus());

            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    orderQueueModel.clear();
                    for (OrderBatch order : orderModel.getSnapshot()) {
                        String orderText = order.getOrderDetails();
                        orderQueueModel.addElement(orderText);
                    }
                }
            });
//    	}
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

        SimulationSettings.setSpeed(5000);
         // Add the slider for speed control
        speedSlider = new JSlider(JSlider.HORIZONTAL, 1000, 10000, SimulationSettings.getSpeed());
        speedSlider.setInverted(true);
        speedSlider.setMajorTickSpacing(3000);
        speedSlider.setMinorTickSpacing(1000);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);

        // Create the control panel for the simulation speed slider
        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(new Color(7, 23, 55)); // Sets background color
        
        // Create the label for the slider
        JLabel speedLabel = new JLabel("Simulation Speed:");
        speedLabel.setForeground(Color.WHITE); 
        controlPanel.add(speedLabel);
        
        // Add the slider to the control panel
        controlPanel.add(speedSlider);

        // Add the control panel to the GUI
        getContentPane().add(controlPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(7, 23, 55));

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
        orderButton.setContentAreaFilled(true);
        orderButton.setPreferredSize(new Dimension(200, 40));

        customerOrderPanel.add(orderButton);

        orderQueueModel = new DefaultListModel<>();
        orderQueueList = new JList<>(orderQueueModel);
        orderQueueList.setCellRenderer(new OrderQueueRenderer());
        JScrollPane orderQueueScrollPane = new JScrollPane(orderQueueList);
        orderQueueScrollPane.setBorder(BorderFactory.createTitledBorder("Order Queue"));

        serverStatusLabel1 = createServerStatusLabel();
        serverStatusLabel2 = createServerStatusLabel();
        JPanel serverPanel1 = createServerPanel("Server 1", serverStatusLabel1, SERVER1_COLOR);
        JPanel serverPanel2 = createServerPanel("Server 2", serverStatusLabel2, SERVER2_COLOR);

        JPanel serversPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        serversPanel.add(serverPanel1);
        serversPanel.add(serverPanel2);
        serversPanel.setBackground(new Color(7, 23, 55));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(orderQueueScrollPane, BorderLayout.CENTER);
        southPanel.add(controlPanel, BorderLayout.SOUTH);

        // MAIN PANEL LAYOUT
        centerPanel.add(menuScrollPane);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(customerOrderPanel);
        centerPanel.add(Box.createVerticalStrut(10));

        getContentPane().add(headerPanel, BorderLayout.NORTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(serversPanel, BorderLayout.EAST);
        getContentPane().add(southPanel, BorderLayout.SOUTH);
    }

    private JLabel createServerStatusLabel() {
        JLabel label = new JLabel();
        label.setVerticalAlignment(SwingConstants.TOP);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(false);
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        return label;
    }

    private JPanel createServerPanel(String title, JLabel label, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(7, 23, 55)), title));
        panel.setPreferredSize(new Dimension(200, 150));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    public void updateOrderQueue(String customerID, List<MenuItem> orderedItems) {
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

    public void displayError(String errorMessage) {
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
        highlightedItems.put(itemText, new HighlightState(serverId, false));
        SwingUtilities.invokeLater(orderQueueList::repaint);
    }

    public void markItemCompleted(String itemText) {
        HighlightState state = highlightedItems.get(itemText);
        if (state != null) {
            state.completed = true;
            SwingUtilities.invokeLater(orderQueueList::repaint);
        }

        System.out.println("Marked completed: " + itemText);

    }

    public void removeHighlight(String itemText) {
        highlightedItems.remove(itemText);
        SwingUtilities.invokeLater(orderQueueList::repaint);
    }

    private class OrderQueueRenderer extends DefaultListCellRenderer {
        private final Color SERVER1_ACTIVE = new Color(255, 255, 153); // pale yellow
        private final Color SERVER2_ACTIVE = new Color(204, 255, 229); // pale green
        private final Color SERVER1_DONE = new Color(204, 204, 0); // darker yellow
        private final Color SERVER2_DONE = new Color(102, 204, 153); // darker green
        private final Color DEFAULT_COLOR = Color.WHITE;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            String itemText = value.toString();

            HighlightState state = highlightedItems.get(itemText);
            if (state != null) {
                if (state.serverId == 1) {
                    label.setBackground(state.completed ? SERVER1_DONE : SERVER1_ACTIVE);
                } else if (state.serverId == 2) {
                    label.setBackground(state.completed ? SERVER2_DONE : SERVER2_ACTIVE);
                }
            } else {
                label.setBackground(DEFAULT_COLOR);
            }

            label.setOpaque(true);
            label.setForeground(Color.BLACK);

            return label;
        }
    }

    private static class HighlightState {
        int serverId;
        boolean completed;

        HighlightState(int serverId, boolean completed) {
            this.serverId = serverId;
            this.completed = completed;
        }
    }

    // add listener to order button
    public void addOrderListener(ActionListener al) {
        orderButton.addActionListener(al);
    }

    // add listener to speed slider
    public void addSpeedListener(ChangeListener cl) {
        speedSlider.addChangeListener(cl);
    }
}