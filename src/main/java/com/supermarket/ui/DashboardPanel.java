package com.supermarket.ui;

import com.supermarket.dao.ProductDAO;
import com.supermarket.dao.SalesDAO;
import com.supermarket.model.Product;
import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final SalesDAO salesDAO = new SalesDAO();

    private JLabel totalProductsValue;
    private JLabel totalSalesValue;
    private JLabel totalRevenueValue;
    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JTable table;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(UITheme.LIGHT_BG);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(buildStatCards(), BorderLayout.NORTH);
        center.add(buildTableSection(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        header.add(title, BorderLayout.WEST);

        JLabel date = new JLabel(MainFrame.todayFormatted(), SwingConstants.CENTER);
        date.setFont(UITheme.FONT_BOLD);
        date.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        date.setPreferredSize(new Dimension(160, 30));
        header.add(date, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 3, 15, 0));
        row.setOpaque(false);

        totalProductsValue = new JLabel("0");
        totalSalesValue = new JLabel("0");
        totalRevenueValue = new JLabel("$0.00");

        row.add(statCard("Total Products", totalProductsValue, UITheme.GREEN));
        row.add(statCard("Total Sales", totalSalesValue, UITheme.ORANGE));
        row.add(statCard("Total Revenue", totalRevenueValue, UITheme.TEAL));
        return row;
    }

    private JPanel statCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(UITheme.FONT_BOLD);
        titleLabel.setForeground(Color.WHITE);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        card.add(titleLabel);
        card.add(valueLabel);
        return card;
    }

    private JPanel buildTableSection() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchField = new JTextField();
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(6, 10, 6, 10)));
        JButton searchBtn = new RoundedButton("Search", UITheme.GREEN);
        searchBtn.addActionListener(e -> refresh());
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        wrap.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"Product ID", "Name", "Product Price", "Product Qty"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        wrap.add(new JScrollPane(table), BorderLayout.CENTER);
        return wrap;
    }

    /** Reloads stat cards and the product table from the database. */
    public void refresh() {
        List<Product> products = productDAO.getAllProducts();
        totalProductsValue.setText(String.valueOf(products.size()));
        totalSalesValue.setText(String.valueOf(salesDAO.countBills()));
        BigDecimal revenue = salesDAO.totalRevenue();
        totalRevenueValue.setText("$" + revenue.setScale(2, java.math.RoundingMode.HALF_UP));

        String keyword = searchField == null ? "" : searchField.getText().trim();
        List<Product> rows = keyword.isEmpty() ? products : productDAO.searchByName(keyword);

        tableModel.setRowCount(0);
        for (Product p : rows) {
            tableModel.addRow(new Object[]{
                    p.getProductId(), p.getName(),
                    p.getPrice().setScale(2, java.math.RoundingMode.HALF_UP) + "$",
                    p.getQty()
            });
        }
    }
}
