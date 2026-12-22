package util;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardCopyOption.*;

public final class FileIOUtil {
    private static final Path DATA = Path.of("data");
    private static final Path PENDING = DATA.resolve(".pending");
    private static final Set<String> TABLES = Set.of("products.dat", "imports.dat", "invoices.dat",
            "users.dat", "customers.dat");

    public static final class StorageException extends RuntimeException {
        public StorageException(String message, Throwable cause) { super(message, cause); }
    }

    // Publish repository maps only when all replacements are durable on disk.
    public record Change(String file, List<? extends Serializable> rows, Runnable publish) {}

    private static void replace(Path tmp, Path target) throws IOException {
        Files.move(tmp, target, ATOMIC_MOVE, REPLACE_EXISTING);
    }

    private static void checkFile(String name) throws IOException {
        if (!TABLES.contains(name)) throw new IOException("Tên tệp dữ liệu không hợp lệ");
    }

    private static void rollback() throws IOException {
        if (Files.notExists(PENDING)) return;
        List<String> files = Files.readAllLines(PENDING);
        if (files.isEmpty()) throw new IOException("Nhật ký phục hồi không hợp lệ");
        for (String line : files) {
            String name = line.substring(1);
            checkFile(name);
            if (line.startsWith("+")) {
                Path restore = DATA.resolve(name + ".restore");
                Files.copy(DATA.resolve(name + ".bak"), restore, REPLACE_EXISTING);
                replace(restore, DATA.resolve(name));
            } else if (line.startsWith("-")) {
                Files.deleteIfExists(DATA.resolve(name));
            } else throw new IOException("Nhật ký phục hồi không hợp lệ");
        }
        Files.delete(PENDING);
    }

    public static synchronized void recover() {
        try { rollback(); }
        catch (Exception e) {
            throw new StorageException("Không thể phục hồi giao dịch. Giữ nguyên thư mục data và kiểm tra bản sao lưu.", e);
        }
    }

    public static synchronized void commit(Change... changes) {
        String current = "data";
        boolean started = false;
        try {
            Files.createDirectories(DATA);
            if (!Files.notExists(PENDING)) throw new IOException("Cần mở lại ứng dụng để phục hồi giao dịch.");
            List<String> journal = new ArrayList<>();
            for (Change change : changes) {
                current = change.file();
                checkFile(current);
                Path target = DATA.resolve(current);
                Path tmp = DATA.resolve(current + ".new");
                try (FileOutputStream stream = new FileOutputStream(tmp.toFile());
                     ObjectOutputStream out = new ObjectOutputStream(stream)) {
                    out.writeObject(change.rows());
                    out.flush();
                    stream.getFD().sync();
                }
                boolean exists = !Files.notExists(target);
                if (exists) {
                    if (!Files.isRegularFile(target)) throw new IOException("Đích không phải tệp");
                    Files.copy(target, DATA.resolve(current + ".bak"), REPLACE_EXISTING);
                }
                journal.add((exists ? "+" : "-") + current);
            }
            // A remaining marker means that the whole set must be restored on startup.
            Path marker = DATA.resolve(".pending.new");
            Files.write(marker, journal);
            replace(marker, PENDING);
            started = true;
            for (Change change : changes) {
                current = change.file();
                replace(DATA.resolve(current + ".new"), DATA.resolve(current));
            }
            Files.delete(PENDING);
        } catch (IOException e) {
            if (started) recover();
            throw new StorageException("Chưa lưu giao dịch. Kiểm tra quyền ghi và dung lượng cho " + current
                    + ".\n" + e.getMessage(), e);
        }
        for (Change change : changes) change.publish().run();
    }

    public static <T> List<T> loadListFromFile(String name, Class<T> type) {
        Path path = DATA.resolve(name);
        if (Files.notExists(path)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            Object obj = in.readObject();
            if (!(obj instanceof List<?> list)) throw new IOException("Sai cấu trúc");
            List<T> rows = new ArrayList<>();
            for (Object row : list) rows.add(type.cast(Objects.requireNonNull(row)));
            return rows;
        } catch (Exception ex) {
            throw new StorageException("Không đọc được " + path + ". Tệp được giữ nguyên. Kiểm tra bản sao .bak trước khi phục hồi.", ex);
        }
    }

    public static void writeTextFile(String path, String text) {
        Path target = Path.of(path);
        try {
            Files.createDirectories(target.getParent());
            Path tmp = Files.createTempFile(target.getParent(), "bill-", ".tmp");
            try {
                Files.writeString(tmp, text);
                replace(tmp, target);
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException e) {
            throw new StorageException("Không xuất được " + path + ". Kiểm tra quyền ghi rồi xuất lại.", e);
        }
    }

    private FileIOUtil() {}
}
