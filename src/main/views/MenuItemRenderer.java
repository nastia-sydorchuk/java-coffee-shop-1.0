package main.views;
import main.model.MenuItem;

import java.awt.*;
import javax.swing.*;

public class MenuItemRenderer extends JPanel implements ListCellRenderer<main.model.MenuItem> {

    private JLabel iconLabel;
    private JLabel nameLabel;
    private JLabel priceLabel;

    public MenuItemRenderer() {
        setLayout(new BorderLayout(10, 5));
        setOpaque(true);

        iconLabel = new JLabel();
        iconLabel.setPreferredSize(new Dimension(24, 24));

        nameLabel = new JLabel();
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        priceLabel = new JLabel();
        priceLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel textPanel = new JPanel(new GridLayout(1, 2));
        textPanel.add(nameLabel);
        textPanel.add(priceLabel);
        textPanel.setOpaque(false);

        add(iconLabel, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends main.model.MenuItem> list, MenuItem value, int index, boolean isSelected, boolean cellHasFocus) {
        nameLabel.setText(value.getName());
        priceLabel.setText("£" + String.format("%.2f", value.getPrice()));

        String category = value.getCategory().toString().toLowerCase();
        iconLabel.setIcon(getCategoryIcon(category));

        if (isSelected) {
            setBackground(new Color(200, 230, 255));
        } else {
            setBackground(Color.WHITE);
        }

        return this;
    }

    private ImageIcon getCategoryIcon(String category) {
        String path = "./data/icons/" + category + ".png";
        ImageIcon icon = new ImageIcon(path);
        return new ImageIcon(icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
    }
}