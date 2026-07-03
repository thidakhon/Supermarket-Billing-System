package com.supermarket;

import com.supermarket.db.DBConnection;
import com.supermarket.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            if (!DBConnection.testConnection()) {
                int choice = JOptionPane.showConfirmDialog(null,
                        "Could not connect to the PostgreSQL database.\n" +
                        "Check DB_URL / DB_USER / DB_PASSWORD (see README.md) and that\n" +
                        "you ran sql/schema.sql. Continue anyway?",
                        "Database connection failed",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) {
                    System.exit(1);
                }
            }
            new LoginFrame().setVisible(true);
        });
    }
}
