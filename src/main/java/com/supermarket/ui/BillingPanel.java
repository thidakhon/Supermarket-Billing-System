package com.supermarket.ui;

import com.supermarket.dao.ProductDAO;
import com.supermarket.dao.SalesDAO;
import com.supermarket.model.BillItem;
import com.supermarket.model.Product;
import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Billing / Point of Sale screen: pick products, build a cart, checkout & print. */
public class BillingPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final SalesDAO salesDAO = new SalesDAO();

    private final List<BillItem> cart = new ArrayList<>();

    private JPanel productGrid;
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JLabel grandTotalLabel;
    private JTextField employeeField;

    public BillingPanel() {
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(UITheme.LIGHT_BG);

        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildProductsSide(), buildCartSide());
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Billing (POS)");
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

    private JPanel buildProductsSide() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JLabel label = new JLabel("Products");
        label.setFont(UITheme.FONT_HEADER);
        wrap.add(label, BorderLayout.NORTH);

        productGrid = new JPanel(new GridLayout(0, 3, 12, 12));
        productGrid.setOpaque(false);
        JScrollPane scroll = new JScrollPane(productGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildCartSide() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 10, 0, 0));

        JLabel cartTitle = new JLabel("Current Bill");
        cartTitle.setFont(UITheme.FONT_HEADER);
        cartTitle.setForeground(Color.WHITE);
        cartTitle.setOpaque(true);
        cartTitle.setBackground(UITheme.GREEN);
        cartTitle.setBorder(new EmptyBorder(10, 12, 10, 12));
        wrap.add(cartTitle, BorderLayout.NORTH);

        String[] cols = {"Item", "Price", "Qty", "Total"};
        cartModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(26);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JPanel employeeRow = new JPanel(new BorderLayout(8, 0));
        employeeRow.setOpaque(false);
        employeeRow.setBorder(new EmptyBorder(8, 0, 8, 0));
        employeeRow.add(new JLabel("Cashier:"), BorderLayout.WEST);
        employeeField = new JTextField();
        employeeRow.add(employeeField, BorderLayout.CENTER);
        bottom.add(employeeRow);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel totalTxt = new JLabel("Grand Total");
        totalTxt.setFont(UITheme.FONT_HEADER);
        grandTotalLabel = new JLabel("$0.00", SwingConstants.RIGHT);
        grandTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        grandTotalLabel.setForeground(UITheme.GREEN_DARK);
        totalRow.add(totalTxt, BorderLayout.WEST);
        totalRow.add(grandTotalLabel, BorderLayout.EAST);
        totalRow.setBorder(new EmptyBorder(6, 0, 10, 0));
        bottom.add(totalRow);

        JPanel buttonsRow = new JPanel(new GridLayout(1, 3, 8, 0));
        buttonsRow.setOpaque(false);
        JButton deleteBtn = new RoundedButton("Delete", UITheme.RED);
        JButton clearBtn = new JButton("Clear");
        JButton printBtn = new RoundedButton("Print", UITheme.GREEN);

        deleteBtn.addActionListener(e -> deleteSelectedCartItem());
        clearBtn.addActionListener(e -> clearCart());
        printBtn.addActionListener(e -> checkoutAndPrint());

        buttonsRow.add(deleteBtn);
        buttonsRow.add(clearBtn);
        buttonsRow.add(printBtn);
        bottom.add(buttonsRow);

        center.add(bottom, BorderLayout.SOUTH);
        wrap.add(center, BorderLayout.CENTER);
        return wrap;
    }

    // --------------------------------------------------------------- logic

    private void addToCart(Product p) {
        if (p.getQty() <= 0) {
            JOptionPane.showMessageDialog(this, p.getName() + " is out of stock.", "Out of stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (BillItem item : cart) {
            if (item.getProductId().equals(p.getProductId())) {
                item.setQty(item.getQty() + 1);
                renderCart();
                return;
            }
        }
        cart.add(new BillItem(p.getProductId(), p.getName(), p.getPrice(), 1));
        renderCart();
    }

    private void deleteSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the bill to delete.", "No selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cart.remove(row);
        renderCart();
    }

    private void clearCart() {
        cart.clear();
        renderCart();
    }

    private void checkoutAndPrint() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The bill is empty.", "Nothing to print", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String cashier = employeeField.getText().trim();
        if (cashier.isEmpty()) cashier = "Unknown";

        BigDecimal grandTotal = calcGrandTotal();
        int billId = salesDAO.saveBill(cashier, cart, grandTotal);
        if (billId < 0) {
            JOptionPane.showMessageDialog(this, "Failed to save the bill.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            cartTable.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Bill #" + billId + " saved. (Printer not available: " + ex.getMessage() + ")",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }

        JOptionPane.showMessageDialog(this, "Bill #" + billId + " completed. Grand Total: $" +
                grandTotal.setScale(2, RoundingMode.HALF_UP), "Success", JOptionPane.INFORMATION_MESSAGE);

        clearCart();
        refresh();
    }

    private BigDecimal calcGrandTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BillItem item : cart) total = total.add(item.getTotal());
        return total;
    }

    private void renderCart() {
        cartModel.setRowCount(0);
        for (BillItem item : cart) {
            cartModel.addRow(new Object[]{
                    item.getProductName(),
                    "$" + item.getPrice().setScale(2, RoundingMode.HALF_UP),
                    item.getQty(),
                    "$" + item.getTotal().setScale(2, RoundingMode.HALF_UP)
            });
        }
        grandTotalLabel.setText("$" + calcGrandTotal().setScale(2, RoundingMode.HALF_UP));
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 8, 8, 8)));

        JLabel img = new JLabel("", SwingConstants.CENTER);
        img.setPreferredSize(new Dimension(80, 70));
        if (p.getImagePath() != null && !p.getImagePath().isEmpty() && new java.io.File(p.getImagePath()).exists()) {
            ImageIcon icon = new ImageIcon(p.getImagePath());
            Image scaled = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            img.setIcon(new ImageIcon(scaled));
        } else {
            img.setText("\uD83D\uDED2");
            img.setFont(new Font("SansSerif", Font.PLAIN, 28));
        }

        JLabel name = new JLabel(p.getName(), SwingConstants.CENTER);
        name.setFont(UITheme.FONT_LABEL);

        JLabel price = new JLabel("$" + p.getPrice().setScale(2, RoundingMode.HALF_UP), SwingConstants.CENTER);
        price.setFont(UITheme.FONT_BOLD);
        price.setForeground(UITheme.GREEN_DARK);

        JButton addBtn = new RoundedButton("+ Add", UITheme.GREEN);
        addBtn.addActionListener(e -> addToCart(p));

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        price.setAlignmentX(Component.CENTER_ALIGNMENT);
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        textWrap.add(name);
        textWrap.add(price);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(addBtn);

        card.add(img, BorderLayout.NORTH);
        card.add(textWrap, BorderLayout.CENTER);
        return card;
    }

    /** Reloads the product grid (with any newly added images) from the database. */
    public void refresh() {
        productGrid.removeAll();
        for (Product p : productDAO.getAllProducts()) {
            productGrid.add(buildProductCard(p));
        }
        productGrid.revalidate();
        productGrid.repaint();
    }
}
