package com.supermarket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One row of the History screen: a product sold within a bill, with its timestamp. */
public class HistoryEntry {
    private int billId;
    private String productId;
    private String productName;
    private BigDecimal price;
    private int qty;
    private LocalDateTime time;
    private String employeeName;

    public HistoryEntry(int billId, String productId, String productName, BigDecimal price,
                         int qty, LocalDateTime time, String employeeName) {
        this.billId = billId;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.qty = qty;
        this.time = time;
        this.employeeName = employeeName;
    }

    public int getBillId() { return billId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getPrice() { return price; }
    public int getQty() { return qty; }
    public LocalDateTime getTime() { return time; }
    public String getEmployeeName() { return employeeName; }
}
