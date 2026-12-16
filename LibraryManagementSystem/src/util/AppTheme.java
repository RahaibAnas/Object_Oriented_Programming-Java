package util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Centralized UI theme manager providing consistent colors, fonts, borders,
 * and styled Swing components across the entire application.
 * Supports switching between Light Mode and Dark Mode.
 */
public final class AppTheme {

    private static boolean darkMode = false;

    // Brand & Status Colors (Shared across themes)
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235); // #2563EB
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216); // #1D4ED8
    public static final Color SUCCESS_GREEN = new Color(22, 163, 74); // #16A34A
    public static final Color WARNING_AMBER = new Color(217, 119, 6); // #D97706
    public static final Color DANGER_RED = new Color(220, 38, 38); // #DC2626
    public static final Color INFO_TEAL = new Color(13, 148, 136); // #0D9488
    public static final Color PURPLE_ACCENT = new Color(124, 58, 237); // #7C3AED

    // Sidebar Colors (Always sleek dark slate)
    public static final Color SIDEBAR_BG = new Color(15, 23, 42); // #0F172A
    public static final Color SIDEBAR_ITEM_HOVER = new Color(30, 41, 59); // #1E293B
    public static final Color SIDEBAR_TEXT = new Color(241, 245, 249); // #F1F5F9

    // Light Mode Palette
    private static final Color LIGHT_BG = new Color(241, 245, 249); // #F1F5F9
    private static final Color LIGHT_CARD_BG = new Color(255, 255, 255); // #FFFFFF
    private static final Color LIGHT_TEXT_PRIMARY = new Color(15, 23, 42);// #0F172A
    private static final Color LIGHT_TEXT_MUTED = new Color(100, 116, 139);// #64748B
    private static final Color LIGHT_BORDER = new Color(226, 232, 240); // #E2E8F0

    // Dark Mode Palette
    private static final Color DARK_BG = new Color(17, 24, 39); // #111827
    private static final Color DARK_CARD_BG = new Color(31, 41, 55); // #1F2937
    private static final Color DARK_TEXT_PRIMARY = new Color(243, 244, 246);// #F3F4F6
    private static final Color DARK_TEXT_MUTED = new Color(156, 163, 175);// #9CA3AF
    private static final Color DARK_BORDER = new Color(55, 65, 81); // #374151

    // Typography
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_CARD_VALUE = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 13);

    private AppTheme() {
        throw new UnsupportedOperationException("AppTheme is a utility class and cannot be instantiated.");
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(boolean enabled) {
        darkMode = enabled;
    }

    public static Color getBackgroundColor() {
        return darkMode ? DARK_BG : LIGHT_BG;
    }

    public static Color getCardBackgroundColor() {
        return darkMode ? DARK_CARD_BG : LIGHT_CARD_BG;
    }

    public static Color getTextPrimaryColor() {
        return darkMode ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY;
    }

    public static Color getTextMutedColor() {
        return darkMode ? DARK_TEXT_MUTED : LIGHT_TEXT_MUTED;
    }

    public static Color getBorderColor() {
        return darkMode ? DARK_BORDER : LIGHT_BORDER;
    }

    /**
     * Creates a standard padded card border with a subtle 1px outline.
     */
    public static Border createCardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(getBorderColor(), 1),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    /**
     * Creates a modern styled JButton with custom background and readable white
     * text.
     */
    public static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return button;
    }
}