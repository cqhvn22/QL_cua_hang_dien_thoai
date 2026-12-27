package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Product;
import repository.ProductRepository;
import util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class ProductService {
    private final ProductRepository productRepository;

    private final java.util.function.BooleanSupplier admin;
    private final java.util.function.Predicate<String> referenced;

    public ProductService(ProductRepository productRepository, java.util.function.BooleanSupplier admin,
            java.util.function.Predicate<String> referenced) {
        this.admin = admin;
        this.referenced = referenced;
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(String id) throws NotFoundException {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy sản phẩm có mã: " + id));
    }

    public synchronized void addProduct(Product product) throws ValidationException, DuplicateIdException {
        validateProduct(product);

        if (productRepository.existsById(product.getId())) {
            throw new DuplicateIdException("Mã sản phẩm '" + product.getId() + "' đã tồn tại!");
        }

        productRepository.save(product);
    }

    public synchronized void updateProduct(Product product, Product original) throws ValidationException, NotFoundException {
        validateProduct(product);

        Product current = getProductById(product.getId());
        if (original == null || !current.getId().equals(original.getId())
                || current.getStockQuantity() != original.getStockQuantity()
                || current.getCostPrice() != original.getCostPrice() || current.getPrice() != original.getPrice()) {
            throw new ValidationException("Giá hoặc tồn kho đã thay đổi. Vui lòng chọn lại sản phẩm.");
        }
        if (current.getStockQuantity() != product.getStockQuantity())
            throw new ValidationException("Không thể sửa tồn kho trực tiếp. Hãy lập chứng từ kho.");

        productRepository.update(product);
    }

    public synchronized void deleteProduct(String id) throws NotFoundException, ValidationException {
        if (!admin.getAsBoolean()) throw new ValidationException("Chỉ quản lý được phép xóa.");
        if (referenced.test(id.trim())) throw new ValidationException("Mã đã có trong chứng từ. Hãy giữ lại để đối chiếu lịch sử.");
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Không tìm thấy sản phẩm có mã '" + id + "' để xóa!");
        }
        productRepository.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.search(keyword);
    }

    public List<Product> getLowStockProducts(int threshold) {
        List<Product> result = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
            if (p.getStockQuantity() <= threshold) {
                result.add(p);
            }
        }
        return result;
    }

    util.FileIOUtil.Change prepareStock(java.util.Collection<Product> changes) throws ValidationException {
        for (Product product : changes) validateProduct(product);
        return productRepository.prepare(changes);
    }

    private void validateProduct(Product p) throws ValidationException {
        if (p == null) throw new ValidationException("Thông tin sản phẩm không được rỗng!");
        ValidationUtil.requireNonEmpty(p.getId(), "Mã sản phẩm");
        ValidationUtil.requireNonEmpty(p.getName(), "Tên sản phẩm");
        ValidationUtil.requireNonEmpty(p.getBrand(), "Hãng sản xuất");

        if (!ValidationUtil.validMoney(p.getPrice())) {
            throw new ValidationException("Giá bán không được âm (>= 0)!");
        }
        if (!ValidationUtil.validMoney(p.getCostPrice())) {
            throw new ValidationException("Giá nhập không được âm (>= 0)!");
        }
        if (p.getStockQuantity() < 0) {
            throw new ValidationException("Số lượng tồn kho không được âm (>= 0)!");
        }
    }
}
