package model;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ImportReceipt implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maPhieuNhap;
    private LocalDateTime ngayNhap;
    private String nhaCungCap;
    private String nguoiLap;
    private double tongTien;
    private List<ImportDetail> dsChiTiet;

    public ImportReceipt() {
        this.ngayNhap = LocalDateTime.now();
        this.dsChiTiet = new ArrayList<>();
    }

    public ImportReceipt(String maPhieuNhap, String nhaCungCap, String nguoiLap) {
        this.maPhieuNhap = maPhieuNhap;
        this.nhaCungCap = nhaCungCap;
        this.nguoiLap = nguoiLap;
        this.ngayNhap = LocalDateTime.now();
        this.dsChiTiet = new ArrayList<>();
        this.tongTien = 0;
    }

    public String layMa() {
        return maPhieuNhap;
    }

    public void datMa(String maPhieuNhap) {
        this.maPhieuNhap = maPhieuNhap;
    }

    public LocalDateTime layNgayNhap() {
        return ngayNhap;
    }

    public void datNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public String layNhaCungCap() {
        return nhaCungCap;
    }

    public void datNhaCungCap(String nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public String layNguoiLap() {
        return nguoiLap;
    }

    public void datNguoiLap(String nguoiLap) {
        this.nguoiLap = nguoiLap;
    }

    public double layTongTien() {
        return tongTien;
    }

    public void datTongTien(double tongTien) {
        this.tongTien = tongTien;
    }

    public List<ImportDetail> layChiTiet() {
        return dsChiTiet;
    }

    public void datChiTiet(List<ImportDetail> dsChiTiet) {
        this.dsChiTiet = dsChiTiet;
        tinhTongTien();
    }

    public void themChiTiet(ImportDetail chiTiet) {
        this.dsChiTiet.add(chiTiet);
        this.tongTien += chiTiet.layThanhTien();
    }

    public void tinhTongTien() {
        this.tongTien = 0;
        if (this.dsChiTiet != null) {
            for (ImportDetail dongNhap : this.dsChiTiet) {
                this.tongTien += dongNhap.layThanhTien();
            }
        }
    }

    // Dùng tên cũ trong tệp .dat để đọc được dữ liệu của các bản trước.
    private static final ObjectStreamField[] serialPersistentFields = {
            new ObjectStreamField("id", String.class),
            new ObjectStreamField("importDate", LocalDateTime.class),
            new ObjectStreamField("supplier", String.class),
            new ObjectStreamField("createdBy", String.class),
            new ObjectStreamField("totalAmount", double.class),
            new ObjectStreamField("details", List.class),
    };

    private void writeObject(ObjectOutputStream luongGhi) throws IOException {
        ObjectOutputStream.PutField duLieu = luongGhi.putFields();
        duLieu.put("id", maPhieuNhap);
        duLieu.put("importDate", ngayNhap);
        duLieu.put("supplier", nhaCungCap);
        duLieu.put("createdBy", nguoiLap);
        duLieu.put("totalAmount", tongTien);
        duLieu.put("details", dsChiTiet);
        luongGhi.writeFields();
    }

    @SuppressWarnings("unchecked")
    private void readObject(ObjectInputStream luongDoc) throws IOException, ClassNotFoundException {
        ObjectInputStream.GetField duLieu = luongDoc.readFields();
        maPhieuNhap = (String) duLieu.get("id", null);
        ngayNhap = (LocalDateTime) duLieu.get("importDate", null);
        nhaCungCap = (String) duLieu.get("supplier", null);
        nguoiLap = (String) duLieu.get("createdBy", null);
        tongTien = duLieu.get("totalAmount", 0.0);
        dsChiTiet = (List<ImportDetail>) duLieu.get("details", null);
    }
}
