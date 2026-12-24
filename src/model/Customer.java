package model;

import java.io.*;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maKhachHang;
    private String ten;
    private String soDienThoai;
    private String diaChiEmail;
    private String diaChi;

    public Customer() {}

    public Customer(String maKhachHang, String ten, String soDienThoai, String diaChiEmail, String diaChi) {
        this.maKhachHang = maKhachHang;
        this.ten = ten;
        this.soDienThoai = soDienThoai;
        this.diaChiEmail = diaChiEmail;
        this.diaChi = diaChi;
    }

    public String layMa() {
        return maKhachHang;
    }

    public void datMa(String maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String layTen() {
        return ten;
    }

    public void datTen(String ten) {
        this.ten = ten;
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

    public String layDiaChi() {
        return diaChi;
    }

    public void datDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    @Override
    public String toString() {
        return ten + " - " + soDienThoai + " (" + maKhachHang + ")";
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("id", String.class),
            new ObjectStreamField("name", String.class),
            new ObjectStreamField("phone", String.class),
            new ObjectStreamField("email", String.class),
            new ObjectStreamField("address", String.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("id", maKhachHang);
        duLieu.put("name", ten);
        duLieu.put("phone", soDienThoai);
        duLieu.put("email", diaChiEmail);
        duLieu.put("address", diaChi);
        luongGhi.writeFields();
    }

    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        maKhachHang = (String) duLieu.get("id", null);
        ten = (String) duLieu.get("name", null);
        soDienThoai = (String) duLieu.get("phone", null);
        diaChiEmail = (String) duLieu.get("email", null);
        diaChi = (String) duLieu.get("address", null);
    }
}
