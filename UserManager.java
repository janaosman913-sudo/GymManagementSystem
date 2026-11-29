package javaapplication1;
import java.util.ArrayList;
public class UserManager {
    private ArrayList<User> users = new ArrayList<>();
    private User currentUser = null;
    public UserManager(){
        users.add(new User(1, "Ahmed", "ahmed@gym.com", "3456", "01012345678", "Admin"));
        users.add(new User(2, "Sara", "sara@gym.com", "1223", "01022222333", "Member"));
        users.add(new User(3, "Omar", "omar@gym.com", "5678", "01089898989", "trainer"));
    }
        
public boolean login(String email, String password){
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
 public void logout(){
     if (currentUser !=null){
         System.out.println("Goodbye"+ currentUser.getName());
         currentUser = null;
     }
 }
     
public void updateProfile(String newName, String newEmail,String newPhone, String newPassword){
    if(currentUser ==null){
        System.out.println("please login first!");
        return;
    }
        
        currentUser.setName(newName);
        currentUser.setEmail(newEmail);
        currentUser.setPhone(newPhone);
        currentUser.setPassword(newPassword);
        System.out.println("Profile updated!ID is still:" + currentUser.getId());
    }
public boolean canAccess(String feature){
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
public User getCurrentUser(){return currentUser;}
}
        

