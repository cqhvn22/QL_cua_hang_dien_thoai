package repository;

import model.Customer;
import java.util.*;

public class CustomerRepository extends FileRepository<Customer> {
    public CustomerRepository() {
        super("customers.dat", Customer.class, Customer::getId);
    }

    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lower = keyword.toLowerCase().trim();
        List<Customer> results = new ArrayList<>();
        for (Customer c : findAll()) {
            if (c.getId().toLowerCase().contains(lower) ||
                c.getName().toLowerCase().contains(lower) ||
                (c.getPhone() != null && c.getPhone().contains(lower))) {
                results.add(c);
            }
        }
        return results;
    }
}
