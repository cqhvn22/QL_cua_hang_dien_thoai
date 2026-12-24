package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Product;
import repository.ProductRepository;
import util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class ProductService {
    private final ProductRepository khoSanPham;

    private final java.util.function.BooleanSupplier laQuanLy;
    private final java.util.function.Predicate<String> daDuocSuDung;

    public ProductService(ProductRepository khoSanPham, java.util.function.BooleanSupplier laQuanLy,
            java.util.function.Predicate<String> daDuocSuDung) {
        this.laQuanLy = laQuanLy;
        this.daDuocSuDung = daDuocSuDung;
        this.khoSanPham = khoSanPham;
    }

    public List<Product> layDanhSachSanPham() {
        return khoSanPham.layTatCa();
    }

    public Product timSanPhamTheoMa(String ma) throws NotFoundException {
        return khoSanPham.timTheoMa(ma).orElseThrow(
                () -> new NotFoundException("Không tìm thấy sản phẩm có mã: " + ma));
    }

    public void themSanPham(Product sanPham) throws ValidationException, DuplicateIdException {
        kiemTraSanPham(sanPham);

        if (khoSanPham.tonTaiMa(sanPham.layMa())) {
            throw new DuplicateIdException("Mã sản phẩm '" + sanPham.layMa() + "' đã tồn tại!");
        }

        khoSanPham.luu(sanPham);
    }

    public void suaSanPham(Product sanPham) throws ValidationException, NotFoundException {
        kiemTraSanPham(sanPham);

        if (!khoSanPham.tonTaiMa(sanPham.layMa())) {
            throw new NotFoundException("Không tìm thấy sản phẩm có mã '" + sanPham.layMa() + "' để cập nhật!");
        }

        khoSanPham.capNhat(sanPham);
    }

    public void xoaSanPham(String ma) throws NotFoundException, ValidationException {
        if (!laQuanLy.getAsBoolean())
            throw new ValidationException("Chỉ quản lý được phép xóa.");
        if (daDuocSuDung.test(ma.trim()))
            throw new ValidationException("Mã đã có trong chứng từ. Hãy giữ lại để đối chiếu lịch sử.");
        if (!khoSanPham.tonTaiMa(ma)) {
            throw new NotFoundException("Không tìm thấy sản phẩm có mã '" + ma + "' để xóa!");
        }
        khoSanPham.xoaTheoMa(ma);
    }

    public List<Product> timSanPham(String tuKhoa) {
        return khoSanPham.timKiem(tuKhoa);
    }

    public List<Product> laySanPhamSapHet(int nguong) {
        List<Product> ketQua = new ArrayList<>();
        for (Product sanPham : khoSanPham.layTatCa()) {
            if (sanPham.laySoLuongTon() <= nguong) {
                ketQua.add(sanPham);
            }
        }
        return ketQua;
    }

    Product saoChepTonKho(String ma) throws NotFoundException {
        Product sanPham = timSanPhamTheoMa(ma);
        return new Product(sanPham.layMa(), sanPham.layTen(), sanPham.layHang(), sanPham.layGiaBan(),
                sanPham.layGiaVon(), sanPham.laySoLuongTon(), sanPham.layMoTa());
    }

    util.FileIOUtil.Change chuanBiCapNhatKho(java.util.Collection<Product> cacThayDoi)
            throws ValidationException {
        for (Product sanPham : cacThayDoi)
            kiemTraSanPham(sanPham);
        return khoSanPham.chuanBiLuu(cacThayDoi);
    }

    private void kiemTraSanPham(Product sanPham) throws ValidationException {
        if (sanPham == null)
            throw new ValidationException("Thông tin sản phẩm không được rỗng!");
        ValidationUtil.kiemTraBatBuoc(sanPham.layMa(), "Mã sản phẩm");
        ValidationUtil.kiemTraBatBuoc(sanPham.layTen(), "Tên sản phẩm");
        ValidationUtil.kiemTraBatBuoc(sanPham.layHang(), "Hãng sản xuất");

        if (!ValidationUtil.tienHopLe(sanPham.layGiaBan())) {
            throw new ValidationException("Giá bán không được âm (>= 0)!");
        }
        if (!ValidationUtil.tienHopLe(sanPham.layGiaVon())) {
            throw new ValidationException("Giá nhập không được âm (>= 0)!");
        }
        if (sanPham.laySoLuongTon() < 0) {
            throw new ValidationException("Số lượng tồn kho không được âm (>= 0)!");
        }
    }
}
