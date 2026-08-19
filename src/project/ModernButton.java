package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom button with modern styling and hover effects.
 */
public class ModernButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color pressedColor;
    private boolean isHovered = false;

    public ModernButton(String text, Color baseColor, Color hoverColor, Color pressedColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;

        setFont(UIConstants.BUTTON_FONT);
        setForeground(UIConstants.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 35));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color currentColor = isHovered ? hoverColor : baseColor;
        if (getModel().isPressed()) {
            currentColor = pressedColor;
        }

        g2d.setColor(currentColor);
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        // No border for modern look
    }
}