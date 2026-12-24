package util;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardCopyOption.*;

public final class FileIOUtil {
    private static final Path THU_MUC_DU_LIEU = Path.of("data");
    private static final Path TEP_CHO_GHI = THU_MUC_DU_LIEU.resolve(".pending");
    private static final Set<String> CAC_TEP_DU_LIEU =
            Set.of("products.dat", "imports.dat", "invoices.dat", "users.dat", "customers.dat");

    public static final class StorageException extends RuntimeException {
        public StorageException(String thongBao, Throwable nguyenNhan) {
            super(thongBao, nguyenNhan);
        }
    }

    // Chỉ cập nhật dữ liệu trong bộ nhớ sau khi ghi xong tất cả các tệp.
    public record Change(String tenTep, List<? extends Serializable> cacDong, Runnable capNhatBoNho) {}

    private static void thayTep(Path tepTam, Path tepDich) throws IOException {
        Files.move(tepTam, tepDich, ATOMIC_MOVE, REPLACE_EXISTING);
    }

    private static void kiemTraTenTep(String tenTep) throws IOException {
        if (!CAC_TEP_DU_LIEU.contains(tenTep))
            throw new IOException("Tên tệp dữ liệu không hợp lệ");
    }

    private static void khoiPhucBanSao() throws IOException {
        if (Files.notExists(TEP_CHO_GHI))
            return;
        List<String> cacTep = Files.readAllLines(TEP_CHO_GHI);
        if (cacTep.isEmpty())
            throw new IOException("Nhật ký phục hồi không hợp lệ");
        for (String dong : cacTep) {
            String tenTep = dong.substring(1);
            kiemTraTenTep(tenTep);
            if (dong.startsWith("+")) {
                Path tepKhoiPhuc = THU_MUC_DU_LIEU.resolve(tenTep + ".restore");
                Files.copy(THU_MUC_DU_LIEU.resolve(tenTep + ".bak"), tepKhoiPhuc, REPLACE_EXISTING);
                thayTep(tepKhoiPhuc, THU_MUC_DU_LIEU.resolve(tenTep));
            } else if (dong.startsWith("-")) {
                Files.deleteIfExists(THU_MUC_DU_LIEU.resolve(tenTep));
            } else
                throw new IOException("Nhật ký phục hồi không hợp lệ");
        }
        Files.delete(TEP_CHO_GHI);
    }

    public static synchronized void phucHoiDuLieu() {
        try {
            khoiPhucBanSao();
        } catch (Exception loi) {
            throw new StorageException(
                    "Không thể phục hồi giao dịch. Giữ nguyên thư mục data và kiểm tra bản sao lưu.", loi);
        }
    }

    public static synchronized void luuDongBo(Change... cacThayDoi) {
        String tepHienTai = "data";
        boolean daBatDau = false;
        try {
            Files.createDirectories(THU_MUC_DU_LIEU);
            if (!Files.notExists(TEP_CHO_GHI))
                throw new IOException("Cần mở lại ứng dụng để phục hồi giao dịch.");
            List<String> nhatKy = new ArrayList<>();
            for (Change thayDoi : cacThayDoi) {
                tepHienTai = thayDoi.tenTep();
                kiemTraTenTep(tepHienTai);
                Path tepDich = THU_MUC_DU_LIEU.resolve(tepHienTai);
                Path tepTam = THU_MUC_DU_LIEU.resolve(tepHienTai + ".new");
                try (FileOutputStream luongTep = new FileOutputStream(tepTam.toFile());
                        ObjectOutputStream luongGhi = new ObjectOutputStream(luongTep)) {
                    luongGhi.writeObject(thayDoi.cacDong());
                    luongGhi.flush();
                    luongTep.getFD().sync();
                }
                boolean daTonTai = !Files.notExists(tepDich);
                if (daTonTai) {
                    if (!Files.isRegularFile(tepDich))
                        throw new IOException("Đích không phải tệp");
                    Files.copy(tepDich, THU_MUC_DU_LIEU.resolve(tepHienTai + ".bak"), REPLACE_EXISTING);
                }
                nhatKy.add((daTonTai ? "+" : "-") + tepHienTai);
            }
            // Nếu còn dấu .pending khi mở lại, khôi phục cả nhóm tệp.
            Path dauGhiTam = THU_MUC_DU_LIEU.resolve(".pending.new");
            Files.write(dauGhiTam, nhatKy);
            thayTep(dauGhiTam, TEP_CHO_GHI);
            daBatDau = true;
            for (Change thayDoi : cacThayDoi) {
                tepHienTai = thayDoi.tenTep();
                thayTep(THU_MUC_DU_LIEU.resolve(tepHienTai + ".new"), THU_MUC_DU_LIEU.resolve(tepHienTai));
            }
            Files.delete(TEP_CHO_GHI);
        } catch (IOException loi) {
            if (daBatDau)
                phucHoiDuLieu();
            throw new StorageException("Chưa lưu giao dịch. Kiểm tra quyền ghi và dung lượng cho " + tepHienTai
                            + ".\n" + loi.getMessage(),
                    loi);
        }
        for (Change thayDoi : cacThayDoi)
            thayDoi.capNhatBoNho().run();
    }

    public static <T> List<T> docDanhSach(String tenTep, Class<T> kieu) {
        Path duongDan = THU_MUC_DU_LIEU.resolve(tenTep);
        if (Files.notExists(duongDan))
            return new ArrayList<>();
        try (ObjectInputStream luongDoc = new ObjectInputStream(Files.newInputStream(duongDan))) {
            Object doiTuong = luongDoc.readObject();
            if (!(doiTuong instanceof List<?> danhSach))
                throw new IOException("Sai cấu trúc");
            List<T> cacDong = new ArrayList<>();
            for (Object dong : danhSach)
                cacDong.add(kieu.cast(Objects.requireNonNull(dong)));
            return cacDong;
        } catch (Exception loi) {
            throw new StorageException("Không đọc được " + duongDan
                            + ". Tệp được giữ nguyên. Kiểm tra bản sao .bak trước khi phục hồi.",
                    loi);
        }
    }

    public static void ghiTepVanBan(String duongDan, String noiDung) {
        Path tepDich = Path.of(duongDan);
        try {
            Files.createDirectories(tepDich.getParent());
            Path tepTam = Files.createTempFile(tepDich.getParent(), "bill-", ".tmp");
            try {
                Files.writeString(tepTam, noiDung);
                thayTep(tepTam, tepDich);
            } finally {
                Files.deleteIfExists(tepTam);
            }
        } catch (IOException loi) {
            throw new StorageException(
                    "Không xuất được " + duongDan + ". Kiểm tra quyền ghi rồi xuất lại.", loi);
        }
    }

    private FileIOUtil() {}
}
