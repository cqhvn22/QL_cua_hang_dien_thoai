import controller.AppController;
import exception.*;
import model.*;
import view.*;
import repository.*;
import java.time.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;
import java.io.File;
class UiCheck extends Check {
 static MainFrame f;static MainLayout m;static LoginPanel l;
 static Object get(Object o,String name)throws Exception{var field=o.getClass().getDeclaredField(name);field.setAccessible(true);return field.get(o);}
 static JTextField box(Object o,String name)throws Exception{return (JTextField)get(o,name);}
 static JTable tbl(Object o,String n)throws Exception{return (JTable)get(o,n);}
 static void action(Object o,String n)throws Exception{var method=o.getClass().getDeclaredMethod(n);method.setAccessible(true);method.invoke(o);}
 static void login(String name,String pass)throws Exception{box(l,"txtUsername").setText(name);box(l,"txtPassword").setText(pass);box(l,"txtPassword").postActionEvent();}
 static void capture(String name)throws Exception{
  f.validate();var c=f.getContentPane();BufferedImage img=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);var g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);c.printAll(g);g.dispose();ImageIO.write(img,"png",new File(name+".png"));
 }
 static void report(Container c){
  for(Component x:c.getComponents())if(x.isVisible()){
   if(x instanceof JButton b&&b.getText()!=null&&!b.getText().isEmpty()&&(b.getY()+b.getHeight()>c.getHeight()||b.getX()+b.getWidth()>c.getWidth()))throw new AssertionError("clipped "+b.getText()+" "+b.getBounds()+" parent "+c.getSize());
   if(x instanceof Container k)report(k);
  }
 }
 static void run()throws Exception{
  init(); f=new MainFrame(a);f.addNotify();f.validate();l=(LoginPanel)get(f,"loginPanel");m=(MainLayout)get(f,"mainLayout");
  log("LookAndFeel="+UIManager.getLookAndFeel().getName()+" screen="+Toolkit.getDefaultToolkit().getScreenSize()+" user field empty="+box(l,"txtUsername").getText().isEmpty()+" password empty="+box(l,"txtPassword").getText().isEmpty());
  capture("login");f.setSize(355,320);capture("login-small");f.setSize(1360,850);
  test("TC01",rejects(AuthenticationException.class,()->a.getUserService().authenticate("admin","wrong"))&&a.getCurrentUser()==null&&l.isVisible(),"bad password service, LOGIN visible");
  login("admin","admin123");
  Object product=get(m,"productPanel"),customer=get(m,"customerPanel"),sales=get(m,"salesPanel"),imp=get(m,"importPanel"),stats=get(m,"statisticsPanel");
  var nav=(java.util.Map<?,?>)get(m,"navButtons");
  var del=(JButton)get(product,"btnDelete");var d2=(JButton)get(customer,"btnDelete");var stat=(JButton)nav.get("STATISTICS");
  test("TC07",a.isAdmin()&&m.isVisible()&&del.isEnabled()&&d2.isEnabled()&&stat.isVisible(),"admin Enter, dashboard, delete enabled, statistics visible");
  for(String name:new String[]{"DASHBOARD","PRODUCT","CUSTOMER","IMPORT","SALES","STATISTICS","STAFF"}){
   ((JButton)nav.get(name)).doClick(0);
   if(name.equals("SALES")){
    tbl(sales,"tblProducts").setRowSelectionInterval(0,0);action(sales,"addToCart");
    box(sales,"txtDiscount").setText("500000");test("Direct checkout",((JButton)get(sales,"btnCheckout")).isEnabled(),"valid cart with discount");
   }
   if(name.equals("IMPORT")){action(imp,"addItemToReceipt");}
   if(name.equals("STATISTICS"))tbl(stats,"tblInvoices").setRowSelectionInterval(0,0);
   for(int w:new int[]{355,480,800,960,1020,1200,1360,1366,1600,1920}){
    f.setSize(w,w==355?320:w==480?640:w<=960?600:w==1020?680:w==1600?900:w==1366?768:w==1360?850:w==1920?1080:760);capture(name+w);log(name+" "+f.getSize()+" content="+f.getContentPane().getSize());report(m);
    if(name.equals("SALES"))test("Cart "+w,tbl(sales,"tblCart").getParent().getHeight()>=96,"cart extent="+tbl(sales,"tblCart").getParent().getSize()+" row height="+tbl(sales,"tblCart").getRowHeight());
   }
   if(name.equals("IMPORT")){((JTabbedPane)get(imp,"tabbedPane")).setSelectedIndex(1);tbl(imp,"tblHistory").setRowSelectionInterval(0,0);capture("history");}
  }
  m.showContentCard("SALES");var cb=(JComboBox<?>)get(sales,"cbCustomer");box(sales,"txtCustomerName").setText("Khách lẻ");log("manual customer name, selected id="+((Customer)cb.getSelectedItem()).getId());cb.setSelectedIndex(1);
  m.showContentCard("PRODUCT");m.showContentCard("SALES");test("Preserve customer",cb.getSelectedIndex()==1,"after navigation");
  a.onLogout();test("TC09",a.getCurrentUser()==null&&l.isVisible()&&!m.isVisible(),"session null, LOGIN visible");
  login("nhanvien","123456");
  m=(MainLayout)get(f,"mainLayout");product=get(m,"productPanel");customer=get(m,"customerPanel");imp=get(m,"importPanel");sales=get(m,"salesPanel");
  del=(JButton)get(product,"btnDelete");d2=(JButton)get(customer,"btnDelete");stat=(JButton)((java.util.Map<?,?>)get(m,"navButtons")).get("STATISTICS");
  test("Revenue permission",rejects(SecurityException.class,()->st.getTotalRevenue()),"employee revenue denied");
  test("Employee service",rejects(ValidationException.class,()->p.deleteProduct("DT07")),"delete forbidden");
  test("TC08",!a.isAdmin()&&!del.isEnabled()&&!d2.isEnabled()&&stat.isVisible()&&m.isVisible(),"employee Enter, delete disabled and own sales visible");f.setSize(1360,850);capture("employee");
  m.showContentCard("STATISTICS");
  stats=get(m,"statisticsPanel");
  test("Personal sales",!((JComboBox<?>)get(stats,"seller")).isVisible() && tbl(stats,"tblInvoices").getRowCount()==1
       && tbl(stats,"tblInvoices").getValueAt(0,0).equals("HD001") && st.getStaffSales(null,null).size()==1
       && st.getStaffSales(null,null).get(0).revenue()==29490000,"staff sees only their own sales");
  m.showContentCard("SALES");test("Session reset",tbl(sales,"tblCart").getRowCount()==0&&tbl(imp,"tblImportItems").getRowCount()==0&&!((JButton)get(sales,"btnCheckout")).isEnabled(),"empty cart, receipt, checkout disabled");log("employee sees previous cart rows="+tbl(sales,"tblCart").getRowCount()+" discount="+box(sales,"txtDiscount").getText()+" import rows="+tbl(imp,"tblImportItems").getRowCount());capture("employee-sale");f.dispose();
  var repo=new InvoiceRepository();var x=sale("HD001",1,0);var y=sale("HD002",2,0);y.setInvoiceDate(LocalDateTime.now().minusDays(7));repo.update(x);repo.update(y);init();a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));
  test("TC05",st.getTotalRevenue()==30000000&&st.getTotalInvoicesCount()==2,"10000000 + 20000000 = "+(long)st.getTotalRevenue());
  f=new MainFrame(a);f.addNotify();f.validate();a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));m=(MainLayout)get(f,"mainLayout");m.showContentCard("STATISTICS");stats=get(m,"statisticsPanel");var filter=(JComboBox<?>)get(stats,"cbTimeFilter");filter.setSelectedIndex(1);var top=tbl(stats,"tblTopProducts");var inv=tbl(stats,"tblInvoices");var rev=(JLabel)get(stats,"lblFilteredRevenue");
  test("TC19-KPI",inv.getRowCount()==1&&inv.getValueAt(0,0).equals("HD001")&&rev.getText().equals(util.FormatUtil.formatCurrency(10000000)),"today="+rev.getText()+" rows="+inv.getRowCount());
  test("TC19-top",top.getValueAt(0,2).equals(1),"today sold 1, top sold "+top.getValueAt(0,2));capture("today");
  filter.setSelectedIndex(2);test("7 days",inv.getRowCount()==1,"today and today-7, rows="+inv.getRowCount());capture("week");
  checkPeriods();
 }

 static void checkPeriods()throws Exception{
  f.dispose();
  var repo=new InvoiceRepository();
  var x=sale("HD001",1,500000);
  x.setInvoiceDate(LocalDateTime.of(2024,2,29,23,59));
  x.setSellerUsername("nhanvien");
  var y=sale("HD002",2,1000000);
  y.setInvoiceDate(LocalDateTime.of(2024,12,31,23,59));
  var z=sale("HD003",3,0);
  z.setInvoiceDate(LocalDateTime.of(2023,2,1,0,0));
  var w=sale("HD004",1,0);
  w.setInvoiceDate(LocalDateTime.of(2024,2,1,0,0));
  repo.update(x);repo.update(y);repo.save(z);repo.save(w);
  init();
  f=new MainFrame(a);f.setSize(1360,850);f.addNotify();f.validate();
  a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));
  a.getUserService().register("zero","Demo12345","Nguyễn, An","","",Role.EMPLOYEE);
  m=(MainLayout)get(f,"mainLayout");m.showContentCard("STATISTICS");
  Object stats=get(m,"statisticsPanel");
  var filter=(JComboBox<?>)get(stats,"cbTimeFilter");
  var period=(JComboBox<?>)get(stats,"cbPeriod");
  var tabs=(JTabbedPane)get(stats,"tabs");
  var rev=(JLabel)get(stats,"lblFilteredRevenue");
  filter.setSelectedItem("Theo tháng");
  test("Month options",period.isVisible() && period.getItemCount()==3 && period.getItemAt(0).equals("12/2024")
       && period.getItemAt(1).equals("02/2024") && period.getItemAt(2).equals("02/2023"),"distinct months newest first");
  period.setSelectedItem("02/2024");
  test("Leap month",tbl(stats,"tblInvoices").getRowCount()==2 && rev.getText().equals(util.FormatUtil.formatCurrency(19500000)),
       "include first and last day, separate years");
  capture("month");
  ((JComboBox<?>)get(stats,"seller")).setSelectedItem("nhanvien");
  tabs.setSelectedIndex(1);
  Object team=get(stats,"staffSales");
  JTable bars=tbl(team,"table");
  test("All sellers",bars.getRowCount()==3 && bars.getValueAt(0,1).equals("admin") && bars.getValueAt(1,1).equals("nhanvien")
       && bars.getValueAt(2,4).equals("0 đ") && bars.getValueAt(1,4).equals("9.500.000 đ"),"include zero sales, net revenue in descending order");
  capture("team");
  var write=team.getClass().getDeclaredMethod("writeReport",File.class);
  write.setAccessible(true);
  var monthly=new File("month.txt");
  write.invoke(team,monthly);
  var lines=java.nio.file.Files.readAllLines(monthly.toPath());
  test("Export month",lines.size()==5 && lines.get(0).contains("Tháng 02/2024")
       && lines.get(2).contains("(admin)") && lines.get(3).contains("(nhanvien) - 1 hóa đơn - 1 máy - 9.500.000 đ")
       && lines.get(4).equals("Nguyễn, An (zero) - 0 hóa đơn - 0 máy - 0 đ"),"one TXT line per employee");
  filter.setSelectedItem("Theo năm");
  test("Year options",period.getItemCount()==2 && period.getItemAt(0).equals("2024")
       && rev.getText().equals("38.500.000 đ") && bars.getValueAt(0,2).equals(2)
       && bars.getValueAt(0,3).equals(3L),"two months in one year, quantity and count");
  period.setSelectedItem("2023");
  action(stats,"loadData");
  var annual=new File("year.txt");
  write.invoke(team,annual);
  test("Export year",rev.getText().equals("30.000.000 đ") && java.nio.file.Files.readString(annual.toPath()).contains("Năm 2023"),
       "export follows selected year");
  for(int width:new int[]{480,800,1360}){
   f.setSize(width,width==1360?850:640);capture("team"+width);report(m);
  }
  tabs.setSelectedIndex(0);
  test("Combined filter",tbl(stats,"tblInvoices").getRowCount()==0,"restore seller on the invoices tab");
  a.onLogout();
  a.onLoginSuccess(a.getUserService().authenticate("nhanvien","123456"));
  m=(MainLayout)get(f,"mainLayout");m.showContentCard("STATISTICS");
  stats=get(m,"statisticsPanel");
  ((JComboBox<?>)get(stats,"cbTimeFilter")).setSelectedItem("Theo tháng");
  period=(JComboBox<?>)get(stats,"cbPeriod");
  ((JTabbedPane)get(stats,"tabs")).setSelectedIndex(1);
  team=get(stats,"staffSales");
  var personal=new File("personal.txt");
  write.invoke(team,personal);
  test("Private report",period.getItemCount()==1 && period.getItemAt(0).equals("02/2024")
       && tbl(team,"table").getRowCount()==1 && !java.nio.file.Files.readString(personal.toPath()).contains("admin"),
       "no other seller data in periods, bars or export");
  a.onLogout();
  a.onLoginSuccess(a.getUserService().changePassword("zero","Demo12345","NewPass123"));
  m=(MainLayout)get(f,"mainLayout");m.showContentCard("STATISTICS");
  stats=get(m,"statisticsPanel");
  ((JComboBox<?>)get(stats,"cbTimeFilter")).setSelectedItem("Theo năm");
  ((JTabbedPane)get(stats,"tabs")).setSelectedIndex(1);
  test("No invoices",!((JComboBox<?>)get(stats,"cbPeriod")).isEnabled()
       && tbl(get(stats,"staffSales"),"table").getValueAt(0,4).equals("0 đ"),"empty period list and zero sales");
 }
}
