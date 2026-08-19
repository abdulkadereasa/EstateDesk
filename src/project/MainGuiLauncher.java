package project;

import javax.swing.*;
import java.awt.*;

/**
 * Launcher for the Real Estate Manager GUI with splash screen.
 */
public class MainGuiLauncher {
    public static void main(String[] args) {
        // Show splash screen
        JWindow splash = new JWindow();
        splash.setLocationRelativeTo(null);

        JPanel splashPanel = new JPanel(new BorderLayout());
        splashPanel.setBackground(UIConstants.PRIMARY_COLOR);
        splashPanel.setBorder(BorderFactory.createLineBorder(UIConstants.DARK_BG, 2));

        JLabel titleLabel = new JLabel("Real Estate Manager Pro");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(UIConstants.WHITE);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        JLabel versionLabel = new JLabel("Version 10 - Profiles, Logout & Managed Photos");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(200, 200, 200));
        versionLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UIConstants.PRIMARY_COLOR);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        centerPanel.add(titleLabel, BorderLayout.NORTH);
        centerPanel.add(versionLabel, BorderLayout.SOUTH);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setBackground(UIConstants.SECONDARY_COLOR);
        progressBar.setForeground(UIConstants.ACCENT_COLOR);
        progressBar.setPreferredSize(new Dimension(300, 10));
        progressBar.setIndeterminate(true);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(UIConstants.PRIMARY_COLOR);
        bottomPanel.add(progressBar);

        splashPanel.add(centerPanel, BorderLayout.CENTER);
        splashPanel.add(bottomPanel, BorderLayout.SOUTH);

        splash.add(splashPanel);
        splash.setSize(400, 250);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        // Load application in background
        SwingUtilities.invokeLater(() -> {
            try {
                Thread.sleep(1500); // Simulate loading time
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            final Manager manager = new Manager();
            try {
                java.util.List<Property> saved = PropertyStorage.load();
                if (saved.isEmpty()) {
                    loadSampleProperties(manager);
                    PropertyStorage.save(manager.getAllProperties());
                } else {
                    for (Property property : saved) manager.addProperty(property);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Saved data could not be loaded. Sample data will be used.\n" + ex.getMessage(),
                        "Data Warning", JOptionPane.WARNING_MESSAGE);
                loadSampleProperties(manager);
            }

            splash.dispose();

            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            UserAccount user = login.getAuthenticatedUser();
            if (user == null) {
                System.exit(0);
                return;
            }
            RealEstateUI ui = new RealEstateUI(manager, user);
            ui.setVisible(true);
        });
    }

    private static void loadSampleProperties(Manager manager) {
        Property p1 = new CommercialCreator("TheThistlesCentre", 20, 1, 6).createProperty();
        p1.setPrice(2000);
        p1.setRent(true);
        manager.addProperty(p1);

        Property p2 = new HouseCreator("StNinians", 120, 4, 2, 1, 1).createProperty();
        p2.setPrice(80000);
        manager.addProperty(p2);

        Property p3 = new CommercialCreator("KingsPark", 30, 2, 10).createProperty();
        p3.setPrice(100000);
        manager.addProperty(p3);

        Property p4 = new HouseCreator("AllanvaleRoad", 148, 1, 1, 1, 1).createProperty();
        p4.setPrice(500);
        p4.setRent(true);
        manager.addProperty(p4);

        Property p5 = new HouseCreator("Barton", 100, 2, 1, 2, 2).createProperty();
        p5.setPrice(650);
        p5.setRent(true);
        manager.addProperty(p5);

        Property p6 = new ApartmentCreator("HermitageRoad", 65, 2, 1).createProperty();
        p6.setPrice(850);
        p6.setRent(true);
        manager.addProperty(p6);

        Property p7 = new ApartmentCreator("HendersonSt", 75, 3, 1).createProperty();
        p7.setPrice(105000);
        manager.addProperty(p7);

        Property p8 = new FarmCreator("McMarne", 15000, true, 1).createProperty();
        p8.setPrice(150000);
        manager.addProperty(p8);

        Property p9 = new FarmCreator("Farlane", 20000, true, 2).createProperty();
        p9.setPrice(200000);
        manager.addProperty(p9);

        Property p10 = new VillaCreator("Venice", 850, 7, 5, 3, 2, 2).createProperty();
        p10.setPrice(500000);
        manager.addProperty(p10);

        Property p11 = new VillaCreator("Bisho", 600, 5, 3, 2, 1, 1).createProperty();
        p11.setPrice(300000);
        manager.addProperty(p11);
    }
}