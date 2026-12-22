package repository;

import model.ImportReceipt;
import java.util.*;

public class ImportReceiptRepository extends FileRepository<ImportReceipt> {
    public ImportReceiptRepository() {
        super("imports.dat", ImportReceipt.class, ImportReceipt::getId);
    }

}
