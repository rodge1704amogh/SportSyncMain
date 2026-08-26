package com.sport.model.BusinessModel;


/*public class BusinessModel { 
    
    private int id;
private String businessName; private String ownerName; private String email;
private String phone; private int venueCount;

        public BusinessModel(int id, String businessName, String ownerName, String email, String phone, int venueCount) {
        this.id = id;

        this.businessName = businessName; this.ownerName = ownerName; this.email = email;

        this.phone = phone;

        this.venueCount = venueCount;
}
public int getId() { 
    
        return id; 
    
    }

    public void setId(int id) { this.id = id; }

    public String getBusinessName() { return businessName; }

    public void setBusinessName(String businessName) { 
        
        this.businessName = businessName; 
}

    public String getOwnerName() { 
        
        return ownerName; }
public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
public String getEmail() { return email; }
public void setEmail(String email) { this.email = email; }
public String getPhone() { return phone; }
public void setPhone(String phone) { this.phone = phone; }
public int getVenueCount() { return venueCount; }
public void setVenueCount(int venueCount) { this.venueCount = venueCount; }
@Override
public String toString() {
return businessName + " (" + ownerName + ")"; }
}
*/



/*public class BusinessModel {
    private int id;
    private String businessName;
    private String ownerName;
    private String email;
    private String phone;
    private int venueCount;

    public BusinessModel(int id, String businessName, String ownerName, String email, String phone, int venueCount) {
        this.id = id;
        this.businessName = businessName;
        this.ownerName = ownerName;
        this.email = email;
        this.phone = phone;
        this.venueCount = venueCount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getVenueCount() {
        return venueCount;
    }

    public void setVenueCount(int venueCount) {
        this.venueCount = venueCount;
    }

    @Override
    public String toString() {
        return "BusinessModel{" +
                "id=" + id +
                ", businessName='" + businessName + '\'' +
                ", ownerName='" + ownerName + '\'' +
                '}';
    }
}*/


public class BusinessModel {
    private int id;
    private String businessName;
    private String ownerName;
    private String email;
    private String phone;
    private int venueCount;
    private String password;

    public BusinessModel() {}
    public BusinessModel(int id, String businessName, String ownerName, String email, String phone, int venueCount, String password) {
        this.id = id;
        this.businessName = businessName;
        this.ownerName = ownerName;
        this.email = email;
        this.phone = phone;
        this.venueCount = venueCount;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getVenueCount() { return venueCount; }
    public void setVenueCount(int venueCount) { this.venueCount = venueCount; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}