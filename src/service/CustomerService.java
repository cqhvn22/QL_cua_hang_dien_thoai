package service;

import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Customer;
import repository.CustomerRepository;
import util.ValidationUtil;

import java.util.List;

public class CustomerService {
    private final CustomerRepository customerRepository;

    private final java.util.function.BooleanSupplier admin;
    private final java.util.function.Predicate<String> referenced;

    public CustomerService(CustomerRepository customerRepository, java.util.function.BooleanSupplier admin,
            java.util.function.Predicate<String> referenced) {
        this.admin = admin;
        this.referenced = referenced;
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) throws NotFoundException {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy khách hàng có mã: " + id));
    }

    public void addCustomer(Customer customer) throws ValidationException, DuplicateIdException {
        validateCustomer(customer);
        if ("KH_LE".equalsIgnoreCase(customer.getId().trim()))
            throw new ValidationException("Mã KH_LE dành cho khách lẻ. Hãy chọn mã khác.");

        if (customerRepository.existsById(customer.getId())) {
            throw new DuplicateIdException("Mã khách hàng '" + customer.getId() + "' đã tồn tại!");
        }

        customerRepository.save(customer);
    }

    public void updateCustomer(Customer customer) throws ValidationException, NotFoundException {
        validateCustomer(customer);

        if (!customerRepository.existsById(customer.getId())) {
            throw new NotFoundException("Không tìm thấy khách hàng có mã '" + customer.getId() + "' để cập nhật!");
        }

        customerRepository.update(customer);
    }

    public void deleteCustomer(String id) throws NotFoundException, ValidationException {
        if (!admin.getAsBoolean()) throw new ValidationException("Chỉ quản lý được phép xóa.");
        if (referenced.test(id.trim())) throw new ValidationException("Mã đã có trong chứng từ. Hãy giữ lại để đối chiếu lịch sử.");
        if (!customerRepository.existsById(id)) {
            throw new NotFoundException("Không tìm thấy khách hàng có mã '" + id + "' để xóa!");
        }
        customerRepository.deleteById(id);
    }

    public List<Customer> searchCustomers(String keyword) {
        return customerRepository.search(keyword);
    }

    private void validateCustomer(Customer c) throws ValidationException {
        if (c == null) throw new ValidationException("Thông tin khách hàng không được rỗng!");
        ValidationUtil.requireNonEmpty(c.getId(), "Mã khách hàng");
        ValidationUtil.requireNonEmpty(c.getName(), "Họ và tên khách hàng");
        ValidationUtil.requireNonEmpty(c.getPhone(), "Số điện thoại");
        ValidationUtil.validatePhone(c.getPhone());
        ValidationUtil.validateEmail(c.getEmail());
    }
}
