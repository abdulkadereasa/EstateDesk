package project;
import java.io.*; import java.nio.file.*; import java.sql.*; import java.util.*;

/** SQLite-backed property repository. Public API retained for UI compatibility. */
public final class PropertyStorage {
 private PropertyStorage(){}
 public static Path getDataFile(){ return DatabaseManager.getDatabaseFile(); }
 private static String key(Property p){return p.getType()+"|"+p.getName();}
 public static void save(List<Property> properties) throws IOException {
  try(Connection c=DatabaseManager.connect()){
   c.setAutoCommit(false);
   try {
   try(Statement s=c.createStatement()){s.executeUpdate("DELETE FROM properties");}
   String sql="INSERT INTO properties(property_key,type,name,size,price,rent,interested,max_interested,years_since_last_sale,on_market,address,description,image_path,bedrooms,bathrooms,floors,living_rooms,kitchens,has_farmhouse,barns,rooms,face_length) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
   try(PreparedStatement ps=c.prepareStatement(sql)){
    for(Property p:properties){int i=1; ps.setString(i++,key(p));ps.setString(i++,p.getType());ps.setString(i++,p.getName());ps.setDouble(i++,p.getSize());ps.setDouble(i++,p.getPrice());ps.setInt(i++,p.isRent()?1:0);ps.setInt(i++,p.getInterested());ps.setInt(i++,p.getMaxInterested());ps.setInt(i++,p.getYearsSinceLastSale());ps.setInt(i++,p.isOnMarket()?1:0);ps.setString(i++,p.getAddress());ps.setString(i++,p.getDescription());ps.setString(i++,p.getImagePath());
     Integer bed=null,bath=null,floors=null,living=null,kitchens=null,farmhouse=null,barns=null,rooms=null; Double face=null;
     if(p instanceof House x){bed=x.getNumBedrooms();bath=x.getNumBathrooms();floors=x.getNumFloors();living=x.getNumLivingRoom();}
     else if(p instanceof Apartment x){bed=x.getNumBedrooms();bath=x.getNumBathrooms();}
     else if(p instanceof Villa x){bed=x.getNumBedrooms();bath=x.getNumBathrooms();floors=x.getNumFloors();living=x.getNumLivingRoom();kitchens=x.getNumKitchens();}
     else if(p instanceof Farm x){farmhouse=x.hasFarmhouse()?1:0;barns=x.getNumberOfBarns();}
     else if(p instanceof Commercial x){rooms=x.getRooms();face=x.getFaceLength();}
     setInt(ps,i++,bed);setInt(ps,i++,bath);setInt(ps,i++,floors);setInt(ps,i++,living);setInt(ps,i++,kitchens);setInt(ps,i++,farmhouse);setInt(ps,i++,barns);setInt(ps,i++,rooms);if(face==null)ps.setNull(i++,Types.REAL);else ps.setDouble(i++,face);ps.addBatch();
    } ps.executeBatch();
   } c.commit();
   } catch(SQLException e){try{c.rollback();}catch(SQLException ignored){} throw e;}
  }catch(SQLException e){throw new IOException("Could not save properties to SQLite",e);}
 }
 private static void setInt(PreparedStatement p,int i,Integer v)throws SQLException{if(v==null)p.setNull(i,Types.INTEGER);else p.setInt(i,v);}
 public static List<Property> load() throws IOException,ClassNotFoundException {
  LegacyDataMigration.migrateIfNeeded(); List<Property> out=new ArrayList<>();
  try(Connection c=DatabaseManager.connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM properties ORDER BY id")){
   while(r.next()){String t=r.getString("type"),n=r.getString("name");double z=r.getDouble("size");Property p;
    switch(t){case "House":p=new House(n,z,r.getInt("bedrooms"),r.getInt("bathrooms"),r.getInt("floors"),r.getInt("living_rooms"));break;case "Apartment":p=new Apartment(n,z,r.getInt("bedrooms"),r.getInt("bathrooms"));break;case "Villa":p=new Villa(n,z,r.getInt("bedrooms"),r.getInt("bathrooms"),r.getInt("floors"),r.getInt("living_rooms"),r.getInt("kitchens"));break;case "Farm":p=new Farm(n,z,r.getInt("has_farmhouse")!=0,r.getInt("barns"));break;default:p=new Commercial(n,z,r.getInt("rooms"),r.getDouble("face_length"));}
    p.setPrice(r.getDouble("price"));p.setRent(r.getInt("rent")!=0);p.setInterested(r.getInt("interested"));p.setMaxInterested(r.getInt("max_interested"));p.setYearsSinceLastSale(r.getInt("years_since_last_sale"));if(r.getInt("on_market")!=0)p.putOnMarket();p.setAddress(r.getString("address"));p.setDescription(r.getString("description"));p.setImagePath(r.getString("image_path"));out.add(p);
   } return out;
  }catch(SQLException e){throw new IOException("Could not load properties from SQLite",e);}
 }
}
