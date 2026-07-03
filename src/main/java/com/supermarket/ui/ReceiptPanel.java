package com.supermarket.ui;

import com.supermarket.dao.SalesDAO;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

public class ReceiptPanel extends JPanel {

    private final SalesDAO salesDAO = new SalesDAO();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a");

    private JTextField billIdField;
    private JTextArea receiptArea;

    public ReceiptPanel() {
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(UITheme.LIGHT_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildReceiptArea(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Receipt");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        header.add(title, BorderLayout.WEST);

        JPanel lookupRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        lookupRow.setOpaque(false);
        lookupRow.add(new JLabel("Bill #:"));
        billIdField = new JTextField(6);
        JButton lookupBtn = new JButton("Load");
        lookupBtn.addActionListener(e -> loadBillById());
        JButton latestBtn = new RoundedButton("Latest Bill", UITheme.GREEN);
        latestBtn.addActionListener(e -> loadLatestBill());
        JButton printBtn = new JButton("Print");
        printBtn.addActionListener(e -> printReceipt());
        lookupRow.add(billIdField);
        lookupRow.add(lookupBtn);
        lookupRow.add(latestBtn);
        lookupRow.add(printBtn);
        header.add(lookupRow, BorderLayout.EAST);
        return header;
    }

    private JScrollPane buildReceiptArea() {
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setBorder(new EmptyBorder(20, 20, 20, 20));
        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return scroll;
    }

    private void loadBillById() {
        try {
            int id = Integer.parseInt(billIdField.getText().trim());
            Bill bill = salesDAO.getBillById(id);
            if (bill == null) {
                JOptionPane.showMessageDialog(this, "Bill not found.", "Not found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            renderReceipt(bill);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid bill number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadLatestBill() {
        Bill bill = salesDAO.getLatestBill();
        if (bill == null) {
            receiptArea.setText("No bills yet. Complete a sale on the Billing (POS) screen first.");
            return;
        }
        renderReceipt(bill);
    }

    private void renderReceipt(Bill bill) {
        StringBuilder sb = new StringBuilder();
        sb.append("        SUPERMARKET RECEIPT\n");
        sb.append("========================================\n");
        sb.append("Bill #     : ").append(bill.getBillId()).append("\n");
        sb.append("Date       : ").append(bill.getBillDate().format(DATE_FMT)).append("\n");
        sb.append("Cashier    : ").append(bill.getEmployeeName()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-18s %5s %8s %8s%n", "Item", "Qty", "Price", "Total"));
        sb.append("----------------------------------------\n");
        for (BillItem item : bill.getItems()) {
            sb.append(String.format("%-18s %5d %8s %8s%n",
                    trim(item.getProductName(), 18),
                    item.getQty(),
                    "$" + item.getPrice().setScale(2, RoundingMode.HALF_UP),
                    "$" + item.getTotal().setScale(2, RoundingMode.HALF_UP)));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-32s %8s%n", "GRAND TOTAL", "$" + bill.getGrandTotal().setScale(2, RoundingMode.HALF_UP)));
        sb.append("========================================\n");
        sb.append("        Thank you for shopping!\n");
        receiptArea.setText(sb.toString());
        billIdField.setText(String.valueOf(bill.getBillId()));
    }

    private String trim(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "\u2026";
    }

    private void printReceipt() {
        try {
            receiptArea.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Printer not available: " + ex.getMessage(), "Print error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Loads the most recent bill each time the Receipt screen is opened. */
    public void refresh() {
        loadLatestBill();
    }
}
