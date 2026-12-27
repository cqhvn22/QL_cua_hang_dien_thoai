package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.ImportDetail;
import model.ImportReceipt;
import model.Product;
import repository.ImportReceiptRepository;
import util.ValidationUtil;

import java.util.List;

public class ImportService {
    private final ImportReceiptRepository importReceiptRepository;
    private final ProductService productService;

    private final UserService userService;

    public ImportService(ImportReceiptRepository importReceiptRepository, ProductService productService, UserService userService) {
        this.userService = userService;
        this.importReceiptRepository = importReceiptRepository;
        this.productService = productService;
    }

    public List<ImportReceipt> getAllReceipts() {
        return importReceiptRepository.findAll();
    }

    public ImportReceipt getReceiptById(String id) throws NotFoundException {
        return importReceiptRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập: " + id));
    }

    public void createImportReceipt(ImportReceipt receipt)
            throws ValidationException, DuplicateIdException, NotFoundException {
        synchronized (productService) {
            saveReceipt(receipt);
        }
    }

    private void saveReceipt(ImportReceipt receipt)
            throws ValidationException, DuplicateIdException, NotFoundException {
        var actor = userService.requireSession();
        if (receipt == null) {
            throw new ValidationException("Phiếu nhập không hợp lệ!");
        }
        ValidationUtil.requireNonEmpty(receipt.getId(), "Mã phiếu nhập");
        ValidationUtil.requireNonEmpty(receipt.getSupplier(), "Nhà cung cấp");

        if (receipt.getDetails() == null || receipt.getDetails().isEmpty()) {
            throw new ValidationException("Phiếu nhập phải có ít nhất 1 sản phẩm!");
        }

        if (importReceiptRepository.existsById(receipt.getId())) {
            throw new DuplicateIdException("Mã phiếu nhập '" + receipt.getId() + "' đã tồn tại!");
        }

        var changes = new java.util.LinkedHashMap<String, Product>();
        for (ImportDetail detail : receipt.getDetails()) {
            if (detail == null || detail.getQuantity() <= 0 || !ValidationUtil.validMoney(detail.getImportPrice()))
                throw new ValidationException("Kiểm tra số lượng dương và giá nhập không âm.");
            ValidationUtil.requireNonEmpty(detail.getProductId(), "Mã sản phẩm");
            String key = detail.getProductId().trim().toUpperCase(java.util.Locale.ROOT);
            Product product = changes.get(key);
            if (product == null) {
                product = productService.getProductById(key);
                changes.put(key, product);
            }
            if ((long) product.getStockQuantity() + detail.getQuantity() > Integer.MAX_VALUE)
                throw new ValidationException("Số lượng nhập vượt giới hạn.");
            detail.setProductId(product.getId());
            detail.setProductName(product.getName());
            detail.setQuantity(detail.getQuantity());
            product.setStockQuantity(product.getStockQuantity() + detail.getQuantity());
            if (detail.getImportPrice() > 0) product.setCostPrice(detail.getImportPrice());
        }
        receipt.setCreatedBy(actor.getUsername());
        receipt.calculateTotal();
        if (!ValidationUtil.validMoney(receipt.getTotalAmount()))
            throw new ValidationException("Tổng giá trị phiếu vượt giới hạn.");
        util.FileIOUtil.commit(productService.prepareStock(changes.values()),
                importReceiptRepository.prepare(List.of(receipt)));
    }
}
