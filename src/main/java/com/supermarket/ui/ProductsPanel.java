package com.supermarket.ui;

import com.supermarket.dao.ProductDAO;
import com.supermarket.model.Product;
import com.supermarket.util.RoundedButton;
import com.supermarket.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Product Management screen: Add / Edit / Delete / Search products, and
 * "Add Image" so each product can have a picture (used again in Billing/POS).
 */
public class ProductsPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();

    // Form fields
    private JTextField idField, nameField, priceField, qtyField;
    private JLabel imagePreview;
    private String selectedImagePath = null;

    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JTable table;

    // Folder where uploaded product pictures are copied to, so the DB only stores a stable path.
    private static final String IMAGE_STORE_DIR = "product_images";

    public ProductsPanel() {
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(UITheme.LIGHT_BG);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(buildForm(), BorderLayout.NORTH);
        center.add(buildTableSection(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        new File(IMAGE_STORE_DIR).mkdirs();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Products");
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

    private JPanel buildForm() {
        JPanel outer = new JPanel(new BorderLayout(15, 0));
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        outer.setBackground(Color.WHITE);
        outer.setOpaque(true);

        // --- Left: image picker ---
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BoxLayout(imagePanel, BoxLayout.Y_AXIS));
        imagePanel.setBorder(new EmptyBorder(15, 15, 15, 0));
        imagePanel.setOpaque(false);

        imagePreview = new JLabel("No Image", SwingConstants.CENTER);
        imagePreview.setPreferredSize(new Dimension(100, 100));
        imagePreview.setMaximumSize(new Dimension(100, 100));
        imagePreview.setBorder(BorderFactory.createDashedBorder(UITheme.TEXT_GRAY));
        imagePreview.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton addImgBtn = new RoundedButton("Add Image", UITheme.GREEN);
        addImgBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addImgBtn.addActionListener(e -> chooseImage());

        imagePanel.add(imagePreview);
        imagePanel.add(Box.createVerticalStrut(8));
        imagePanel.add(addImgBtn);

        // --- Right: text fields + action buttons ---
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 15, 10));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setBorder(new EmptyBorder(15, 0, 5, 15));

        idField = new JTextField();
        nameField = new JTextField();
        priceField = new JTextField();
        qtyField = new JTextField();

        fieldsPanel.add(labeled("Product ID", idField));
        fieldsPanel.add(labeled("Name", nameField));
        fieldsPanel.add(labeled("Price", priceField));
        fieldsPanel.add(labeled("QTY", qtyField));

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsRow.setOpaque(false);
        JButton addBtn = new RoundedButton("Add", UITheme.GREEN);
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new RoundedButton("Delete", UITheme.RED);
        JButton clearBtn = new JButton("Clear");

        addBtn.addActionListener(e -> addProduct());
        editBtn.addActionListener(e -> editProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearForm());

        buttonsRow.add(addBtn);
        buttonsRow.add(editBtn);
        buttonsRow.add(deleteBtn);
        buttonsRow.add(clearBtn);

        JPanel rightWrap = new JPanel(new BorderLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(fieldsPanel, BorderLayout.CENTER);
        rightWrap.add(buttonsRow, BorderLayout.SOUTH);

        outer.add(imagePanel, BorderLayout.WEST);
        outer.add(rightWrap, BorderLayout.CENTER);
        return outer;
    }

    private JPanel labeled(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(5, 8, 5, 8)));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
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
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        ListSelectionListener onSelect = e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) loadSelectedRowIntoForm();
        };
        table.getSelectionModel().addListSelectionListener(onSelect);
        wrap.add(new JScrollPane(table), BorderLayout.CENTER);
        return wrap;
    }

    // ---------------------------------------------------------------- actions

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Product Image");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File src = chooser.getSelectedFile();
            try {
                Path targetDir = Path.of(IMAGE_STORE_DIR);
                Files.createDirectories(targetDir);
                String newName = System.currentTimeMillis() + "_" + src.getName();
                Path target = targetDir.resolve(newName);
                Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                selectedImagePath = target.toString();
                showPreview(selectedImagePath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not copy image: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showPreview(String path) {
        if (path == null) {
            imagePreview.setIcon(null);
            imagePreview.setText("No Image");
            return;
        }
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(96, 96, Image.SCALE_SMOOTH);
        imagePreview.setIcon(new ImageIcon(scaled));
        imagePreview.setText(null);
    }

    private void addProduct() {
        Product p = readForm();
        if (p == null) return;
        if (productDAO.getById(p.getProductId()) != null) {
            JOptionPane.showMessageDialog(this, "Product ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (productDAO.addProduct(p)) {
            clearForm();
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add product.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editProduct() {
        Product p = readForm();
        if (p == null) return;
        if (productDAO.getById(p.getProductId()) == null) {
            JOptionPane.showMessageDialog(this, "Product ID not found. Use Add instead.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (productDAO.updateProduct(p)) {
            clearForm();
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update product.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select or enter a Product ID to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete product " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            productDAO.deleteProduct(id);
            clearForm();
            refresh();
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        qtyField.setText("");
        selectedImagePath = null;
        showPreview(null);
        table.clearSelection();
    }

    private Product readForm() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String qtyText = qtyField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || priceText.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        try {
            BigDecimal price = new BigDecimal(priceText);
            int qty = Integer.parseInt(qtyText);
            return new Product(id, name, price, qty, selectedImagePath, 10);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a number and Qty a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void loadSelectedRowIntoForm() {
        int row = table.getSelectedRow();
        String id = (String) tableModel.getValueAt(row, 0);
        Product p = productDAO.getById(id);
        if (p == null) return;
        idField.setText(p.getProductId());
        nameField.setText(p.getName());
        priceField.setText(p.getPrice().toPlainString());
        qtyField.setText(String.valueOf(p.getQty()));
        selectedImagePath = p.getImagePath();
        showPreview(selectedImagePath);
    }

    /** Reloads the product table from the database, applying the search box if used. */
    public void refresh() {
        String keyword = searchField == null ? "" : searchField.getText().trim();
        List<Product> rows = keyword.isEmpty() ? productDAO.getAllProducts() : productDAO.searchByName(keyword);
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
