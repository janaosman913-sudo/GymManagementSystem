package gymmanagmentsystem;

/**
 *
 * @author Jana Ismail
 */
public class Member {
    private String id;
    private String name;
    private String phone;
    private String email;
    private String planId; 
    private String status; 
    public Member() {
    }
    public Member(String id, String name, String phone, String email, String planId, String status) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.planId = planId;
        this.status = status;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPlanId() {
        return planId;
    }
    public void setPlanId(String planId) {
        this.planId = planId;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String toString() {
        return id + " - " + name + " - " + phone + " - " + email + " - " + planId + " - " + status;
    }
}


