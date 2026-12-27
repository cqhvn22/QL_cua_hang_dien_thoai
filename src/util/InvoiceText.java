package util;

import model.Invoice;
import model.InvoiceDetail;

import java.text.Normalizer;

public final class InvoiceText {
    private static final int WIDTH = 53;
    private static final String BORDER = "=".repeat(WIDTH) + "\n";
    private static final String RULE = "-".repeat(WIDTH) + "\n";

    private InvoiceText() {}

    public static String format(Invoice invoice) {
        StringBuilder out = new StringBuilder(BORDER);
        center(out, "CỬA HÀNG ĐIỆN THOẠI TECHSTORE");
        center(out, "Địa chỉ: TP Hà Nội");
        center(out, "Hotline: 1900 8989");
        out.append(BORDER);
        center(out, "HÓA ĐƠN BÁN HÀNG");
        out.append(RULE);
        line(out, "Mã HĐ      : ", invoice.getId());
        line(out, "Ngày lập   : ", FormatUtil.formatDateTime(invoice.getInvoiceDate()));
        line(out, "Khách hàng : ", invoice.getCustomerName());
        line(out, "Số ĐT      : ", invoice.getCustomerPhone());
        line(out, "Thu ngân   : ", invoice.getSellerUsername());
        out.append(RULE);
        int index = 1;
        for (InvoiceDetail item : invoice.getDetails()) {
            line(out, index++ + ". ", "[" + item.getProductId() + "] " + item.getProductName());
            line(out, "   ", item.getQuantity() + " x " + FormatUtil.formatCurrency(item.getUnitPrice())
                    + " = " + FormatUtil.formatCurrency(item.getTotalAmount()));
        }
        out.append(RULE);
        line(out, "Tổng tiền hàng : ", FormatUtil.formatCurrency(invoice.getTotalAmount()));
        if (invoice.getDiscount() > 0)
            line(out, "Giảm giá       : ", FormatUtil.formatCurrency(invoice.getDiscount()));
        line(out, "THANH TOÁN     : ", FormatUtil.formatCurrency(invoice.getFinalAmount()));
        out.append(BORDER);
        center(out, "CẢM ƠN QUÝ KHÁCH VÀ HẸN GẶP LẠI!");
        center(out, "Bảo hành chính hãng 12 tháng");
        center(out, "1 đổi 1 trong 30 ngày");
        return out.append(BORDER).toString();
    }

    private static void center(StringBuilder out, String text) {
        out.append(" ".repeat((WIDTH - text.length()) / 2)).append(text).append('\n');
    }

    private static void line(StringBuilder out, String prefix, String value) {
        String text = value == null || value.isBlank() ? "---"
                : Normalizer.normalize(value, Normalizer.Form.NFC).strip().replaceAll("\\s+", " ");
        int room = WIDTH - prefix.length();
        out.append(prefix);
        // Ưu tiên ngắt ở khoảng trắng. Mã dài liền nhau vẫn phải in đủ trên các dòng kế tiếp.
        int start = 0;
        while (text.length() - start > room) {
            int end = text.lastIndexOf(' ', start + room);
            if (end <= start) {
                end = start + room;
                if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            }
            out.append(text, start, end).append('\n').append(" ".repeat(prefix.length()));
            start = text.charAt(end) == ' ' ? end + 1 : end;
        }
        out.append(text, start, text.length()).append('\n');
    }
}
