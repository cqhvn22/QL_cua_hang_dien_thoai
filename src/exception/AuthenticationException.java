package exception;

public class AuthenticationException extends AppException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String thongBao) {
        super(thongBao);
    }
}
