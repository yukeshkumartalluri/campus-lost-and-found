import lostfound.db.*; import lostfound.service.*; import lostfound.model.*; import lostfound.exceptions.*; import lostfound.util.*;
import java.io.File; import java.util.*;
public class LogicTest {
  static int pass=0, fail=0;
  static void check(String n, boolean ok){ System.out.println((ok?"PASS ":"FAIL ")+n); if(ok)pass++; else fail++; }
  interface R { void run() throws Exception; }
  static void expect(String n, Class<?> ex, R r){ try{ r.run(); check(n+" (no exception!)", false);}catch(Exception e){ check(n+" -> "+e.getClass().getSimpleName()+": "+e.getMessage(), ex.isInstance(e)); } }
  public static void main(String[] a) throws Exception {
    File dir = new File(a[0]); ActivityLogger.init(new File(dir,"log.txt"));
    DataStore s = DataStoreFactory.create(dir);
    check("seeded", DemoDataSeeder.seedIfEmpty(s));
    AuthService auth=new AuthService(s); ItemService items=new ItemService(s); ClaimService claims=new ClaimService(s);
    User admin = auth.login("admin@campus.edu","Admin@123"); check("admin is Admin", admin instanceof Admin);
    User aarav = auth.login("RACHIT@campus.edu","Student@123"); check("student login case-insens", aarav instanceof Student);
    expect("wrong pw", AuthenticationException.class, ()->auth.login("rachit@campus.edu","x"));
    expect("bad email reg", InvalidInputException.class, ()->auth.registerStudent("Test User","bad","0501234567","2024A1","abc123","abc123"));
    expect("weak pw", InvalidInputException.class, ()->auth.registerStudent("Test User","t@campus.edu","0501234567","2024A1","abcdef","abcdef"));
    expect("dup email", DuplicateUserException.class, ()->auth.registerStudent("Test User","sara@campus.edu","0501234567","2024A1","abc123","abc123"));
    Student t = auth.registerStudent("Test User","t@campus.edu","0501234567","2024a1ps","abc123","abc123");
    check("new id USR-0005: "+t.getId(), t.getId().equals("USR-0005"));
    Item lost = items.reportItem(t,true,"Silver ring",Category.CLOTHING,"Silver ring with engraving","Cafeteria",java.time.LocalDate.now().toString(),"20");
    check("item id ITM-0010", lost.getId().equals("ITM-0010"));
    expect("future date", InvalidInputException.class, ()->items.reportItem(t,true,"X ring",Category.OTHER,"description long enough","Cafeteria","2099-01-01",""));
    expect("reward NaN", InvalidInputException.class, ()->items.reportItem(t,true,"X ring",Category.OTHER,"description long enough","Cafeteria",java.time.LocalDate.now().toString(),"abc"));
    List<Item> m = items.findPossibleMatches(s.findItemById("ITM-0001"));
    check("matches for lost wallet -> "+m, m.size()==1 && m.get(0).getId().equals("ITM-0002"));
    check("search 'charger' -> 1", items.search("charger",null,null,null).size()==1);
    check("search FOUND ELECTRONICS -> 2", items.search(null,"FOUND",Category.ELECTRONICS,null).size()==2);
    expect("claim lost item", ItemNotAvailableException.class, ()->claims.submitClaim(t, s.findItemById("ITM-0001"), "proof proof proof proof"));
    expect("claim own item", ItemNotAvailableException.class, ()->claims.submitClaim(aarav, s.findItemById("ITM-0005"), "proof proof proof proof"));
    expect("duplicate pending claim", ItemNotAvailableException.class, ()->claims.submitClaim(aarav, s.findItemById("ITM-0002"), "proof proof proof proof"));
    expect("short proof", InvalidInputException.class, ()->claims.submitClaim(t, s.findItemById("ITM-0009"), "mine"));
    Claim c3 = claims.submitClaim(t, s.findItemById("ITM-0002"), "I think it is mine, black leather");
    check("second claim on wallet pending", s.findItemById("ITM-0002").getStatus()==ItemStatus.CLAIM_PENDING);
    expect("student approves", ItemNotAvailableException.class, ()->claims.approve(aarav, c3, ""));
    Claim c1 = s.findAllClaims().stream().filter(c->c.getId().equals("CLM-0001")).findFirst().get();
    claims.approve(admin, c1, "");
    check("wallet RETURNED", s.findItemById("ITM-0002").getStatus()==ItemStatus.RETURNED);
    check("other claim auto-rejected", s.findAllClaims().stream().filter(c->c.getId().equals(c3.getId())).findFirst().get().getStatus()==ClaimStatus.REJECTED);
    expect("approve twice", ItemNotAvailableException.class, ()->claims.approve(admin, s.findAllClaims().stream().filter(c->c.getId().equals("CLM-0001")).findFirst().get(), ""));
    Claim c2 = s.findAllClaims().stream().filter(c->c.getId().equals("CLM-0002")).findFirst().get();
    expect("reject w/o reason", InvalidInputException.class, ()->claims.reject(admin, c2, ""));
    claims.reject(admin, c2, "Serial number did not match");
    check("airpods back to OPEN", s.findItemById("ITM-0003").getStatus()==ItemStatus.OPEN);
    expect("student delete", ItemNotAvailableException.class, ()->items.deleteItem(aarav, s.findItemById("ITM-0003")));
    items.deleteItem(admin, s.findItemById("ITM-0003"));
    check("deleted + cascade claims", s.findItemById("ITM-0003")==null && s.findAllClaims().stream().noneMatch(c->c.getItemId().equals("ITM-0003")));
    // reload from disk
    DataStore s2 = DataStoreFactory.create(dir);
    check("persisted users="+s2.findAllUsers().size(), s2.findAllUsers().size()==5);
    check("persisted items="+s2.findAllItems().size(), s2.findAllItems().size()==9);
    check("persisted description with comma", s2.findItemById("ITM-0002").getDescription().contains(", has some cards"));
    check("login after reload", new AuthService(s2).login("t@campus.edu","abc123")!=null);
    ReportExporter.exportCsv(new File(dir,"r.csv"), new String[]{"a"}, s2.findAllItems());
    ReportExporter.exportText(new File(dir,"r.txt"), "All", s2.findAllItems());
    System.out.println("\n"+pass+" passed, "+fail+" failed");
  }
}
