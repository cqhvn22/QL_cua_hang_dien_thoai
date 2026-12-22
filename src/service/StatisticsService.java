package service;

import model.Invoice;
import model.InvoiceDetail;
import model.Product;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {
    private final java.util.function.BooleanSupplier admin;

    private void requireAdmin() {
        if (!admin.getAsBoolean()) throw new SecurityException("Chỉ quản lý được xem thống kê doanh thu.");
    }

    private final ProductService productService;
    private final SalesService salesService;
    private final ImportService importService;
    private final CustomerService customerService;

    public StatisticsService(ProductService productService, SalesService salesService,
                             ImportService importService, CustomerService customerService, java.util.function.BooleanSupplier admin) {
        this.admin = admin;
        this.productService = productService;
        this.salesService = salesService;
        this.importService = importService;
        this.customerService = customerService;
    }

    public double getTotalRevenue() {
        requireAdmin();
        return salesService.getAllInvoices().stream()
                .mapToDouble(Invoice::getFinalAmount)
                .sum();
    }

    public int getTotalInvoicesCount() {
        requireAdmin();
        return salesService.getAllInvoices().size();
    }

    public int getTotalProductsCount() {
        return productService.getAllProducts().size();
    }

    public int getTotalCustomersCount() {
        return customerService.getAllCustomers().size();
    }

    public int getLowStockCount(int threshold) {
        return productService.getLowStockProducts(threshold).size();
    }

    public double getRevenueBetween(LocalDate fromDate, LocalDate toDate) {
        requireAdmin();
        return salesService.getAllInvoices().stream()
                .filter(inv -> {
                    LocalDate d = inv.getInvoiceDate().toLocalDate();
                    boolean afterFrom = fromDate == null || !d.isBefore(fromDate);
                    boolean beforeTo = toDate == null || !d.isAfter(toDate);
                    return afterFrom && beforeTo;
                })
                .mapToDouble(Invoice::getFinalAmount)
                .sum();
    }

    public List<Invoice> getInvoicesBetween(LocalDate fromDate, LocalDate toDate) {
        requireAdmin();
        return salesService.getAllInvoices().stream()
                .filter(inv -> {
                    LocalDate d = inv.getInvoiceDate().toLocalDate();
                    boolean afterFrom = fromDate == null || !d.isBefore(fromDate);
                    boolean beforeTo = toDate == null || !d.isAfter(toDate);
                    return afterFrom && beforeTo;
                })
                .sorted((a, b) -> b.getInvoiceDate().compareTo(a.getInvoiceDate()))
                .collect(Collectors.toList());
    }

    public static class TopProductItem {
        private final String productId;
        private final String productName;
        private final int totalSold;
        private final double totalRevenue;

        public TopProductItem(String productId, String productName, int totalSold, double totalRevenue) {
            this.productId = productId;
            this.productName = productName;
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
        }

        public String getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public int getTotalSold() {
            return totalSold;
        }

        public double getTotalRevenue() {
            return totalRevenue;
        }
    }

    public List<TopProductItem> getTopSellingProducts(int limit) {
        requireAdmin();
        return getTopSellingProducts(salesService.getAllInvoices(), limit);
    }

    public List<TopProductItem> getTopSellingProducts(List<Invoice> invoices, int limit) {
        requireAdmin();
        Map<String, TopProductItem> statsMap = new HashMap<>();

        for (Invoice inv : invoices) {
            for (InvoiceDetail d : inv.getDetails()) {
                statsMap.compute(d.getProductId(), (k, v) -> {
                    if (v == null) {
                        return new TopProductItem(d.getProductId(), d.getProductName(), d.getQuantity(), d.getTotalAmount());
                    } else {
                        return new TopProductItem(
                                d.getProductId(),
                                d.getProductName(),
                                v.getTotalSold() + d.getQuantity(),
                                v.getTotalRevenue() + d.getTotalAmount()
                        );
                    }
                });
            }
        }

        return statsMap.values().stream()
                .sorted((a, b) -> Integer.compare(b.getTotalSold(), a.getTotalSold()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
