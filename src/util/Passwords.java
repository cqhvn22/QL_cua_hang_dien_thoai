package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;

public final class Passwords {
    private Passwords() {}
    private static final String PREFIX = "pbkdf2-sha256:600000:";

    private static byte[] derive(String value, byte[] salt) {
        PBEKeySpec key = new PBEKeySpec(value.toCharArray(), salt, 600000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded(); }
        catch (GeneralSecurityException ex) { throw new IllegalStateException("Không tạo được khóa mật khẩu", ex); }
        finally { key.clearPassword(); }
    }

    public static String hash(String value) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var enc = Base64.getEncoder();
        return PREFIX + enc.encodeToString(salt) + ":" + enc.encodeToString(derive(value,salt));
    }

    public static boolean encoded(String stored) { return stored.startsWith(PREFIX); }

    public static boolean matches(String input, String stored) {
        if (!encoded(stored)) return stored.equals(input); // Existing local accounts migrate after login.
        String[] parts = stored.substring(PREFIX.length()).split(":");
        var dec = Base64.getDecoder();
        return parts.length == 2 && MessageDigest.isEqual(derive(input, dec.decode(parts[0])), dec.decode(parts[1]));
    }
}
