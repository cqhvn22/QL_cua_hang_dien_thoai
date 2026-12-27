package service;

import model.Invoice;
import model.InvoiceDetail;
import model.Role;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {
    private final java.util.function.BooleanSupplier admin;

    private void requireAdmin() {
        if (!admin.getAsBoolean()) throw new SecurityException("Chỉ quản lý được xem thống kê doanh thu.");
    }

    private final ProductService productService;
    private final SalesService salesService;
    private final UserService userService;
    private final CustomerService customerService;

    public StatisticsService(ProductService productService, SalesService salesService,
                             UserService userService, CustomerService customerService, java.util.function.BooleanSupplier admin) {
        this.admin = admin;
        this.productService = productService;
        this.salesService = salesService;
        this.userService = userService;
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

    public List<YearMonth> invoiceMonths() {
        return salesService.getAllInvoices().stream()
                .map(i -> YearMonth.from(i.getInvoiceDate()))
                .distinct().sorted(Comparator.reverseOrder()).toList();
    }

    public List<Invoice> getInvoicesBetween(LocalDate fromDate, LocalDate toDate) {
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

    public record StaffSales(String username, String fullName, int orders, long units, double revenue) {
        private StaffSales add(Invoice invoice) {
            long quantity = invoice.getDetails().stream().mapToLong(InvoiceDetail::getQuantity).sum();
            return new StaffSales(username, fullName, orders + 1, units + quantity, revenue + invoice.getFinalAmount());
        }
    }

    public List<StaffSales> getStaffSales(LocalDate fromDate, LocalDate toDate) {
        var actor = userService.currentReader();
        var rows = new TreeMap<String, StaffSales>(String.CASE_INSENSITIVE_ORDER);
        // Khởi tạo từ danh sách tài khoản để người chưa bán được máy nào vẫn có một dòng.
        if (actor.getRole() == Role.ADMIN) {
            for (var user : userService.getAllUsers())
                rows.put(user.username(), new StaffSales(user.username(), user.fullName(), 0, 0, 0));
        } else {
            rows.put(actor.getUsername(), new StaffSales(actor.getUsername(), actor.getFullName(), 0, 0, 0));
        }
        for (Invoice invoice : getInvoicesBetween(fromDate, toDate)) {
            String name = invoice.getSellerUsername();
            if (name == null || name.isBlank()) name = "Chưa xác định";
            StaffSales row = rows.computeIfAbsent(name, key -> new StaffSales(key, key, 0, 0, 0));
            rows.put(name, row.add(invoice));
        }
        return rows.values().stream().sorted(Comparator.comparingDouble(StaffSales::revenue).reversed()
                .thenComparing(StaffSales::username, String.CASE_INSENSITIVE_ORDER)).toList();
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
