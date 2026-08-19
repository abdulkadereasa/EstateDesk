package project;

import java.awt.*;

/**
 * Central place for all UI constants and styling.
 * Ensures consistent professional appearance across the application.
 */
public class UIConstants {
    // Colors
    public static final Color PRIMARY_COLOR = new Color(37, 99, 235);      // Professional Blue
    public static final Color SECONDARY_COLOR = new Color(59, 130, 246);    // Light Blue
    public static final Color ACCENT_COLOR = new Color(13, 148, 136);       // Teal
    public static final Color DANGER_COLOR = new Color(231, 76, 60);        // Red
    public static final Color SUCCESS_COLOR = new Color(39, 174, 96);       // Green
    public static final Color WARNING_COLOR = new Color(241, 196, 15);      // Yellow
    public static final Color DARK_BG = new Color(30, 41, 59);              // Dark Gray
    public static final Color LIGHT_BG = new Color(248, 250, 252);          // Light Gray
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color TEXT_COLOR = new Color(30, 41, 59);           // Dark Text
    public static final Color BORDER_COLOR = new Color(226, 232, 240);      // Light Border
    public static final Color CARD_BORDER = new Color(226, 232, 240);
    public static final Color TABLE_GRID = new Color(238, 241, 244);
    public static final Color MUTED_TEXT = new Color(100, 116, 139);
    public static final Color SOFT_ACCENT = new Color(224, 247, 242);
    public static final Color ACCENT_DARK = new Color(0, 121, 107);

    // Fonts
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font MONOSPACE_FONT = new Font("Consolas", Font.PLAIN, 11);

    // Padding and spacing
    public static final int PADDING_SMALL = 5;
    public static final int PADDING_MEDIUM = 10;
    public static final int PADDING_LARGE = 15;
    public static final int BORDER_RADIUS = 5;

    // Window sizes
    public static final int MAIN_WINDOW_WIDTH = 1280;
    public static final int MAIN_WINDOW_HEIGHT = 860;
    public static final int DIALOG_WIDTH = 500;
    public static final int DIALOG_HEIGHT = 600;
}