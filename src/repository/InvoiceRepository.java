package repository;

import model.Invoice;
import java.util.*;

public class InvoiceRepository extends FileRepository<Invoice> {
    public InvoiceRepository() {
        super("invoices.dat", Invoice.class, Invoice::getId);
    }

}
