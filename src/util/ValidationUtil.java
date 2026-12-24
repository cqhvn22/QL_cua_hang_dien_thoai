package util;

import exception.ValidationException;

import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public static void requireNonEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " không được để trống!");
        }
    }

    public static void validatePhone(String phone) throws ValidationException {
        if (phone != null && !phone.trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
                throw new ValidationException("Số điện thoại không hợp lệ! (Phải bắt đầu bằng số 0 và có 10-11 chữ số)");
            }
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        if (email != null && !email.trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
                throw new ValidationException("Email không đúng định dạng!");
            }
        }
    }

    public static boolean validMoney(double value) {
        return Double.isFinite(value) && value >= 0 && value <= 9_000_000_000_000_000L && value == Math.rint(value);
    }

    public static double validatePositiveNumber(String value, String fieldName) throws ValidationException {
        requireNonEmpty(value, fieldName);
        try {
            String cleaned = value.replace(".", "").replace(",", "").trim();
            if (!value.trim().matches("[0-9]+|[0-9]{1,3}([.,][0-9]{3})+")) throw new NumberFormatException();
            double num = Double.parseDouble(cleaned);
            if (!validMoney(num)) {
                throw new ValidationException(fieldName + " phải là số không âm (>= 0)!");
            }
            return num;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " phải là một số hợp lệ!");
        }
    }

    public static int validatePositiveInt(String value, String fieldName) throws ValidationException {
        requireNonEmpty(value, fieldName);
        try {
            String cleaned = value.replace(".", "").replace(",", "").trim();
            if (!value.trim().matches("[0-9]+")) throw new NumberFormatException();
            int num = Integer.parseInt(cleaned);
            if (num < 0) {
                throw new ValidationException(fieldName + " phải là số nguyên không âm (>= 0)!");
            }
            return num;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " phải là một số nguyên hợp lệ!");
        }
    }

    public static int validateStrictPositiveInt(String value, String fieldName) throws ValidationException {
        int num = validatePositiveInt(value, fieldName);
        if (num <= 0) {
            throw new ValidationException(fieldName + " phải lớn hơn 0!");
        }
        return num;
    }
}
