package model;

import java.io.*;

public class InvoiceDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maSanPham;
    private String tenSanPham;
    private int soLuong;
    private double donGia;
    private double thanhTien;

    public InvoiceDetail() {}

    public InvoiceDetail(String maSanPham, String tenSanPham, int soLuong, double donGia) {
        this.maSanPham = maSanPham;
        this.tenSanPham = tenSanPham;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = soLuong * donGia;
    }

    public String layMaSanPham() {
        return maSanPham;
    }

    public void datMaSanPham(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String layTenSanPham() {
        return tenSanPham;
    }

    public void datTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public int laySoLuong() {
        return soLuong;
    }

    public void datSoLuong(int soLuong) {
        this.soLuong = soLuong;
        this.thanhTien = this.soLuong * this.donGia;
    }

    public double layDonGia() {
        return donGia;
    }

    public void datDonGia(double donGia) {
        this.donGia = donGia;
        this.thanhTien = this.soLuong * this.donGia;
    }

    public double layThanhTien() {
        return thanhTien;
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("productId", String.class),
            new ObjectStreamField("productName", String.class),
            new ObjectStreamField("quantity", int.class),
            new ObjectStreamField("unitPrice", double.class),
            new ObjectStreamField("totalAmount", double.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("productId", maSanPham);
        duLieu.put("productName", tenSanPham);
        duLieu.put("quantity", soLuong);
        duLieu.put("unitPrice", donGia);
        duLieu.put("totalAmount", thanhTien);
        luongGhi.writeFields();
    }

    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        maSanPham = (String) duLieu.get("productId", null);
        tenSanPham = (String) duLieu.get("productName", null);
        soLuong = duLieu.get("quantity", 0);
        donGia = duLieu.get("unitPrice", 0.0);
        thanhTien = duLieu.get("totalAmount", 0.0);
    }
}
