package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private LocalDateTime invoiceDate;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String sellerUsername;
    private double totalAmount;
    private double discount;
    private double finalAmount;
    private List<InvoiceDetail> details;

    public Invoice() {
        this.invoiceDate = LocalDateTime.now();
        this.details = new ArrayList<>();
    }

    public Invoice(String id, String customerId, String customerName, String customerPhone, String sellerUsername) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.sellerUsername = sellerUsername;
        this.invoiceDate = LocalDateTime.now();
        this.details = new ArrayList<>();
        this.totalAmount = 0;
        this.discount = 0;
        this.finalAmount = 0;
    }

    public Invoice copy() {
        Invoice result = new Invoice(id, customerId, customerName, customerPhone, sellerUsername);
        result.invoiceDate = invoiceDate;
        result.discount = discount;
        result.totalAmount = totalAmount;
        result.finalAmount = finalAmount;
        for (InvoiceDetail d : details)
            result.details.add(new InvoiceDetail(d.getProductId(), d.getProductName(), d.getQuantity(), d.getUnitPrice()));
        return result;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public void setSellerUsername(String sellerUsername) {
        this.sellerUsername = sellerUsername;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        this.finalAmount = this.totalAmount - this.discount;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
        this.finalAmount = Math.max(0, this.totalAmount - this.discount);
    }

    public double getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(double finalAmount) {
        this.finalAmount = finalAmount;
    }

    public List<InvoiceDetail> getDetails() {
        return details;
    }

    public void setDetails(List<InvoiceDetail> details) {
        this.details = details;
        calculateTotal();
    }

    public void addDetail(InvoiceDetail detail) {
        this.details.add(detail);
        calculateTotal();
    }

    public void calculateTotal() {
        this.totalAmount = 0;
        if (this.details != null) {
            for (InvoiceDetail d : this.details) {
                this.totalAmount += d.getTotalAmount();
            }
        }
        this.finalAmount = Math.max(0, this.totalAmount - this.discount);
    }
}
