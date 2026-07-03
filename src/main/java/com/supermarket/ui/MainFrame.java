package com.supermarket.ui;

import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main application window: dark green sidebar on the left + CardLayout content on the right. */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private ProductsPanel productsPanel;
    private BillingPanel billingPanel;
    private HistoryPanel historyPanel;
    private ReceiptPanel receiptPanel;

    public MainFrame() {
        setTitle("SuperMarket - Billing System");
        setSize(1000, 620);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);

        showCard("DashBoard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel logo = new JLabel("\uD83D\uDED2 SuperMarket");
        logo.setFont(new Font("SansSerif", Font.BOLD, 18));
        logo.setForeground(UITheme.GREEN);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(new EmptyBorder(0, 20, 30, 0));
        sidebar.add(logo);

        String[][] items = {
                {"DashBoard", "\u25A6"},
                {"Products", "\u25A4"},
                {"Billing (POS)", "\uD83D\uDCB3"},
                {"History", "\u23F1"},
                {"Receipt", "\uD83E\uDDFE"}
        };

        for (String[] item : items) {
            JButton btn = createNavButton(item[1] + "   " + item[0], item[0]);
            navButtons.put(item[0], btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton createNavButton(String label, String cardName) {
        JButton btn = new JButton(label);
        btn.setFont(UITheme.FONT_LABEL);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setBorder(new EmptyBorder(10, 20, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showCard(cardName));
        btn.addChangeListener(e -> {
            if (btn.getModel().isRollover()) {
                btn.setBackground(UITheme.SIDEBAR_HOVER);
            } else if (!cardName.equals(activeCard)) {
                btn.setBackground(UITheme.SIDEBAR_BG);
            }
        });
        return btn;
    }

    private String activeCard = "";

    private JPanel buildContent() {
        contentPanel.setBackground(UITheme.LIGHT_BG);

        dashboardPanel = new DashboardPanel();
        productsPanel = new ProductsPanel();
        billingPanel = new BillingPanel();
        historyPanel = new HistoryPanel();
        receiptPanel = new ReceiptPanel();

        contentPanel.add(dashboardPanel, "DashBoard");
        contentPanel.add(productsPanel, "Products");
        contentPanel.add(billingPanel, "Billing (POS)");
        contentPanel.add(historyPanel, "History");
        contentPanel.add(receiptPanel, "Receipt");

        return contentPanel;
    }

    private void showCard(String name) {
        activeCard = name;
        cardLayout.show(contentPanel, name);
        navButtons.forEach((key, btn) -> btn.setBackground(key.equals(name) ? UITheme.GREEN_DARK : UITheme.SIDEBAR_BG));

        // Refresh data every time a screen becomes visible
        switch (name) {
            case "DashBoard" -> dashboardPanel.refresh();
            case "Products" -> productsPanel.refresh();
            case "Billing (POS)" -> billingPanel.refresh();
            case "History" -> historyPanel.refresh();
            case "Receipt" -> receiptPanel.refresh();
            default -> { }
        }
    }

    public static String todayFormatted() {
        return java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d,yyyy"));
    }
}
