package exception;

public class NotFoundException extends AppException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String thongBao) {
        super(thongBao);
    }
}
