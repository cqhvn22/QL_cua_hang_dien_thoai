package model;

import java.io.*;
import java.time.LocalDateTime;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tenDangNhap;
    private String matKhau;
    private String hoTen;
    private Role vaiTro;
    private String soDienThoai;
    private String diaChiEmail;
    private LocalDateTime ngayTao;

    public User() {
        this.ngayTao = LocalDateTime.now();
    }

    public User(String tenDangNhap, String matKhau, String hoTen, Role vaiTro, String soDienThoai,
            String diaChiEmail) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
        this.soDienThoai = soDienThoai;
        this.diaChiEmail = diaChiEmail;
        this.ngayTao = LocalDateTime.now();
    }

    public String layTenDangNhap() {
        return tenDangNhap;
    }

    public void datTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String layMatKhau() {
        return matKhau;
    }

    public void datMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String layHoTen() {
        return hoTen;
    }

    public void datHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public Role layVaiTro() {
        return vaiTro;
    }

    public void datVaiTro(Role vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String laySoDienThoai() {
        return soDienThoai;
    }

    public void datSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String layEmail() {
        return diaChiEmail;
    }

    public void datEmail(String diaChiEmail) {
        this.diaChiEmail = diaChiEmail;
    }

    public LocalDateTime layNgayTao() {
        return ngayTao;
    }

    public void datNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    // Tài khoản cũ chưa có hai cờ này, mặc định đều là false.
    private boolean biKhoa;
    private boolean matKhauTam;

    public boolean biKhoa() {
        return biKhoa;
    }

    public void datTrangThaiKhoa(boolean giaTri) {
        biKhoa = giaTri;
    }

    public boolean dungMatKhauTam() {
        return matKhauTam;
    }

    public void datMatKhauTam(boolean giaTri) {
        matKhauTam = giaTri;
    }

    public User saoChep() {
        User ketQua = new User(tenDangNhap, matKhau, hoTen, vaiTro, soDienThoai, diaChiEmail);
        ketQua.ngayTao = ngayTao;
        ketQua.biKhoa = biKhoa;
        ketQua.matKhauTam = matKhauTam;
        return ketQua;
    }

    @Override
    public String toString() {
        return hoTen + " (" + tenDangNhap + " - " + vaiTro.layTenHienThi() + ")";
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("username", String.class),
            new ObjectStreamField("password", String.class),
            new ObjectStreamField("fullName", String.class),
            new ObjectStreamField("role", Role.class),
            new ObjectStreamField("phone", String.class),
            new ObjectStreamField("email", String.class),
            new ObjectStreamField("createdAt", LocalDateTime.class),
            new ObjectStreamField("locked", boolean.class),
            new ObjectStreamField("temporary", boolean.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("username", tenDangNhap);
        duLieu.put("password", matKhau);
        duLieu.put("fullName", hoTen);
        duLieu.put("role", vaiTro);
        duLieu.put("phone", soDienThoai);
        duLieu.put("email", diaChiEmail);
        duLieu.put("createdAt", ngayTao);
        duLieu.put("locked", biKhoa);
        duLieu.put("temporary", matKhauTam);
        luongGhi.writeFields();
    }

    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        tenDangNhap = (String) duLieu.get("username", null);
        matKhau = (String) duLieu.get("password", null);
        hoTen = (String) duLieu.get("fullName", null);
        vaiTro = (Role) duLieu.get("role", null);
        soDienThoai = (String) duLieu.get("phone", null);
        diaChiEmail = (String) duLieu.get("email", null);
        ngayTao = (LocalDateTime) duLieu.get("createdAt", null);
        biKhoa = duLieu.get("locked", false);
        matKhauTam = duLieu.get("temporary", false);
    }
}
