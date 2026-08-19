package project;
import java.sql.*;import java.util.*;
public final class InquiryStorage{
 private InquiryStorage(){}
 public static List<Inquiry> load(){LegacyDataMigration.migrateIfNeeded();List<Inquiry> out=new ArrayList<>();try(Connection c=DatabaseManager.connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM inquiries ORDER BY id")){while(r.next())out.add(Inquiry.fromStored(r.getString("username"),r.getString("property_key"),r.getString("property_name"),r.getString("full_name"),r.getString("email"),r.getString("phone"),r.getString("message"),r.getString("created_at")));return out;}catch(SQLException e){throw new RuntimeException("Could not load inquiries",e);}}
 public static void add(Inquiry q){try(Connection c=DatabaseManager.connect();PreparedStatement p=c.prepareStatement("INSERT INTO inquiries(username,property_key,property_name,full_name,email,phone,message,created_at) VALUES(?,?,?,?,?,?,?,?)")){bind(p,q);p.executeUpdate();}catch(SQLException e){throw new RuntimeException("Could not save inquiry",e);}}
 public static void save(List<Inquiry> all){
  try(Connection c=DatabaseManager.connect()){
   c.setAutoCommit(false);
   try {
    try(Statement s=c.createStatement()){s.executeUpdate("DELETE FROM inquiries");}
    try(PreparedStatement p=c.prepareStatement("INSERT INTO inquiries(username,property_key,property_name,full_name,email,phone,message,created_at) VALUES(?,?,?,?,?,?,?,?)")){
     for(Inquiry q:all){bind(p,q);p.addBatch();}
     p.executeBatch();
    }
    c.commit();
   } catch(SQLException e){
    try{c.rollback();}catch(SQLException ignored){}
    throw e;
   }
  }catch(SQLException e){throw new RuntimeException("Could not save inquiries",e);}
 }
 private static void bind(PreparedStatement p,Inquiry q)throws SQLException{p.setString(1,q.getUsername());p.setString(2,q.getPropertyKey());p.setString(3,q.getPropertyName());p.setString(4,q.getFullName());p.setString(5,q.getEmail());p.setString(6,q.getPhone());p.setString(7,q.getMessage());p.setString(8,q.getCreatedAt());}
}
