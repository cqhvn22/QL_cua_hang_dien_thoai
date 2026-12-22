package model;

import java.io.Serializable;

public class ImportDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    private String productId;
    private String productName;
    private int quantity;
    private double importPrice;
    private double totalAmount;

    public ImportDetail() {}

    public ImportDetail(String productId, String productName, int quantity, double importPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.importPrice = importPrice;
        this.totalAmount = quantity * importPrice;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalAmount = this.quantity * this.importPrice;
    }

    public double getImportPrice() {
        return importPrice;
    }

    public void setImportPrice(double importPrice) {
        this.importPrice = importPrice;
        this.totalAmount = this.quantity * this.importPrice;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
