package service;

import exception.*;
import model.Role;
import model.User;
import repository.UserRepository;
import util.Passwords;
import util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class UserService {
    private final UserRepository users;
    private final Supplier<User> session;
    private final Predicate<String> referenced;

    public UserService(UserRepository users, Supplier<User> session, Predicate<String> referenced) {
        this.users = users;
        this.session = session;
        this.referenced = referenced;
    }

    public static final class TemporaryPassword extends AuthenticationException {
        public TemporaryPassword() { super("Hãy đổi mật khẩu tạm trước khi tiếp tục."); }
    }

    public record Profile(String username, String fullName, String phone, String email, Role role,
                          LocalDateTime createdAt, boolean locked, boolean temporary) {
        public String status() {
            return locked ? "Đã khóa" : temporary ? "Chờ đổi mật khẩu" : "Hoạt động";
        }
    }

    private User verify(String username, String password) throws AuthenticationException, ValidationException {
        ValidationUtil.requireNonEmpty(username, "Tên đăng nhập");
        ValidationUtil.requireNonEmpty(password, "Mật khẩu");
        String invalid = "Tài khoản hoặc mật khẩu không chính xác!";
        User user = users.findById(username).orElseThrow(() -> new AuthenticationException(invalid));
        if (!Passwords.matches(password, user.getPassword())) throw new AuthenticationException(invalid);
        if (user.isLocked()) throw new AuthenticationException("Tài khoản đã khóa. Hãy liên hệ quản lý.");
        return user;
    }

    public User authenticate(String username, String password) throws AuthenticationException, ValidationException {
        User user = verify(username, password);
        if (user.isTemporary()) throw new TemporaryPassword();
        if (!Passwords.encoded(user.getPassword())) {
            user = user.copy();
            user.setPassword(Passwords.hash(password));
            users.update(user);
        }
        return user;
    }

    User requireSession() throws ValidationException {
        User actor = session.get();
        if (actor == null || actor.isLocked() || actor.isTemporary() || actor.getRole() == null
                || actor.getUsername() == null || actor.getUsername().isBlank())
            throw new ValidationException("Vui lòng đăng nhập lại để tiếp tục.");
        return actor;
    }

    User currentReader() {
        try { return requireSession(); }
        catch (ValidationException ex) { throw new SecurityException(ex.getMessage(), ex); }
    }

    private User requireAdmin() {
        User actor = session.get();
        if (actor == null || actor.getRole() != Role.ADMIN || actor.isLocked() || actor.isTemporary())
            throw new SecurityException("Chỉ quản lý được quản lý nhân viên.");
        return actor;
    }

    private User editable(String username) throws NotFoundException {
        requireAdmin();
        return users.findById(username).orElseThrow(() -> new NotFoundException("Tài khoản không còn tồn tại.")).copy();
    }

    private void checkOther(User user) throws ValidationException {
        if (requireAdmin().getUsername().equalsIgnoreCase(user.getUsername()))
            throw new ValidationException("Không thể thực hiện thao tác này trên tài khoản đang đăng nhập.");
        if ("admin".equalsIgnoreCase(user.getUsername()))
            throw new ValidationException("Tài khoản quản lý mặc định được bảo vệ.");
    }

    private void validatePassword(String password) throws ValidationException {
        ValidationUtil.requireNonEmpty(password, "Mật khẩu mới");
        if (password.length() < 8 || password.length() > 128 || !password.equals(password.strip()))
            throw new ValidationException("Mật khẩu cần 8 đến 128 ký tự, không có khoảng trắng ở hai đầu.");
    }

    private void setContact(User user, String fullName, String phone, String email) throws ValidationException {
        ValidationUtil.requireNonEmpty(fullName, "Họ và tên");
        phone = phone == null ? "" : phone.strip();
        email = email == null ? "" : email.strip();
        if (fullName.strip().length() > 80 || email.length() > 128)
            throw new ValidationException("Họ tên tối đa 80 ký tự, email tối đa 128 ký tự.");
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateEmail(email);
        user.setFullName(fullName.strip());
        user.setPhone(phone);
        user.setEmail(email);
    }

    public void register(String username, String password, String fullName, String phone, String email, Role role)
            throws ValidationException, DuplicateIdException {
        requireAdmin();
        ValidationUtil.requireNonEmpty(username, "Tên đăng nhập");
        username = username.strip();
        if (!username.matches("[a-zA-Z0-9._-]{3,32}"))
            throw new ValidationException("Tên đăng nhập cần 3 đến 32 ký tự gồm chữ không dấu, số, dấu chấm, gạch dưới hoặc gạch ngang.");
        if (users.existsById(username) || referenced.test(username))
            throw new DuplicateIdException("Tên đăng nhập đã tồn tại hoặc đã gắn với chứng từ.");
        validatePassword(password);
        User user = new User();
        user.setUsername(username);
        setContact(user, fullName, phone, email);
        user.setRole(role == null ? Role.EMPLOYEE : role);
        user.setPassword(Passwords.hash(password));
        user.setTemporary(true);
        users.save(user);
    }

    public List<Profile> getAllUsers() {
        requireAdmin();
        return users.findAll().stream().map(u -> new Profile(u.getUsername(), u.getFullName(), u.getPhone(),
                u.getEmail(), u.getRole(), u.getCreatedAt(), u.isLocked(), u.isTemporary())).toList();
    }

    public void updateProfile(String username, String fullName, String phone, String email, Role role)
            throws ValidationException, NotFoundException {
        User user = editable(username);
        if (role == null) throw new ValidationException("Hãy chọn vai trò.");
        if (user.getRole() != role) checkOther(user);
        setContact(user, fullName, phone, email);
        user.setRole(role);
        users.update(user);
        User current = session.get();
        if (current.getUsername().equalsIgnoreCase(user.getUsername())) {
            current.setFullName(user.getFullName());
            current.setPhone(user.getPhone());
            current.setEmail(user.getEmail());
        }
    }

    public void setLocked(String username, boolean locked) throws NotFoundException, ValidationException {
        User user = editable(username);
        checkOther(user);
        user.setLocked(locked);
        users.update(user);
    }

    public void resetPassword(String username, String temporary) throws NotFoundException, ValidationException {
        User user = editable(username);
        checkOther(user);
        replacePassword(user, temporary, true);
    }

    public User changePassword(String username, String current, String replacement)
            throws AuthenticationException, ValidationException {
        User user = verify(username, current).copy();
        replacePassword(user, replacement, false);
        return user;
    }

    private void replacePassword(User user, String password, boolean temporary) throws ValidationException {
        validatePassword(password);
        if (Passwords.matches(password, user.getPassword()))
            throw new ValidationException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        user.setPassword(Passwords.hash(password));
        user.setTemporary(temporary);
        users.update(user);
    }

    public void deleteUser(String username) throws NotFoundException, ValidationException {
        User user = editable(username);
        checkOther(user);
        if (referenced.test(user.getUsername()))
            throw new ValidationException("Tài khoản đã lập chứng từ. Hãy khóa để giữ lịch sử.");
        if (!user.isLocked()) throw new ValidationException("Hãy khóa tài khoản trước khi xóa.");
        users.deleteById(user.getUsername());
    }
}
