package com.sport.model.VenueModel;

public class VenueModel {
    private int id;
    private String name;
    private String sport;
    private String area;
    private int price;
    private double rating;
    private double distanceKm;
    private int slots;
    private String icon;
    private String status;
    private String locationUrl; // Google Maps link
    private String imageData;   // legacy: first/primary photo (base64 data-URL)
    private java.util.ArrayList<String> photos; // all uploaded venue photos

    public VenueModel() {
    }

    public VenueModel(int id, String name, String sport, String area, int price,
                      double rating, double distanceKm, int slots, String icon, String status) {
        this.id = id;
        this.name = name;
        this.sport = sport;
        this.area = area;
        this.price = price;
        this.rating = rating;
        this.distanceKm = distanceKm;
        this.slots = slots;
        this.icon = icon;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }
    public int getSlots() { return slots; }
    public void setSlots(int slots) { this.slots = slots; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLocationUrl() { return locationUrl; }
    public void setLocationUrl(String locationUrl) { this.locationUrl = locationUrl; }

    /** Primary photo (first of the gallery), kept for Firestore/back-compat. */
    public String getImageData() {
        if ((imageData == null || imageData.isEmpty()) && photos != null && !photos.isEmpty()) {
            return photos.get(0);
        }
        return imageData;
    }
    public void setImageData(String imageData) {
        this.imageData = imageData;
    }

    public java.util.ArrayList<String> getPhotos() { return photos; }
    public void setPhotos(java.util.ArrayList<String> photos) {
        this.photos = photos;
        if (photos != null && !photos.isEmpty()) {
            this.imageData = photos.get(0);
        }
    }

    /** Adds a set of photos and keeps imageData pointed at the first one. */
    public void setPhotosFrom(java.util.List<String> all) {
        this.photos = new java.util.ArrayList<>();
        if (all != null) {
            for (String p : all) {
                if (p != null && !p.trim().isEmpty()) {
                    this.photos.add(p);
                }
            }
        }
        this.imageData = this.photos.isEmpty() ? null : this.photos.get(0);
    }
}