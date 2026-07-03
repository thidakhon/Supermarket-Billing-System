package com.supermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** A completed transaction, used by History and Receipt screens. */
public class Bill {
    private int billId;
    private String employeeName;
    private LocalDateTime billDate;
    private BigDecimal grandTotal;
    private List<BillItem> items;

    public Bill(int billId, String employeeName, LocalDateTime billDate, BigDecimal grandTotal, List<BillItem> items) {
        this.billId = billId;
        this.employeeName = employeeName;
        this.billDate = billDate;
        this.grandTotal = grandTotal;
        this.items = items;
    }

    public int getBillId() { return billId; }
    public String getEmployeeName() { return employeeName; }
    public LocalDateTime getBillDate() { return billDate; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public List<BillItem> getItems() { return items; }
}
