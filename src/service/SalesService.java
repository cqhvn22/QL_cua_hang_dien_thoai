package service;

import exception.DuplicateIdException;
import exception.InsufficientStockException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Invoice;
import model.InvoiceDetail;
import model.Product;
import repository.InvoiceRepository;
import util.FileIOUtil;
import util.FormatUtil;
import util.ValidationUtil;

import java.util.List;

public class SalesService {
    private final InvoiceRepository khoHoaDon;
    private final ProductService xuLySanPham;

    public SalesService(InvoiceRepository khoHoaDon, ProductService xuLySanPham) {
        this.khoHoaDon = khoHoaDon;
        this.xuLySanPham = xuLySanPham;
    }

    public List<Invoice> layDanhSachHoaDon() {
        return khoHoaDon.layTatCa();
    }

    public Invoice timHoaDonTheoMa(String ma) throws NotFoundException {
        return khoHoaDon.timTheoMa(ma).orElseThrow(
                () -> new NotFoundException("Không tìm thấy hóa đơn: " + ma));
    }

    public synchronized Invoice lapHoaDon(Invoice hoaDon)
            throws ValidationException, DuplicateIdException, InsufficientStockException, NotFoundException {
        if (hoaDon == null) {
            throw new ValidationException("Thông tin hóa đơn không hợp lệ!");
        }

        ValidationUtil.kiemTraBatBuoc(hoaDon.layMa(), "Mã hóa đơn");
        ValidationUtil.kiemTraBatBuoc(hoaDon.layTenKhachHang(), "Tên khách hàng");

        if (hoaDon.layChiTiet() == null || hoaDon.layChiTiet().isEmpty()) {
            throw new ValidationException("Giỏ hàng đang trống! Vui lòng chọn ít nhất 1 sản phẩm.");
        }

        if (khoHoaDon.tonTaiMa(hoaDon.layMa())) {
            throw new DuplicateIdException("Mã hóa đơn '" + hoaDon.layMa() + "' đã tồn tại!");
        }

        kiemTraMaHoaDon(hoaDon.layMa());
        ValidationUtil.kiemTraSoDienThoai(hoaDon.laySdtKhachHang());
        var cacThayDoi = new java.util.LinkedHashMap<String, Product>();
        for (InvoiceDetail chiTiet : hoaDon.layChiTiet()) {
            if (chiTiet == null || chiTiet.laySoLuong() <= 0 || !ValidationUtil.tienHopLe(chiTiet.layDonGia()))
                throw new ValidationException("Số lượng phải dương, đơn giá phải là số nguyên không âm.");
            ValidationUtil.kiemTraBatBuoc(chiTiet.layMaSanPham(), "Mã sản phẩm");
            String khoa = chiTiet.layMaSanPham().trim().toUpperCase(java.util.Locale.ROOT);
            Product sanPham = cacThayDoi.get(khoa);
            if (sanPham == null) {
                sanPham = xuLySanPham.saoChepTonKho(khoa);
                cacThayDoi.put(khoa, sanPham);
            }
            if (sanPham.layGiaBan() != chiTiet.layDonGia())
                throw new ValidationException(
                        "Giá đã đổi. Vui lòng thêm lại " + sanPham.layTen() + " vào giỏ.");
            if (sanPham.laySoLuongTon() < chiTiet.laySoLuong())
                throw new InsufficientStockException(
                        "Không đủ hàng cho " + sanPham.layTen() + ". Kiểm tra lại giỏ.");
            chiTiet.datMaSanPham(sanPham.layMa());
            chiTiet.datTenSanPham(sanPham.layTen());
            chiTiet.datSoLuong(chiTiet.laySoLuong());
            sanPham.datSoLuongTon(sanPham.laySoLuongTon() - chiTiet.laySoLuong());
        }
        hoaDon.tinhTongTien();
        if (!ValidationUtil.tienHopLe(hoaDon.layTongTien()) || !ValidationUtil.tienHopLe(hoaDon.layGiamGia())
                || hoaDon.layGiamGia() > hoaDon.layTongTien())
            throw new ValidationException("Giảm giá phải từ 0 đến tổng tiền hàng.");
        FileIOUtil.luuDongBo(
                xuLySanPham.chuanBiCapNhatKho(cacThayDoi.values()), khoHoaDon.chuanBiLuu(List.of(hoaDon)));
        try {
            xuatHoaDonTxt(hoaDon);
        } catch (FileIOUtil.StorageException loi) {
            throw new ExportFailed(hoaDon.layMa(), loi);
        }
        return hoaDon;
    }

