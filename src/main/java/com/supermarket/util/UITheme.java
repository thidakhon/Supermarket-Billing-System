package com.supermarket.util;

import java.awt.*;

/**
 * Central place for the colors / fonts used across the app so every
 * screen matches the Figma design (green primary, dark sidebar).
 */
public final class UITheme {

    public static final Color GREEN        = new Color(0x2ECC71); // primary buttons / accents
    public static final Color GREEN_DARK   = new Color(0x27AE60);
    public static final Color ORANGE       = new Color(0xF39C12); // dashboard card 2
    public static final Color TEAL         = new Color(0x1ABC9C); // dashboard card 3
    public static final Color RED          = new Color(0xE74C3C); // delete buttons / low stock
    public static final Color SIDEBAR_BG   = new Color(0x3F3D56);
    public static final Color SIDEBAR_HOVER= new Color(0x545070);
    public static final Color TEXT_DARK    = new Color(0x2C3E50);
    public static final Color TEXT_GRAY    = new Color(0x7F8C8D);
    public static final Color BORDER       = new Color(0xBDBDBD);
    public static final Color WHITE        = Color.WHITE;
    public static final Color LIGHT_BG     = new Color(0xF5F6FA);

    public static final Font FONT_TITLE   = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_HEADER  = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_LABEL   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BUTTON  = new Font("SansSerif", Font.BOLD, 13);

    private UITheme() { }
}
