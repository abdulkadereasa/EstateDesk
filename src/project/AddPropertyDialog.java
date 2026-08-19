package project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AddPropertyDialog extends JDialog {

    private boolean confirmed = false;
    private Property createdProperty = null;

    // Basic fields
    private final ModernTextField nameField =
            new ModernTextField(20, "Property name");

    private final ModernTextField sizeField =
            new ModernTextField(10, "Size in sqm");

    private final ModernTextField priceField =
            new ModernTextField(10, "Price");

    private final ModernTextField addressField =
            new ModernTextField(22, "Street, city, area");

    private final JTextArea descriptionArea =
            new JTextArea(4, 24);

    private final ModernTextField imageField =
            new ModernTextField(20, "Optional image file");

    private final JCheckBox rentCheck =
            new JCheckBox("Property is for rent");

    // Property type
    private final ModernComboBox<String> typeCombo =
            new ModernComboBox<>(
                    new String[]{
                            "House",
                            "Apartment",
                            "Commercial",
                            "Farm",
                            "Villa"
                    }
            );

    // Type-specific fields
    private final ModernTextField bedroomsField =
            new ModernTextField(6, "");

    private final ModernTextField bathroomsField =
            new ModernTextField(6, "");

    private final ModernTextField floorsField =
            new ModernTextField(6, "");

    private final ModernTextField livingRoomsField =
            new ModernTextField(6, "");

    private final ModernTextField kitchensField =
            new ModernTextField(6, "");

    private final ModernTextField roomsField =
            new ModernTextField(6, "");

    private final ModernTextField facadeField =
            new ModernTextField(6, "");

    private final JCheckBox farmhouseCheck =
            new JCheckBox("Property has a farmhouse");

    private final ModernTextField barnsField =
            new ModernTextField(6, "");

    // Dynamic type-specific area
    private final JPanel typeFieldsPanel =
            new JPanel(new GridBagLayout());

    public AddPropertyDialog(Frame owner) {

        super(owner, "Add Property", true);

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        init();

        pack();

        /*
         * Prevent the dialog from becoming taller than
         * the user's screen.
         */
        Dimension screen =
                Toolkit.getDefaultToolkit().getScreenSize();

        int width =
                Math.min(760, screen.width - 80);

        int height =
                Math.min(760, screen.height - 120);

        setSize(width, height);

        setMinimumSize(
                new Dimension(620, 520)
        );

        setResizable(true);

        setLocationRelativeTo(owner);
    }

    private void init() {

        setLayout(new BorderLayout());

        getContentPane().setBackground(
                UIConstants.LIGHT_BG
        );

        add(createHeader(), BorderLayout.NORTH);
        add(createScrollableForm(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        updateTypeFields();

        typeCombo.addActionListener(
                e -> updateTypeFields()
        );
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private JPanel createHeader() {

        JPanel header =
                new RoundedPanel(
                        UIConstants.PRIMARY_COLOR
                );

        header.setLayout(
                new BorderLayout()
        );

        header.setBorder(
                new EmptyBorder(
                        15,
                        20,
                        15,
                        20
                )
        );

        header.setPreferredSize(
                new Dimension(0, 65)
        );

        JLabel title =
                new JLabel("Add New Property");

        title.setFont(
                UIConstants.TITLE_FONT
        );

        title.setForeground(
                UIConstants.WHITE
        );

        JLabel subtitle =
                new JLabel(
                        "Enter the listing information below"
                );

        subtitle.setForeground(
                new Color(225, 230, 240)
        );

        JPanel text =
                new JPanel(
                        new GridLayout(2, 1, 0, 2)
                );

        text.setOpaque(false);

        text.add(title);
        text.add(subtitle);

        header.add(
                text,
                BorderLayout.WEST
        );

        return header;
    }

    // --------------------------------------------------
    // SCROLLABLE FORM
    // --------------------------------------------------

    private JScrollPane createScrollableForm() {

        JPanel form =
                new JPanel(
                        new GridBagLayout()
                );

        form.setBackground(
                UIConstants.LIGHT_BG
        );

        form.setBorder(
                new EmptyBorder(
                        20,
                        25,
                        20,
                        25
                )
        );

        GridBagConstraints c =
                createConstraints();

        int row = 0;

        /*
         * BASIC INFORMATION
         */

        addSectionTitle(
                form,
                c,
                row++,
                "Property Information"
        );

        addFullRow(
                form,
                c,
                row++,
                "Property Type",
                typeCombo
        );

        addFullRow(
                form,
                c,
                row++,
                "Property Name",
                nameField
        );

        /*
         * Size and Price on one row
         */

        c.gridy = row++;
        c.gridwidth = 1;

        c.gridx = 0;
        c.weightx = 0;
        form.add(
                createLabel("Size (sqm)"),
                c
        );

        c.gridx = 1;
        c.weightx = 0.5;
        form.add(
                sizeField,
                c
        );

        c.gridx = 2;
        c.weightx = 0;
        form.add(
                createLabel("Price ($)"),
                c
        );

        c.gridx = 3;
        c.weightx = 0.5;
        form.add(
                priceField,
                c
        );

        addFullRow(
                form,
                c,
                row++,
                "Address / Location",
                addressField
        );

        /*
         * Description
         */

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(
                UIConstants.INPUT_FONT
        );

        descriptionArea.setBorder(
                new EmptyBorder(
                        6,
                        6,
                        6,
                        6
                )
        );

        JScrollPane descriptionScroll =
                new JScrollPane(
                        descriptionArea
                );

        descriptionScroll.setPreferredSize(
                new Dimension(400, 90)
        );

        addFullRow(
                form,
                c,
                row++,
                "Description",
                descriptionScroll
        );

        /*
         * Photo
         */

        JPanel imageRow =
                new JPanel(
                        new BorderLayout(
                                8,
                                0
                        )
                );

        imageRow.setOpaque(false);

        JButton browseButton =
                new JButton(
                        "Choose Photo"
                );

        browseButton.addActionListener(
                e -> chooseImage()
        );

        imageRow.add(
                imageField,
                BorderLayout.CENTER
        );

        imageRow.add(
                browseButton,
                BorderLayout.EAST
        );

        addFullRow(
                form,
                c,
                row++,
                "Property Photo",
                imageRow
        );

        /*
         * Rent / Sale
         */

        rentCheck.setFont(
                UIConstants.LABEL_FONT
        );

        rentCheck.setBackground(
                UIConstants.LIGHT_BG
        );

        c.gridy = row++;
        c.gridx = 1;
        c.gridwidth = 3;
        c.weightx = 1;

        form.add(
                rentCheck,
                c
        );

        /*
         * TYPE SPECIFIC DETAILS
         */

        addSectionTitle(
                form,
                c,
                row++,
                "Property Details"
        );

        typeFieldsPanel.setOpaque(false);

        c.gridy = row++;
        c.gridx = 0;
        c.gridwidth = 4;
        c.weightx = 1;

        form.add(
                typeFieldsPanel,
                c
        );

        /*
         * Push everything to the top.
         */

        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 4;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;

        form.add(
                Box.createVerticalGlue(),
                c
        );

        JScrollPane scroll =
                new JScrollPane(form);

        scroll.setBorder(null);

        scroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        scroll.getViewport()
                .setBackground(
                        UIConstants.LIGHT_BG
                );

        return scroll;
    }

    // --------------------------------------------------
    // FIXED BUTTON PANEL
    // --------------------------------------------------

    private JPanel createButtonPanel() {

        JPanel panel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                12
                        )
                );

        panel.setBackground(
                UIConstants.WHITE
        );

        panel.setBorder(
                BorderFactory.createMatteBorder(
                        1,
                        0,
                        0,
                        0,
                        UIConstants.BORDER_COLOR
                )
        );

        ModernButton cancelButton =
                new ModernButton(
                        "Cancel",
                        UIConstants.DANGER_COLOR,
                        new Color(
                                236,
                                112,
                                86
                        ),
                        new Color(
                                231,
                                76,
                                60
                        )
                );

        ModernButton addButton =
                new ModernButton(
                        "Add Property",
                        UIConstants.SUCCESS_COLOR,
                        new Color(
                                46,
                                204,
                                113
                        ),
                        new Color(
                                39,
                                174,
                                96
                        )
                );

        cancelButton.addActionListener(
                e -> {
                    confirmed = false;
                    createdProperty = null;
                    dispose();
                }
        );

        addButton.addActionListener(
                e -> {

                    if (createPropertyFromFields()) {

                        confirmed = true;

                        dispose();
                    }
                }
        );

        panel.add(cancelButton);
        panel.add(addButton);

        getRootPane()
                .setDefaultButton(addButton);

        return panel;
    }

    // --------------------------------------------------
    // DYNAMIC PROPERTY TYPE FIELDS
    // --------------------------------------------------

    private void updateTypeFields() {

        typeFieldsPanel.removeAll();

        GridBagConstraints c =
                createConstraints();

        c.insets =
                new Insets(
                        6,
                        6,
                        6,
                        6
                );

        String type =
                (String)
                        typeCombo.getSelectedItem();

        int row = 0;

        if ("House".equals(type)) {

            addTypePair(
                    c,
                    row++,
                    "Bedrooms",
                    bedroomsField,
                    "Bathrooms",
                    bathroomsField
            );

            addTypePair(
                    c,
                    row++,
                    "Floors",
                    floorsField,
                    "Living Rooms",
                    livingRoomsField
            );

        } else if ("Apartment".equals(type)) {

            addTypePair(
                    c,
                    row++,
                    "Bedrooms",
                    bedroomsField,
                    "Bathrooms",
                    bathroomsField
            );

        } else if ("Commercial".equals(type)) {

            addTypePair(
                    c,
                    row++,
                    "Rooms",
                    roomsField,
                    "Facade (m)",
                    facadeField
            );

        } else if ("Farm".equals(type)) {

            farmhouseCheck.setFont(
                    UIConstants.LABEL_FONT
            );

            farmhouseCheck.setBackground(
                    UIConstants.LIGHT_BG
            );

            c.gridx = 0;
            c.gridy = row;
            c.gridwidth = 2;

            typeFieldsPanel.add(
                    farmhouseCheck,
                    c
            );

            c.gridx = 2;
            c.gridwidth = 1;

            typeFieldsPanel.add(
                    createLabel("Barns"),
                    c
            );

            c.gridx = 3;

            typeFieldsPanel.add(
                    barnsField,
                    c
            );

        } else if ("Villa".equals(type)) {

            addTypePair(
                    c,
                    row++,
                    "Bedrooms",
                    bedroomsField,
                    "Bathrooms",
                    bathroomsField
            );

            addTypePair(
                    c,
                    row++,
                    "Floors",
                    floorsField,
                    "Living Rooms",
                    livingRoomsField
            );

            addTypePair(
                    c,
                    row,
                    "Kitchens",
                    kitchensField,
                    "",
                    new JLabel("")
            );
        }

        typeFieldsPanel.revalidate();
        typeFieldsPanel.repaint();
    }

    private void addTypePair(
            GridBagConstraints c,
            int row,
            String label1,
            Component field1,
            String label2,
            Component field2
    ) {

        c.gridy = row;
        c.gridwidth = 1;

        c.gridx = 0;
        c.weightx = 0;

        typeFieldsPanel.add(
                createLabel(label1),
                c
        );

        c.gridx = 1;
        c.weightx = 0.5;

        typeFieldsPanel.add(
                field1,
                c
        );

        if (
                label2 != null &&
                !label2.isEmpty()
        ) {

            c.gridx = 2;
            c.weightx = 0;

            typeFieldsPanel.add(
                    createLabel(label2),
                    c
            );

            c.gridx = 3;
            c.weightx = 0.5;

            typeFieldsPanel.add(
                    field2,
                    c
            );
        }
    }

    // --------------------------------------------------
    // FORM HELPERS
    // --------------------------------------------------

    private GridBagConstraints createConstraints() {

        GridBagConstraints c =
                new GridBagConstraints();

        c.insets =
                new Insets(
                        8,
                        8,
                        8,
                        8
                );

        c.anchor =
                GridBagConstraints.WEST;

        c.fill =
                GridBagConstraints.HORIZONTAL;

        return c;
    }

    private void addSectionTitle(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String text
    ) {

        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 4;
        c.weightx = 1;

        JPanel section =
                new JPanel(
                        new BorderLayout(
                                0,
                                5
                        )
                );

        section.setOpaque(false);

        JLabel label =
                new JLabel(text);

        label.setFont(
                UIConstants.HEADER_FONT
        );

        label.setForeground(
                UIConstants.TEXT_COLOR
        );

        section.add(
                label,
                BorderLayout.NORTH
        );

        section.add(
                new JSeparator(),
                BorderLayout.SOUTH
        );

        panel.add(
                section,
                c
        );
    }

    private void addFullRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String label,
            Component component
    ) {

        c.gridy = row;

        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;

        panel.add(
                createLabel(label),
                c
        );

        c.gridx = 1;
        c.gridwidth = 3;
        c.weightx = 1;

        panel.add(
                component,
                c
        );
    }

    private JLabel createLabel(
            String text
    ) {

        JLabel label =
                new JLabel(text);

        label.setFont(
                UIConstants.LABEL_FONT
        );

        label.setForeground(
                UIConstants.TEXT_COLOR
        );

        return label;
    }

    // --------------------------------------------------
    // IMAGE PICKER
    // --------------------------------------------------

    private void chooseImage() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setDialogTitle(
                "Choose Property Photo"
        );

        int result =
                chooser.showOpenDialog(this);

        if (
                result ==
                JFileChooser.APPROVE_OPTION
        ) {

            imageField.setText(
                    chooser
                            .getSelectedFile()
                            .getAbsolutePath()
            );
        }
    }

    // --------------------------------------------------
    // PROPERTY CREATION
    // --------------------------------------------------

    private boolean createPropertyFromFields() {

        String name =
                nameField
                        .getText()
                        .trim();

        if (name.isEmpty()) {

            showError(
                    "Property name is required."
            );

            nameField.requestFocus();

            return false;
        }

        double size;

        try {

            size =
                    Double.parseDouble(
                            sizeField
                                    .getText()
                                    .trim()
                    );

            if (size <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            showError(
                    "Size must be a positive number."
            );

            sizeField.requestFocus();

            return false;
        }

        double price = 0.0;

        try {

            String value =
                    priceField
                            .getText()
                            .trim();

            if (!value.isEmpty()) {

                price =
                        Double.parseDouble(
                                value
                        );

                if (price < 0) {
                    throw new NumberFormatException();
                }
            }

        } catch (NumberFormatException ex) {

            showError(
                    "Price must be zero or a positive number."
            );

            priceField.requestFocus();

            return false;
        }

        boolean rent =
                rentCheck.isSelected();

        String type =
                (String)
                        typeCombo.getSelectedItem();

        try {

            switch (type) {

                case "House": {

                    int beds =
                            parseIntField(
                                    bedroomsField,
                                    1
                            );

                    int baths =
                            parseIntField(
                                    bathroomsField,
                                    1
                            );

                    int floors =
                            parseIntField(
                                    floorsField,
                                    1
                            );

                    int living =
                            parseIntField(
                                    livingRoomsField,
                                    1
                            );

                    Property property =
                            new HouseCreator(
                                    name,
                                    size,
                                    beds,
                                    baths,
                                    floors,
                                    living
                            ).createProperty();

                    property.setPrice(price);
                    property.setRent(rent);

                    createdProperty = property;

                    break;
                }

                case "Apartment": {

                    int beds =
                            parseIntField(
                                    bedroomsField,
                                    1
                            );

                    int baths =
                            parseIntField(
                                    bathroomsField,
                                    1
                            );

                    Property property =
                            new ApartmentCreator(
                                    name,
                                    size,
                                    beds,
                                    baths
                            ).createProperty();

                    property.setPrice(price);
                    property.setRent(rent);

                    createdProperty = property;

                    break;
                }

                case "Commercial": {

                    int rooms =
                            parseIntField(
                                    roomsField,
                                    1
                            );

                    double facade =
                            parseDoubleField(
                                    facadeField,
                                    1.0
                            );

                    Property property =
                            new CommercialCreator(
                                    name,
                                    size,
                                    rooms,
                                    facade
                            ).createProperty();

                    property.setPrice(price);
                    property.setRent(rent);

                    createdProperty = property;

                    break;
                }

                case "Farm": {

                    boolean farmhouse =
                            farmhouseCheck.isSelected();

                    int barns =
                            parseIntField(
                                    barnsField,
                                    0
                            );

                    Property property =
                            new FarmCreator(
                                    name,
                                    size,
                                    farmhouse,
                                    barns
                            ).createProperty();

                    property.setPrice(price);
                    property.setRent(rent);

                    createdProperty = property;

                    break;
                }

                case "Villa": {

                    int beds =
                            parseIntField(
                                    bedroomsField,
                                    1
                            );

                    int baths =
                            parseIntField(
                                    bathroomsField,
                                    1
                            );

                    int floors =
                            parseIntField(
                                    floorsField,
                                    1
                            );

                    int living =
                            parseIntField(
                                    livingRoomsField,
                                    1
                            );

                    int kitchens =
                            parseIntField(
                                    kitchensField,
                                    1
                            );

                    Property property =
                            new VillaCreator(
                                    name,
                                    size,
                                    beds,
                                    baths,
                                    floors,
                                    living,
                                    kitchens
                            ).createProperty();

                    property.setPrice(price);
                    property.setRent(rent);

                    createdProperty = property;

                    break;
                }

                default:

                    showError(
                            "Please select a valid property type."
                    );

                    return false;
            }

        } catch (IllegalArgumentException ex) {

            showError(
                    "Please check the property details. " +
                    ex.getMessage()
            );

            return false;
        }

        if (createdProperty == null) {

            showError(
                    "Could not create the property."
            );

            return false;
        }

        createdProperty.setAddress(
                addressField
                        .getText()
                        .trim()
        );

        createdProperty.setDescription(
                descriptionArea
                        .getText()
                        .trim()
        );

        try {

            createdProperty.setImagePath(
                    AssetStorage.importPhoto(
                            imageField
                                    .getText()
                                    .trim()
                    )
            );

        } catch (Exception ex) {

            showError(
                    "The property was created, but the photo could not be imported: "
                    + ex.getMessage()
            );

            return false;
        }

        return true;
    }

    // --------------------------------------------------
    // VALIDATION HELPERS
    // --------------------------------------------------

    private int parseIntField(
            JTextField field,
            int defaultValue
    ) {

        String value =
                field
                        .getText()
                        .trim();

        if (value.isEmpty()) {
            return defaultValue;
        }

        try {

            int number =
                    Integer.parseInt(value);

            if (number < 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "A whole-number field contains an invalid value."
            );
        }
    }

    private double parseDoubleField(
            JTextField field,
            double defaultValue
    ) {

        String value =
                field
                        .getText()
                        .trim();

        if (value.isEmpty()) {
            return defaultValue;
        }

        try {

            double number =
                    Double.parseDouble(value);

            if (number < 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "A decimal field contains an invalid value."
            );
        }
    }

    private void showError(
            String message
    ) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Check Property Information",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // --------------------------------------------------
    // RESULT
    // --------------------------------------------------

    public boolean wasConfirmed() {
        return confirmed;
    }

    public Property getCreatedProperty() {
        return createdProperty;
    }
}