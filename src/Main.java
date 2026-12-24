import controller.AppController;
import view.MainFrame;
import javax.swing.*;
import java.nio.channels.*;
import java.nio.file.*;

public class Main {
    private static FileChannel channel;
    private static FileLock lock;

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("OptionPane.yesButtonText", "Đồng ý");
        UIManager.put("OptionPane.noButtonText", "Hủy");
        UIManager.put("OptionPane.okButtonText", "Đóng");
        UIManager.put("Label.font", util.UIStyle.FONT_REGULAR);
        try {
            Files.createDirectories(Path.of("data"));
            channel = FileChannel.open(Path.of("data/.store.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            lock = channel.tryLock();
            if (lock == null) throw new IllegalStateException("Cửa hàng đang mở trong một cửa sổ khác.");
            AppController controller = new AppController();
            SwingUtilities.invokeLater(() -> new MainFrame(controller).setVisible(true));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Không thể mở TechStore", JOptionPane.ERROR_MESSAGE);
        }
    }
}
