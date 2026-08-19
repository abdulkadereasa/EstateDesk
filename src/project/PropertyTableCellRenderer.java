package project;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Custom table cell renderer for professional styling with alternating row colors.
 */
public class PropertyTableCellRenderer extends DefaultTableCellRenderer {
    private static final Color ALTERNATE_ROW_COLOR = new Color(245, 245, 245);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (isSelected) {
            setBackground(UIConstants.PRIMARY_COLOR);
            setForeground(UIConstants.WHITE);
            setFont(UIConstants.LABEL_FONT.deriveFont(Font.BOLD));
        } else {
            if (row % 2 == 0) {
                setBackground(ALTERNATE_ROW_COLOR);
            } else {
                setBackground(UIConstants.WHITE);
            }
            setForeground(UIConstants.TEXT_COLOR);
            setFont(UIConstants.LABEL_FONT);
        }

        setHorizontalAlignment(JLabel.CENTER);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        return this;
    }
}