package com.supermarket.model;

import java.math.BigDecimal;

/** A single line in the current bill (Billing/POS screen) or a saved receipt. */
public class BillItem {
    private String productId;
    private String productName;
    private BigDecimal price;
    private int qty;

    public BillItem(String productId, String productName, BigDecimal price, int qty) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.qty = qty;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getPrice() { return price; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public BigDecimal getTotal() { return price.multiply(BigDecimal.valueOf(qty)); }
}
