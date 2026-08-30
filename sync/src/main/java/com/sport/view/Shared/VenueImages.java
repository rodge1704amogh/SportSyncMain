package com.sport.view.Shared;

public class VenueImages {

    private static final int[] VENUE_IDS = {1, 2, 3, 4, 5, 6};

    private static final String[] FILE_NAMES = {
            "download-1.jpg",
            "images-7.jpg",
            "images-4.jpg",
            "images-8.jpg",
            "images-5.jpg",
            "images-6.jpg"
    };

    public static String pathFor(int venueId) {
        for (int i = 0; i < VENUE_IDS.length; i++) {
            if (VENUE_IDS[i] == venueId) {
                return "/assets/images/" + FILE_NAMES[i];
            }
        }
        return null;
    }

    public static boolean hasImage(int venueId) {
        return pathFor(venueId) != null;
    }
}
