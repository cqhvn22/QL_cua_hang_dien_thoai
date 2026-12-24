import exception.*;
import model.*;
import repository.*;
import service.UserService;
import view.MainFrame;
import view.MainLayout;
import view.LoginPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;

public class StaffCheck extends UiCheck {
    private static void serviceChecks() throws Exception {
        init();
        UserService u = a.getUserService();
        a.onLoginSuccess(u.authenticate("admin", "admin123"));
        u.register("linh", "Tam12345", "Trần Hà Linh", "0901234567", "linh@example.com", Role.EMPLOYEE);
        User entry = new UserRepository().findById("LINH").orElseThrow();
        test("TC21", entry.isTemporary() && util.Passwords.encoded(entry.getPassword()) &&
                rejects(DuplicateIdException.class, () -> u.register(" LINH ", "Tam12345","X","","", Role.ADMIN)) &&
                rejects(ValidationException.class, () -> u.register("sai", "Tam12345","X","123","", Role.EMPLOYEE)),
                "create, hash, duplicate username and invalid contact");
        test("TC22", rejects(UserService.TemporaryPassword.class, () -> u.authenticate("linh","Tam12345")) &&
                rejects(AuthenticationException.class, () -> u.changePassword("linh","Wrong","Moi12345")) &&
                rejects(ValidationException.class, () -> u.changePassword("linh","Tam12345","Tam12345")),
                "temporary password blocked, incorrect and reused password rejected");
        u.changePassword("linh","Tam12345","Moi12345");
        u.updateProfile("linh","Trần Thùy Linh","0901234567","linh@example.com",Role.ADMIN);
        User changed = u.authenticate("linh","Moi12345");
        test("TC23", changed.getRole()==Role.ADMIN && changed.getFullName().contains("Thùy")
                && changed.getCreatedAt().equals(entry.getCreatedAt())
                && rejects(AuthenticationException.class, () -> u.authenticate("linh","Tam12345")), "edit, promote, retain date");
        u.updateProfile("linh","Trần Thùy Linh","0901234567","linh@example.com",Role.EMPLOYEE);
        u.setLocked("linh",true);
        test("TC24", new UserRepository().findById("linh").orElseThrow().isLocked()
                && rejects(AuthenticationException.class, () -> u.authenticate("linh","Moi12345")), "lock and read back");
        u.setLocked("linh",false);
        u.resetPassword("linh","CapLai123");
        test("TC25", rejects(AuthenticationException.class, () -> u.authenticate("linh","Moi12345"))
                && rejects(UserService.TemporaryPassword.class, () -> u.authenticate("linh","CapLai123")),
                "reset invalidates old password and requires replacement");
        a.onLoginSuccess(u.changePassword("linh","CapLai123","Moi123456"));
        test("TC26", rejects(SecurityException.class,u::getAllUsers)
                && rejects(SecurityException.class,()->u.setLocked("admin",true))
                && rejects(SecurityException.class,()->u.resetPassword("admin","Matkhau01"))
                && rejects(SecurityException.class,()->u.register("abc","Test1234","abc","","",Role.ADMIN))
                && rejects(SecurityException.class,()->u.deleteUser("linh"))
                && rejects(SecurityException.class,()->u.updateProfile("linh","A","","",Role.ADMIN)),
                "employee cannot manage users");
        a.onLoginSuccess(u.authenticate("admin","admin123"));
        u.setLocked("nhanvien",true);
        test("TC27", rejects(ValidationException.class,()->u.deleteUser("nhanvien"))
                && rejects(ValidationException.class,()->u.setLocked("admin",true))
                && rejects(ValidationException.class,()->u.updateProfile("admin","Admin","","",Role.EMPLOYEE))
                && rejects(ValidationException.class,()->u.deleteUser("linh")), "protected, linked and active accounts");
        u.setLocked("nhanvien",false);
        u.register("nghi","Matkhau01","Nhân viên thử","","",Role.EMPLOYEE);
        u.setLocked("nghi",true);
        u.deleteUser("nghi");
        test("TC28", !new UserRepository().existsById("nghi") && u.getAllUsers().size()==3, "delete unused locked account");
        Path obstacle = Path.of("data/users.dat.new");
        Files.createDirectory(obstacle);
        try {
            test("TC29", rejects(util.FileIOUtil.StorageException.class,()->u.setLocked("linh",true))
                    && !u.authenticate("linh","Moi123456").isLocked()
                    && !new UserRepository().findById("linh").orElseThrow().isLocked(), "failed write keeps old profile");
        } finally { Files.delete(obstacle); }
    }

    static <T extends Component> void collect(Container root, Class<T> type, List<T> result) {
        for (Component child:root.getComponents()) {
            if (type.isInstance(child)) result.add(type.cast(child));
            if (child instanceof Container nested) collect(nested,type,result);
        }
    }

