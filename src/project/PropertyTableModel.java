package project;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Table model for displaying properties in a JTable.
 * Columns: Name, Type, Size, Price, Rent, Interested
 */
public class PropertyTableModel extends AbstractTableModel {
    private final String[] columns = {"Name", "Type", "Size (sqm)", "Price ($)", "For Rent?", "Interested"};
    private List<Property> data = new ArrayList<>();

    public void setData(List<Property> properties) {
        this.data = new ArrayList<>(properties);
        fireTableDataChanged();
    }

    public Property getPropertyAt(int row) {
        if (row < 0 || row >= data.size()) return null;
        return data.get(row);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 2: return Double.class; // size
            case 3: return Double.class; // price
            case 4: return Boolean.class; // rent
            case 5: return Integer.class; // interested
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Property p = data.get(rowIndex);
        switch (columnIndex) {
            case 0: return p.getName();
            case 1: return p.getType();
            case 2: return p.getSize();
            case 3: return p.getPrice();
            case 4: return p.isRent();
            case 5: return p.getInterested();
            default: return "";
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false; // Table is read-only
    }
}