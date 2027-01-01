import java.sql.*;
import java.util.concurrent.*;
import java.util.*;
public class StockLockCheck {
 static final String URL="jdbc:h2:mem:locktest;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=30000";
 static boolean borrow() throws SQLException{
  try(Connection c=DriverManager.getConnection(URL,"sa","")){
   c.setAutoCommit(false);
   try(PreparedStatement q=c.prepareStatement("SELECT stock FROM books WHERE id=1 FOR UPDATE");ResultSet r=q.executeQuery()){
    r.next();int stock=r.getInt(1);
    if(stock<=0){c.rollback();return false;}
    try(PreparedStatement u=c.prepareStatement("UPDATE books SET stock=? WHERE id=1")){u.setInt(1,stock-1);u.executeUpdate();}
    c.commit();return true;
   }catch(SQLException e){c.rollback();throw e;}
  }
 }
 public static void main(String[] args)throws Exception{
  try(Connection c=DriverManager.getConnection(URL,"sa","");Statement s=c.createStatement()){
   s.execute("CREATE TABLE books (id INT PRIMARY KEY, stock INT NOT NULL CHECK(stock>=0))");
   s.execute("INSERT INTO books VALUES(1,10)");
  }
  ExecutorService pool=Executors.newFixedThreadPool(20);CountDownLatch start=new CountDownLatch(1);
  List<Future<Boolean>> futures=new ArrayList<>();
  for(int i=0;i<50;i++)futures.add(pool.submit(()->{start.await();return borrow();}));
  start.countDown();int ok=0;for(Future<Boolean> f:futures)if(f.get())ok++;pool.shutdown();
  try(Connection c=DriverManager.getConnection(URL,"sa","");Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT stock FROM books WHERE id=1")){
   r.next();int finalStock=r.getInt(1);
   System.out.println("Test SQL H2 : verrou SELECT FOR UPDATE, connexions independantes");
   System.out.println("Stock initial : 10");System.out.println("Emprunts concurrents : 50");
   System.out.println("Succes : "+ok);System.out.println("Refus : "+(50-ok));System.out.println("Stock final : "+finalStock);
   if(ok!=10||finalStock!=0)throw new AssertionError("Invariant invalide");
   System.out.println("INVARIANT VALIDE : le stock ne devient pas negatif");
  }
 }
}