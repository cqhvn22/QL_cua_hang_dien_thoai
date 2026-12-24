package repository;

import model.Customer;
import java.util.*;

public class CustomerRepository extends FileRepository<Customer> {
    public CustomerRepository() {
        super("customers.dat", Customer.class, Customer::layMa);
    }

    public List<Customer> timKiem(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return layTatCa();
        }
        String tuKhoaThuong = tuKhoa.toLowerCase().trim();
        List<Customer> dsKetQua = new ArrayList<>();
        for (Customer khachHang : layTatCa()) {
            if (khachHang.layMa().toLowerCase().contains(tuKhoaThuong)
                    || khachHang.layTen().toLowerCase().contains(tuKhoaThuong)
                    || (khachHang.laySoDienThoai() != null
                            && khachHang.laySoDienThoai().contains(tuKhoaThuong))) {
                dsKetQua.add(khachHang);
            }
        }
        return dsKetQua;
    }
}
