import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import model.*;
import view.*;
class Pos extends UiCheck {
 static String label;
 static String last;
 static void closeDialogs(){
   for(Window w:Window.getWindows()) if(w instanceof JDialog d && d.isShowing()){
    try{
     last=d.getTitle(); log("Dialog "+label+" = "+last);
     var c=d.getContentPane();var img=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB); var g=img.createGraphics(); c.printAll(g);g.dispose();ImageIO.write(img,"png",new File(label+".png"));
    }catch(Exception ex){ex.printStackTrace();}finally{d.dispose();}
   }
 }
 static void runPos()throws Exception{
  init();f=new MainFrame(a);f.setSize(1600,900);f.addNotify();f.validate();l=(LoginPanel)get(f,"loginPanel");m=(MainLayout)get(f,"mainLayout");
  label="wrong";login("admin","wrong");test("TC01-UI",a.getCurrentUser()==null&&l.isVisible()&&"Lỗi đăng nhập".equals(last),"login denied");
  login("admin","admin123");p.addProduct(prod("TEST01"));
  m.showContentCard("PRODUCT");Object pr=get(m,"productPanel");tbl(pr,"tblProduct").setRowSelectionInterval(7,7);capture("before");
  m.showContentCard("IMPORT");Object imp=get(m,"importPanel");((JComboBox<?>)get(imp,"cbProducts")).setSelectedIndex(7);box(imp,"txtSupplier").setText("Kho Hà Nội");box(imp,"txtReceiptId").setText("PN_TEST");box(imp,"txtQuantity").setText("3");box(imp,"txtImportPrice").setText("7200000");action(imp,"addItemToReceipt");capture("import");label="receipt";action(imp,"saveImportReceipt");tbl(imp,"tblHistory").setRowSelectionInterval(1,1);capture("history");log("TC03 UI stock="+stock());
  m.showContentCard("PRODUCT");tbl(pr,"tblProduct").setRowSelectionInterval(7,7);capture("after");
  Object sales=get(m,"salesPanel");
  for(String id:new String[]{"HD_TEST","LOWCASH","FAILTXT"}){
   m.showContentCard("SALES");box(sales,"txtInvoiceId").setText(id);box(sales,"txtSearchProduct").setText("TEST01");tbl(sales,"tblProducts").setRowSelectionInterval(0,0);
   boolean demo=id.equals("HD_TEST");((JSpinner)get(sales,"spQuantity")).setValue(demo?2:1);action(sales,"addToCart");box(sales,"txtDiscount").setText(demo?"500000":"0");box(sales,"txtCustomerCash").setText(demo?"20000000":id.equals("LOWCASH")?"1000":"10000000");
   if(id.equals("LOWCASH")){box(sales,"txtCustomerName").setText("Khách lẻ");box(sales,"txtCustomerPhone").setText("");}
   Path file=Path.of("data/invoices/"+id+".txt");if(id.equals("FAILTXT"))Files.createDirectories(file);
   capture("cart-"+id);label=id;action(sales,"performCheckout");if(id.equals("LOWCASH")) {
     test("POS short cash",disk()==6 && !Files.exists(file) && !((JButton)get(sales,"btnCheckout")).isEnabled(),"1000 < 10000000");
     action(sales,"clearCart"); continue;
   }
   var v=s.getInvoiceById(id);
   test("POS "+id,v.getCustomerId().equals("KH_LE") && (demo ? last.equals("Thanh toán hoàn tất") : last.equals("Kiểm tra giao dịch")),"guest and expected dialog");log(id+" customer="+v.getCustomerId()+" name="+v.getCustomerName()+" amount="+(long)v.getFinalAmount()+" stock="+disk()+" txt="+Files.isRegularFile(file));
   if(demo){
     m.showContentCard("STATISTICS");var stats=get(m,"statisticsPanel");tbl(stats,"tblInvoices").setRowSelectionInterval(0,0);capture("stat");log("TC16 UI sales="+(long)st.getTotalRevenue());f.dispose();
     init();f=new MainFrame(a);f.setSize(1600,900);f.addNotify();f.validate();l=(LoginPanel)get(f,"loginPanel");m=(MainLayout)get(f,"mainLayout");login("admin","admin123");capture("reopen");log("Reopen stock="+stock()+" sales="+(long)st.getTotalRevenue()+" invoices="+st.getTotalInvoicesCount());sales=get(m,"salesPanel");
   }
  }
 }
 public static void main(String[] args)throws Exception{
  if(!Files.exists(Path.of("../.isolated-tech-check"))||!Path.of("").toAbsolutePath().getFileName().toString().equals("pos")||Files.exists(Path.of("data")))throw new IllegalStateException();
  UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());UIManager.put("Label.font",util.UIStyle.FONT_REGULAR);SwingUtilities.invokeAndWait(()->{javax.swing.Timer t=new javax.swing.Timer(100,e->closeDialogs());t.start();try{runPos();}catch(Exception e){throw new RuntimeException(e);}finally{t.stop();for(Window w:Window.getWindows())w.dispose();}});
 }
}
