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

    /**
     * Bundled fallback image chosen by the venue's SPORT (not its numeric id).
     * Newly onboarded partners have ids outside the seeded range, so the old
     * id-based table could give e.g. a football turf a tennis-court picture.
     * Matching by the sport string keeps the fallback visually correct.
     */
    public static String pathForSport(String sport) {
        String s = sport == null ? "" : sport.toLowerCase();
        if (s.contains("cricket")) {
            return "/assets/images/images-4.jpg";
        }
        if (s.contains("badminton") || s.contains("shuttle")) {
            return "/assets/images/images-7.jpg";
        }
        if (s.contains("tennis") || s.contains("pickle")) {
            return "/assets/images/images-8.jpg";
        }
        if (s.contains("swim") || s.contains("pool")) {
            return "/assets/images/images-5.jpg";
        }
        if (s.contains("game") || s.contains("esport")) {
            return "/assets/images/images-6.jpg";
        }
        if (s.contains("football") || s.contains("turf") || s.contains("soccer")
                || s.contains("box cricket") || s.contains("multi")) {
            return "/assets/images/download-1.jpg";
        }
        // Default generic sports/turf image.
        return "/assets/images/download-1.jpg";
    }
}