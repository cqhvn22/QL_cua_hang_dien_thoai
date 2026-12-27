package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ImportReceipt implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private LocalDateTime importDate;
    private String supplier;
    private String createdBy; // username
    private double totalAmount;
    private List<ImportDetail> details;

    public ImportReceipt() {
        this.importDate = LocalDateTime.now();
        this.details = new ArrayList<>();
    }

    public ImportReceipt(String id, String supplier, String createdBy) {
        this.id = id;
        this.supplier = supplier;
        this.createdBy = createdBy;
        this.importDate = LocalDateTime.now();
        this.details = new ArrayList<>();
        this.totalAmount = 0;
    }

    public ImportReceipt copy() {
        ImportReceipt result = new ImportReceipt(id, supplier, createdBy);
        result.importDate = importDate;
        result.totalAmount = totalAmount;
        for (ImportDetail d : details)
            result.details.add(new ImportDetail(d.getProductId(), d.getProductName(), d.getQuantity(), d.getImportPrice()));
        return result;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getImportDate() {
        return importDate;
    }

    public void setImportDate(LocalDateTime importDate) {
        this.importDate = importDate;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<ImportDetail> getDetails() {
        return details;
    }

    public void setDetails(List<ImportDetail> details) {
        this.details = details;
        calculateTotal();
    }

    public void addDetail(ImportDetail detail) {
        this.details.add(detail);
        this.totalAmount += detail.getTotalAmount();
    }

    public void calculateTotal() {
        this.totalAmount = 0;
        if (this.details != null) {
            for (ImportDetail d : this.details) {
                this.totalAmount += d.getTotalAmount();
            }
        }
    }
}
