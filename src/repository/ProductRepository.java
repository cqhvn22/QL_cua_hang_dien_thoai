package repository;

import model.Product;
import java.util.*;

public class ProductRepository extends FileRepository<Product> {
    @Override
    protected Product copy(Product row) { return row.copy(); }

    public ProductRepository() {
        super("products.dat", Product.class, Product::getId);
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lower = keyword.toLowerCase().trim();
        List<Product> results = new ArrayList<>();
        for (Product p : findAll()) {
            if (p.getId().toLowerCase().contains(lower) ||
                p.getName().toLowerCase().contains(lower) ||
                p.getBrand().toLowerCase().contains(lower)) {
                results.add(p);
            }
        }
        return results;
    }
}
