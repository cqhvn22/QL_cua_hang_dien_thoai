import controller.AppController;
import view.MainFrame;
import javax.swing.*;
import java.nio.channels.*;
import java.nio.file.*;

public class Main {
    private static FileChannel kenhTep;
    private static FileLock khoaTep;

    public static void main(String[] thamSo) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception boQua) {
        }
        UIManager.put("OptionPane.yesButtonText", "Đồng ý");
        UIManager.put("OptionPane.noButtonText", "Hủy");
        UIManager.put("OptionPane.okButtonText", "Đóng");
        UIManager.put("Label.font", util.UIStyle.CHU_THUONG);
        try {
            Files.createDirectories(Path.of("data"));
            kenhTep = FileChannel.open(
                    Path.of("data/.store.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            khoaTep = kenhTep.tryLock();
            if (khoaTep == null)
                throw new IllegalStateException("Cửa hàng đang mở trong một cửa sổ khác.");
            AppController dieuKhien = new AppController();
            SwingUtilities.invokeLater(() -> new MainFrame(dieuKhien).setVisible(true));
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(
                    null, loi.getMessage(), "Không thể mở TechStore", JOptionPane.ERROR_MESSAGE);
        }
    }
}
