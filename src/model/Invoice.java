package model;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maHoaDon;
    private LocalDateTime ngayLap;
    private String maKhachHang;
    private String tenKhachHang;
    private String sdtKhachHang;
    private String tenDangNhapThuNgan;
    private double tongTien;
    private double giamGia;
    private double tienPhaiTra;
    private List<InvoiceDetail> dsChiTiet;

    public Invoice() {
        this.ngayLap = LocalDateTime.now();
        this.dsChiTiet = new ArrayList<>();
    }

    public Invoice(String maHoaDon, String maKhachHang, String tenKhachHang, String sdtKhachHang,
            String tenDangNhapThuNgan) {
        this.maHoaDon = maHoaDon;
        this.maKhachHang = maKhachHang;
        this.tenKhachHang = tenKhachHang;
        this.sdtKhachHang = sdtKhachHang;
        this.tenDangNhapThuNgan = tenDangNhapThuNgan;
        this.ngayLap = LocalDateTime.now();
        this.dsChiTiet = new ArrayList<>();
        this.tongTien = 0;
        this.giamGia = 0;
        this.tienPhaiTra = 0;
    }

    public String layMa() {
        return maHoaDon;
    }

    public void datMa(String maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public LocalDateTime layNgayLap() {
        return ngayLap;
    }

    public void datNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public String layMaKhachHang() {
        return maKhachHang;
    }

    public void datMaKhachHang(String maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String layTenKhachHang() {
        return tenKhachHang;
    }

    public void datTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String laySdtKhachHang() {
        return sdtKhachHang;
    }

    public void datSdtKhachHang(String sdtKhachHang) {
        this.sdtKhachHang = sdtKhachHang;
    }

    public String layTenDangNhapThuNgan() {
        return tenDangNhapThuNgan;
    }

    public void datTenDangNhapThuNgan(String tenDangNhapThuNgan) {
        this.tenDangNhapThuNgan = tenDangNhapThuNgan;
    }

    public double layTongTien() {
        return tongTien;
    }

    public void datTongTien(double tongTien) {
        this.tongTien = tongTien;
        this.tienPhaiTra = this.tongTien - this.giamGia;
    }

    public double layGiamGia() {
        return giamGia;
    }

    public void datGiamGia(double giamGia) {
        this.giamGia = giamGia;
        this.tienPhaiTra = Math.max(0, this.tongTien - this.giamGia);
    }

    public double layTienPhaiTra() {
        return tienPhaiTra;
    }

    public void datTienPhaiTra(double tienPhaiTra) {
        this.tienPhaiTra = tienPhaiTra;
    }

    public List<InvoiceDetail> layChiTiet() {
        return dsChiTiet;
    }

    public void datChiTiet(List<InvoiceDetail> dsChiTiet) {
        this.dsChiTiet = dsChiTiet;
        tinhTongTien();
    }

    public void themChiTiet(InvoiceDetail chiTiet) {
        this.dsChiTiet.add(chiTiet);
        tinhTongTien();
    }

    public void tinhTongTien() {
        this.tongTien = 0;
        if (this.dsChiTiet != null) {
            for (InvoiceDetail dongHang : this.dsChiTiet) {
                this.tongTien += dongHang.layThanhTien();
            }
        }
        this.tienPhaiTra = Math.max(0, this.tongTien - this.giamGia);
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("id", String.class),
            new ObjectStreamField("invoiceDate", LocalDateTime.class),
            new ObjectStreamField("customerId", String.class),
            new ObjectStreamField("customerName", String.class),
            new ObjectStreamField("customerPhone", String.class),
            new ObjectStreamField("sellerUsername", String.class),
            new ObjectStreamField("totalAmount", double.class),
            new ObjectStreamField("discount", double.class),
            new ObjectStreamField("finalAmount", double.class),
            new ObjectStreamField("details", List.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("id", maHoaDon);
        duLieu.put("invoiceDate", ngayLap);
        duLieu.put("customerId", maKhachHang);
        duLieu.put("customerName", tenKhachHang);
        duLieu.put("customerPhone", sdtKhachHang);
        duLieu.put("sellerUsername", tenDangNhapThuNgan);
        duLieu.put("totalAmount", tongTien);
        duLieu.put("discount", giamGia);
        duLieu.put("finalAmount", tienPhaiTra);
        duLieu.put("details", dsChiTiet);
        luongGhi.writeFields();
    }

    @SuppressWarnings("unchecked")
    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        maHoaDon = (String) duLieu.get("id", null);
        ngayLap = (LocalDateTime) duLieu.get("invoiceDate", null);
        maKhachHang = (String) duLieu.get("customerId", null);
        tenKhachHang = (String) duLieu.get("customerName", null);
        sdtKhachHang = (String) duLieu.get("customerPhone", null);
        tenDangNhapThuNgan = (String) duLieu.get("sellerUsername", null);
        tongTien = duLieu.get("totalAmount", 0.0);
        giamGia = duLieu.get("discount", 0.0);
        tienPhaiTra = duLieu.get("finalAmount", 0.0);
        dsChiTiet = (List<InvoiceDetail>) duLieu.get("details", null);
    }
}
