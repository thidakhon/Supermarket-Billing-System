package com.supermarket.dao;

import com.supermarket.db.DBConnection;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.HistoryEntry;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data access object for bills / bill_items (Billing checkout, History, Receipt). */
public class SalesDAO {

    /** Saves the current cart as a completed bill, reduces stock, and returns the new bill id. */
    public int saveBill(String employeeName, List<BillItem> items, BigDecimal grandTotal) {
        String insertBill = "INSERT INTO bills (employee_name, bill_date, grand_total) VALUES (?, NOW(), ?) RETURNING bill_id";
        String insertItem = "INSERT INTO bill_items (bill_id, product_id, product_name, price, qty, total) VALUES (?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            int billId;
            try (PreparedStatement ps = con.prepareStatement(insertBill)) {
                ps.setString(1, employeeName);
                ps.setBigDecimal(2, grandTotal);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    billId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(insertItem)) {
                for (BillItem item : items) {
                    ps.setInt(1, billId);
                    ps.setString(2, item.getProductId());
                    ps.setString(3, item.getProductName());
                    ps.setBigDecimal(4, item.getPrice());
                    ps.setInt(5, item.getQty());
                    ps.setBigDecimal(6, item.getTotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();

            ProductDAO productDAO = new ProductDAO();
            for (BillItem item : items) {
                productDAO.reduceStock(item.getProductId(), item.getQty());
            }
            return billId;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<HistoryEntry> getAllHistory() {
        List<HistoryEntry> list = new ArrayList<>();
        String sql = "SELECT bi.bill_id, bi.product_id, bi.product_name, bi.price, bi.qty, " +
                     "b.bill_date, b.employee_name " +
                     "FROM bill_items bi JOIN bills b ON bi.bill_id = b.bill_id " +
                     "ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapHistoryRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HistoryEntry> searchHistoryByEmployee(String keyword) {
        List<HistoryEntry> list = new ArrayList<>();
        String sql = "SELECT bi.bill_id, bi.product_id, bi.product_name, bi.price, bi.qty, " +
                     "b.bill_date, b.employee_name " +
                     "FROM bill_items bi JOIN bills b ON bi.bill_id = b.bill_id " +
                     "WHERE LOWER(b.employee_name) LIKE ? ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapHistoryRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Bill getLatestBill() {
        String billSql = "SELECT * FROM bills ORDER BY bill_date DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(billSql)) {
            if (rs.next()) return getBillById(rs.getInt("bill_id"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Bill getBillById(int billId) {
        String billSql = "SELECT * FROM bills WHERE bill_id = ?";
        String itemSql = "SELECT * FROM bill_items WHERE bill_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            String employeeName;
            LocalDateTime billDate;
            BigDecimal grandTotal;
            try (PreparedStatement ps = con.prepareStatement(billSql)) {
                ps.setInt(1, billId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    employeeName = rs.getString("employee_name");
                    billDate = rs.getTimestamp("bill_date").toLocalDateTime();
                    grandTotal = rs.getBigDecimal("grand_total");
                }
            }
            List<BillItem> items = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                ps.setInt(1, billId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(new BillItem(
                                rs.getString("product_id"),
                                rs.getString("product_name"),
                                rs.getBigDecimal("price"),
                                rs.getInt("qty")));
                    }
                }
            }
            return new Bill(billId, employeeName, billDate, grandTotal, items);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int countBills() {
        String sql = "SELECT COUNT(*) FROM bills";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public BigDecimal totalRevenue() {
        String sql = "SELECT COALESCE(SUM(grand_total),0) FROM bills";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    private HistoryEntry mapHistoryRow(ResultSet rs) throws SQLException {
        return new HistoryEntry(
                rs.getInt("bill_id"),
                rs.getString("product_id"),
                rs.getString("product_name"),
                rs.getBigDecimal("price"),
                rs.getInt("qty"),
                rs.getTimestamp("bill_date").toLocalDateTime(),
                rs.getString("employee_name")
        );
    }
}
