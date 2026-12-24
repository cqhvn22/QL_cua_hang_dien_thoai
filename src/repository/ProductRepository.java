package repository;

import model.Product;
import java.util.*;

public class ProductRepository extends FileRepository<Product> {
    public ProductRepository() {
        super("products.dat", Product.class, Product::layMa);
    }

    public List<Product> timKiem(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return layTatCa();
        }
        String tuKhoaThuong = tuKhoa.toLowerCase().trim();
        List<Product> dsKetQua = new ArrayList<>();
        for (Product sanPham : layTatCa()) {
            if (sanPham.layMa().toLowerCase().contains(tuKhoaThuong)
                    || sanPham.layTen().toLowerCase().contains(tuKhoaThuong)
                    || sanPham.layHang().toLowerCase().contains(tuKhoaThuong)) {
                dsKetQua.add(sanPham);
            }
        }
        return dsKetQua;
    }
}
