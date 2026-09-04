package com.sport.controller.VerificationController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.VenueController.VenueController;
import com.sport.dao.BusinessDao.BusinessDao;
import com.sport.dao.CoachDao.CoachDao;
import com.sport.dao.VerificationDao.VerificationDao;
import com.sport.dao.VerificationDao.VerificationFirestoreDao;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.VenueModel.VenueModel;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.view.Shared.DemoState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class VerificationController {

    /** Simple submission (back-compatible). */
    public static void submit(String type, String name, String email, String summary) {
        submitFull(type, name, email, null, null, null, null, null, summary);
    }

    /**
     * Full submission carrying the login credentials and profile details the
     * applicant chose on the KYC / onboarding form. These are stored on the
     * verification request and used to create a real login account on approval.
     */
    public static void submitFull(String type, String name, String email, String password,
                                  String sport, String city, String phone, String orgName,
                                  String summary) {
        submitFull(type, name, email, password, sport, city, phone, orgName, null, null, summary);
    }

    /**
     * Full submission carrying login credentials, profile details, and - for
     * partner venue onboarding - the Google Maps location link and an uploaded
     * venue photo (base64 data-URL). These are stored on the verification request
     * (local + Firestore) so the admin can view them while reviewing, and used to
     * build the venue/business listing on approval.
     */
    public static void submitFull(String type, String name, String email, String password,
                                  String sport, String city, String phone, String orgName,
                                  String locationUrl, String imageData, String summary) {
        submitFull(type, name, email, password, sport, city, phone, orgName,
                locationUrl, imageData, null, summary);
    }

    /**
     * Full submission carrying login credentials, profile details, the Google
     * Maps link and the uploaded venue photos (list of base64 data-URLs). The
     * photos are stored on the verification request (local + Firestore) for the
     * admin to review, and copied onto the business/venue listing on approval.
     */
    public static void submitFull(String type, String name, String email, String password,
                                  String sport, String city, String phone, String orgName,
                                  String locationUrl, String imageData,
                                  java.util.List<String> photos, String summary) {
        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            return;
        }

        VerificationModel request = new VerificationModel(
                type == null ? "COACH" : type.trim().toUpperCase(),
                name.trim(),
                email.trim().toLowerCase(),
                summary == null ? "" : summary.trim(),
                "PENDING",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        request.setPassword(password);
        request.setSport(sport);
        request.setCity(city);
        request.setPhone(phone);
        request.setOrgName(orgName);
        request.setLocationUrl(locationUrl);
        request.setImageData(imageData);
        if (photos != null && !photos.isEmpty()) {
            java.util.ArrayList<String> copy = new java.util.ArrayList<>();
            for (String p : photos) {
                if (p != null && !p.trim().isEmpty()) {
                    copy.add(p);
                }
            }
            request.setPhotos(copy);
        }

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.add(request);
        }

        VerificationDao.add(request);
    }

    /**
     * Coach KYC submission. Same as {@link #submitFull} but also carries the
     * uploaded ID proof image and certification images (base64 data-URLs), which
     * are stored on the verification request (local + Firestore) for admin
     * review only.
     */
    public static void submitCoachKyc(String name, String email, String password,
                                      String sport, String city, String phone,
                                      String summary,
                                      String idProofImage, java.util.List<String> certificates) {
        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            return;
        }

        VerificationModel request = new VerificationModel(
                "COACH",
                name.trim(),
                email.trim().toLowerCase(),
                summary == null ? "" : summary.trim(),
                "PENDING",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        request.setPassword(password);
        request.setSport(sport);
        request.setCity(city);
        request.setPhone(phone);
        request.setIdProofImage(idProofImage);
        if (certificates != null && !certificates.isEmpty()) {
            java.util.ArrayList<String> copy = new java.util.ArrayList<>();
            for (String c : certificates) {
                if (c != null && !c.trim().isEmpty()) {
                    copy.add(c);
                }
            }
            request.setCertificates(copy);
        }

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.add(request);
        }

        VerificationDao.add(request);
    }

    public static ArrayList<VerificationModel> getAllRequests() {
        if (VerificationFirestoreDao.isAvailable()) {
            ArrayList<VerificationModel> fromCloud = VerificationFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        return VerificationDao.getAll();
    }

    public static void decide(String type, String email, String decision) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        VerificationModel request = findRequest(type, email);

        // An approved user editing their own form -> changes must be approved
        // before they are published to the live profile / listing.
        if (request != null && "PENDING_CHANGES".equalsIgnoreCase(request.getStatus())) {
            if ("APPROVED".equalsIgnoreCase(decision)) {
                publishChanges(request);
            } else if ("REJECTED".equalsIgnoreCase(decision)) {
                discardChanges(request);
            } else {
                return;
            }
            persist(request);
            return;
        }

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.updateStatus(email, decision);
        }

        VerificationDao.updateStatus(email, decision);

        if ("APPROVED".equals(decision)) {
            if ("COACH".equalsIgnoreCase(type)) {
                DemoState.approve("COACH");
                provisionCoachAccount(findRequest("COACH", email));
            } else if ("PARTNER".equalsIgnoreCase(type)) {
                DemoState.approve("PARTNER");
                provisionPartnerAccount(findRequest("PARTNER", email));
            }
        }
    }

    // ------------------------------------------------------------------
    //  Profile review & edit (approved partners/coaches)
    // ------------------------------------------------------------------

    /**
     * Coach edits their own approved KYC form. The new values are stored as a
     * draft and the request moves to "PENDING_CHANGES" until an admin approves.
     */
    public static boolean submitCoachEdits(String email, String sport, String city, String phone,
                                           String summary, java.util.List<String> certificates) {
        VerificationModel request = findRequest("COACH", email);
        if (request == null) {
            return false;
        }
        request.setDraftSport(sport);
        request.setDraftCity(city);
        request.setDraftPhone(phone);
        request.setDraftSummary(summary);
        if (certificates != null) {
            java.util.ArrayList<String> copy = new java.util.ArrayList<>();
            for (String c : certificates) {
                if (c != null && !c.trim().isEmpty()) {
                    copy.add(c);
                }
            }
            request.setDraftCertificates(copy);
        }
        request.setStatus("PENDING_CHANGES");
        persist(request);
        return true;
    }

    /**
     * Partner edits their own approved onboarding form. The new values are stored
     * as a draft and the request moves to "PENDING_CHANGES" until an admin approves.
     */
    public static boolean submitPartnerEdits(String email, String orgName, String sport, String city,
                                             String phone, String locationUrl, String summary,
                                             java.util.List<String> photos) {
        VerificationModel request = findRequest("PARTNER", email);
        if (request == null) {
            return false;
        }
        request.setDraftOrgName(orgName);
        request.setDraftSport(sport);
        request.setDraftCity(city);
        request.setDraftPhone(phone);
        request.setDraftLocationUrl(locationUrl);
        request.setDraftSummary(summary);
        if (photos != null) {
            java.util.ArrayList<String> copy = new java.util.ArrayList<>();
            for (String p : photos) {
                if (p != null && !p.trim().isEmpty()) {
                    copy.add(p);
                }
            }
            request.setDraftPhotos(copy);
        }
        request.setStatus("PENDING_CHANGES");
        persist(request);
        return true;
    }

    /** Extracts "Key: value" entries from a summary string (case-insensitive key). */
    public static String summaryField(String summary, String key) {
        if (summary == null || key == null) {
            return "";
        }
        for (String part : summary.split("\\|")) {
            String p = part.trim();
            if (p.isEmpty()) {
                continue;
            }
            int idx = p.indexOf(':');
            if (idx > 0 && p.substring(0, idx).trim().equalsIgnoreCase(key.trim())) {
                return p.substring(idx + 1).trim();
            }
        }
        return "";
    }

    /** Writes a request back to both stores (local + Firestore), keyed by email. */
    private static void persist(VerificationModel request) {
        if (request == null) {
            return;
        }
        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.add(request);
        }
        VerificationDao.add(request);
    }

    /** Copies the pending draft into the published fields, clears the draft. */
    private static void applyDraft(VerificationModel request) {
        if (request.getDraftOrgName() != null) {
            request.setOrgName(request.getDraftOrgName());
        }
        if (request.getDraftSport() != null) {
            request.setSport(request.getDraftSport());
        }
        if (request.getDraftCity() != null) {
            request.setCity(request.getDraftCity());
        }
        if (request.getDraftPhone() != null) {
            request.setPhone(request.getDraftPhone());
        }
        if (request.getDraftLocationUrl() != null) {
            request.setLocationUrl(request.getDraftLocationUrl());
        }
        if (request.getDraftSummary() != null) {
            request.setSummary(request.getDraftSummary());
        }
        if (request.getDraftPhotos() != null) {
            request.setPhotos(request.getDraftPhotos());
        }
        if (request.getDraftCertificates() != null) {
            request.setCertificates(request.getDraftCertificates());
        }
        clearDraft(request);
    }

    private static void clearDraft(VerificationModel request) {
        request.setDraftSummary(null);
        request.setDraftSport(null);
        request.setDraftCity(null);
        request.setDraftPhone(null);
        request.setDraftOrgName(null);
        request.setDraftLocationUrl(null);
        request.setDraftPhotos(null);
        request.setDraftCertificates(null);
    }

    /** Approve the pending change: publish the draft and update the live account/listing. */
    private static void publishChanges(VerificationModel request) {
        String oldOrgName = request.getOrgName();
        applyDraft(request);
        request.setStatus("APPROVED");
        if ("COACH".equalsIgnoreCase(request.getType())) {
            updateCoachLive(request);
        } else {
            updatePartnerLive(request, oldOrgName);
        }
    }

    /** Reject the pending change: discard the draft and keep the published form. */
    private static void discardChanges(VerificationModel request) {
        clearDraft(request);
        request.setStatus("APPROVED");
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** Applies published (approved) values to the coach's live profile. */
    private static void updateCoachLive(VerificationModel req) {
        CoachModel coach = CoachController.getCoachByEmail(req.getEmail());
        if (coach == null) {
            provisionCoachAccount(req);
            return;
        }
        if (notBlank(req.getSport())) {
            coach.setSport(req.getSport().trim());
        }
        if (notBlank(req.getCity())) {
            coach.setLocation(req.getCity().trim());
        }
        coach.setBio(coach.getSport() + " coach"
                + (notBlank(req.getSummary()) ? ". " + req.getSummary().trim() : ""));
        CoachController.updateCoach(coach);
    }

    /** Applies published (approved) values to the partner's account + venue listing. */
    private static void updatePartnerLive(VerificationModel req, String oldOrgName) {
        String venueName = notBlank(req.getOrgName()) ? req.getOrgName().trim()
                : (notBlank(oldOrgName) ? oldOrgName.trim() : req.getName());

        BusinessModel business = BusinessController.getBusinessByEmail(req.getEmail());
        if (business == null) {
            provisionPartnerAccount(req);
            return;
        }
        business.setBusinessName(venueName);
        if (notBlank(req.getPhone())) {
            business.setPhone(req.getPhone().trim());
        }
        if (notBlank(req.getLocationUrl())) {
            business.setLocationUrl(req.getLocationUrl().trim());
        }
        if (req.getPhotos() != null && !req.getPhotos().isEmpty()) {
            business.setPhotos(req.getPhotos());
        }
        BusinessController.updateBusiness(business);

        VenueModel venue = VenueController.getVenueByName(oldOrgName);
        if (venue == null) {
            venue = VenueController.getVenueByName(venueName);
        }
        if (venue != null) {
            if (notBlank(req.getSport())) {
                venue.setSport(req.getSport().trim());
            }
            if (notBlank(req.getCity())) {
                venue.setArea(req.getCity().trim());
            }
            venue.setPrice(extractBasePrice(req.getSummary()));
            if (notBlank(req.getLocationUrl())) {
                venue.setLocationUrl(req.getLocationUrl().trim());
            }
            if (req.getPhotos() != null && !req.getPhotos().isEmpty()) {
                venue.setPhotos(req.getPhotos());
            }
            if (!venueName.equalsIgnoreCase(venue.getName()) && !VenueController.hasVenueNamed(venueName)) {
                venue.setName(venueName);
            }
            VenueController.updateVenue(venue);
        } else {
            String sport = notBlank(req.getSport()) ? req.getSport().trim() : "Multi-Sport";
            String area = notBlank(req.getCity()) ? req.getCity().trim() : "Pune";
            VenueController.registerApprovedVenue(venueName, sport, area, extractBasePrice(req.getSummary()),
                    "VENUE", req.getLocationUrl(), req.getImageData(), req.getPhotos());
        }
    }

    /** Locate the full verification request (local + cloud) for an applicant. */
    public static VerificationModel findRequest(String type, String email) {
        String target = email.trim().toLowerCase();
        for (VerificationModel v : getAllRequests()) {
            if (v.getEmail() != null && v.getEmail().trim().toLowerCase().equals(target)
                    && (type == null || type.equalsIgnoreCase(v.getType()))) {
                return v;
            }
        }
        return null;
    }

    /**
     * On approval, create the coach's real login account from the details they
     * provided on the KYC form. Idempotent: if an account with that email
     * already exists it is not duplicated.
     */
    private static void provisionCoachAccount(VerificationModel req) {
        if (req == null) {
            return;
        }
        String coachEmail = req.getEmail() == null ? "" : req.getEmail().trim().toLowerCase();
        if (coachEmail.isEmpty()) {
            return;
        }
        // Already has an account? Nothing to do.
        for (CoachModel existing : CoachController.getAllCoaches()) {
            if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(coachEmail)) {
                return;
            }
        }

        String password = req.getPassword() == null || req.getPassword().trim().isEmpty()
                ? "password123" : req.getPassword();
        String sport = req.getSport() == null || req.getSport().trim().isEmpty()
                ? "Fitness" : req.getSport().trim();
        String city = req.getCity() == null || req.getCity().trim().isEmpty()
                ? "Pune" : req.getCity().trim();
        String bio = (sport + " coach"
                + (req.getSummary() != null && !req.getSummary().trim().isEmpty()
                    ? ". " + req.getSummary().trim() : ""));

        CoachModel coach = new CoachModel(nextCoachId(), req.getName(), sport, city,
                0.0, bio, 0, coachEmail, password);

        CoachController.addCoach(coach);
        System.out.println("Approved coach account created: " + coachEmail);
    }

    /**
     * On approval, create the partner's real login account / venue listing from
     * the onboarding form. Idempotent.
     */
    private static void provisionPartnerAccount(VerificationModel req) {
        if (req == null) {
            return;
        }
        String partnerEmail = req.getEmail() == null || req.getEmail().trim().isEmpty()
                ? "" : req.getEmail().trim().toLowerCase();
        if (partnerEmail.isEmpty()) {
            return;
        }

        String venueName = req.getOrgName() == null || req.getOrgName().trim().isEmpty()
                ? ((req.getName() == null ? "Partner" : req.getName().trim()) + "'s Venue")
                : req.getOrgName().trim();
        String phone = req.getPhone() == null ? "" : req.getPhone();

        // 1) Login account - create only if one does not already exist.
        boolean hasAccount = false;
        for (BusinessModel existing : BusinessController.getAllBusinesses()) {
            if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(partnerEmail)) {
                hasAccount = true;
                break;
            }
        }
        if (!hasAccount) {
            String password = req.getPassword() == null || req.getPassword().trim().isEmpty()
                    ? "password123" : req.getPassword();
            BusinessModel business = new BusinessModel(nextBusinessId(), venueName, req.getName(),
                    partnerEmail, phone, 1, password);
            business.setLocationUrl(req.getLocationUrl());
            business.setImageData(req.getImageData());
            business.setPhotos(req.getPhotos());
            BusinessController.addBusiness(business);
            System.out.println("Approved partner account created: " + partnerEmail);
        }

        // 2) Player-visible venue listing - ALWAYS ensure it exists (independent
        //    of the account above), so the venue shows in Explore/search and in
        //    the Firestore venues collection even if the account predates it.
        if (!VenueController.hasVenueNamed(venueName)) {
            String sport = req.getSport() == null || req.getSport().trim().isEmpty()
                    ? "Multi-Sport" : req.getSport().trim();
            String area = req.getCity() == null || req.getCity().trim().isEmpty()
                    ? "Pune" : req.getCity().trim();
            int price = extractBasePrice(req.getSummary());
            VenueController.registerApprovedVenue(venueName, sport, area, price, "VENUE",
                    req.getLocationUrl(), req.getImageData(), req.getPhotos());
            System.out.println("Approved venue listing created: " + venueName);
        }
    }

    /** Pulls the "Base price: Rs.<n>/hr" value the onboarding form puts in summary. */
    private static int extractBasePrice(String summary) {
        if (summary == null) {
            return 0;
        }
        int idx = summary.toLowerCase().indexOf("base price:");
        if (idx < 0) {
            return 0;
        }
        String tail = summary.substring(idx);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(tail);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignore) {
                return 0;
            }
        }
        return 0;
    }

    private static int nextCoachId() {
        int max = 0;
        for (CoachModel c : CoachDao.getAll()) {
            max = Math.max(max, c.getId());
        }
        return max + 1;
    }

    private static int nextBusinessId() {
        int max = 0;
        for (BusinessModel b : BusinessDao.getAll()) {
            max = Math.max(max, b.getId());
        }
        return max + 1;
    }
}
