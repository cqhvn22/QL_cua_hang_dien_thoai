package util;

import model.*;
import repository.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataInitializer {

    public static boolean isNewStore() {
        int count = 0;
        for (String name : List.of("users","products","customers","imports","invoices")) {
            if (!java.nio.file.Files.notExists(java.nio.file.Path.of("data", name + ".dat"))) count++;
        }
        if (count == 0 && !new File("data/invoices").exists()) return true;
        if (count != 5) throw new IllegalStateException(
                "Thiếu tệp dữ liệu. Hãy khôi phục đủ 5 tệp .dat từ cùng một bản sao lưu.");
        return false;
    }

    public static void initializeSampleData(UserRepository userRepo, ProductRepository productRepo,
                                           CustomerRepository customerRepo, ImportReceiptRepository importRepo,
                                           InvoiceRepository invoiceRepo) {
        // 1. Users
        List<User> userRows = new ArrayList<>();
        {
            userRows.add(new User("admin", Passwords.hash("admin123"), "Nguyễn Quản Trị", Role.ADMIN, "0988888888", "admin@techstore.vn"));
            userRows.add(new User("nhanvien", Passwords.hash("123456"), "Trần Văn Bán Hàng", Role.EMPLOYEE, "0977777777", "nhanvien@techstore.vn"));
            System.out.println("Đã khởi tạo tài khoản mẫu");
        }

        // 2. Products
        List<Product> productRows = new ArrayList<>();
        {
            productRows.add(new Product("DT01", "iPhone 15 Pro Max 256GB", "Apple", 29990000, 26000000, 15, "Titan Tự Nhiên, Chip A17 Pro"));
            productRows.add(new Product("DT02", "iPhone 14 128GB", "Apple", 17490000, 15000000, 8, "Màn hình Super Retina XDR 6.1 inch"));
            productRows.add(new Product("DT03", "Samsung Galaxy S24 Ultra", "Samsung", 28490000, 24500000, 12, "AI Phone, Snapdragon 8 Gen 3, S-Pen"));
            productRows.add(new Product("DT04", "Samsung Galaxy Z Flip5", "Samsung", 21990000, 18500000, 6, "Màn hình gập Flex Window"));
            productRows.add(new Product("DT05", "Xiaomi 14 Pro 256GB", "Xiaomi", 16990000, 14000000, 20, "Camera Leica Summilux, HyperOS"));
            productRows.add(new Product("DT06", "OPPO Find X7 Ultra", "OPPO", 19500000, 17000000, 3, "2 camera kính tiềm vọng"));
            productRows.add(new Product("DT07", "Vivo X100 Pro 256GB", "Vivo", 18200000, 15800000, 2, "Ống kính Zeiss APO"));
            System.out.println("Đã khởi tạo danh sách sản phẩm mẫu.");
        }

        // 3. Customers
        List<Customer> customerRows = new ArrayList<>();
        {
            customerRows.add(new Customer("KH01", "Nguyễn Văn An", "0987654321", "an.nguyen@gmail.com", "Số 12 Cầu Giấy, Hà Nội"));
            customerRows.add(new Customer("KH02", "Trần Thị Bích", "0912345678", "bich.tran@yahoo.com", "Hải Châu, Đà Nẵng"));
            customerRows.add(new Customer("KH03", "Lê Hoàng Nam", "0909123456", "nam.le@outlook.com", "Quận 1, TP. Hồ Chí Minh"));
            System.out.println("Đã khởi tạo danh sách khách hàng mẫu.");
        }

        // 4. Sample Import Receipt
        List<ImportReceipt> importRows = new ArrayList<>();
        {
            ImportReceipt receipt = new ImportReceipt("PN001", "Tổng kho phân phối FPT Synnex", "admin");
            receipt.setImportDate(LocalDateTime.now().minusDays(3));
            receipt.addDetail(new ImportDetail("DT01", "iPhone 15 Pro Max 256GB", 10, 26000000));
            receipt.addDetail(new ImportDetail("DT03", "Samsung Galaxy S24 Ultra", 10, 24500000));
            importRows.add(receipt);
        }

        // 5. Sample Invoices
        List<Invoice> invoiceRows = new ArrayList<>();
        {
            Invoice inv1 = new Invoice("HD001", "KH01", "Nguyễn Văn An", "0987654321", "nhanvien");
            inv1.setInvoiceDate(LocalDateTime.now().minusDays(2));
            inv1.addDetail(new InvoiceDetail("DT01", "iPhone 15 Pro Max 256GB", 1, 29990000));
            inv1.setDiscount(500000);
            inv1.calculateTotal();
            invoiceRows.add(inv1);

            Invoice inv2 = new Invoice("HD002", "KH02", "Trần Thị Bích", "0912345678", "admin");
            inv2.setInvoiceDate(LocalDateTime.now().minusDays(1));
            inv2.addDetail(new InvoiceDetail("DT03", "Samsung Galaxy S24 Ultra", 1, 28490000));
            inv2.addDetail(new InvoiceDetail("DT05", "Xiaomi 14 Pro 256GB", 1, 16990000));
            inv2.setDiscount(1000000);
            inv2.calculateTotal();
            invoiceRows.add(inv2);
        }
        FileIOUtil.commit(userRepo.prepare(userRows), productRepo.prepare(productRows),
                customerRepo.prepare(customerRows), importRepo.prepare(importRows), invoiceRepo.prepare(invoiceRows));
    }
}
