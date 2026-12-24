package service;

import exception.*;
import model.Role;
import model.User;
import repository.UserRepository;
import util.Passwords;
import util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class UserService {
    private final UserRepository khoTaiKhoan;
    private final Supplier<User> phienDangNhap;
    private final Predicate<String> daDuocSuDung;

    public UserService(
            UserRepository khoTaiKhoan, Supplier<User> phienDangNhap, Predicate<String> daDuocSuDung) {
        this.khoTaiKhoan = khoTaiKhoan;
        this.phienDangNhap = phienDangNhap;
        this.daDuocSuDung = daDuocSuDung;
    }

    public static final class TemporaryPassword extends AuthenticationException {
        public TemporaryPassword() {
            super("Hãy đổi mật khẩu tạm trước khi tiếp tục.");
        }
    }

    // Chỉ trả về thông tin hồ sơ, không trả về mật khẩu hay đối tượng gốc.
    public record Profile(String tenDangNhap, String hoTen, String soDienThoai, String diaChiEmail, Role vaiTro,
            LocalDateTime ngayTao, boolean biKhoa, boolean matKhauTam) {
        public String trangThai() {
            return biKhoa ? "Đã khóa" : matKhauTam ? "Chờ đổi mật khẩu" : "Hoạt động";
        }
    }

    private User kiemTraDangNhap(String tenDangNhap, String matKhau)
            throws AuthenticationException, ValidationException {
        ValidationUtil.kiemTraBatBuoc(tenDangNhap, "Tên đăng nhập");
        ValidationUtil.kiemTraBatBuoc(matKhau, "Mật khẩu");
        String thongBaoSai = "Tài khoản hoặc mật khẩu không chính xác!";
        User nguoiDung =
                khoTaiKhoan.timTheoMa(tenDangNhap).orElseThrow(() -> new AuthenticationException(thongBaoSai));
        if (!Passwords.khopMatKhau(matKhau, nguoiDung.layMatKhau()))
            throw new AuthenticationException(thongBaoSai);
        if (nguoiDung.biKhoa())
            throw new AuthenticationException("Tài khoản đã khóa. Hãy liên hệ quản lý.");
        return nguoiDung;
    }

    public User dangNhap(String tenDangNhap, String matKhau)
            throws AuthenticationException, ValidationException {
        User nguoiDung = kiemTraDangNhap(tenDangNhap, matKhau);
        if (nguoiDung.dungMatKhauTam())
            throw new TemporaryPassword();
        if (!Passwords.daBam(nguoiDung.layMatKhau())) {
            nguoiDung = nguoiDung.saoChep();
            nguoiDung.datMatKhau(Passwords.bamMatKhau(matKhau));
            khoTaiKhoan.capNhat(nguoiDung);
        }
        return nguoiDung;
    }

    private User layQuanLyHienTai() {
        User nguoiThaoTac = phienDangNhap.get();
        if (nguoiThaoTac == null || nguoiThaoTac.layVaiTro() != Role.ADMIN || nguoiThaoTac.biKhoa()
                || nguoiThaoTac.dungMatKhauTam())
            throw new SecurityException("Chỉ quản lý được quản lý nhân viên.");
        return nguoiThaoTac;
    }

    private User layTaiKhoanDeSua(String tenDangNhap) throws NotFoundException {
        layQuanLyHienTai();
        return khoTaiKhoan.timTheoMa(tenDangNhap)
                .orElseThrow(() -> new NotFoundException("Tài khoản không còn tồn tại."))
                .saoChep();
    }

    private void kiemTraQuyenSua(User nguoiDung) throws ValidationException {
        if (layQuanLyHienTai().layTenDangNhap().equalsIgnoreCase(nguoiDung.layTenDangNhap()))
            throw new ValidationException("Không thể thực hiện thao tác này trên tài khoản đang đăng nhập.");
        if ("admin".equalsIgnoreCase(nguoiDung.layTenDangNhap()))
            throw new ValidationException("Tài khoản quản lý mặc định được bảo vệ.");
    }

    private void kiemTraMatKhau(String matKhau) throws ValidationException {
        ValidationUtil.kiemTraBatBuoc(matKhau, "Mật khẩu mới");
        if (matKhau.length() < 8 || matKhau.length() > 128 || !matKhau.equals(matKhau.strip()))
            throw new ValidationException("Mật khẩu cần 8 đến 128 ký tự, không có khoảng trắng ở hai đầu.");
    }

    private void capNhatLienHe(User nguoiDung, String hoTen, String soDienThoai, String diaChiEmail)
            throws ValidationException {
        ValidationUtil.kiemTraBatBuoc(hoTen, "Họ và tên");
        soDienThoai = soDienThoai == null ? "" : soDienThoai.strip();
        diaChiEmail = diaChiEmail == null ? "" : diaChiEmail.strip();
        if (hoTen.strip().length() > 80 || diaChiEmail.length() > 128)
            throw new ValidationException("Họ tên tối đa 80 ký tự, email tối đa 128 ký tự.");
        ValidationUtil.kiemTraSoDienThoai(soDienThoai);
        ValidationUtil.kiemTraEmail(diaChiEmail);
        nguoiDung.datHoTen(hoTen.strip());
        nguoiDung.datSoDienThoai(soDienThoai);
        nguoiDung.datEmail(diaChiEmail);
    }

    public void taoTaiKhoan(String tenDangNhap, String matKhau, String hoTen, String soDienThoai,
            String diaChiEmail, Role vaiTro) throws ValidationException, DuplicateIdException {
        layQuanLyHienTai();
        ValidationUtil.kiemTraBatBuoc(tenDangNhap, "Tên đăng nhập");
        tenDangNhap = tenDangNhap.strip();
        if (!tenDangNhap.matches("[a-zA-Z0-9._-]{3,32}"))
            throw new ValidationException("Tên đăng nhập cần 3 đến 32 ký tự gồm chữ không dấu, số, dấu chấm, "
                                          + "gạch dưới hoặc gạch ngang.");
        if (khoTaiKhoan.tonTaiMa(tenDangNhap) || daDuocSuDung.test(tenDangNhap))
            throw new DuplicateIdException("Tên đăng nhập đã tồn tại hoặc đã gắn với chứng từ.");
        kiemTraMatKhau(matKhau);
        User nguoiDung = new User();
        nguoiDung.datTenDangNhap(tenDangNhap);
        capNhatLienHe(nguoiDung, hoTen, soDienThoai, diaChiEmail);
        nguoiDung.datVaiTro(vaiTro == null ? Role.EMPLOYEE : vaiTro);
        nguoiDung.datMatKhau(Passwords.bamMatKhau(matKhau));
        nguoiDung.datMatKhauTam(true);
        khoTaiKhoan.luu(nguoiDung);
    }

    public List<Profile> layDanhSachTaiKhoan() {
        layQuanLyHienTai();
        return khoTaiKhoan.layTatCa()
                .stream()
                .map(nguoiDung
                        -> new Profile(nguoiDung.layTenDangNhap(), nguoiDung.layHoTen(),
                                nguoiDung.laySoDienThoai(), nguoiDung.layEmail(), nguoiDung.layVaiTro(),
                                nguoiDung.layNgayTao(), nguoiDung.biKhoa(), nguoiDung.dungMatKhauTam()))
                .toList();
    }

    public void capNhatHoSo(String tenDangNhap, String hoTen, String soDienThoai, String diaChiEmail,
            Role vaiTro) throws ValidationException, NotFoundException {
        User nguoiDung = layTaiKhoanDeSua(tenDangNhap);
        if (vaiTro == null)
            throw new ValidationException("Hãy chọn vai trò.");
        if (nguoiDung.layVaiTro() != vaiTro)
            kiemTraQuyenSua(nguoiDung);
        capNhatLienHe(nguoiDung, hoTen, soDienThoai, diaChiEmail);
        nguoiDung.datVaiTro(vaiTro);
        khoTaiKhoan.capNhat(nguoiDung);
        User nguoiDangNhap = phienDangNhap.get();
        if (nguoiDangNhap.layTenDangNhap().equalsIgnoreCase(nguoiDung.layTenDangNhap())) {
            nguoiDangNhap.datHoTen(nguoiDung.layHoTen());
            nguoiDangNhap.datSoDienThoai(nguoiDung.laySoDienThoai());
            nguoiDangNhap.datEmail(nguoiDung.layEmail());
        }
    }

    public void datTrangThaiKhoa(String tenDangNhap, boolean biKhoa)
            throws NotFoundException, ValidationException {
        User nguoiDung = layTaiKhoanDeSua(tenDangNhap);
        kiemTraQuyenSua(nguoiDung);
        nguoiDung.datTrangThaiKhoa(biKhoa);
        khoTaiKhoan.capNhat(nguoiDung);
    }

    public void datLaiMatKhau(String tenDangNhap, String matKhauTam)
            throws NotFoundException, ValidationException {
        User nguoiDung = layTaiKhoanDeSua(tenDangNhap);
        kiemTraQuyenSua(nguoiDung);
        luuMatKhauMoi(nguoiDung, matKhauTam, true);
    }

    public User doiMatKhau(String tenDangNhap, String matKhauHienTai, String matKhauMoi)
            throws AuthenticationException, ValidationException {
        User nguoiDung = kiemTraDangNhap(tenDangNhap, matKhauHienTai).saoChep();
        luuMatKhauMoi(nguoiDung, matKhauMoi, false);
        return nguoiDung;
    }

    private void luuMatKhauMoi(User nguoiDung, String matKhau, boolean matKhauTam) throws ValidationException {
        kiemTraMatKhau(matKhau);
        if (Passwords.khopMatKhau(matKhau, nguoiDung.layMatKhau()))
            throw new ValidationException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        nguoiDung.datMatKhau(Passwords.bamMatKhau(matKhau));
        nguoiDung.datMatKhauTam(matKhauTam);
        khoTaiKhoan.capNhat(nguoiDung);
    }

    public void xoaTaiKhoan(String tenDangNhap) throws NotFoundException, ValidationException {
        User nguoiDung = layTaiKhoanDeSua(tenDangNhap);
        kiemTraQuyenSua(nguoiDung);
        if (daDuocSuDung.test(nguoiDung.layTenDangNhap()))
            throw new ValidationException("Tài khoản đã lập chứng từ. Hãy khóa để giữ lịch sử.");
        if (!nguoiDung.biKhoa())
            throw new ValidationException("Hãy khóa tài khoản trước khi xóa.");
        khoTaiKhoan.xoaTheoMa(nguoiDung.layTenDangNhap());
    }
}
