package com.sport.model.PlayerModel;

/*public class PlayerModel { private int id;
    private String name;
    private String email;
    private String phone;
    private String preferredSport;
    public PlayerModel(int id, String name, String email, String phone, String preferredSport) { this.id = id;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.preferredSport = preferredSport; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPreferredSport() { return preferredSport; }
    public void setPreferredSport(String preferredSport) { this.preferredSport = preferredSport;
    }

    @Override
    public String toString(){

        return name + "("+email+")";
    }

}
    
*/



/*public class PlayerModel {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String preferredSport;

    public PlayerModel(int id, String name, String email, String phone, String preferredSport) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.preferredSport = preferredSport;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getPreferredSport() {
        return preferredSport;
    }

    public void setPreferredSport(String preferredSport) {
        this.preferredSport = preferredSport;
    }

    @Override
    public String toString() {
        return "PlayerModel{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", preferredSport='" + preferredSport + '\'' +
                '}';
    }
}*/


public class PlayerModel {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String preferredSport;
    private String password;

    public PlayerModel() {}
    public PlayerModel(int id, String name, String email, String phone, String preferredSport, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.preferredSport = preferredSport;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPreferredSport() { return preferredSport; }
    public void setPreferredSport(String preferredSport) { this.preferredSport = preferredSport; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Optional circular profile picture (base64 data-URL); null until the user sets it.
    private String avatarData;
    public String getAvatarData() { return avatarData; }
    public void setAvatarData(String avatarData) { this.avatarData = avatarData; }
}