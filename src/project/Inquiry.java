package project;
import java.io.Serializable;
import java.time.LocalDateTime;
public class Inquiry implements Serializable {
 private static final long serialVersionUID=1L;
 private final String username, propertyKey, propertyName, fullName, email, phone, message, createdAt;
 public Inquiry(String username,String propertyKey,String propertyName,String fullName,String email,String phone,String message){this.username=username;this.propertyKey=propertyKey;this.propertyName=propertyName;this.fullName=fullName;this.email=email;this.phone=phone;this.message=message;this.createdAt=LocalDateTime.now().toString();}
 public static Inquiry fromStored(String username,String propertyKey,String propertyName,String fullName,String email,String phone,String message,String createdAt){return new Inquiry(username,propertyKey,propertyName,fullName,email,phone,message,createdAt);}
 private Inquiry(String username,String propertyKey,String propertyName,String fullName,String email,String phone,String message,String createdAt){this.username=username;this.propertyKey=propertyKey;this.propertyName=propertyName;this.fullName=fullName;this.email=email;this.phone=phone;this.message=message;this.createdAt=createdAt;}
 public String getUsername(){return username;} public String getPropertyKey(){return propertyKey;} public String getPropertyName(){return propertyName;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getMessage(){return message;} public String getCreatedAt(){return createdAt;}
}
