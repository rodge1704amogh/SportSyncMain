package com.sport.model.CoachModel;

public class CoachModel {
    private int id;
    private String name;
    private String sport;
    private String location;
    private double rating;
    private String bio;
    private int pricePerSession;

    public CoachModel() {
    }

    public CoachModel(int id, String name, String sport, String location, double rating, String bio, int pricePerSession) {
        this.id = id;
        this.name = name;
        this.sport = sport;
        this.location = location;
        this.rating = rating;
        this.bio = bio;
        this.pricePerSession = pricePerSession;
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

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public int getPricePerSession() {
        return pricePerSession;
    }

    public void setPricePerSession(int pricePerSession) {
        this.pricePerSession = pricePerSession;
    }

    @Override
    public String toString() {
        return "CoachModel{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sport='" + sport + '\'' +
                ", location='" + location + '\'' +
                ", rating=" + rating +
                ", bio='" + bio + '\'' +
                ", pricePerSession=" + pricePerSession +
                '}';
    }
}

