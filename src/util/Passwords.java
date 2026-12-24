package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;

public final class Passwords {
    private Passwords() {}

    private static final String TIEN_TO = "pbkdf2-sha256:600000:";

    private static byte[] taoKhoa(String giaTri, byte[] muoi) {
        PBEKeySpec thongSoKhoa = new PBEKeySpec(giaTri.toCharArray(), muoi, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(thongSoKhoa)
                    .getEncoded();
        } catch (GeneralSecurityException loi) {
            throw new IllegalStateException("Không tạo được khóa mật khẩu", loi);
        } finally {
            thongSoKhoa.clearPassword();
        }
    }

    public static String bamMatKhau(String giaTri) {
        byte[] muoi = new byte[16];
        new SecureRandom().nextBytes(muoi);
        var boMaHoa = Base64.getEncoder();
        return TIEN_TO + boMaHoa.encodeToString(muoi) + ":" + boMaHoa.encodeToString(taoKhoa(giaTri, muoi));
    }

    public static boolean daBam(String matKhauDaLuu) {
        return matKhauDaLuu.startsWith(TIEN_TO);
    }

    public static boolean khopMatKhau(String duLieuNhap, String matKhauDaLuu) {
        if (!daBam(matKhauDaLuu))
            return matKhauDaLuu.equals(
                    duLieuNhap); // Tài khoản cũ chuyển sang mật khẩu đã băm sau lần đăng nhập thành công.
        String[] cacPhan = matKhauDaLuu.substring(TIEN_TO.length()).split(":");
        var boGiaiMa = Base64.getDecoder();
        return cacPhan.length == 2
                && MessageDigest.isEqual(
                        taoKhoa(duLieuNhap, boGiaiMa.decode(cacPhan[0])), boGiaiMa.decode(cacPhan[1]));
    }
}
