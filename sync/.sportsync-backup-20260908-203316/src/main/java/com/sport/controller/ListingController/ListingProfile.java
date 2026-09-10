package com.sport.controller.ListingController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.SlotController.SlotController;
import com.sport.controller.VenueController.VenueController;
import com.sport.controller.VerificationController.VerificationController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.model.VenueModel.VenueModel;
import com.sport.model.VerificationModel.ApplicantType;
import com.sport.model.VerificationModel.VerificationModel;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Everything the PLAYER console shows about a venue or a coach, resolved from
 * real data only: the catalog entry, the owning business / coach account, the
 * approved verification application (KYC / onboarding form) and live activity
 * (published slots, bookings). Nothing here is indexed by demo id and no field
 * is invented - whatever the application did not provide is reported as
 * absent ({@code null} / empty) so the view can say "Not provided" instead of
 * showing a made-up value.
 *
 * <p>Resolution order for each fact: live catalog/account object first (it
 * already reflects admin-approved edits), then the application, then nothing.
 */
public final class ListingProfile {

    private ListingProfile() {
    }

    // ------------------------------------------------------------------
    //  Venue
    // ------------------------------------------------------------------

    /** Player-facing venue facts. Fields may be null/empty when unknown. */
    public static final class Venue {
        public int id;
        public String name;
        public String sport;
        public String area;        // locality / city as typed in the application (used for map + weather)
        public String address;     // full address from the application
        public String venueType;   // "Outdoor Turf", "Indoor Court", ...
        public String ownership;   // "Owned" / "Leased" / "Managed Property"
        public String amenities;   // free text from the application
        public String ownerName;
        public String phone;
        public String email;
        public String locationUrl; // Google Maps link from the application
        public int price;          // base price per hour (0 = not provided)
        public String verifiedOn;  // when the admin approved the application (null if unknown)
        public boolean verified;   // true when an APPROVED application exists (or it's a seeded catalog venue)
        public double rating;      // 0 = no ratings yet
        public int ratingCount;
        public int publishedSlots; // slots the partner has published
        public int openSlots;      // published and not yet booked
        public int completedBookings;
        public List<String> photos = new ArrayList<>();

        public boolean has(String s) {
            return s != null && !s.trim().isEmpty();
        }

        /** "Area, Address" style single line for the map/weather header; falls back to whatever exists. */
        public String locationLabel() {
            if (has(area)) {
                return area.trim();
            }
            if (has(address)) {
                return address.trim();
            }
            return "";
        }

        /** Best free-text query for geocoding: address first (most precise), then area. */
        public String geocodeQuery() {
            if (has(address) && has(area) && !address.toLowerCase(Locale.ROOT).contains(area.toLowerCase(Locale.ROOT))) {
                return address.trim() + ", " + area.trim();
            }
            if (has(address)) {
                return address.trim();
            }
            return has(area) ? area.trim() : "";
        }
    }

    /** Resolves a venue by catalog id. Returns null only when nothing at all is known about the id. */
    public static Venue venue(int venueId) {
        VenueModel catalog = VenueController.getVenueById(venueId);
        BusinessModel business = null;
        if (catalog != null) {
            business = businessForVenueName(catalog.getName());
        }
        if (business == null) {
            // Legacy screens pass the business id as the venue id; accept it when names line up or no catalog entry exists.
            BusinessModel byId = BusinessController.getBusinessById(venueId);
            if (byId != null && (catalog == null || sameName(byId.getBusinessName(), catalog.getName()))) {
                business = byId;
            }
        }
        if (catalog == null && business != null) {
            catalog = venueByName(business.getBusinessName());
        }
        if (catalog == null && business == null) {
            return null;
        }
        return build(catalog, business);
    }

    /** Resolves a venue by its catalog name (bookings, slots and waitlists reference venues by name). */
    public static Venue venueByListingName(String name) {
        VenueModel catalog = venueByName(name);
        BusinessModel business = businessForVenueName(name);
        if (catalog == null && business == null) {
            return null;
        }
        return build(catalog, business);
    }