    public static class ExportFailed extends RuntimeException {
        public ExportFailed(String ma, Throwable nguyenNhan) {
            super("Đã lưu hóa đơn " + ma
                            + " và trừ kho. Chưa xuất được TXT. Chọn Xuất lại TXT, không thanh toán lần nữa.",
                    nguyenNhan);
        }
    }

    private void kiemTraMaHoaDon(String ma) throws ValidationException {
        if (ma == null || !ma.matches("[a-zA-Z0-9_-]{1,64}")
                || ma.matches("(?i)CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"))
            throw new ValidationException("Mã hóa đơn chỉ dùng chữ không dấu, số, gạch ngang hoặc gạch dưới.");
    }

    public String xuatHoaDonTxt(Invoice hoaDon) throws ValidationException {
        kiemTraMaHoaDon(hoaDon.layMa());
        StringBuilder noiDungHoaDon = new StringBuilder();
        noiDungHoaDon.append("=====================================================\n");
        noiDungHoaDon.append("             CỬA HÀNG ĐIỆN THOẠI TECHSTORE           \n");
        noiDungHoaDon.append("         Địa chỉ: 123 Đường Công Nghệ, TP. Hà Nội    \n");
        noiDungHoaDon.append("                 Hotline: 1900 6868                  \n");
        noiDungHoaDon.append("=====================================================\n");
        noiDungHoaDon.append("                  HÓA ĐƠN BÁN HÀNG                   \n");
        noiDungHoaDon.append("-----------------------------------------------------\n");
        noiDungHoaDon.append(String.format("Mã HĐ      : %s\n", hoaDon.layMa()));
        noiDungHoaDon.append(
                String.format("Ngày lập   : %s\n", FormatUtil.dinhDangNgayGio(hoaDon.layNgayLap())));
        noiDungHoaDon.append(String.format("Khách hàng : %s\n", hoaDon.layTenKhachHang()));
        noiDungHoaDon.append(String.format(
                "Số ĐT      : %s\n", hoaDon.laySdtKhachHang() != null ? hoaDon.laySdtKhachHang() : "---"));
        noiDungHoaDon.append(String.format("Thu ngân   : %s\n", hoaDon.layTenDangNhapThuNgan()));
        noiDungHoaDon.append("-----------------------------------------------------\n");
        noiDungHoaDon.append(String.format(
                "%-4s %-20s %-5s %-12s %-12s\n", "STT", "Tên sản phẩm", "SL", "Đơn giá", "Thành tiền"));
        noiDungHoaDon.append("-----------------------------------------------------\n");

        int viTri = 1;
        for (InvoiceDetail dongHang : hoaDon.layChiTiet()) {
            String tenHang = dongHang.layTenSanPham();
            if (tenHang.length() > 18) {
                tenHang = tenHang.substring(0, 15) + "...";
            }
            noiDungHoaDon.append(String.format("%-4d %-20s %-5d %-12s %-12s\n", viTri++, tenHang,
                    dongHang.laySoLuong(), FormatUtil.dinhDangTien(dongHang.layDonGia()),
                    FormatUtil.dinhDangTien(dongHang.layThanhTien())));
        }

        noiDungHoaDon.append("-----------------------------------------------------\n");
        noiDungHoaDon.append(
                String.format("Tổng tiền hàng : %s\n", FormatUtil.dinhDangTien(hoaDon.layTongTien())));
        if (hoaDon.layGiamGia() > 0) {
            noiDungHoaDon.append(
                    String.format("Giảm giá       : %s\n", FormatUtil.dinhDangTien(hoaDon.layGiamGia())));
        }
        noiDungHoaDon.append(
                String.format("THANH TOÁN     : %s\n", FormatUtil.dinhDangTien(hoaDon.layTienPhaiTra())));
        noiDungHoaDon.append("=====================================================\n");
        noiDungHoaDon.append("           CẢM ƠN QUÝ KHÁCH VÀ HẸN GẶP LẠI!          \n");
        noiDungHoaDon.append("     Bảo hành chính hãng 12 tháng - 1 đổi 1 trong 30 ngày\n");
        noiDungHoaDon.append("=====================================================\n");

        String duongDanTep = "data/invoices/" + hoaDon.layMa() + ".txt";
        FileIOUtil.ghiTepVanBan(duongDanTep, noiDungHoaDon.toString());
        return duongDanTep;
    }
}
