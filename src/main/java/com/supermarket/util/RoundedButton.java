package com.supermarket.util;

import javax.swing.*;
import java.awt.*;

/** Flat, rounded-corner button matching the Figma mock (solid color, white text). */
public class RoundedButton extends JButton {

    private final Color base;
    private final Color hover;

    public RoundedButton(String text, Color base) {
        super(text);
        this.base = base;
        this.hover = base.darker();
        setFont(UITheme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 16, 8, 16));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getModel().isRollover() || getModel().isPressed() ? hover : base);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
