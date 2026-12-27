package repository;

import model.Invoice;
import java.util.*;

public class InvoiceRepository extends FileRepository<Invoice> {
    @Override
    protected Invoice copy(Invoice row) { return row.copy(); }

    public InvoiceRepository() {
        super("invoices.dat", Invoice.class, Invoice::getId);
    }

}
