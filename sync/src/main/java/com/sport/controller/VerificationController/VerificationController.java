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

    /** Locate the full verification request (local + cloud) for an applicant. */
    private static VerificationModel findRequest(String type, String email) {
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
