package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Customer;
import repository.CustomerRepository;
import util.ValidationUtil;

import java.util.List;

public class CustomerService {
    private final CustomerRepository khoKhachHang;

    private final java.util.function.BooleanSupplier laQuanLy;
    private final java.util.function.Predicate<String> daDuocSuDung;

    public CustomerService(CustomerRepository khoKhachHang, java.util.function.BooleanSupplier laQuanLy,
            java.util.function.Predicate<String> daDuocSuDung) {
        this.laQuanLy = laQuanLy;
        this.daDuocSuDung = daDuocSuDung;
        this.khoKhachHang = khoKhachHang;
    }

    public List<Customer> layDanhSachKhachHang() {
        return khoKhachHang.layTatCa();
    }

    public Customer timKhachTheoMa(String ma) throws NotFoundException {
        return khoKhachHang.timTheoMa(ma).orElseThrow(
                () -> new NotFoundException("Không tìm thấy khách hàng có mã: " + ma));
    }

    public void themKhachHang(Customer khachHang) throws ValidationException, DuplicateIdException {
        kiemTraKhachHang(khachHang);

        if (khoKhachHang.tonTaiMa(khachHang.layMa())) {
            throw new DuplicateIdException("Mã khách hàng '" + khachHang.layMa() + "' đã tồn tại!");
        }

        khoKhachHang.luu(khachHang);
    }

    public void suaKhachHang(Customer khachHang) throws ValidationException, NotFoundException {
        kiemTraKhachHang(khachHang);

        if (!khoKhachHang.tonTaiMa(khachHang.layMa())) {
            throw new NotFoundException(
                    "Không tìm thấy khách hàng có mã '" + khachHang.layMa() + "' để cập nhật!");
        }

        khoKhachHang.capNhat(khachHang);
    }

    public void xoaKhachHang(String ma) throws NotFoundException, ValidationException {
        if (!laQuanLy.getAsBoolean())
            throw new ValidationException("Chỉ quản lý được phép xóa.");
        if (daDuocSuDung.test(ma.trim()))
            throw new ValidationException("Mã đã có trong chứng từ. Hãy giữ lại để đối chiếu lịch sử.");
        if (!khoKhachHang.tonTaiMa(ma)) {
            throw new NotFoundException("Không tìm thấy khách hàng có mã '" + ma + "' để xóa!");
        }
        khoKhachHang.xoaTheoMa(ma);
    }

    public List<Customer> timKhachHang(String tuKhoa) {
        return khoKhachHang.timKiem(tuKhoa);
    }

    private void kiemTraKhachHang(Customer khachHang) throws ValidationException {
        if (khachHang == null)
            throw new ValidationException("Thông tin khách hàng không được rỗng!");
        ValidationUtil.kiemTraBatBuoc(khachHang.layMa(), "Mã khách hàng");
        ValidationUtil.kiemTraBatBuoc(khachHang.layTen(), "Họ và tên khách hàng");
        ValidationUtil.kiemTraBatBuoc(khachHang.laySoDienThoai(), "Số điện thoại");
        ValidationUtil.kiemTraSoDienThoai(khachHang.laySoDienThoai());
        ValidationUtil.kiemTraEmail(khachHang.layEmail());
    }
}
