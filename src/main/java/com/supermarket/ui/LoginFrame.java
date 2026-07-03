package com.supermarket.ui;

import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import java.awt.*;

/** The "Welcome Back! / Enter" splash screen shown in the Figma mock. */
public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("SuperMarket - Billing System");
        setSize(560, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

        JLabel cart = new JLabel("\uD83D\uDED2"); // shopping cart emoji as a simple stand-in icon
        cart.setFont(new Font("SansSerif", Font.PLAIN, 40));
        cart.setForeground(UITheme.GREEN);
        cart.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SuperMarket");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(UITheme.GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Supermarket Billing System");
        subtitle.setFont(UITheme.FONT_LABEL);
        subtitle.setForeground(UITheme.TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome Back!");
        welcome.setFont(UITheme.FONT_HEADER);
        welcome.setForeground(UITheme.TEXT_DARK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));

        RoundedButton enterBtn = new RoundedButton("\u2192  Enter", UITheme.GREEN);
        enterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        enterBtn.setPreferredSize(new Dimension(130, 40));
        enterBtn.setMaximumSize(new Dimension(130, 40));
        enterBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        });

        content.add(cart);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(subtitle);
        content.add(welcome);
        content.add(enterBtn);

        setContentPane(content);
    }
}
