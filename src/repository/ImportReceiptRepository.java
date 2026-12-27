package repository;

import model.ImportReceipt;
import java.util.*;

public class ImportReceiptRepository extends FileRepository<ImportReceipt> {
    @Override
    protected ImportReceipt copy(ImportReceipt row) { return row.copy(); }

    public ImportReceiptRepository() {
        super("imports.dat", ImportReceipt.class, ImportReceipt::getId);
    }

}
