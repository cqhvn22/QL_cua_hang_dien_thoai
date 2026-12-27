package controller;

import model.Role;
import model.User;
import repository.*;
import service.*;
import util.DataInitializer;
import view.MainFrame;

public class AppController {
    // Repositories
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final ImportReceiptRepository importReceiptRepository;
    private final InvoiceRepository invoiceRepository;

    // Services
    private final UserService userService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final ImportService importService;
    private final SalesService salesService;
    private final StatisticsService statisticsService;

    // Current Session
    private User currentUser;
    private MainFrame mainFrame;

    public AppController() {
        util.FileIOUtil.recover();
        boolean firstRun = util.DataInitializer.isNewStore();
        this.userRepository = new UserRepository();
        this.productRepository = new ProductRepository();
        this.customerRepository = new CustomerRepository();
        this.importReceiptRepository = new ImportReceiptRepository();
        this.invoiceRepository = new InvoiceRepository();

        // Seed data if first run
        if (firstRun) DataInitializer.initializeSampleData(
                userRepository, productRepository, customerRepository, importReceiptRepository, invoiceRepository
        );

        // Initialize services
        this.userService = new UserService(userRepository, this::getCurrentUser, this::hasDocuments);
        this.productService = new ProductService(productRepository, this::isAdmin, id ->
                invoiceRepository.findAll().stream().flatMap(i -> i.getDetails().stream()).anyMatch(d -> id.equalsIgnoreCase(d.getProductId()))
                || importReceiptRepository.findAll().stream().flatMap(i -> i.getDetails().stream()).anyMatch(d -> id.equalsIgnoreCase(d.getProductId())));
        this.customerService = new CustomerService(customerRepository, this::isAdmin, id ->
                invoiceRepository.findAll().stream().anyMatch(i -> id.equalsIgnoreCase(i.getCustomerId())));
        this.importService = new ImportService(importReceiptRepository, productService, userService);
        this.salesService = new SalesService(invoiceRepository, productService, userService);
        this.statisticsService = new StatisticsService(productService, salesService, importService, customerService, this::isAdmin);
    }

    public void setMainFrame(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public MainFrame getMainFrame() {
        return mainFrame;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    public void onLoginSuccess(User user) {
        this.currentUser = user;
        if (mainFrame != null) {
            mainFrame.onLoginSuccess(user);
        }
    }

    public void onLogout() {
        this.currentUser = null;
        if (mainFrame != null) {
            mainFrame.showCard("LOGIN");
        }
    }

    private boolean hasDocuments(String username) {
        return invoiceRepository.findAll().stream().anyMatch(i -> username.equalsIgnoreCase(i.getSellerUsername()))
                || importReceiptRepository.findAll().stream().anyMatch(r -> username.equalsIgnoreCase(r.getCreatedBy()));
    }

    // Service getters
    public UserService getUserService() {
        return userService;
    }

    public ProductService getProductService() {
        return productService;
    }

    public CustomerService getCustomerService() {
        return customerService;
    }

    public ImportService getImportService() {
        return importService;
    }

    public SalesService getSalesService() {
        return salesService;
    }

    public StatisticsService getStatisticsService() {
        return statisticsService;
    }
}
