package com.sport.controller.VenueController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.dao.VenueDao.VenueDao;
import com.sport.dao.VenueDao.VenueFirestoreDao;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.VenueModel.VenueModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class VenueController {

    private static boolean seedAttempted = false;

    public static ArrayList<VenueModel> getAllVenues() {
        // Self-healing: make sure every approved partner (business account) has
        // a player-visible venue listing, including partners approved before this
        // feature or on another device. Writes missing listings to local + cloud.
        syncBusinessesToCatalog();

        ArrayList<VenueModel> result = new ArrayList<>();

        if (VenueFirestoreDao.isAvailable()) {
            ArrayList<VenueModel> cloud = VenueFirestoreDao.getAll();

            if (cloud.isEmpty() && !seedAttempted) {
                seedAttempted = true;
                System.out.println("Seeding Firestore venues collection with demo venues...");
                for (VenueModel venue : VenueDao.getAll()) {
                    VenueFirestoreDao.add(venue);
                }
            }

            // Merge cloud venues with any locally-registered ones (e.g. a venue
            // created a moment ago from an approved partner) so newly approved
            // venues are visible to players even before/without a cloud refresh.
            for (VenueModel v : cloud) {
                if (!containsVenue(result, v)) {
                    result.add(v);
                }
            }
        }

        for (VenueModel v : VenueDao.getAll()) {
            if (!containsVenue(result, v)) {
                result.add(v);
            }
        }

        return result;
    }

    private static boolean containsVenue(ArrayList<VenueModel> list, VenueModel venue) {
        if (venue == null) {
            return false;
        }
        for (VenueModel v : list) {
            if (v.getName() != null && venue.getName() != null
                    && v.getName().trim().equalsIgnoreCase(venue.getName().trim())) {
                return true;
            }
        }
        return false;
    }

    public static VenueModel getVenueById(int id) {
        for (VenueModel venue : getAllVenues()) {
            if (venue.getId() == id) {
                return venue;
            }
        }
        return null;
    }

    /**
     * Backfill: every approved partner (a BusinessModel that can log in) should
     * have a matching venue listing players can find. If a business has no
     * corresponding venue (by name), create it locally and in Firestore. This
     * makes partners approved before/elsewhere visible automatically.
     */
    public static void syncBusinessesToCatalog() {
        try {
            ArrayList<BusinessModel> businesses;
            try {
                businesses = BusinessController.getAllBusinesses();
            } catch (Throwable ignore) {
                return;
            }
            if (businesses == null || businesses.isEmpty()) {
                return;
            }

            // Names already represented (local + cloud) so we never duplicate.
            Set<String> have = new HashSet<>();
            for (VenueModel v : VenueDao.getAll()) {
                if (v.getName() != null) {
                    have.add(v.getName().trim().toLowerCase(Locale.ROOT));
                }
            }
            if (VenueFirestoreDao.isAvailable()) {
                for (VenueModel v : VenueFirestoreDao.getAll()) {
                    if (v.getName() != null) {
                        have.add(v.getName().trim().toLowerCase(Locale.ROOT));
                    }
                }
            }

            for (BusinessModel b : businesses) {
                String name = b == null ? null : b.getBusinessName();
                if (name == null || name.trim().isEmpty()) {
                    continue;
                }
                String key = name.trim().toLowerCase(Locale.ROOT);
                if (have.contains(key)) {
                    continue;
                }
                // Facts come from the partner's onboarding application when one exists;
                // otherwise the listing stays honest ("Multi-Sport", no area, no price) instead of guessing.
                com.sport.model.VerificationModel.VerificationModel app =
                        com.sport.controller.VerificationController.VerificationController.findRequest(
                                com.sport.model.VerificationModel.ApplicantType.PARTNER, b.getEmail());
                String sport = app != null && app.getSport() != null && !app.getSport().trim().isEmpty()
                        ? app.getSport().trim() : "Multi-Sport";
                String area = app != null && app.getCity() != null && !app.getCity().trim().isEmpty()
                        ? app.getCity().trim() : "";
                int price = app != null ? com.sport.controller.ListingController.ListingProfile.rupees(
                        com.sport.controller.VerificationController.VerificationController.summaryField(app.getSummary(), "Base price")) : 0;
                VenueModel v = new VenueModel(
                        VenueDao.nextId(), name.trim(), sport, area,
                        price, 0.0, 0.0, 0, "VENUE", "LIVE");
                v.setLocationUrl(b.getLocationUrl() != null ? b.getLocationUrl() : (app != null ? app.getLocationUrl() : null));
                v.setImageData(b.getImageData());
                v.setPhotos(b.getPhotos());
                VenueDao.add(v);
                if (VenueFirestoreDao.isAvailable()) {
                    VenueFirestoreDao.add(v);
                }
                have.add(key);
            }
        } catch (Exception e) {
            System.out.println("Venue catalog sync skipped: " + e.getMessage());
        }
    }

    /**
     * Registers a new venue listing (from an approved partner onboarding) into
     * the local catalog and Firestore, so players can find it in Explore/search.
     */
    public static void addVenue(VenueModel venue) {
        if (venue == null || venue.getName() == null || venue.getName().trim().isEmpty()) {
            return;
        }
        if (venue.getId() <= 0) {
            venue.setId(VenueDao.nextId());
        }
        if (venue.getStatus() == null || venue.getStatus().trim().isEmpty()) {
            venue.setStatus("LIVE");
        }
        VenueDao.add(venue);
        if (VenueFirestoreDao.isAvailable()) {
            VenueFirestoreDao.add(venue);
        }
    }

    /** Convenience used when a partner onboarding request is approved. */
    public static void registerApprovedVenue(String name, String sport, String area,
                                             int price, String icon) {
        registerApprovedVenue(name, sport, area, price, icon, null, null);
    }

    /** Full variant that also carries the Google Maps link and uploaded photo. */
    public static void registerApprovedVenue(String name, String sport, String area,
                                             int price, String icon,
                                             String locationUrl, String imageData) {
        registerApprovedVenue(name, sport, area, price, icon, locationUrl, imageData, null);
    }

    /** Fullest variant: also carries the multi-photo gallery. */
    public static void registerApprovedVenue(String name, String sport, String area,
                                             int price, String icon,
                                             String locationUrl, String imageData,
                                             java.util.List<String> photos) {
        String cleanName = name == null ? "New Venue" : name.trim();
        String cleanSport = (sport == null || sport.trim().isEmpty()) ? "Multi-Sport" : sport.trim();
        String cleanArea = (area == null) ? "" : area.trim();   // unknown stays unknown - never a made-up locality
        int cleanPrice = Math.max(price, 0);                    // 0 = partner did not set a price yet
        String cleanIcon = (icon == null || icon.trim().isEmpty()) ? "VENUE" : icon.trim();

        VenueModel venue = new VenueModel(
                VenueDao.nextId(), cleanName, cleanSport, cleanArea, cleanPrice,
                0.0, 0.0, 0, cleanIcon, "LIVE");
        if (locationUrl != null && !locationUrl.trim().isEmpty()) {
            venue.setLocationUrl(locationUrl.trim());
        }
        java.util.ArrayList<String> allPhotos = new java.util.ArrayList<>();
        if (photos != null) {
            for (String p : photos) {
                if (p != null && !p.trim().isEmpty()) {
                    allPhotos.add(p);
                }
            }
        }
        if (!allPhotos.isEmpty()) {
            venue.setPhotos(allPhotos);
        } else if (imageData != null && !imageData.trim().isEmpty()) {
            java.util.ArrayList<String> one = new java.util.ArrayList<>();
            one.add(imageData);
            venue.setPhotos(one);
        }
        addVenue(venue);
    }

    /** All photos for a venue (falls back to business photos by matching name). */
    public static java.util.List<String> photosFor(VenueModel venue) {
        java.util.ArrayList<String> result = new java.util.ArrayList<>();
        if (venue != null) {
            if (venue.getPhotos() != null) {
                for (String p : venue.getPhotos()) {
                    if (p != null && !p.isEmpty()) {
                        result.add(p);
                    }
                }
            }
            if (result.isEmpty() && venue.getImageData() != null && !venue.getImageData().isEmpty()) {
                result.add(venue.getImageData());
            }
        }
        if (result.isEmpty() && venue != null) {
            BusinessModel b = businessNamed(venue.getName());
            if (b != null) {
                if (b.getPhotos() != null) {
                    result.addAll(b.getPhotos());
                } else if (b.getImageData() != null && !b.getImageData().isEmpty()) {
                    result.add(b.getImageData());
                }
            }
        }
        return result;
    }

    private static BusinessModel businessNamed(String name) {
        if (name == null) {
            return null;
        }
        try {
            for (BusinessModel b : BusinessController.getAllBusinesses()) {
                if (b.getBusinessName() != null
                        && b.getBusinessName().equalsIgnoreCase(name.trim())) {
                    return b;
                }
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    /**
     * Updates a venue's hourly rate, in the local catalog AND Firestore, so the
     * new price flows immediately to players (Explore + venue detail) and to the
     * admin console. Matched by venue name. Returns true if the venue was found.
     */
    public static boolean updatePriceByName(String name, int price) {
        if (name == null || name.trim().isEmpty() || price < 0) {
            return false;
        }
        syncBusinessesToCatalog();

        boolean found = false;

        VenueModel local = VenueDao.getByName(name);
        if (local != null) {
            local.setPrice(price);
            found = true;
            if (VenueFirestoreDao.isAvailable()) {
                VenueFirestoreDao.add(local); // set() overwrites -> updates cloud
            }
        }

        // If it only lives in the cloud (seeded demo venue), register it locally
        // with the updated price and write it back to Firestore.
        if (!found) {
            for (VenueModel v : getAllVenues()) {
                if (v.getName() != null && v.getName().equalsIgnoreCase(name.trim())) {
                    v.setPrice(price);
                    VenueDao.add(v);
                    found = true;
                    if (VenueFirestoreDao.isAvailable()) {
                        VenueFirestoreDao.add(v);
                    }
                    break;
                }
            }
        }
        return found;
    }

    /**
     * Applies admin-approved partner edits to the live venue listing (matched
     * by its previous name). Blank/zero values keep the existing value. If the
     * listing somehow doesn't exist yet it is created. Writes local + cloud.
     * @return true if a listing was updated or created.
     */
    public static boolean applyApprovedEdits(String oldName, String newName, String sport, String area,
                                             int price, String locationUrl, java.util.List<String> photos) {
        String lookup = (oldName == null || oldName.trim().isEmpty()) ? newName : oldName;
        if (lookup == null || lookup.trim().isEmpty()) {
            return false;
        }

        VenueModel target = VenueDao.getByName(lookup);
        if (target == null) {
            for (VenueModel v : getAllVenues()) {
                if (v.getName() != null && v.getName().trim().equalsIgnoreCase(lookup.trim())) {
                    target = v;
                    break;
                }
            }
        }
        if (target == null) {
            registerApprovedVenue(newName, sport, area, price, "VENUE", locationUrl, null, photos);
            return true;
        }

        if (newName != null && !newName.trim().isEmpty()) {
            target.setName(newName.trim());
        }
        if (sport != null && !sport.trim().isEmpty()) {
            target.setSport(sport.trim());
        }
        if (area != null && !area.trim().isEmpty()) {
            target.setArea(area.trim());
        }
        if (price > 0) {
            target.setPrice(price);
        }
        if (locationUrl != null && !locationUrl.trim().isEmpty()) {
            target.setLocationUrl(locationUrl.trim());
        }
        if (photos != null && !photos.isEmpty()) {
            target.setPhotosFrom(photos);
        }

        // Make sure the (possibly renamed) listing is in the local catalog, then
        // overwrite the cloud document (same "venue-<id>" doc ID, so no duplicate).
        if (VenueDao.getByName(target.getName()) == null) {
            VenueDao.add(target);
        }
        if (VenueFirestoreDao.isAvailable()) {
            VenueFirestoreDao.add(target);
        }
        return true;
    }

    /**
     * After an approved rename, re-points every record that references the
     * venue by name (bookings, published slots, waitlist entries, tournaments)
     * so history, availability checks and queues keep working. Each store is
     * updated independently and failures are isolated, so a hiccup in one
     * (e.g. Firestore offline) never blocks the others.
     * @return number of records re-pointed.
     */
    public static int renameVenueReferences(String oldName, String newName) {
        if (oldName == null || newName == null
                || oldName.trim().isEmpty() || newName.trim().isEmpty()
                || oldName.trim().equalsIgnoreCase(newName.trim())) {
            return 0;
        }
        final String from = oldName.trim().toLowerCase(Locale.ROOT);
        final String to = newName.trim();
        int count = 0;

        // Bookings
        try {
            for (com.sport.model.PlayerModel.BookingModel b : com.sport.dao.PlayerDao.BookingDao.getAll()) {
                if (b != null && b.getVenueName() != null && b.getVenueName().trim().toLowerCase(Locale.ROOT).equals(from)) {
                    b.setVenueName(to);
                    com.sport.dao.PlayerDao.BookingDao.update(b);
                    count++;
                }
            }
        } catch (Exception e) {
            System.out.println("Rename: bookings skipped - " + e.getMessage());
        }

        // Published slots (provider name = venue name for partners)
        try {
            for (com.sport.model.SlotModel.SlotModel s : com.sport.dao.SlotDao.SlotDao.getAll()) {
                if (s != null && com.sport.controller.SlotController.SlotController.PARTNER.equalsIgnoreCase(s.getProviderType())
                        && s.getProviderName() != null && s.getProviderName().trim().toLowerCase(Locale.ROOT).equals(from)) {
                    s.setProviderName(to);
                    com.sport.dao.SlotDao.SlotDao.update(s);
                    count++;
                }
            }
        } catch (Exception e) {
            System.out.println("Rename: slots skipped - " + e.getMessage());
        }

        // Waitlist entries (venue name is also baked into the slot key)
        try {
            for (com.sport.model.WaitlistModel.WaitlistModel w : com.sport.dao.WaitlistDao.WaitlistDao.getAll()) {
                if (w != null && w.getVenueName() != null && w.getVenueName().trim().toLowerCase(Locale.ROOT).equals(from)) {
                    w.setVenueName(to);
                    w.setSlotKey(com.sport.controller.WaitlistController.WaitlistController
                            .slotKey(to, w.getBookingDate(), w.getTimeSlot()));
                    com.sport.dao.WaitlistDao.WaitlistDao.update(w);
                    count++;
                }
            }
        } catch (Exception e) {
            System.out.println("Rename: waitlist skipped - " + e.getMessage());
        }

        // Tournaments hosted at the venue
        try {
            for (com.sport.model.TournamentModel.TournamentModel t
                    : com.sport.controller.TournamentController.TournamentController.getAllTournaments()) {
                if (t != null && t.getVenue() != null && t.getVenue().trim().toLowerCase(Locale.ROOT).equals(from)) {
                    t.setVenue(to);
                    com.sport.dao.TournamentDao.TournamentDao.update(t);
                    count++;
                }
            }
        } catch (Exception e) {
            System.out.println("Rename: tournaments skipped - " + e.getMessage());
        }

        return count;
    }

    /** Current hourly rate for a venue name (0 if unknown). */
    public static int priceOf(String name) {
        VenueModel v = VenueDao.getByName(name);
        if (v != null) {
            return v.getPrice();
        }
        for (VenueModel x : getAllVenues()) {
            if (x.getName() != null && name != null && x.getName().equalsIgnoreCase(name.trim())) {
                return x.getPrice();
            }
        }
        return 0;
    }

    public static boolean hasVenueNamed(String name) {
        if (name == null) {
            return false;
        }
        String target = name.trim().toLowerCase(Locale.ROOT);
        for (VenueModel v : getAllVenues()) {
            if (v.getName() != null && v.getName().trim().toLowerCase(Locale.ROOT).equals(target)) {
                return true;
            }
        }
        return false;
    }
}