    static Throwable dialogError;
    static void dialog(String file, String button, String... values) {
        Timer timer = new Timer(180, null);
        timer.addActionListener(e -> {
            for (Window win : Window.getWindows()) if (win instanceof JDialog d && win.isShowing()) {
                timer.stop();
                try {
                    var form = d.getContentPane();
                    List<JTextField> inputs = new ArrayList<>();
                    collect(form,JTextField.class,inputs);
                    if (inputs.size()!=values.length) throw new AssertionError("fields: "+inputs.size());
                    for (int i=0;i<values.length;i++) inputs.get(i).setText(values[i]);
                    BufferedImage image = new BufferedImage(form.getWidth(),form.getHeight(),BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = image.createGraphics();
                    form.printAll(g);
                    g.dispose();
                    ImageIO.write(image,"png",Path.of(file+".png").toFile());
                    List<JButton> buttons = new ArrayList<>();
                    collect(form,JButton.class,buttons);
                    buttons.stream().filter(b->button.equals(b.getText())).findFirst().orElseThrow().doClick(0);
                } catch (Throwable ex) {
                    dialogError=ex;
                    d.dispose();
                }
            }
        });
        timer.start();
    }

    static void swingChecks() throws Exception {
        init();
        f=new MainFrame(a);
        f.addNotify();
        f.setSize(1360,850);
        f.validate();
        m=(MainLayout)get(f,"mainLayout");
        l=(LoginPanel)get(f,"loginPanel");
        login("admin","admin123");
        Object staff=get(m,"staffPanel");
        m.showContentCard("STAFF");
        f.validate();
        JTable table = tbl(staff,"table");
        List<JButton> buttons = new ArrayList<>();
        collect((Container)staff,JButton.class,buttons);
        dialog("create","Tạo tài khoản","hoang","Lê Minh Hoàng","0981234567","hoang@example.com","MatKhau02","MatKhau02");
        buttons.stream().filter(b->"+ Thêm nhân viên".equals(b.getText())).findFirst().orElseThrow().doClick(0);
        if (dialogError!=null) throw new AssertionError(dialogError);
        test("TC30",table.getRowCount()==4 && table.getSelectedRow()>=0, "staff entry via Swing");
        table.setRowSelectionInterval(1,1);
        capture("list");
        for(int w:new int[]{355,480,800,960,1020,1200,1360,1366,1600,1920}) {
            f.setSize(w,w==355?320:w==480?640:w<=960?600:w==1020?680:w==1600?900:w==1366?768:w==1360?850:w==1920?1080:760);
            capture("staff"+w);
            report(m);
        }
        f.setSize(1360,850);
        box(staff,"search").setText("NHANVIEN");
        test("TC31",table.getRowCount()==1 && table.getValueAt(0,1).equals("nhanvien"), "filter account");
        table.setRowSelectionInterval(0,0);
        ((JButton)get(staff,"sales")).doClick(0);
        Object stats=get(m,"statisticsPanel");
        JTable bills=tbl(stats,"tblInvoices");
        f.setSize(1600,900);
        bills.setRowSelectionInterval(0,0);
        capture("seller");
        boolean ok=bills.getRowCount()==1 && bills.getValueAt(0,0).equals("HD001")
                && ((JLabel)get(stats,"lblFilteredRevenue")).getText().equals(util.FormatUtil.formatCurrency(29490000));
        box(stats,"query").setText("HD002");
        ok &= bills.getRowCount()==0;
        box(stats,"query").setText("hd001");
        test("TC32",ok && bills.getRowCount()==1 && tbl(stats,"tblTopProducts").getRowCount()==1,
                "cashier and invoice filters, total=29490000");
        a.onLogout();
        dialog("first","Đổi mật khẩu","Khac12345","Khac12345");
        login("hoang","MatKhau02");
        if (dialogError!=null) throw new AssertionError(dialogError);
        m=(MainLayout)get(f,"mainLayout");
        m.showContentCard("STAFF");
        test("TC33",a.getCurrentUser()!=null && !a.isAdmin() && get(m,"currentCard").equals("DASHBOARD")
                && !((JButton)((java.util.Map<?,?>)get(m,"navButtons")).get("STAFF")).isVisible()
                && a.getUserService().authenticate("hoang","Khac12345").getUsername().equals("hoang"),
                "first login, new password, restricted menu and direct navigation");
        capture("regular");
        dialog("personal","Đổi mật khẩu","Khac12345","DaDoi12345","DaDoi12345");
        Timer acknowledge = new Timer(100, e -> {
            for (Window w: Window.getWindows()) if (w instanceof JDialog d && d.isShowing()
                    && d.getContentPane().getComponent(0) instanceof JOptionPane pane
                    && "Đã đổi mật khẩu.".equals(pane.getMessage())) d.dispose();
        });
        acknowledge.start();
        try { action(m,"changeOwnPassword"); } finally { acknowledge.stop(); }
        if (dialogError != null) throw new AssertionError(dialogError);
        test("TC34",rejects(AuthenticationException.class,()->a.getUserService().authenticate("hoang","Khac12345"))
                && a.getUserService().authenticate("hoang","DaDoi12345").getRole()==Role.EMPLOYEE,
                "self-service password change on Swing");
        a.onLogout();
        login("admin","admin123");
        m=(MainLayout)get(f,"mainLayout");
        m.showContentCard("STAFF");
        staff=get(m,"staffPanel");
        a.getUserService().setLocked("linh",true);
        action(staff,"loadData");
        ((JComboBox<?>)get(staff,"roles")).setSelectedIndex(2);
        ((JComboBox<?>)get(staff,"statuses")).setSelectedIndex(3);
        table = tbl(staff,"table");
        table.setRowSelectionInterval(0,0);
        capture("locked");
        test("TC35",table.getRowCount()==1 && table.getValueAt(0,1).equals("linh") &&
                ((JButton)get(staff,"lock")).getText().equals("Mở khóa"), "filter employees by role and locked status");
    }

    public static void main(String[] args) throws Exception {
        if (!Files.exists(Path.of("../.isolated-tech-check")) || Files.exists(Path.of("data"))
                || !Path.of("").toAbsolutePath().getFileName().toString().equals("staff")) throw new IllegalStateException();
        serviceChecks();
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        UIManager.put("Label.font",util.UIStyle.FONT_REGULAR);
        SwingUtilities.invokeAndWait(()->{
            try { swingChecks(); }
            catch(Exception ex) { throw new RuntimeException(ex); }
            finally { for(Window w:Window.getWindows())w.dispose(); }
        });
    }
}
