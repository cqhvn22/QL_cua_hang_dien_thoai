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
import util.FormatUtil;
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
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(String id) throws NotFoundException {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn: " + id));
    }

    public Invoice createInvoice(Invoice invoice)
            throws ValidationException, DuplicateIdException, InsufficientStockException, NotFoundException {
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
            detail.setQuantity(detail.getQuantity());
            product.setStockQuantity(product.getStockQuantity() - detail.getQuantity());
        }
        invoice.setSellerUsername(actor.getUsername());
        invoice.calculateTotal();
        if (!ValidationUtil.validMoney(invoice.getTotalAmount()) || !ValidationUtil.validMoney(invoice.getDiscount())
                || invoice.getDiscount() > invoice.getTotalAmount())
            throw new ValidationException("Giảm giá phải từ 0 đến tổng tiền hàng.");
        FileIOUtil.commit(productService.prepareStock(changes.values()), invoiceRepository.prepare(List.of(invoice)));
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
        var actor = userService.requireSession();
        Invoice invoice = getInvoiceById(id);
        if (actor.getRole() != model.Role.ADMIN && !actor.getUsername().equalsIgnoreCase(invoice.getSellerUsername()))
            throw new ValidationException("Chỉ xuất lại được hóa đơn do bạn lập.");
        return writeInvoice(invoice);
    }

    private String writeInvoice(Invoice invoice) throws ValidationException {
        validateFileId(invoice.getId());
        StringBuilder sb = new StringBuilder();
        sb.append("=====================================================\n");
        sb.append("             CỬA HÀNG ĐIỆN THOẠI TECHSTORE           \n");
        sb.append("         Địa chỉ: 123 Đường Công Nghệ, TP. Hà Nội    \n");
        sb.append("                 Hotline: 1900 6868                  \n");
        sb.append("=====================================================\n");
        sb.append("                  HÓA ĐƠN BÁN HÀNG                   \n");
        sb.append("-----------------------------------------------------\n");
        sb.append(String.format("Mã HĐ      : %s\n", invoice.getId()));
        sb.append(String.format("Ngày lập   : %s\n", FormatUtil.formatDateTime(invoice.getInvoiceDate())));
        sb.append(String.format("Khách hàng : %s\n", invoice.getCustomerName()));
        String phone = invoice.getCustomerPhone();
        sb.append(String.format("Số ĐT      : %s\n", phone == null || phone.isBlank() ? "---" : phone));
        sb.append(String.format("Thu ngân   : %s\n", invoice.getSellerUsername()));
        sb.append("-----------------------------------------------------\n");
        int index = 1;
        for (InvoiceDetail d : invoice.getDetails()) {
            sb.append(String.format("%d. [%s] %s\n", index++, d.getProductId(), d.getProductName()));
            sb.append(String.format("   %d x %s = %s\n", d.getQuantity(),
                    FormatUtil.formatCurrency(d.getUnitPrice()), FormatUtil.formatCurrency(d.getTotalAmount())));
        }

        sb.append("-----------------------------------------------------\n");
        sb.append(String.format("Tổng tiền hàng : %s\n", FormatUtil.formatCurrency(invoice.getTotalAmount())));
        if (invoice.getDiscount() > 0) {
            sb.append(String.format("Giảm giá       : %s\n", FormatUtil.formatCurrency(invoice.getDiscount())));
        }
        sb.append(String.format("THANH TOÁN     : %s\n", FormatUtil.formatCurrency(invoice.getFinalAmount())));
        sb.append("=====================================================\n");
        sb.append("           CẢM ƠN QUÝ KHÁCH VÀ HẸN GẶP LẠI!          \n");
        sb.append("     Bảo hành chính hãng 12 tháng - 1 đổi 1 trong 30 ngày\n");
        sb.append("=====================================================\n");

        String filePath = "data/invoices/" + invoice.getId() + ".txt";
        FileIOUtil.writeTextFile(filePath, sb.toString());
        return filePath;
    }
}
