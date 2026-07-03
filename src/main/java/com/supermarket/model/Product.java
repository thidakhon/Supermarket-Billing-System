package com.supermarket.model;

import java.math.BigDecimal;

public class Product {
    private String productId;
    private String name;
    private BigDecimal price;
    private int qty;
    private String imagePath;      // local file path to the product's picture, may be null
    private int lowStockThreshold; // qty below this triggers the Low Stock Alert

    public Product() { }

    public Product(String productId, String name, BigDecimal price, int qty, String imagePath, int lowStockThreshold) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.imagePath = imagePath;
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public boolean isLowStock() { return qty < lowStockThreshold; }
}
