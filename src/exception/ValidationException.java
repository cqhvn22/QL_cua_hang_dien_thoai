package exception;

public class ValidationException extends AppException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String thongBao) {
        super(thongBao);
    }
}
