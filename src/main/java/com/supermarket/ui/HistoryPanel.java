package com.supermarket.ui;

import com.supermarket.dao.SalesDAO;
import com.supermarket.model.HistoryEntry;
import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final SalesDAO salesDAO = new SalesDAO();
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mma");

    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JTable table;

    public HistoryPanel() {
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(UITheme.LIGHT_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("History");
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

    private JPanel buildTableSection() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchField = new JTextField();
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(6, 10, 6, 10)));
        JButton searchBtn = new RoundedButton("Search by cashier", UITheme.GREEN);
        searchBtn.addActionListener(e -> refresh());
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        wrap.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"Product ID", "Product Name", "Product Price", "Product Qty", "Time"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        wrap.add(new JScrollPane(table), BorderLayout.CENTER);
        return wrap;
    }

    /** Reloads sales history rows (product/price/qty/time) from the database. */
    public void refresh() {
        String keyword = searchField == null ? "" : searchField.getText().trim();
        List<HistoryEntry> rows = keyword.isEmpty() ? salesDAO.getAllHistory() : salesDAO.searchHistoryByEmployee(keyword);
        tableModel.setRowCount(0);
        for (HistoryEntry h : rows) {
            tableModel.addRow(new Object[]{
                    h.getProductId(),
                    h.getProductName(),
                    "$" + h.getPrice().setScale(2, RoundingMode.HALF_UP),
                    h.getQty(),
                    h.getTime().format(TIME_FMT)
            });
        }
    }
}
