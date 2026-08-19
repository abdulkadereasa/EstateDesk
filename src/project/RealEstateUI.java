package project;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Professional Real Estate Manager GUI application.
 * Features modern styling, responsive layout, and intuitive UX.
 */
public class RealEstateUI extends JFrame {
    private final Manager manager;
    private final UserAccount currentUser;
    private final PropertyTableModel tableModel = new PropertyTableModel();
    private final JTable table = new JTable(tableModel);
    private final JPanel cardsPanel = new JPanel();
    private final JScrollPane cardsScroll = new JScrollPane(cardsPanel);
    private final JPanel favoritesPanel = new JPanel();
    private final JScrollPane favoritesScroll = new JScrollPane(favoritesPanel);

    // Filters
    private final ModernTextField searchNameField = new ModernTextField(12, "Search by name...");
    private final ModernTextField minPriceField = new ModernTextField(6, "Min...");
    private final ModernTextField maxPriceField = new ModernTextField(6, "Max...");
    private final ModernComboBox<String> typeCombo = new ModernComboBox<>(
            new String[]{"All", "House", "Apartment", "Commercial", "Farm", "Villa"}
    );
    private final ModernComboBox<String> rentCombo = new ModernComboBox<>(
            new String[]{"All", "Rent", "Sale"}
    );

    // Details and status
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel totalValue = new JLabel("0");
    private final JLabel rentValue = new JLabel("0");
    private final JLabel saleValue = new JLabel("0");
    private final JLabel averageValue = new JLabel("$0");

    // Undo support
    private Property lastDeleted = null;
    private ModernButton undoBtn;

