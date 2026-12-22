import controller.AppController;
import exception.*;
import model.*;
import service.*;
import repository.*;
import view.*;
import java.nio.file.*;
import java.util.*;
import java.time.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;
import java.io.File;
class Check {
 static AppController a;
 static ProductService p;
 static SalesService s;
 static ImportService im;
 static StatisticsService st;
 static void init(){a=new AppController(); p=a.getProductService();s=a.getSalesService();im=a.getImportService();st=a.getStatisticsService();}
 static void log(Object x){System.out.println(x);}
 static void test(String id,boolean ok,Object msg){log(id+" "+(ok?"PASS":"FAIL")+" | "+msg); if(!ok) throw new AssertionError(id);}
 interface Op {void run() throws Exception;}
 static boolean rejects(Class<?> c,Op o) throws Exception {try{o.run();return false;}catch(Exception e){if(!c.isInstance(e))throw e; return true;}}
 static Product prod(String id){return new Product(id,"Demo X","Test",10000000,7000000,5,"");}
 static Invoice sale(String id,int n,int d){Invoice v=new Invoice(id,"KH01","Demo","0900000000","admin");if(n!=0)v.addDetail(new InvoiceDetail("TEST01","Demo X",n,10000000));v.setDiscount(d);return v;}
 static ImportReceipt receipt(String id,int n,int price){ImportReceipt r=new ImportReceipt(id,"Demo","admin");r.addDetail(new ImportDetail("TEST01","Demo X",n,price));return r;}
 static int stock() throws Exception{return p.getProductById("TEST01").getStockQuantity();}
 static int disk(){return new ProductRepository().findById("TEST01").get().getStockQuantity();}
 static void basic() throws Exception{
  init();var u=a.getUserService();var c=a.getCustomerService();
  a.onLoginSuccess(u.authenticate("admin","admin123"));
  log("Seed | products="+st.getTotalProductsCount()+" customers="+st.getTotalCustomersCount()+" receipts="+im.getAllReceipts().size()+" invoices="+st.getTotalInvoicesCount()+" revenue="+(long)st.getTotalRevenue());
  test("TC02",rejects(DuplicateIdException.class,()->p.addProduct(prod("DT01")))&&st.getTotalProductsCount()==7,"DT01; size="+st.getTotalProductsCount());
  var bad=prod("EMPTY");bad.setName("");var neg=prod("NEG");neg.setPrice(-1);
  test("TC10",rejects(ValidationException.class,()->p.addProduct(bad))&&rejects(ValidationException.class,()->p.addProduct(neg))&&st.getTotalProductsCount()==7,"empty name and negative price");
  var q=prod("TEST01");q.setPrice(11000000);p.addProduct(q);p.updateProduct(prod("TEST01"));
  test("TC11",p.searchProducts("test01").get(0).getPrice()==10000000&&p.searchProducts("Demo X").get(0).getId().equals("TEST01"),"11000000 -> 10000000, id/name");
  test("TC12",rejects(ValidationException.class,()->c.addCustomer(new Customer("C1","Demo","123","",""))),"phone 123");
  c.addCustomer(new Customer("C1","Demo","0900000000","",""));c.updateCustomer(new Customer("C1","Changed","0900000000","",""));
  boolean found=c.searchCustomers("0900000000").get(0).getName().equals("Changed");c.deleteCustomer("C1");
  test("TC13",a.isAdmin()&&found&&c.searchCustomers("0900000000").isEmpty(),"add, edit, phone search, delete as admin");
  test("TC14",rejects(ValidationException.class,()->im.createImportReceipt(receipt("BAD",0,10)))&&rejects(ValidationException.class,()->im.createImportReceipt(receipt("BAD",1,-1)))&&stock()==5&&disk()==5,"qty 0 / negative cost, stock="+disk());
  int before=stock();im.createImportReceipt(receipt("PN_TEST",3,7200000));
  test("TC03",before==5&&disk()==8&&im.getReceiptById("PN_TEST").getTotalAmount()==21600000&&p.getProductById("TEST01").getCostPrice()==7200000,"5 + 3 = "+disk()+", import total="+(long)im.getReceiptById("PN_TEST").getTotalAmount());
  test("TC04",rejects(InsufficientStockException.class,()->s.createInvoice(sale("NOS",9,0),100000000))&&stock()==8&&disk()==8,"sell 9, stock="+disk());
  test("TC17",rejects(ValidationException.class,()->s.createInvoice(sale("EMPTY",0,0),100000000))&&rejects(DuplicateIdException.class,()->s.createInvoice(sale("HD001",1,0),100000000))&&disk()==8&&stock()==8,"empty cart and duplicate id, stock="+disk());
  Invoice v=s.createInvoice(sale("HD_TEST",2,500000),100000000);
  var txt=Files.readString(Path.of("data/invoices/HD_TEST.txt")).replaceAll("[.,]","");
  test("TC16",disk()==6&&v.getFinalAmount()==19500000&&txt.contains("19500000")&&txt.contains("500000")&&txt.contains("Demo X")&&txt.contains("HD_TEST"),"8 - 2 = "+disk()+", amount="+(long)v.getFinalAmount()+", TXT");
 }
 static void resume()throws Exception{
  init();a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));test("3.3 restart",stock()==6&&im.getReceiptById("PN_TEST").getTotalAmount()==21600000&&s.getInvoiceById("HD_TEST").getFinalAmount()==19500000&&st.getTotalRevenue()==93470000&&st.getTotalInvoicesCount()==3,"stock="+stock()+" revenue="+(long)st.getTotalRevenue()+" invoices="+st.getTotalInvoicesCount());
  test("Linked product",rejects(ValidationException.class,()->p.deleteProduct("TEST01")),"cannot delete referenced product");
  test("Bad sales", rejects(ValidationException.class,()->s.createInvoice(sale("LOW",1,0),1000))
       &&rejects(ValidationException.class,()->s.createInvoice(sale("HIGH",1,10000001),10000000))
       &&rejects(ValidationException.class,()->s.createInvoice(sale("QTY",-1,0),0))
       &&rejects(ValidationException.class,()->s.createInvoice(sale("NAN",1,0),Double.NaN))
       &&disk()==6,"short cash, excessive discount, negative quantity, NaN");
  var r=receipt("PART",3,7200000);r.addDetail(new ImportDetail("DT02","Test",0,2000000));
  boolean rejected=rejects(ValidationException.class,()->im.createImportReceipt(r));
  test("TC15",rejected&&disk()==6&&stock()==6&&!new ImportReceiptRepository().existsById("PART"),"rejected="+rejected+" receipt saved="+new ImportReceiptRepository().existsById("PART")+" before=6 after="+disk());
  var v=sale("DUP",5,0);v.addDetail(new InvoiceDetail("TEST01","Demo X",5,10000000));int b=stock();
  try{s.createInvoice(v,100000000);log("duplicate lines accepted");}catch(AppException e){log("duplicate lines "+e);}
  test("TC18a",stock()==b&&disk()==b&&!new InvoiceRepository().existsById("DUP"),"5+5 before="+b+" after(memory)="+stock()+" disk="+disk());
  init();var z=sale("NEG",1,-500000);boolean no=rejects(ValidationException.class,()->s.createInvoice(z,100000000));test("TC18b",no&&disk()==6,"discount=-500000 rejected, stock unchanged");
 }
 static void faults(String mode)throws Exception{
  init();p.addProduct(prod("TEST01"));
  if(mode.equals("broken")){
   var f=Path.of("data/products.dat");Files.writeString(f,"invalid-test");
   boolean caught=rejects(util.FileIOUtil.StorageException.class,Check::init);
   test("TC06",caught && Files.readString(f).equals("invalid-test"),"corrupt file left intact, error reported");
   return;
  }
  Path out=Path.of("data/invoices/FAILTXT.txt"); Files.createDirectories(out);
  boolean txt=rejects(SalesService.ExportFailed.class,()->s.createInvoice(sale("FAILTXT",1,0),10000000));
  test("TC20-TXT",txt && !Files.isRegularFile(out) && disk()==4 && new InvoiceRepository().existsById("FAILTXT"),"saved bill, export failure reported");
  Files.move(out,out.resolveSibling("blocked"));
  s.exportInvoiceToTxt(s.getInvoiceById("FAILTXT"));
  test("TXT retry",Files.isRegularFile(out)&&disk()==4,"re-export without stock changes");
  var f=Path.of("data/invoices.dat");Files.move(f,f.resolveSibling("invoices-backup.dat"));Files.createDirectory(f);
  boolean dat=rejects(util.FileIOUtil.StorageException.class,()->s.createInvoice(sale("FAILDAT",1,0),10000000));
  test("TC20-DAT",dat&&!Files.isRegularFile(f)&&stock()==4&&disk()==4&&!Files.exists(Path.of("data/invoices/FAILDAT.txt"))&&s.getAllInvoices().size()==3,"DAT error, stock and invoice count unchanged");
  Files.move(f, f.resolveSibling("blocked-dat"));
  Files.move(f.resolveSibling("invoices-backup.dat"),f);
  var products=Path.of("data/products.dat");
  Files.copy(products,Path.of("data/products.dat.bak"),StandardCopyOption.REPLACE_EXISTING);
  Files.writeString(products,"interrupted");
  Files.writeString(Path.of("data/.pending"),"+products.dat");
  init();test("Recovery",stock()==4&&disk()==4,"restored interrupted write from backup");
 }
 public static void main(String[] args)throws Exception{
  String mode=args[0];if(!Files.exists(Path.of("../.isolated-tech-check"))||!Path.of("").toAbsolutePath().getFileName().toString().equals(mode))throw new IllegalStateException("isolated directories only");
  log(mode+" "+LocalDateTime.now()+" "+System.getProperty("os.name")+" java "+System.getProperty("java.version"));
  switch(mode){
   case "data-copy":init();a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));
   init();a.onLoginSuccess(a.getUserService().authenticate("admin","admin123"));
   test("Legacy",util.Passwords.encoded(a.getCurrentUser().getPassword()),"old account migrated and login verified");log("Provided copy | users="+a.getUserService().getAllUsers().size()+" products="+st.getTotalProductsCount()+" customers="+st.getTotalCustomersCount()+" receipts="+im.getAllReceipts().size()+" invoices="+st.getTotalInvoicesCount()+" revenue="+(long)st.getTotalRevenue());break;
   case "flow":if(args.length==1)basic();else resume();break;
   case "broken":case "io":faults(mode);break;
   case "ui":UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());UIManager.put("Label.font",util.UIStyle.FONT_REGULAR);SwingUtilities.invokeAndWait(()->{try{UiCheck.run();}catch(Exception ex){throw new RuntimeException(ex);}finally{for(Window w:Window.getWindows())w.dispose();}});break;
  }
 }
}
