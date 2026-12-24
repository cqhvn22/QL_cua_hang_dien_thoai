package util;

import model.*;
import repository.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataInitializer {
    public static boolean laCuaHangMoi() {
        int soTepDaCo = 0;
        for (String tenTep : List.of("users", "products", "customers", "imports", "invoices")) {
            if (!java.nio.file.Files.notExists(java.nio.file.Path.of("data", tenTep + ".dat")))
                soTepDaCo++;
        }
        if (soTepDaCo == 0 && !new File("data/invoices").exists())
            return true;
        if (soTepDaCo != 5)
            throw new IllegalStateException(
                    "Thiếu tệp dữ liệu. Hãy khôi phục đủ 5 tệp .dat từ cùng một bản sao lưu.");
        return false;
    }

    public static void taoDuLieuMau(UserRepository khoTaiKhoan, ProductRepository khoSanPham,
            CustomerRepository khoKhachHang, ImportReceiptRepository khoPhieuNhap,
            InvoiceRepository khoHoaDon) {
        // Tài khoản mẫu
        List<User> dsTaiKhoan = new ArrayList<>();
        {
            dsTaiKhoan.add(new User("admin", Passwords.bamMatKhau("admin123"), "Nguyễn Quản Trị", Role.ADMIN,
                    "0988888888", "admin@techstore.vn"));
            dsTaiKhoan.add(new User("nhanvien", Passwords.bamMatKhau("123456"), "Trần Văn Bán Hàng",
                    Role.EMPLOYEE, "0977777777", "nhanvien@techstore.vn"));
            System.out.println("Đã khởi tạo tài khoản mẫu");
        }

        // Sản phẩm mẫu
        List<Product> dsSanPham = new ArrayList<>();
        {
            dsSanPham.add(new Product("DT01", "iPhone 15 Pro Max 256GB", "Apple", 29990000, 26000000, 15,
                    "Titan Tự Nhiên, Chip A17 Pro"));
            dsSanPham.add(new Product("DT02", "iPhone 14 128GB", "Apple", 17490000, 15000000, 8,
                    "Màn hình Super Retina XDR 6.1 inch"));
            dsSanPham.add(new Product("DT03", "Samsung Galaxy S24 Ultra", "Samsung", 28490000, 24500000, 12,
                    "AI Phone, Snapdragon 8 Gen 3, S-Pen"));
            dsSanPham.add(new Product("DT04", "Samsung Galaxy Z Flip5", "Samsung", 21990000, 18500000, 6,
                    "Màn hình gập Flex Window"));
            dsSanPham.add(new Product("DT05", "Xiaomi 14 Pro 256GB", "Xiaomi", 16990000, 14000000, 20,
                    "Camera Leica Summilux, HyperOS"));
            dsSanPham.add(new Product(
                    "DT06", "OPPO Find X7 Ultra", "OPPO", 19500000, 17000000, 3, "2 camera kính tiềm vọng"));
            dsSanPham.add(new Product(
                    "DT07", "Vivo X100 Pro 256GB", "Vivo", 18200000, 15800000, 2, "Ống kính Zeiss APO"));
            System.out.println("Đã khởi tạo danh sách sản phẩm mẫu.");
        }

        // Khách hàng mẫu
        List<Customer> dsKhachHang = new ArrayList<>();
        {
            dsKhachHang.add(new Customer(
                    "KH01", "Nguyễn Văn An", "0987654321", "an.nguyen@gmail.com", "Số 12 Cầu Giấy, Hà Nội"));
            dsKhachHang.add(new Customer(
                    "KH02", "Trần Thị Bích", "0912345678", "bich.tran@yahoo.com", "Hải Châu, Đà Nẵng"));
            dsKhachHang.add(new Customer(
                    "KH03", "Lê Hoàng Nam", "0909123456", "nam.le@outlook.com", "Quận 1, TP. Hồ Chí Minh"));
            System.out.println("Đã khởi tạo danh sách khách hàng mẫu.");
        }

        // Phiếu nhập mẫu
        List<ImportReceipt> dsPhieuNhap = new ArrayList<>();
        {
            ImportReceipt phieuNhap = new ImportReceipt("PN001", "Tổng kho phân phối FPT Synnex", "admin");
            phieuNhap.datNgayNhap(LocalDateTime.now().minusDays(3));
            phieuNhap.themChiTiet(new ImportDetail("DT01", "iPhone 15 Pro Max 256GB", 10, 26000000));
            phieuNhap.themChiTiet(new ImportDetail("DT03", "Samsung Galaxy S24 Ultra", 10, 24500000));
            dsPhieuNhap.add(phieuNhap);
        }

        // Hóa đơn mẫu
        List<Invoice> dsHoaDon = new ArrayList<>();
        {
            Invoice hoaDon1 = new Invoice("HD001", "KH01", "Nguyễn Văn An", "0987654321", "nhanvien");
            hoaDon1.datNgayLap(LocalDateTime.now().minusDays(2));
            hoaDon1.themChiTiet(new InvoiceDetail("DT01", "iPhone 15 Pro Max 256GB", 1, 29990000));
            hoaDon1.datGiamGia(500000);
            hoaDon1.tinhTongTien();
            dsHoaDon.add(hoaDon1);

            Invoice hoaDon2 = new Invoice("HD002", "KH02", "Trần Thị Bích", "0912345678", "admin");
            hoaDon2.datNgayLap(LocalDateTime.now().minusDays(1));
            hoaDon2.themChiTiet(new InvoiceDetail("DT03", "Samsung Galaxy S24 Ultra", 1, 28490000));
            hoaDon2.themChiTiet(new InvoiceDetail("DT05", "Xiaomi 14 Pro 256GB", 1, 16990000));
            hoaDon2.datGiamGia(1000000);
            hoaDon2.tinhTongTien();
            dsHoaDon.add(hoaDon2);
        }
        FileIOUtil.luuDongBo(khoTaiKhoan.chuanBiLuu(dsTaiKhoan), khoSanPham.chuanBiLuu(dsSanPham),
                khoKhachHang.chuanBiLuu(dsKhachHang), khoPhieuNhap.chuanBiLuu(dsPhieuNhap),
                khoHoaDon.chuanBiLuu(dsHoaDon));
    }
}