    private static Venue build(VenueModel catalog, BusinessModel business) {
        Venue v = new Venue();
        String name = catalog != null ? catalog.getName() : business.getBusinessName();
        v.id = catalog != null ? catalog.getId() : business.getId();
        v.name = name;

        VerificationModel app = business != null ? VerificationController.findRequest(ApplicantType.PARTNER, business.getEmail()) : null;
        if (app == null) {
            app = applicationForVenueName(name);
        }
        String summary = app != null ? app.getSummary() : null;

        v.sport = firstNonBlank(catalog != null ? catalog.getSport() : null, app != null ? app.getSport() : null);
        v.area = firstNonBlank(catalog != null ? catalog.getArea() : null, app != null ? app.getCity() : null);
        v.address = VerificationController.summaryField(summary, "Address");
        v.venueType = VerificationController.summaryField(summary, "Type");
        v.ownership = VerificationController.summaryField(summary, "Ownership");
        v.amenities = VerificationController.summaryField(summary, "Amenities");
        v.ownerName = firstNonBlank(business != null ? business.getOwnerName() : null, app != null ? app.getName() : null);
        v.phone = firstNonBlank(business != null ? business.getPhone() : null, app != null ? app.getPhone() : null);
        v.email = firstNonBlank(business != null ? business.getEmail() : null, app != null ? app.getEmail() : null);
        v.locationUrl = firstNonBlank(catalog != null ? catalog.getLocationUrl() : null,
                business != null ? business.getLocationUrl() : null, app != null ? app.getLocationUrl() : null);
        int price = catalog != null ? catalog.getPrice() : 0;
        if (price <= 0) {
            price = parseInt(VerificationController.summaryField(summary, "Base price"));
        }
        v.price = price;
        v.verified = app != null ? app.statusEnum().isEditable() /* APPROVED or PENDING_CHANGES */ : catalog != null;
        v.verifiedOn = app != null ? app.getSubmittedAt() : null;
        v.rating = catalog != null ? catalog.getRating() : 0.0;
        v.ratingCount = 0; // no review system yet - never invent one
        if (catalog != null) {
            v.photos = new ArrayList<>(VenueController.photosFor(catalog));
        } else if (business != null && business.getPhotos() != null) {
            v.photos = new ArrayList<>(business.getPhotos());
        }

        // Live activity - counted, not configured.
        List<SlotModel> slots = SlotController.getVenueSlots(name);
        v.publishedSlots = slots.size();
        int open = 0;
        for (SlotModel s : slots) {
            if (BookingController.isSlotAvailable(name, s.getDate(), s.getTimeSlot())) {
                open++;
            }
        }
        v.openSlots = open;
        int done = 0;
        for (BookingModel b : BookingController.getAllBookings()) {
            if (b.getVenueName() != null && sameName(b.getVenueName(), name)
                    && b.getStatus() != null && !b.getStatus().equalsIgnoreCase("CANCELLED")) {
                done++;
            }
        }
        v.completedBookings = done;
        return v;
    }

    // ------------------------------------------------------------------
    //  Coach
    // ------------------------------------------------------------------

    /** Player-facing coach facts. Fields may be null/empty when unknown. */
    public static final class Coach {
        public int id;
        public String name;
        public String sport;
        public String location;    // city from the KYC form
        public String phone;
        public String email;
        public String level;       // "Beginner" ... "All Levels" from the KYC form
        public String experience;  // "6 yrs" from the KYC form
        public String certificate; // certificate / federation proof text
        public String bio;
        public int pricePerSession;
        public double rating;
        public boolean verified;
        public String verifiedOn;
        public int certificateImages;
        public int publishedSlots;
        public int openSlots;
        public int sessionsCoached;
        public String avatarData;

        public boolean has(String s) {
            return s != null && !s.trim().isEmpty();
        }
    }

    public static Coach coach(int coachId) {
        CoachModel c = CoachController.getCoachById(coachId);
        return c == null ? null : build(c);
    }

    public static Coach coachByEmail(String email) {
        CoachModel c = CoachController.getCoachByEmail(email);
        return c == null ? null : build(c);
    }

