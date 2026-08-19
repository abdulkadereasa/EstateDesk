package project;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EditPropertyDialog extends JDialog {

    private boolean confirmed = false;
    private final Property property;

    private final ModernTextField priceField =
            new ModernTextField(12, "Price");

    private final JCheckBox rentCheck =
            new JCheckBox("Property is for rent");

    private final JCheckBox onMarketCheck =
            new JCheckBox("Property is currently on the market");

    private final ModernTextField addressField =
            new ModernTextField(24, "Street, city, area");

    private final JTextArea descriptionArea =
            new JTextArea(5, 26);

    private final ModernTextField imageField =
            new ModernTextField(22, "Property photo");

    public EditPropertyDialog(Frame owner, Property property) {

        super(owner, "Edit Property", true);

        if (property == null) {
            throw new IllegalArgumentException("Property is null");
        }

        this.property = property;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        init();

        pack();

        Dimension screen =
                Toolkit.getDefaultToolkit().getScreenSize();

        int width =
                Math.min(720, screen.width - 80);

        int height =
                Math.min(700, screen.height - 120);

        setSize(width, height);

        setMinimumSize(
                new Dimension(580, 480)
        );

        setResizable(true);

        setLocationRelativeTo(owner);
    }

    private void init() {

        setLayout(new BorderLayout());

        getContentPane().setBackground(
                UIConstants.LIGHT_BG
        );

        add(
                createHeader(),
                BorderLayout.NORTH
        );

        add(
                createScrollableForm(),
                BorderLayout.CENTER
        );

        add(
                createButtonPanel(),
                BorderLayout.SOUTH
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
                new JLabel("Edit Property");

        title.setFont(
                UIConstants.TITLE_FONT
        );

        title.setForeground(
                UIConstants.WHITE
        );

        JLabel subtitle =
                new JLabel(property.getName());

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
    // FORM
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
         * LISTING INFORMATION
         */

        addSectionTitle(
                form,
                c,
                row++,
                "Listing Information"
        );

        addReadOnlyRow(
                form,
                c,
                row++,
                "Property Name",
                property.getName()
        );

        addReadOnlyRow(
                form,
                c,
                row++,
                "Property Type",
                property.getType()
        );

        addReadOnlyRow(
                form,
                c,
                row++,
                "Size",
                String.format(
                        "%.2f sqm",
                        property.getSize()
                )
        );

        /*
         * ADDRESS
         */

        addressField.setText(
                safe(property.getAddress())
        );

        addFullRow(
                form,
                c,
                row++,
                "Address / Location",
                addressField
        );

        /*
         * DESCRIPTION
         */

        descriptionArea.setText(
                safe(property.getDescription())
        );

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
                new Dimension(400, 110)
        );

        addFullRow(
                form,
                c,
                row++,
                "Description",
                descriptionScroll
        );

        /*
         * PHOTO
         */

        imageField.setText(
                safe(property.getImagePath())
        );

        JPanel photoPanel =
                new JPanel(
                        new BorderLayout(
                                8,
                                0
                        )
                );

        photoPanel.setOpaque(false);

        JButton browseButton =
                new JButton(
                        "Choose Photo"
                );

        browseButton.addActionListener(
                e -> chooseImage()
        );

        photoPanel.add(
                imageField,
                BorderLayout.CENTER
        );

        photoPanel.add(
                browseButton,
                BorderLayout.EAST
        );

        addFullRow(
                form,
                c,
                row++,
                "Property Photo",
                photoPanel
        );

        /*
         * MARKET DETAILS
         */

        addSectionTitle(
                form,
                c,
                row++,
                "Market Details"
        );

        priceField.setText(
                String.valueOf(
                        property.getPrice()
                )
        );

        addFullRow(
                form,
                c,
                row++,
                "Price ($)",
                priceField
        );

        rentCheck.setSelected(
                property.isRent()
        );

        rentCheck.setFont(
                UIConstants.LABEL_FONT
        );

        rentCheck.setBackground(
                UIConstants.LIGHT_BG
        );

        c.gridx = 1;
        c.gridy = row++;
        c.gridwidth = 3;
        c.weightx = 1;

        form.add(
                rentCheck,
                c
        );

        onMarketCheck.setSelected(
                property.isOnMarket()
        );

        onMarketCheck.setFont(
                UIConstants.LABEL_FONT
        );

        onMarketCheck.setBackground(
                UIConstants.LIGHT_BG
        );

        c.gridx = 1;
        c.gridy = row++;
        c.gridwidth = 3;

        form.add(
                onMarketCheck,
                c
        );

        /*
         * Customer interest is deliberately NOT editable here.
         *
         * Interest should come from actual customer inquiries,
         * rather than an administrator manually typing a number.
         */

        c.gridx = 0;
        c.gridy = row;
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
    // BUTTONS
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

        ModernButton saveButton =
                new ModernButton(
                        "Save Changes",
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
                    dispose();
                }
        );

        saveButton.addActionListener(
                e -> {

                    if (applyChanges()) {

                        confirmed = true;

                        dispose();
                    }
                }
        );

        panel.add(cancelButton);
        panel.add(saveButton);

        getRootPane()
                .setDefaultButton(saveButton);

        return panel;
    }

    // --------------------------------------------------
    // HELPERS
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

    private void addReadOnlyRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String labelText,
            String value
    ) {

        JLabel valueLabel =
                new JLabel(
                        safe(value)
                );

        valueLabel.setFont(
                UIConstants.INPUT_FONT
        );

        valueLabel.setForeground(
                UIConstants.TEXT_COLOR
        );

        addFullRow(
                panel,
                c,
                row,
                labelText,
                valueLabel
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

    private String safe(
            String value
    ) {

        return value == null
                ? ""
                : value;
    }

    // --------------------------------------------------
    // PHOTO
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
    // SAVE
    // --------------------------------------------------

    private boolean applyChanges() {

        try {

            String priceText =
                    priceField
                            .getText()
                            .trim();

            double price =
                    priceText.isEmpty()
                            ? 0.0
                            : Double.parseDouble(
                                    priceText
                            );

            if (price < 0) {

                throw new NumberFormatException(
                        "Price cannot be negative."
                );
            }

            property.setPrice(price);

            property.setRent(
                    rentCheck.isSelected()
            );

            property.setAddress(
                    addressField
                            .getText()
                            .trim()
            );

            property.setDescription(
                    descriptionArea
                            .getText()
                            .trim()
            );

            /*
             * Only import the image if the field actually changed.
             * This avoids unnecessarily copying an already managed
             * EstateDesk image every time the listing is edited.
             */

            String newImage =
                    imageField
                            .getText()
                            .trim();

            String oldImage =
                    safe(
                            property.getImagePath()
                    ).trim();

            if (!newImage.equals(oldImage)) {

                property.setImagePath(
                        AssetStorage.importPhoto(
                                newImage
                        )
                );
            }

            if (
                    onMarketCheck.isSelected()
            ) {

                property.putOnMarket();

            } else {

                property.takeOffMarket();
            }

            return true;

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid price.",
                    "Check Property Information",
                    JOptionPane.WARNING_MESSAGE
            );

            priceField.requestFocus();

            return false;

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save the property:\n"
                            + ex.getMessage(),
                    "Save Property",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    public boolean wasConfirmed() {
        return confirmed;
    }
}