package project;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

/**
 * Custom combo box with modern styling.
 */
public class ModernComboBox<T> extends JComboBox<T> {
    public ModernComboBox(T[] items) {
        super(items);
        setFont(UIConstants.INPUT_FONT);
        setForeground(UIConstants.TEXT_COLOR);
        setBackground(UIConstants.WHITE);
        setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1));
        setPreferredSize(new Dimension(getPreferredSize().width, 35));
    }

    @Override
    public void updateUI() {
        super.updateUI();
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(UIConstants.INPUT_FONT);
                if (isSelected) {
                    setBackground(UIConstants.PRIMARY_COLOR);
                    setForeground(UIConstants.WHITE);
                } else {
                    setBackground(UIConstants.WHITE);
                    setForeground(UIConstants.TEXT_COLOR);
                }
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                return this;
            }
        });
    }
}