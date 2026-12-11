package javaapplication1;
import java.util.ArrayList;
import java.io.*;
public class UserManager {
    ArrayList<User> users = new ArrayList<>();
     User currentUser = null;
     String fileName ="users.txt";
    public UserManager(){
         loadFromFile();
         if(users.isEmpty()){
            users.add(new User(1, "Ahmed", "ahmed@gym.com", "3456", "01012345678", "Admin"));
            users.add(new User(2, "Sara", "sara@gym.com", "1223", "01022222333", "Member"));
            users.add(new User(3, "Omar", "omar@gym.com", "5678", "01089898989", "trainer")); 
            saveToFile();
    }
    }
        
public boolean login(String email, String password){
    try{
        for(User u : users){
        if(u.getEmail().equals(email)&&u.getPassword().equals(password)){
            currentUser= u;
            System.out.println("Welcom"+u.getName()+"Role"+u.getRole());
            return true;
        }
    }
       System.out.println("Wrong email or password!");
 return false;
}
    catch(Exception e){
        System.out.println("Login error:" + e.getMessage());
        return false;
    }
}
 public void logout(){
     currentUser = null;
     System.out.println("logged out successfully!");
 }
     
public void updateProfile(String newName, String newEmail,String newPhone, String newPassword){ 
    try{
        if(currentUser ==null){
        System.out.println("please login first!");
        return;
        }
        currentUser.setName(newName);
        currentUser.setEmail(newEmail);
        currentUser.setPhone(newPhone);
        currentUser.setPassword(newPassword);
        System.out.println("Profile updated!ID is still:" + currentUser.getId());
        saveToFile();
        }
        catch(Exception e){
                System.out.println("Failed to update profile:" + e.getMessage());
                }
    }
public boolean canAccess(String feature){
    try{
        if(currentUser==null)
        return false;
    String role = currentUser.getRole();
    if(role.equals("Admin"))
        return true;
    if (role.equals("Trainer"))
        return feature.equals("View Schedule");
    if(role.equals("Member"))
        return feature.equals("Book Session") || feature.equals("View Profile");
    return false;
}
    catch(Exception e){
        System.out.println("Access denied:" + e.getMessage());
        return false;
    }
}
public User getCurrentUser(){
    return currentUser;
}
public void saveToFile(){
    try{
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));
        for(User u : users){
          writer.write(u.toFileString());
          writer.newLine();
        }
        writer.close();
        System.out.println("Saved to file successfully");
    }
    catch(IOException e){
        System.out.println("Failed to save to file:" + e.getMessage());
    }
}
public void loadFromFile(){
     try{
          BufferedReader reader = new BufferedReader(new FileReader(fileName));
         String line;
         users.clear();
         while((line = reader.readLine())!= null){
              String[] data = line.split(",");
              User u = new User(Integer.parseInt(data[0]), data[1] ,data[2],data[3], data[4], data[5]);
             if(u != null){
                  users.add(u);
             }
         }
         reader.close();
System.out.println("Read from file successfully");
     }
     catch(FileNotFoundException e){
         System.out.println("No file found, creating a new one");
     }
     catch(IOException e){
         System.out.println("Error reading from file:" + e.getMessage());
     }
}
}
   

            
                 

