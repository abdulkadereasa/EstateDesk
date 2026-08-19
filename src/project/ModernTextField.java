package project;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Custom text field with modern styling.
 */
public class ModernTextField extends JTextField {
    private String placeholder = "";

    public ModernTextField(int columns, String placeholder) {
        super(columns);
        this.placeholder = placeholder;
        setFont(UIConstants.INPUT_FONT);
        setForeground(UIConstants.TEXT_COLOR);
        setCaretColor(UIConstants.PRIMARY_COLOR);
        setBackground(UIConstants.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1),
            new EmptyBorder(8, 8, 8, 8)
        ));
        setPreferredSize(new Dimension(getPreferredSize().width, 35));
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getText().isEmpty() && !hasFocus()) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(150, 150, 150));
            g2d.setFont(UIConstants.INPUT_FONT);
            g2d.drawString(placeholder, 10, getHeight() / 2 + 5);
        }
    }
}