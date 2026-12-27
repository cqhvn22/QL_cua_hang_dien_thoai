package service;

import exception.DuplicateIdException;
import exception.InsufficientStockException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Invoice;
import model.InvoiceDetail;
import model.Product;
import repository.InvoiceRepository;
import util.FileIOUtil;
import util.InvoiceText;
import util.ValidationUtil;

import java.util.List;

public class SalesService {
    private final InvoiceRepository invoiceRepository;
    private final ProductService productService;

    private final UserService userService;

    public SalesService(InvoiceRepository invoiceRepository, ProductService productService, UserService userService) {
        this.userService = userService;
        this.invoiceRepository = invoiceRepository;
        this.productService = productService;
    }

    public List<Invoice> getAllInvoices() {
        var actor = userService.currentReader();
        var invoices = invoiceRepository.findAll();
        if (actor.getRole() != model.Role.ADMIN)
            invoices.removeIf(i -> !actor.getUsername().equalsIgnoreCase(i.getSellerUsername()));
        return invoices;
    }

    public Invoice getInvoiceById(String id) throws NotFoundException, ValidationException {
        var actor = userService.requireSession();
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn: " + id));
        if (actor.getRole() != model.Role.ADMIN && !actor.getUsername().equalsIgnoreCase(invoice.getSellerUsername()))
            throw new ValidationException("Bạn chỉ được xem và xuất hóa đơn do mình lập.");
        return invoice;
    }

    public Invoice createInvoice(Invoice invoice)
            throws ValidationException, DuplicateIdException, InsufficientStockException, NotFoundException {
        // Nhập hàng và bán hàng dùng chung khóa này từ lúc kiểm tra tồn đến khi lưu chứng từ.
        synchronized (productService) {
            return saveInvoice(invoice);
        }
    }

    private Invoice saveInvoice(Invoice invoice)
            throws ValidationException, DuplicateIdException, InsufficientStockException, NotFoundException {
        var actor = userService.requireSession();
        if (invoice == null) {
            throw new ValidationException("Thông tin hóa đơn không hợp lệ!");
        }

        ValidationUtil.requireNonEmpty(invoice.getId(), "Mã hóa đơn");
        ValidationUtil.requireNonEmpty(invoice.getCustomerName(), "Tên khách hàng");

        if (invoice.getDetails() == null || invoice.getDetails().isEmpty()) {
            throw new ValidationException("Giỏ hàng đang trống! Vui lòng chọn ít nhất 1 sản phẩm.");
        }

        if (invoiceRepository.existsById(invoice.getId())) {
            throw new DuplicateIdException("Mã hóa đơn '" + invoice.getId() + "' đã tồn tại!");
        }

        validateFileId(invoice.getId());
        ValidationUtil.validatePhone(invoice.getCustomerPhone());
        // Các dòng cùng mã dùng chung một bản sao sản phẩm để dòng sau chỉ bán được số còn lại.
        var changes = new java.util.LinkedHashMap<String, Product>();
        for (InvoiceDetail detail : invoice.getDetails()) {
            if (detail == null || detail.getQuantity() <= 0 || !ValidationUtil.validMoney(detail.getUnitPrice()))
                throw new ValidationException("Số lượng phải dương, đơn giá phải là số nguyên không âm.");
            ValidationUtil.requireNonEmpty(detail.getProductId(), "Mã sản phẩm");
            String key = detail.getProductId().trim().toUpperCase(java.util.Locale.ROOT);
            Product product = changes.get(key);
            if (product == null) {
                product = productService.getProductById(key);
                changes.put(key, product);
            }
            if (product.getPrice() != detail.getUnitPrice())
                throw new ValidationException("Giá đã đổi. Vui lòng thêm lại " + product.getName() + " vào giỏ.");
            if (product.getStockQuantity() < detail.getQuantity())
                throw new InsufficientStockException("Không đủ hàng cho " + product.getName() + ". Kiểm tra lại giỏ.");
            detail.setProductId(product.getId());
            detail.setProductName(product.getName());
            // Gán lại số lượng để tính lại thành tiền từ đơn giá vừa kiểm tra.
            detail.setQuantity(detail.getQuantity());
            product.setStockQuantity(product.getStockQuantity() - detail.getQuantity());
        }
        invoice.setSellerUsername(actor.getUsername());
        invoice.calculateTotal();
        if (!ValidationUtil.validMoney(invoice.getTotalAmount()) || !ValidationUtil.validMoney(invoice.getDiscount())
                || invoice.getDiscount() > invoice.getTotalAmount())
            throw new ValidationException("Giảm giá phải từ 0 đến tổng tiền hàng.");
        FileIOUtil.commit(productService.prepareStock(changes.values()), invoiceRepository.prepare(List.of(invoice)));
        // Hóa đơn đã lưu và kho đã trừ. Nếu ghi TXT thất bại, chỉ xuất lại tệp để tránh trừ kho lần nữa.
        try { writeInvoice(invoice); }
        catch (FileIOUtil.StorageException e) { throw new ExportFailed(invoice.getId(), e); }
        return invoice;
    }

    public static class ExportFailed extends RuntimeException {
        public ExportFailed(String id, Throwable cause) {
            super("Đã lưu hóa đơn " + id + " và trừ kho. Chưa xuất được TXT. Chọn Xuất lại TXT, không thanh toán lần nữa.", cause);
        }
    }

    private void validateFileId(String id) throws ValidationException {
        if (id == null || !id.matches("[a-zA-Z0-9_-]{1,64}") ||
                id.matches("(?i)CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"))
            throw new ValidationException("Mã hóa đơn chỉ dùng chữ không dấu, số, gạch ngang hoặc gạch dưới.");
    }

    public String exportInvoiceToTxt(String id) throws ValidationException, NotFoundException {
        // Dùng người lập trên hóa đơn đã lưu để kiểm tra quyền xuất lại.
        return writeInvoice(getInvoiceById(id));
    }

    private String writeInvoice(Invoice invoice) throws ValidationException {
        validateFileId(invoice.getId());
        String path = invoicePath(invoice.getId());
        FileIOUtil.writeTextFile(path, InvoiceText.format(invoice));
        return path;
    }

    public static String invoicePath(String id) {
        return "data/invoices/" + id + ".txt";
    }
}
