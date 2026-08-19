package project;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

/** Rich read-only property details view with optional photo. */
public class PropertyDetailsDialog extends JDialog {
    public PropertyDetailsDialog(Frame owner, Property property) {
        super(owner, property.getName() + " - Property Details", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        getRootPane().setBorder(new EmptyBorder(16,16,16,16));

        JLabel title = new JLabel(property.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        JLabel photo = new JLabel("No property photo", SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(300, 300));
        photo.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR));
        String path = property.getImagePath();
        if (path != null && !path.isEmpty() && new File(path).isFile()) {
            ImageIcon raw = new ImageIcon(path);
            Image scaled = raw.getImage().getScaledInstance(290, 290, Image.SCALE_SMOOTH);
            photo.setIcon(new ImageIcon(scaled));
            photo.setText("");
        }
        body.add(photo, BorderLayout.WEST);

        JTextArea info = new JTextArea();
        info.setEditable(false); info.setLineWrap(true); info.setWrapStyleWord(true);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        info.setBackground(UIConstants.WHITE);
        info.setText(String.format("Type: %s\n\nAddress: %s\n\nSize: %.2f sqm\nPrice: $%,.2f\nListing: %s\nMarket: %s\nInterested: %d / %d\n\nDescription\n%s",
            property.getType(), property.getAddress().isEmpty() ? "Not provided" : property.getAddress(),
            property.getSize(), property.getPrice(), property.isRent() ? "For Rent" : "For Sale",
            property.isOnMarket() ? "On market" : "Off market", property.getInterested(), property.getMaxInterested(),
            property.getDescription().isEmpty() ? "No description provided." : property.getDescription()));
        body.add(new JScrollPane(info), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JButton close = new JButton("Close"); close.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.add(close); add(actions, BorderLayout.SOUTH);
    }
}
