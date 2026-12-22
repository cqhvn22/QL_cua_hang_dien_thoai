package service;

import exception.AuthenticationException;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Role;
import model.User;
import repository.UserRepository;
import util.ValidationUtil;

import java.util.List;

public class UserService {
    private final UserRepository userRepository;

    private final java.util.function.BooleanSupplier admin;
    public UserService(UserRepository userRepository, java.util.function.BooleanSupplier admin) {
        this.admin = admin;
        this.userRepository = userRepository;
    }

    public User authenticate(String username, String password) throws AuthenticationException, ValidationException {
        ValidationUtil.requireNonEmpty(username, "Tên đăng nhập");
        ValidationUtil.requireNonEmpty(password, "Mật khẩu");

        User user = userRepository.findById(username)
                .orElseThrow(() -> new AuthenticationException("Tài khoản hoặc mật khẩu không chính xác!"));

        if (!util.Passwords.matches(password, user.getPassword())) {
            throw new AuthenticationException("Tài khoản hoặc mật khẩu không chính xác!");
        }

        if (!util.Passwords.encoded(user.getPassword())) {
            String old = user.getPassword();
            user.setPassword(util.Passwords.hash(password));
            try { userRepository.update(user); }
            catch (RuntimeException e) { user.setPassword(old); throw e; }
        }
        return user;
    }

    public void register(String username, String password, String fullName, String phone, String email, Role role)
            throws ValidationException, DuplicateIdException {
        ValidationUtil.requireNonEmpty(username, "Tên đăng nhập");
        ValidationUtil.requireNonEmpty(password, "Mật khẩu");
        if (!admin.getAsBoolean()) throw new ValidationException("Chỉ quản lý được tạo tài khoản.");
        ValidationUtil.requireNonEmpty(fullName, "Họ và tên");
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateEmail(email);

        if (username.length() < 3) {
            throw new ValidationException("Tên đăng nhập phải có ít nhất 3 ký tự!");
        }
        if (password.length() < 6) {
            throw new ValidationException("Mật khẩu phải có ít nhất 6 ký tự!");
        }

        if (userRepository.existsById(username)) {
            throw new DuplicateIdException("Tên đăng nhập '" + username + "' đã tồn tại trên hệ thống!");
        }

        User user = new User(username, util.Passwords.hash(password), fullName, role != null ? role : Role.EMPLOYEE, phone, email);
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        if (!admin.getAsBoolean()) throw new SecurityException("Chỉ quản lý được xem tài khoản.");
        return userRepository.findAll();
    }

    public void deleteUser(String username) throws NotFoundException, ValidationException {
        if (!admin.getAsBoolean()) throw new ValidationException("Chỉ quản lý được xóa tài khoản.");
        if ("admin".equalsIgnoreCase(username.trim())) {
            throw new ValidationException("Không thể xóa tài khoản Quản trị viên mặc định!");
        }
        if (!userRepository.existsById(username)) {
            throw new NotFoundException("Không tìm thấy tài khoản: " + username);
        }
        userRepository.deleteById(username);
    }
}
