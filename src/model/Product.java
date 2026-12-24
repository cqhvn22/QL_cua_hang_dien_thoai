package model;

import java.io.*;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maSanPham;
    private String ten;
    private String hang;
    private double giaBan; // Giá bán
    private double giaVon; // Giá vốn nhập
    private int soLuongTon; // Tồn kho
    private String moTa;

    public Product() {}

    public Product(String maSanPham, String ten, String hang, double giaBan, double giaVon, int soLuongTon,
            String moTa) {
        this.maSanPham = maSanPham;
        this.ten = ten;
        this.hang = hang;
        this.giaBan = giaBan;
        this.giaVon = giaVon;
        this.soLuongTon = soLuongTon;
        this.moTa = moTa;
    }

    public String layMa() {
        return maSanPham;
    }

    public void datMa(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String layTen() {
        return ten;
    }

    public void datTen(String ten) {
        this.ten = ten;
    }

    public String layHang() {
        return hang;
    }

    public void datHang(String hang) {
        this.hang = hang;
    }

    public double layGiaBan() {
        return giaBan;
    }

    public void datGiaBan(double giaBan) {
        this.giaBan = giaBan;
    }

    public double layGiaVon() {
        return giaVon;
    }

    public void datGiaVon(double giaVon) {
        this.giaVon = giaVon;
    }

    public int laySoLuongTon() {
        return soLuongTon;
    }

    public void datSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public String layMoTa() {
        return moTa;
    }

    public void datMoTa(String moTa) {
        this.moTa = moTa;
    }

    @Override
    public String toString() {
        return "[" + maSanPham + "] " + ten + " (" + hang + ") - " + soLuongTon + " chiếc";
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("id", String.class),
            new ObjectStreamField("name", String.class),
            new ObjectStreamField("brand", String.class),
            new ObjectStreamField("price", double.class),
            new ObjectStreamField("costPrice", double.class),
            new ObjectStreamField("stockQuantity", int.class),
            new ObjectStreamField("description", String.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("id", maSanPham);
        duLieu.put("name", ten);
        duLieu.put("brand", hang);
        duLieu.put("price", giaBan);
        duLieu.put("costPrice", giaVon);
        duLieu.put("stockQuantity", soLuongTon);
        duLieu.put("description", moTa);
        luongGhi.writeFields();
    }

    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        maSanPham = (String) duLieu.get("id", null);
        ten = (String) duLieu.get("name", null);
        hang = (String) duLieu.get("brand", null);
        giaBan = duLieu.get("price", 0.0);
        giaVon = duLieu.get("costPrice", 0.0);
        soLuongTon = duLieu.get("stockQuantity", 0);
        moTa = (String) duLieu.get("description", null);
    }
}
