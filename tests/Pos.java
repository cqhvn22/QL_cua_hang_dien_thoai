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
 static final java.util.List<Path> opened=new ArrayList<>();
 static void init(){
  Check.init(new controller.AppController(){
   @Override public void openInvoice(String path){
    if(!Files.isRegularFile(Path.of(path)))throw new AssertionError("Missing invoice "+path);
    opened.add(Path.of(path));
   }
  });
 }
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
  label="password-space";login("admin","admin123 ");
  test("Exact password",a.getCurrentUser()==null,"extra space does not authenticate");
  login("admin","admin123");p.addProduct(prod("TEST01"));
  m.showContentCard("PRODUCT");Object pr=get(m,"productPanel");tbl(pr,"tblProduct").setRowSelectionInterval(7,7);capture("before");
  m.showContentCard("IMPORT");Object imp=get(m,"importPanel");((JComboBox<?>)get(imp,"cbProducts")).setSelectedIndex(7);box(imp,"txtSupplier").setText("Kho Hà Nội");box(imp,"txtReceiptId").setText("PN_TEST");box(imp,"txtQuantity").setText("3");box(imp,"txtImportPrice").setText("7200000");action(imp,"addItemToReceipt");capture("import");label="receipt";action(imp,"saveImportReceipt");tbl(imp,"tblHistory").setRowSelectionInterval(1,1);capture("history");log("TC03 UI stock="+stock());
  test("Stock locked",!box(pr,"txtStock").isEditable(),"selected product");
  m.showContentCard("PRODUCT");
  test("Clear stale form",box(pr,"txtId").getText().isEmpty() && box(pr,"txtStock").isEditable(),"return from import");
  tbl(pr,"tblProduct").setRowSelectionInterval(7,7);capture("after");
  test("Reload product",box(pr,"txtStock").getText().equals("8")
       && util.ValidationUtil.validatePositiveNumber(box(pr,"txtCostPrice").getText(),"Giá nhập")==7200000,"new stock and cost");
  Object sales=get(m,"salesPanel");
  for(String id:new String[]{"HD_TEST","BAD_DISCOUNT","FAILTXT"}){
   m.showContentCard("SALES");box(sales,"txtInvoiceId").setText(id);box(sales,"txtSearchProduct").setText("TEST01");tbl(sales,"tblProducts").setRowSelectionInterval(0,0);
   boolean demo=id.equals("HD_TEST");
   JButton checkout=(JButton)get(sales,"btnCheckout");
   test("Empty "+id,!checkout.isEnabled(),"empty cart cannot be paid");
   ((JSpinner)get(sales,"spQuantity")).setValue(demo?2:1);
   action(sales,"addToCart");
   test("Ready "+id,checkout.isEnabled(),"one click available immediately");
   Path file=Path.of("data/invoices/"+id+".txt");
   if(id.equals("BAD_DISCOUNT")) {
     box(sales,"txtDiscount").setText("10000001");
     capture("cart-"+id);
     checkout.doClick(0);
     test("Invalid discount",disk()==6 && !Files.exists(file) && !checkout.isEnabled(),"discount exceeds total");
     box(sales,"txtDiscount").setText("");
     test("Corrected discount",checkout.isEnabled(),"blank means zero");
     action(sales,"clearCart"); continue;
   }
   if(demo)box(sales,"txtDiscount").setText("500000");
   if(id.equals("FAILTXT"))Files.createDirectories(file);
   capture("cart-"+id);label=id;last=null;opened.clear();
   checkout.doClick(0);
   test("Reset "+id,!checkout.isEnabled() && tbl(sales,"tblCart").getRowCount()==0,"cart cleared once");
   var v=s.getInvoiceById(id);
   test("POS "+id,v.getCustomerId().equals("KH_LE") && (demo
        ? last==null && opened.equals(java.util.List.of(file))
        : "Kiểm tra giao dịch".equals(last) && opened.isEmpty()),"auto-open only after successful export");
   if(demo){
     test("Direct payment",disk()==6 && v.getFinalAmount()==19500000 &&
          Files.readString(file).replaceAll("[.,]","").contains("19500000"),"paid total and TXT match");
     m.showContentCard("STATISTICS");var stats=get(m,"statisticsPanel");tbl(stats,"tblInvoices").setRowSelectionInterval(0,0);capture("stat");log("TC16 UI sales="+(long)st.getTotalRevenue());
     var details=(javax.swing.table.DefaultTableModel)get(stats,"detailTableModel");
     test("Invoice details",details.getRowCount()>0,"details visible");
     opened.clear();
     var buttons=new ArrayList<JButton>();
     StaffCheck.collect((Container)stats,JButton.class,buttons);
     buttons.stream().filter(b->"Xuất lại TXT".equals(b.getText())).findFirst().orElseThrow().doClick(0);
     test("Reprint",opened.equals(java.util.List.of(file)) && disk()==6,"open selected TXT without another sale");
     tbl(stats,"tblInvoices").getModel().setValueAt("MISSING",0,0);
     label="missing";action(stats,"showSelectedInvoiceDetails");
     test("Missing invoice",details.getRowCount()==0 && "Không đọc được hóa đơn MISSING".equals(last),"clear and report");
     f.dispose();
     init();f=new MainFrame(a);f.setSize(1600,900);f.addNotify();f.validate();l=(LoginPanel)get(f,"loginPanel");m=(MainLayout)get(f,"mainLayout");login("admin","admin123");capture("reopen");log("Reopen stock="+stock()+" sales="+(long)st.getTotalRevenue()+" invoices="+st.getTotalInvoicesCount());sales=get(m,"salesPanel");
   }
  }
  checkDemoFlows(sales);
 }

 static void checkDemoFlows(Object sales) throws Exception {
  m.showContentCard("SALES");
  box(sales,"txtSearchProduct").setText("TEST01");
  tbl(sales,"tblProducts").setRowSelectionInterval(0,0);
  action(sales,"addToCart");
  box(sales,"txtDiscount").setText("500000");
  tbl(sales,"tblCart").setRowSelectionInterval(0,0);
  action(sales,"removeFromCart");
  test("Empty cart discount",box(sales,"txtDiscount").getText().equals("0"),"last item removed");

  var spinner=(JSpinner)get(sales,"spQuantity");
  var quantity=((JSpinner.DefaultEditor)spinner.getEditor()).getTextField();
  label="invalid-quantity";
  quantity.setText("2abc");
  action(sales,"addToCart");
  test("Invalid quantity",tbl(sales,"tblCart").getRowCount()==0,"reject trailing characters");
  quantity.setText("1");
  action(sales,"addToCart");
  var original=p.getProductById("TEST01");
  var changed=original.copy();
  changed.setPrice(11000000);
  p.updateProduct(changed,original);
  m.showContentCard("DASHBOARD");
  m.showContentCard("SALES");
  tbl(sales,"tblProducts").setRowSelectionInterval(0,0);
  label="price-changed";last=null;
  action(sales,"addToCart");
  test("Changed price",tbl(sales,"tblCart").getValueAt(0,3).equals(1)
       && "Kiểm tra giao dịch".equals(last),"no merge at an old price");
  action(sales,"clearCart");

  for (String type : new String[]{"Product","Customer"}) {
   m.showContentCard(type.toUpperCase(Locale.ROOT));
   Object panel=get(m,type.toLowerCase(Locale.ROOT)+"Panel");
   JTable table=tbl(panel,"tbl"+type);
   table.setRowSelectionInterval(0,0);
   box(panel,"txtSearch").setText("no-such-item");
   box(panel,"txtSearch").postActionEvent();
   test(type+" search",table.getRowCount()==0 && box(panel,"txtId").getText().isEmpty()
        && box(panel,"txtId").isEnabled(),"old selection cleared");
  }

  m.showContentCard("PRODUCT");
  var panel=get(m,"productPanel");
  box(panel,"txtId").setText("CUSTOM");
  box(panel,"txtName").setText("Demo Phone");
  ((JComboBox<?>)get(panel,"cbBrand")).getEditor().setItem("Custom Brand");
  box(panel,"txtPrice").setText("100000");
  box(panel,"txtCostPrice").setText("80000");
  box(panel,"txtStock").setText("0");
  label="brand";
  action(panel,"addProduct");
  test("Typed brand",p.getProductById("CUSTOM").getBrand().equals("Custom Brand"),"use editor text without Enter");
  var brands=(JComboBox<?>)get(panel,"cbBrand");
  test("Brand dropdown",hasBrand(brands,"Custom Brand"),"new brand available immediately");
  var table=tbl(panel,"tblProduct");
  table.setRowSelectionInterval(table.getRowCount()-1,table.getRowCount()-1);
  brands.getEditor().setItem("Huawei");
  label="brand-update";
  action(panel,"updateProduct");
  test("Brand update",hasBrand(brands,"Huawei") && !hasBrand(brands,"Custom Brand"),"refresh after edit");
  p.addProduct(new Product("CUSTOM2","Demo Phone 2","HUAWEI",100000,80000,0,""));
  var reopened=new ProductPanel(new controller.AppController());
  reopened.loadData();
  var refreshed=(JComboBox<?>)get(reopened,"cbBrand");
  test("Brand reload",hasBrand(refreshed,"Huawei") && !hasBrand(refreshed,"HUAWEI")
       && hasBrand(refreshed,"Apple") && refreshed.getItemAt(refreshed.getItemCount()-1).equals("Khác"),
       "saved brands restored without duplicates");

  m.showContentCard("IMPORT");
  Object imp=get(m,"importPanel");
  var products=(JComboBox<?>)get(imp,"cbProducts");
  products.setSelectedIndex(1);
  box(imp,"txtQuantity").setText("2");
  box(imp,"txtImportPrice").setText("123000");
  m.showContentCard("PRODUCT");
  m.showContentCard("IMPORT");
  test("Import draft",products.getSelectedIndex()==1 && box(imp,"txtQuantity").getText().equals("2")
       && box(imp,"txtImportPrice").getText().equals("123.000"),"preserve product, quantity and manual price");
  action(imp,"addItemToReceipt");
  box(imp,"txtImportPrice").setText("234000");
  action(imp,"addItemToReceipt");
  box(imp,"txtImportPrice").setText("123000");
  action(imp,"addItemToReceipt");
  box(imp,"txtSupplier").setText("Demo");
  box(imp,"txtReceiptId").setText("ORDERED");
  label="import-order";
  action(imp,"saveImportReceipt");
  test("Import order",p.getProductById("DT02").getCostPrice()==123000
       && im.getReceiptById("ORDERED").getTotalAmount()==960000,"last entered cost wins");
  JTable history=tbl(imp,"tblHistory");
  test("Saved receipt selected",history.getSelectedRow()==history.getRowCount()-1
       && tbl(imp,"tblHistoryDetail").getRowCount()==3,"new receipt details visible");
  history.setRowSelectionInterval(0,0);
  history.clearSelection();
  test("Import details",tbl(imp,"tblHistoryDetail").getRowCount()==0,"clear on deselection");
 }
 static boolean hasBrand(JComboBox<?> brands, String name) {
  for (int i=0;i<brands.getItemCount();i++) if (name.equals(brands.getItemAt(i))) return true;
  return false;
 }
 public static void main(String[] args)throws Exception{
  if(!Files.exists(Path.of("../.isolated-tech-check"))||!Path.of("").toAbsolutePath().getFileName().toString().equals("pos")||Files.exists(Path.of("data")))throw new IllegalStateException();
  UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());UIManager.put("Label.font",util.UIStyle.FONT_REGULAR);SwingUtilities.invokeAndWait(()->{javax.swing.Timer t=new javax.swing.Timer(100,e->closeDialogs());t.start();try{runPos();}catch(Exception e){throw new RuntimeException(e);}finally{t.stop();for(Window w:Window.getWindows())w.dispose();}});
 }
}
