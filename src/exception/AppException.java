package exception;

public class AppException extends Exception {
    private static final long serialVersionUID = 1L;

    public AppException(String thongBao) {
        super(thongBao);
    }

    public AppException(String thongBao, Throwable nguyenNhan) {
        super(thongBao, nguyenNhan);
    }
}
