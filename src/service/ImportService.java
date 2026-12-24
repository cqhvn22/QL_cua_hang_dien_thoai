package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.ImportDetail;
import model.ImportReceipt;
import model.Product;
import repository.ImportReceiptRepository;
import util.ValidationUtil;

import java.util.List;

public class ImportService {
    private final ImportReceiptRepository khoPhieuNhap;
    private final ProductService xuLySanPham;

    public ImportService(ImportReceiptRepository khoPhieuNhap, ProductService xuLySanPham) {
        this.khoPhieuNhap = khoPhieuNhap;
        this.xuLySanPham = xuLySanPham;
    }

    public List<ImportReceipt> layDanhSachPhieuNhap() {
        return khoPhieuNhap.layTatCa();
    }

    public ImportReceipt timPhieuNhapTheoMa(String ma) throws NotFoundException {
        return khoPhieuNhap.timTheoMa(ma).orElseThrow(
                () -> new NotFoundException("Không tìm thấy phiếu nhập: " + ma));
    }

    public synchronized void lapPhieuNhap(ImportReceipt phieuNhap)
            throws ValidationException, DuplicateIdException, NotFoundException {
        if (phieuNhap == null) {
            throw new ValidationException("Phiếu nhập không hợp lệ!");
        }
        ValidationUtil.kiemTraBatBuoc(phieuNhap.layMa(), "Mã phiếu nhập");
        ValidationUtil.kiemTraBatBuoc(phieuNhap.layNhaCungCap(), "Nhà cung cấp");

        if (phieuNhap.layChiTiet() == null || phieuNhap.layChiTiet().isEmpty()) {
            throw new ValidationException("Phiếu nhập phải có ít nhất 1 sản phẩm!");
        }

        if (khoPhieuNhap.tonTaiMa(phieuNhap.layMa())) {
            throw new DuplicateIdException("Mã phiếu nhập '" + phieuNhap.layMa() + "' đã tồn tại!");
        }

        var cacThayDoi = new java.util.LinkedHashMap<String, Product>();
        for (ImportDetail chiTiet : phieuNhap.layChiTiet()) {
            if (chiTiet == null || chiTiet.laySoLuong() <= 0 || !ValidationUtil.tienHopLe(chiTiet.layGiaNhap()))
                throw new ValidationException("Kiểm tra số lượng dương và giá nhập không âm.");
            ValidationUtil.kiemTraBatBuoc(chiTiet.layMaSanPham(), "Mã sản phẩm");
            String khoa = chiTiet.layMaSanPham().trim().toUpperCase(java.util.Locale.ROOT);
            Product sanPham = cacThayDoi.get(khoa);
            if (sanPham == null) {
                sanPham = xuLySanPham.saoChepTonKho(khoa);
                cacThayDoi.put(khoa, sanPham);
            }
            if ((long) sanPham.laySoLuongTon() + chiTiet.laySoLuong() > Integer.MAX_VALUE)
                throw new ValidationException("Số lượng nhập vượt giới hạn.");
            chiTiet.datMaSanPham(sanPham.layMa());
            chiTiet.datTenSanPham(sanPham.layTen());
            chiTiet.datSoLuong(chiTiet.laySoLuong());
            sanPham.datSoLuongTon(sanPham.laySoLuongTon() + chiTiet.laySoLuong());
            if (chiTiet.layGiaNhap() > 0)
                sanPham.datGiaVon(chiTiet.layGiaNhap());
        }
        phieuNhap.tinhTongTien();
        if (!ValidationUtil.tienHopLe(phieuNhap.layTongTien()))
            throw new ValidationException("Tổng giá trị phiếu vượt giới hạn.");
        util.FileIOUtil.luuDongBo(xuLySanPham.chuanBiCapNhatKho(cacThayDoi.values()),
                khoPhieuNhap.chuanBiLuu(List.of(phieuNhap)));
    }
}