    private static Coach build(CoachModel c) {
        Coach k = new Coach();
        VerificationModel app = VerificationController.findRequest(ApplicantType.COACH, c.getEmail());
        String summary = app != null ? app.getSummary() : null;
        k.id = c.getId();
        k.name = c.getName();
        k.sport = firstNonBlank(c.getSport(), app != null ? app.getSport() : null);
        k.location = firstNonBlank(c.getLocation(), app != null ? app.getCity() : null,
                VerificationController.summaryField(summary, "City"));
        k.phone = firstNonBlank(app != null ? app.getPhone() : null, VerificationController.summaryField(summary, "Phone"));
        k.email = c.getEmail();
        k.level = VerificationController.summaryField(summary, "Level");
        k.experience = VerificationController.summaryField(summary, "Experience");
        k.certificate = VerificationController.summaryField(summary, "Certificate");
        k.bio = c.getBio();
        k.pricePerSession = c.getPricePerSession();
        k.rating = c.getRating();
        k.verified = app != null ? app.statusEnum().isEditable() : true; // seeded demo coaches count as verified
        k.verifiedOn = app != null ? app.getSubmittedAt() : null;
        k.certificateImages = app != null && app.getCertificates() != null ? app.getCertificates().size() : 0;
        k.avatarData = CoachController.avatarForCoachId(c.getId());

        List<SlotModel> slots = SlotController.getCoachSlots(c.getName());
        k.publishedSlots = slots.size();
        int open = 0;
        String sessionVenue = "Coach Session - " + c.getName();
        for (SlotModel s : slots) {
            if (BookingController.isSlotAvailable(sessionVenue, s.getDate(), s.getTimeSlot())) {
                open++;
            }
        }
        k.openSlots = open;
        int done = 0;
        for (BookingModel b : BookingController.getAllBookings()) {
            if (b.getVenueName() != null && b.getVenueName().equalsIgnoreCase(sessionVenue)
                    && b.getStatus() != null && !b.getStatus().equalsIgnoreCase("CANCELLED")) {
                done++;
            }
        }
        k.sessionsCoached = done;
        return k;
    }

    // ------------------------------------------------------------------
    //  Distinct values for filters (so combo boxes follow the data)
    // ------------------------------------------------------------------

    /** Distinct venue areas/cities from the catalog, in first-seen order. */
    public static List<String> venueAreas() {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (VenueModel v : VenueController.getAllVenues()) {
            if (v.getArea() != null && !v.getArea().trim().isEmpty()) {
                out.add(v.getArea().trim());
            }
        }
        return new ArrayList<>(out);
    }

    /** Distinct sports from the catalog ("Football • Box Cricket" contributes both), in first-seen order. */
    public static List<String> venueSports() {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (VenueModel v : VenueController.getAllVenues()) {
            if (v.getSport() == null) {
                continue;
            }
            for (String part : v.getSport().split("[•/,]")) {
                if (!part.trim().isEmpty()) {
                    out.add(part.trim());
                }
            }
        }
        return new ArrayList<>(out);
    }

    // ------------------------------------------------------------------
    //  helpers
    // ------------------------------------------------------------------

    private static VenueModel venueByName(String name) {
        if (name == null) {
            return null;
        }
        for (VenueModel v : VenueController.getAllVenues()) {
            if (sameName(v.getName(), name)) {
                return v;
            }
        }
        return null;
    }

    private static BusinessModel businessForVenueName(String name) {
        if (name == null) {
            return null;
        }
        for (BusinessModel b : BusinessController.getAllBusinesses()) {
            if (sameName(b.getBusinessName(), name)) {
                return b;
            }
        }
        // A partner may have renamed the venue in an approved edit; match through the application's org name.
        VerificationModel app = applicationForVenueName(name);
        return app != null ? BusinessController.getBusinessByEmail(app.getEmail()) : null;
    }

    private static VerificationModel applicationForVenueName(String name) {
        if (name == null) {
            return null;
        }
        for (VerificationModel v : VerificationController.getAllRequests()) {
            if (v.typeEnum() == ApplicantType.PARTNER && sameName(v.getOrgName(), name)) {
                return v;
            }
        }
        return null;
    }

    static boolean sameName(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }

    /** "Rs.900/hr" -> 900, "1,200" -> 1200, "" -> 0. */
    public static int rupees(String text) {
        return parseInt(text);
    }

    static int parseInt(String text) {
        if (text == null) {
            return 0;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(text.replace(",", ""));
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