    public RealEstateUI(Manager manager, UserAccount currentUser) {
        super("EstateDesk");
        this.manager = manager;
        this.currentUser = currentUser;

        setDefaultLookAndFeel();
        initUI();
        refreshTable();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 760));
        setSize(UIConstants.MAIN_WINDOW_WIDTH, UIConstants.MAIN_WINDOW_HEIGHT);
        setLocationRelativeTo(null);
    }

    private void setDefaultLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(UIConstants.LIGHT_BG);

        // ===== TOP PANEL =====
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(UIConstants.LIGHT_BG);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(createBrandHeader());
        topPanel.add(Box.createVerticalStrut(12));

        // Dashboard summary cards
        topPanel.add(createDashboardPanel());
        topPanel.add(Box.createVerticalStrut(12));

        // Toolbar
        JPanel toolbar = createToolbar();
        topPanel.add(toolbar);
        topPanel.add(Box.createVerticalStrut(10));

        // Filter panel
        JPanel filterPanel = createFilterPanel();
        topPanel.add(filterPanel);

        add(topPanel, BorderLayout.NORTH);

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(UIConstants.LIGHT_BG);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table setup
        styleTable();
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(UIConstants.WHITE);
        tableScroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1));

        // The dashboard already summarizes statistics and double-click opens full details.
        // Keep the admin table focused instead of repeating the same information in side panels.
        JPanel mainSplit = new JPanel(new BorderLayout());
        mainSplit.setOpaque(false);
        mainSplit.add(tableScroll, BorderLayout.CENTER);

        cardsPanel.setLayout(new GridLayout(0, 3, 16, 16));
        cardsPanel.setBackground(UIConstants.LIGHT_BG);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        cardsScroll.setBorder(null);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(18);
        cardsScroll.getViewport().setBackground(UIConstants.LIGHT_BG);

        favoritesPanel.setLayout(new GridLayout(0, 3, 16, 16));
        favoritesPanel.setBackground(UIConstants.LIGHT_BG);
        favoritesPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        favoritesScroll.setBorder(null);
        favoritesScroll.getVerticalScrollBar().setUnitIncrement(18);
        favoritesScroll.getViewport().setBackground(UIConstants.LIGHT_BG);

        JTabbedPane views = new JTabbedPane();
        views.setFont(UIConstants.HEADER_FONT);
        views.addTab("Browse Properties", cardsScroll);
        views.addTab("My Favorites", favoritesScroll);
        if (currentUser.isAdmin()) {
            views.addTab("Manage Listings", mainSplit);
            views.addTab("Inquiries", createInquiriesPanel());
        }
        centerPanel.add(views, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ===== BOTTOM PANEL =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UIConstants.DARK_BG);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel.setFont(UIConstants.LABEL_FONT);
        statusLabel.setForeground(UIConstants.WHITE);
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Double click -> full property details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onViewDetails();
                }
            }
        });
    }


    private JPanel createBrandHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(8, 6, 2, 6));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("EstateDesk");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIConstants.DARK_BG);
        JLabel subtitle = new JLabel(currentUser.isAdmin() ? "Manage listings and customer inquiries" : "Find and save the right property");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UIConstants.MUTED_TEXT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        account.setOpaque(false);
        account.add(new JLabel(currentUser.getUsername() + (currentUser.isAdmin() ? "  •  Administrator" : "")));
        JButton profileBtn = new JButton("Profile");
        profileBtn.addActionListener(e -> showProfileDialog());
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        account.add(profileBtn);
        account.add(logoutBtn);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        panel.setPreferredSize(new Dimension(0, 88));
        panel.add(createMetricCard("TOTAL PROPERTIES", totalValue, UIConstants.PRIMARY_COLOR));
        panel.add(createMetricCard("FOR RENT", rentValue, UIConstants.ACCENT_COLOR));
        panel.add(createMetricCard("FOR SALE", saleValue, UIConstants.SUCCESS_COLOR));
        panel.add(createMetricCard("AVERAGE PRICE", averageValue, UIConstants.WARNING_COLOR));
        return panel;
    }

    private JPanel createMetricCard(String labelText, JLabel valueLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(UIConstants.WHITE, UIConstants.CARD_BORDER, 1);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(13, 16, 12, 14)));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(UIConstants.MUTED_TEXT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(UIConstants.DARK_BG);
        card.add(label, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void updateDashboard() {
        PropertyStatistics stats = manager.getStatistics();
        totalValue.setText(String.valueOf(stats.getTotalProperties()));
        rentValue.setText(String.valueOf(stats.getRentCount()));
        saleValue.setText(String.valueOf(stats.getSaleCount()));
        averageValue.setText(String.format("$%,.0f", stats.getAveragePrice()));
    }

    private JPanel createToolbar() {
        RoundedPanel toolbar = new RoundedPanel(UIConstants.WHITE, UIConstants.BORDER_COLOR, 1);
        toolbar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setPreferredSize(new Dimension(0, 50));

        ModernButton addBtn = new ModernButton("Add Property", UIConstants.SUCCESS_COLOR,
                new Color(46, 204, 113), new Color(39, 174, 96));
        ModernButton editBtn = new ModernButton("Edit Selected", UIConstants.PRIMARY_COLOR,
                UIConstants.SECONDARY_COLOR, new Color(41, 128, 185));
        ModernButton deleteBtn = new ModernButton("Delete", UIConstants.DANGER_COLOR,
                new Color(236, 112, 86), new Color(231, 76, 60));
        undoBtn = new ModernButton("Undo Delete", UIConstants.WARNING_COLOR,
                new Color(245, 183, 0), new Color(241, 196, 15));
        ModernButton refreshBtn = new ModernButton("Reset View", UIConstants.ACCENT_COLOR,
                new Color(52, 211, 153), new Color(26, 188, 156));
        ModernButton exportBtn = new ModernButton("Export CSV", UIConstants.PRIMARY_COLOR,
                UIConstants.SECONDARY_COLOR, new Color(41, 128, 185));
        ModernButton backupBtn = new ModernButton("Backup", UIConstants.ACCENT_COLOR,
                new Color(52, 211, 153), new Color(26, 188, 156));

        if (currentUser.isAdmin()) {
            toolbar.add(addBtn);
            toolbar.add(editBtn);
            toolbar.add(deleteBtn);
            toolbar.add(undoBtn);
            toolbar.add(exportBtn);
            toolbar.add(backupBtn);
            toolbar.add(new JSeparator(JSeparator.VERTICAL));
        }
        toolbar.add(refreshBtn);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        undoBtn.addActionListener(e -> onUndo());
        refreshBtn.addActionListener(e -> {
            clearFilters();
            refreshTable();
        });
        exportBtn.addActionListener(e -> exportPropertiesCsv());
        backupBtn.addActionListener(e -> createBackup());

        updateUndoButton();
        return toolbar;
    }

    private JPanel createFilterPanel() {
        RoundedPanel filterPanel = new RoundedPanel(UIConstants.WHITE, UIConstants.BORDER_COLOR, 1);
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setPreferredSize(new Dimension(0, 60));

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchNameField);

        filterPanel.add(new JLabel("Price:"));
        filterPanel.add(minPriceField);
        filterPanel.add(new JLabel("to"));
        filterPanel.add(maxPriceField);

        filterPanel.add(new JLabel("Type:"));
        filterPanel.add(typeCombo);

        filterPanel.add(new JLabel("Listing:"));
        filterPanel.add(rentCombo);

        ModernButton applyBtn = new ModernButton("Apply Filters", UIConstants.PRIMARY_COLOR,
                UIConstants.SECONDARY_COLOR, new Color(41, 128, 185));
        ModernButton clearBtn = new ModernButton("Clear Filters", UIConstants.ACCENT_COLOR,
                new Color(52, 211, 153), new Color(26, 188, 156));

        applyBtn.addActionListener(e -> applyFilters());
        clearBtn.addActionListener(e -> {
            clearFilters();
            refreshTable();
        });

        filterPanel.add(applyBtn);
        filterPanel.add(clearBtn);

        return filterPanel;
    }

    private void styleTable() {
        table.setFont(UIConstants.LABEL_FONT);
        table.setRowHeight(34);
        table.setGridColor(UIConstants.TABLE_GRID);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(UIConstants.PRIMARY_COLOR);
        table.setSelectionForeground(UIConstants.WHITE);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(UIConstants.WHITE);
        table.setForeground(UIConstants.TEXT_COLOR);

        // Apply custom cell renderer for alternating row colors
        PropertyTableCellRenderer renderer = new PropertyTableCellRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(UIConstants.HEADER_FONT);
        header.setBackground(UIConstants.DARK_BG);
        header.setForeground(UIConstants.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(UIConstants.DARK_BG);
                setForeground(UIConstants.WHITE);
                setHorizontalAlignment(JLabel.CENTER);
                setFont(UIConstants.HEADER_FONT);
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                return this;
            }
        };

        header.setDefaultRenderer(headerRenderer);
    }

    private void onAdd() {
        AddPropertyDialog dlg = new AddPropertyDialog(this);
        dlg.setVisible(true);

        if (dlg.wasConfirmed()) {
            Property p = dlg.getCreatedProperty();
            try {
                manager.addProperty(p);
                saveData();
                refreshTable();
                selectPropertyByName(p.getName());
                statusLabel.setText("✓ Successfully added: " + p.getName());
                showNotification("Property Added", p.getName() + " has been added successfully.", 3000);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,
                    "Failed to add property:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void onViewDetails() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        Property p = tableModel.getPropertyAt(modelRow);
        if (p != null) new PropertyDetailsDialog(this, p).setVisible(true);
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a property to edit.",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        Property p = tableModel.getPropertyAt(modelRow);

        EditPropertyDialog dlg = new EditPropertyDialog(this, p);
        dlg.setVisible(true);

        if (dlg.wasConfirmed()) {
            saveData();
            refreshTable();
            selectPropertyByName(p.getName());
            statusLabel.setText("Updated: " + p.getName());
            showNotification("Property Updated", p.getName() + " has been updated.", 3000);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a property to delete.",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        Property p = tableModel.getPropertyAt(modelRow);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete '" + p.getName() + "'?\nThis action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        Property removed = manager.deleteProperty(p.getName());
        if (removed != null) {
            lastDeleted = removed;
            saveData();
            refreshTable();
            statusLabel.setText("Deleted: " + p.getName() + " — Undo is available");
            showNotification("Property Deleted", p.getName() + " has been deleted.", 3000);
        } else {
            JOptionPane.showMessageDialog(this,
                "Failed to delete property.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }

        updateUndoButton();
    }

    private void onUndo() {
        if (lastDeleted == null) {
            JOptionPane.showMessageDialog(this,
                "Nothing to undo.",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            manager.addProperty(lastDeleted);
            statusLabel.setText("Restored: " + lastDeleted.getName());
            lastDeleted = null;
            saveData();
            refreshTable();
            showNotification("Undo Successful", "Property has been restored.", 3000);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                "Cannot restore property:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }

        updateUndoButton();
    }

    private void refreshTable() {
        List<Property> all = manager.getAllProperties();
        tableModel.setData(all);
        rebuildCards(all);
        rebuildFavorites(all);
        table.clearSelection();
        statusLabel.setText(all.size() + (all.size() == 1 ? " property" : " properties") + " available");
        updateDashboard();
    }

    private void applyFilters() {
        Double min = null;
        Double max = null;

        String minText = minPriceField.getText().trim();
        String maxText = maxPriceField.getText().trim();
        String nameQuery = searchNameField.getText().trim().toLowerCase();

        try {
            if (!minText.isEmpty()) min = Double.parseDouble(minText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid minimum price.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (!maxText.isEmpty()) max = Double.parseDouble(maxText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid maximum price.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String type = (String) typeCombo.getSelectedItem();
        String rent = (String) rentCombo.getSelectedItem();

        List<Property> results = manager.searchByCriteria(min, max, type, rent);

        if (!nameQuery.isEmpty()) {
            results = results.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(nameQuery))
                    .collect(Collectors.toList());
        }

        tableModel.setData(results);
        rebuildCards(results);
        table.clearSelection();
        statusLabel.setText("Filtered: " + results.size() + " properties");
    }

    private void rebuildCards(List<Property> properties) {
        cardsPanel.removeAll();
        if (properties.isEmpty()) {
            JLabel empty = new JLabel("No properties match your filters.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            empty.setForeground(UIConstants.MUTED_TEXT);
            cardsPanel.add(empty);
        } else {
            for (Property p : properties) cardsPanel.add(createPropertyCard(p));
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }


    private void rebuildFavorites(List<Property> properties) {
        favoritesPanel.removeAll();
        List<Property> favorites = properties.stream().filter(p -> currentUser.isFavorite(propertyKey(p))).collect(Collectors.toList());
        if (favorites.isEmpty()) {
            JLabel empty = new JLabel("No saved properties yet. Use Save on any listing to keep it here.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            empty.setForeground(UIConstants.MUTED_TEXT);
            favoritesPanel.add(empty);
        } else {
            for (Property p : favorites) favoritesPanel.add(createPropertyCard(p));
        }
        favoritesPanel.revalidate();
        favoritesPanel.repaint();
    }

    private String propertyKey(Property p) { return p.getType() + "|" + p.getName(); }

    private void toggleFavorite(Property p) {
        String key = propertyKey(p);
        boolean next = !currentUser.isFavorite(key);
        currentUser.setFavorite(key, next);
        UserStorage.saveAccount(currentUser);
        refreshTable();
        statusLabel.setText(next ? "Saved to your favorites: " + p.getName() : "Removed from your favorites: " + p.getName());
    }

    private void registerInterest(Property p) {
        String key = propertyKey(p);
        if (currentUser.isInterested(key)) {
            JOptionPane.showMessageDialog(this, "You already sent an inquiry for this property.", "Already Interested", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JTextField name = new JTextField(); JTextField email = new JTextField(); JTextField phone = new JTextField();
        JTextArea message = new JTextArea(4, 28); message.setLineWrap(true); message.setWrapStyleWord(true);
        JPanel form = new JPanel(new GridLayout(0,1,4,4));
        form.add(new JLabel("Full name:")); form.add(name); form.add(new JLabel("Email:")); form.add(email); form.add(new JLabel("Phone:")); form.add(phone); form.add(new JLabel("Message:")); form.add(new JScrollPane(message));
        int result = JOptionPane.showConfirmDialog(this, form, "Contact about " + p.getName(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty() || email.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this,"Name and email are required.","Missing Details",JOptionPane.WARNING_MESSAGE); return; }
        if (!p.addInterested(1)) { JOptionPane.showMessageDialog(this,"This property has reached its interest limit.","Interest Limit",JOptionPane.WARNING_MESSAGE); return; }
        InquiryStorage.add(new Inquiry(currentUser.getUsername(), key, p.getName(), name.getText().trim(), email.getText().trim(), phone.getText().trim(), message.getText().trim()));
        currentUser.setInterested(key, true); UserStorage.saveAccount(currentUser); saveData(); refreshTable();
        JOptionPane.showMessageDialog(this,"Your inquiry was sent. The administrator can now view your contact details.","Inquiry Sent",JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel createInquiriesPanel() {
        String[] cols={"Date","Property","User","Name","Email","Phone","Message"};
        java.util.List<Inquiry> qs=InquiryStorage.load();
        javax.swing.table.DefaultTableModel model=new javax.swing.table.DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        for(Inquiry q:qs) model.addRow(new Object[]{q.getCreatedAt(),q.getPropertyName(),q.getUsername(),q.getFullName(),q.getEmail(),q.getPhone(),q.getMessage()});
        JTable t=new JTable(model); t.setAutoCreateRowSorter(true); t.setRowHeight(26); t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton delete=new JButton("Delete Selected Inquiry");
        delete.addActionListener(e->{ int vr=t.getSelectedRow(); if(vr<0){JOptionPane.showMessageDialog(this,"Select an inquiry first.");return;} int r=t.convertRowIndexToModel(vr); Inquiry q=qs.get(r); int ok=JOptionPane.showConfirmDialog(this,"Delete inquiry from " + q.getFullName() + " about " + q.getPropertyName() + "?","Delete Inquiry",JOptionPane.YES_NO_OPTION); if(ok==JOptionPane.YES_OPTION){qs.remove(r); InquiryStorage.save(qs); model.removeRow(r); statusLabel.setText("Inquiry deleted");}});
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.add(delete);
        JPanel panel=new JPanel(new BorderLayout()); panel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12)); panel.add(new JScrollPane(t),BorderLayout.CENTER); panel.add(actions,BorderLayout.SOUTH); return panel;
    }

    private void exportPropertiesCsv() {
        JFileChooser chooser=new JFileChooser(); chooser.setSelectedFile(new java.io.File("properties.csv"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        try { BackupManager.exportPropertiesCsv(chooser.getSelectedFile().toPath(), manager.getAllProperties()); JOptionPane.showMessageDialog(this,"Property list exported successfully.","Export Complete",JOptionPane.INFORMATION_MESSAGE); }
        catch(Exception ex){ JOptionPane.showMessageDialog(this,"Could not export: " + ex.getMessage(),"Export Error",JOptionPane.ERROR_MESSAGE); }
    }

    private void createBackup() {
        JFileChooser chooser=new JFileChooser(); chooser.setSelectedFile(new java.io.File("EstateDesk-backup.zip"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        try { BackupManager.createBackup(chooser.getSelectedFile().toPath()); JOptionPane.showMessageDialog(this,"Backup created. It includes EstateDesk data and managed photos.","Backup Complete",JOptionPane.INFORMATION_MESSAGE); }
        catch(Exception ex){ JOptionPane.showMessageDialog(this,"Could not create backup: " + ex.getMessage(),"Backup Error",JOptionPane.ERROR_MESSAGE); }
    }

    private JPanel createPropertyCard(Property p) {
        RoundedPanel card = new RoundedPanel(UIConstants.WHITE, UIConstants.CARD_BORDER, 1);
        card.setLayout(new BorderLayout(0, 0));
        card.setPreferredSize(new Dimension(320, 365));

        JLabel photo = new JLabel("No photo", SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(320, 185));
        photo.setOpaque(true);
        photo.setBackground(new Color(235, 239, 243));
        photo.setForeground(UIConstants.MUTED_TEXT);
        String path = p.getImagePath();
        if (path != null && !path.isEmpty()) {
            ImageIcon icon = new ImageIcon(path);
            if (icon.getIconWidth() > 0) {
                Image img = icon.getImage().getScaledInstance(360, 190, Image.SCALE_SMOOTH);
                photo.setIcon(new ImageIcon(img));
                photo.setText("");
            }
        }
        card.add(photo, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(UIConstants.DARK_BG);
        JLabel price = new JLabel(String.format("$%,.0f", p.getPrice()));
        price.setFont(new Font("Segoe UI", Font.BOLD, 20));
        price.setForeground(UIConstants.PRIMARY_COLOR);
        String loc = p.getAddress().isEmpty() ? "Location not provided" : p.getAddress();
        JLabel address = new JLabel(loc);
        address.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        address.setForeground(UIConstants.MUTED_TEXT);
        JLabel meta = new JLabel(p.getType() + "  •  " + String.format("%.0f sqm", p.getSize()) + "  •  " + (p.isRent() ? "FOR RENT" : "FOR SALE"));
        meta.setFont(new Font("Segoe UI", Font.BOLD, 11));
        meta.setForeground(p.isRent() ? UIConstants.ACCENT_DARK : UIConstants.SUCCESS_COLOR);
        body.add(name); body.add(Box.createVerticalStrut(5)); body.add(price);
        body.add(Box.createVerticalStrut(5)); body.add(address); body.add(Box.createVerticalStrut(8)); body.add(meta);
        card.add(body, BorderLayout.CENTER);

        JButton view = new JButton("View Details");
        JButton favorite = new JButton(currentUser.isFavorite(propertyKey(p)) ? "Saved" : "Save");
        JButton interest = new JButton(currentUser.isInterested(propertyKey(p)) ? "Inquiry Sent" : "Contact Agent");
        interest.setEnabled(!currentUser.isInterested(propertyKey(p)));
        for (JButton b : new JButton[]{view, favorite, interest}) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        view.addActionListener(e -> new PropertyDetailsDialog(this, p).setVisible(true));
        favorite.addActionListener(e -> toggleFavorite(p));
        interest.addActionListener(e -> registerInterest(p));
        JPanel action = new JPanel(new GridLayout(1, 3, 8, 0));
        action.setOpaque(false);
        action.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));
        action.add(view);
        action.add(favorite);
        action.add(interest);
        card.add(action, BorderLayout.SOUTH);
        return card;
    }

    private void clearFilters() {
        searchNameField.setText("");
        minPriceField.setText("");
        maxPriceField.setText("");
        typeCombo.setSelectedIndex(0);
        rentCombo.setSelectedIndex(0);
    }

    private void selectPropertyByName(String name) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Property p = tableModel.getPropertyAt(i);
            if (p != null && p.getName().equals(name)) {
                int viewRow = table.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                }
                return;
            }
        }
    }

    private void updateUndoButton() {
        if (undoBtn != null) {
            undoBtn.setEnabled(lastDeleted != null);
        }
    }

    private void saveData() {
        try {
            PropertyStorage.save(manager.getAllProperties());
        } catch (Exception ex) {
            statusLabel.setText("Warning: could not save data: " + ex.getMessage());
        }
    }

    private void showNotification(String title, String message, int duration) {
        // Notification will show in status bar
        // You can enhance this with a popup notification later
    }
    private void showProfileDialog() {
        JPasswordField newPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Username: " + currentUser.getUsername()));
        form.add(new JLabel("Role: " + (currentUser.isAdmin() ? "Administrator" : "User")));
        form.add(new JLabel("New password (leave blank to keep current):"));
        form.add(newPassword);
        form.add(new JLabel("Confirm new password:"));
        form.add(confirmPassword);
        int result = JOptionPane.showConfirmDialog(this, form, "My Profile", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        String a = new String(newPassword.getPassword());
        String b = new String(confirmPassword.getPassword());
        if (a.isEmpty()) return;
        if (a.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password must contain at least 8 characters.", "Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!a.equals(b)) {
            JOptionPane.showMessageDialog(this, "The passwords do not match.", "Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        currentUser.setPassword(a);
        UserStorage.saveAccount(currentUser);
        JOptionPane.showMessageDialog(this, "Password updated successfully.", "Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this, "Log out and switch user?", "Logout", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        UserStorage.saveAccount(currentUser);
        dispose();
        LoginDialog login = new LoginDialog(null);
        login.setVisible(true);
        UserAccount user = login.getAuthenticatedUser();
        if (user == null) {
            System.exit(0);
            return;
        }
        RealEstateUI ui = new RealEstateUI(manager, user);
        ui.setVisible(true);
    }

}