package exception;

public class DuplicateIdException extends AppException {
    private static final long serialVersionUID = 1L;

    public DuplicateIdException(String thongBao) {
        super(thongBao);
    }
}
