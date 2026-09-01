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

    // Google Maps location link for the venue (optional).
    private String locationUrl;
    // Primary venue photo (first of the gallery), base64 data-URL.
    private String imageData;
    // All uploaded venue photos (base64 data-URLs).
    private java.util.ArrayList<String> photos;

    public String getLocationUrl() { return locationUrl; }
    public void setLocationUrl(String locationUrl) { this.locationUrl = locationUrl; }
    public String getImageData() {
        if ((imageData == null || imageData.isEmpty()) && photos != null && !photos.isEmpty()) {
            return photos.get(0);
        }
        return imageData;
    }
    public void setImageData(String imageData) { this.imageData = imageData; }
    public java.util.ArrayList<String> getPhotos() { return photos; }
    public void setPhotos(java.util.ArrayList<String> photos) {
        this.photos = photos;
        if (photos != null && !photos.isEmpty()) {
            this.imageData = photos.get(0);
        }
    }
}