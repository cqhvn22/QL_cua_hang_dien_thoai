package exception;

public class InsufficientStockException extends AppException {
    private static final long serialVersionUID = 1L;

    public InsufficientStockException(String thongBao) {
        super(thongBao);
    }
}
