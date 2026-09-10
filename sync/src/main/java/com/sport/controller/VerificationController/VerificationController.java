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
import com.sport.model.VerificationModel.ApplicantType;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.model.VerificationModel.VerificationStatus;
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
                ApplicantType.from(type).name(),
                name.trim(),
                email.trim().toLowerCase(),
                summary == null ? "" : summary.trim(),
                VerificationStatus.PENDING.name(),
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
        com.sport.controller.NotificationController.Notify.kycSubmitted(request);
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
                ApplicantType.COACH.name(),
                name.trim(),
                email.trim().toLowerCase(),
                summary == null ? "" : summary.trim(),
                VerificationStatus.PENDING.name(),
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
        com.sport.controller.NotificationController.Notify.kycSubmitted(request);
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
        VerificationStatus verdict = VerificationStatus.from(decision);
        if (verdict != VerificationStatus.APPROVED && verdict != VerificationStatus.REJECTED) {
            return; // only those two are decisions
        }
        ApplicantType applicant = ApplicantType.from(type);

        // A request sitting in PENDING_CHANGES is an already-approved account
        // whose owner proposed edits. Approve = publish the drafts, Reject =
        // discard them. Either way the account itself stays APPROVED.
        VerificationModel existing = findRequest(applicant, email);
        if (existing != null && existing.hasPendingChanges()) {
            if (verdict == VerificationStatus.APPROVED) {
                publishDrafts(existing);
            } else {
                existing.clearDrafts();
                existing.applyStatus(VerificationStatus.APPROVED);
                persist(existing);
            }
            com.sport.controller.NotificationController.Notify.kycDecided(existing, verdict == VerificationStatus.APPROVED, true);
            return;
        }

        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.updateStatus(email, verdict.name());
        }
        VerificationDao.updateStatus(email, verdict.name());

        if (verdict == VerificationStatus.APPROVED) {
            DemoState.approve(applicant.name());
            switch (applicant) {
                case COACH:
                    provisionCoachAccount(findRequest(applicant, email));
                    break;
                case PARTNER:
                    provisionPartnerAccount(findRequest(applicant, email));
                    break;
                default:
                    break;
            }
        }
        VerificationModel decided = findRequest(applicant, email);
        if (decided == null) {
            decided = new VerificationModel();
            decided.setType(applicant.name());
            decided.setEmail(email.trim());
        }
        com.sport.controller.NotificationController.Notify.kycDecided(decided, verdict == VerificationStatus.APPROVED, false);
    }

    /** Locate the full verification request (local + cloud) for an applicant. */
    public static VerificationModel findRequest(String type, String email) {
        return findRequest(type == null ? null : ApplicantType.from(type), email);
    }

    /** Typed variant. {@code type == null} matches either applicant type. */
    public static VerificationModel findRequest(ApplicantType type, String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String target = email.trim().toLowerCase();
        for (VerificationModel v : getAllRequests()) {
            if (v.getEmail() != null && v.getEmail().trim().toLowerCase().equals(target)
                    && (type == null || v.typeEnum() == type)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Pulls one "Key: value" segment out of the pipe-delimited summary the
     * onboarding / KYC forms build, e.g.
     * {@code summaryField("Venue: X | Type: Turf | Base price: Rs.900/hr", "Type")} -> {@code "Turf"}.
     * Case-insensitive on the key; returns "" when absent.
     */
    public static String summaryField(String summary, String key) {
        if (summary == null || key == null || key.trim().isEmpty()) {
            return "";
        }
        String wanted = key.trim().toLowerCase();
        for (String part : summary.split("\\|")) {
            int colon = part.indexOf(':');
            if (colon < 0) {
                continue;
            }
            if (part.substring(0, colon).trim().toLowerCase().equals(wanted)) {
                return part.substring(colon + 1).trim();
            }
        }
        return "";
    }

    // ------------------------------------------------------------------
    //  Self-service edits (coach "My KYC Form" / partner "My Onboarding")
    // ------------------------------------------------------------------

    /**
     * Stores a coach's proposed profile edits as a draft and flags the request
     * PENDING_CHANGES for admin review. Only live (APPROVED / PENDING_CHANGES)
     * requests can be edited.
     * @return true if the draft was saved, false if no editable form exists.
     */
    public static boolean submitCoachEdits(String email, String sport, String city, String phone,
                                           String summary, java.util.List<String> replacementCertificates) {
        VerificationModel req = findRequest(ApplicantType.COACH, email);
        if (req == null || !req.isEditable()) {
            return false;
        }
        req.setDraftSport(clean(sport));
        req.setDraftCity(clean(city));
        req.setDraftPhone(clean(phone));
        req.setDraftSummary(clean(summary));
        req.setDraftCertificates(copyNonBlank(replacementCertificates));
        return stageDrafts(req);
    }

    /**
     * Stores a partner's proposed venue edits as a draft and flags the request
     * PENDING_CHANGES for admin review. Nothing reaches the live venue listing
     * until {@link #decide} is called with APPROVED.
     * @return true if the draft was saved, false if no editable form exists.
     */
    public static boolean submitPartnerEdits(String email, String orgName, String sport, String city,
                                             String phone, String locationUrl, String summary,
                                             java.util.List<String> replacementPhotos) {
        VerificationModel req = findRequest(ApplicantType.PARTNER, email);
        if (req == null || !req.isEditable()) {
            return false;
        }
        req.setDraftOrgName(clean(orgName));
        req.setDraftSport(clean(sport));
        req.setDraftCity(clean(city));
        req.setDraftPhone(clean(phone));
        req.setDraftLocationUrl(clean(locationUrl));
        req.setDraftSummary(clean(summary));
        req.setDraftPhotos(copyNonBlank(replacementPhotos));
        return stageDrafts(req);
    }

    /** Shared tail of both submit*Edits: no-op if nothing changed, else flag + persist. */
    private static boolean stageDrafts(VerificationModel req) {
        if (req.changedFields().isEmpty() && req.draftImages().isEmpty()) {
            req.clearDrafts(); // nothing actually differs - don't bother the admin
            return true;
        }
        req.setChangesRequestedAt(now());
        req.applyStatus(VerificationStatus.PENDING_CHANGES);
        persist(req);
        com.sport.controller.NotificationController.Notify.kycEditsSubmitted(req);
        return true;
    }

    /**
     * Copies approved drafts onto the live request and every downstream record
     * (coach account / business account / venue listing / references that key
     * on the venue name), then clears the drafts.
     */
    private static void publishDrafts(VerificationModel req) {
        String oldVenueName = req.getOrgName();

        // Live <- draft for every editable field, generically.
        req.setOrgName(firstNonBlank(req.getDraftOrgName(), req.getOrgName()));
        req.setSport(firstNonBlank(req.getDraftSport(), req.getSport()));
        req.setCity(firstNonBlank(req.getDraftCity(), req.getCity()));
        req.setPhone(firstNonBlank(req.getDraftPhone(), req.getPhone()));
        req.setLocationUrl(firstNonBlank(req.getDraftLocationUrl(), req.getLocationUrl()));
        req.setSummary(firstNonBlank(req.getDraftSummary(), req.getSummary()));

        switch (req.typeEnum()) {
            case COACH:
                if (!req.draftImages().isEmpty()) {
                    req.setCertificates(new ArrayList<>(req.draftImages()));
                }
                CoachController.applyApprovedEdits(req.getEmail(), req.getSport(), req.getCity(),
                        extractRupees(req.getSummary(), "Session fee"), coachBioFrom(req));
                break;
            case PARTNER:
                if (!req.draftImages().isEmpty()) {
                    req.setPhotos(new ArrayList<>(req.draftImages()));
                }
                BusinessController.applyApprovedEdits(req.getEmail(), req.getOrgName(), req.getPhone(),
                        req.getLocationUrl(), req.getPhotos());
                VenueController.applyApprovedEdits(oldVenueName, req.getOrgName(), req.getSport(), req.getCity(),
                        extractBasePrice(req.getSummary()), req.getLocationUrl(), req.getPhotos());
                if (oldVenueName != null && req.getOrgName() != null
                        && !oldVenueName.trim().equalsIgnoreCase(req.getOrgName().trim())) {
                    // Bookings, slots, waitlists and tournaments all reference
                    // the venue by name - carry them across so history and
                    // availability checks keep working after a rename.
                    VenueController.renameVenueReferences(oldVenueName, req.getOrgName());
                }
                break;
            default:
                break;
        }

        req.clearDrafts();
        req.applyStatus(VerificationStatus.APPROVED);
        persist(req);
    }

    private static void persist(VerificationModel req) {
        if (VerificationFirestoreDao.isAvailable()) {
            VerificationFirestoreDao.update(req);
        }
        VerificationDao.update(req);
    }

    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    private static String clean(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private static String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.trim().isEmpty() ? preferred.trim() : fallback;
    }

    private static ArrayList<String> copyNonBlank(java.util.List<String> src) {
        if (src == null || src.isEmpty()) {
            return null;
        }
        ArrayList<String> copy = new ArrayList<>();
        for (String s : src) {
            if (s != null && !s.trim().isEmpty()) {
                copy.add(s);
            }
        }
        return copy.isEmpty() ? null : copy;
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
        // Every profile fact comes from the KYC application; nothing is assumed.
        String sport = req.getSport() == null || req.getSport().trim().isEmpty()
                ? summaryField(req.getSummary(), "Sport") : req.getSport().trim();
        String city = req.getCity() == null || req.getCity().trim().isEmpty()
                ? summaryField(req.getSummary(), "City") : req.getCity().trim();
        String bio = coachBioFrom(req);
        int fee = extractRupees(req.getSummary(), "Session fee");

        CoachModel coach = new CoachModel(nextCoachId(), req.getName(), sport, city,
                0.0, bio, fee, coachEmail, password);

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

        // 1) Player-visible venue listing FIRST, with the real sport / city /
        //    price from the form. This must happen before the business account
        //    is created: VenueController.syncBusinessesToCatalog() (run inside
        //    hasVenueNamed/getAllVenues) auto-creates a placeholder listing
        //    (price 0, "Multi-Sport") for any business without a venue, which
        //    would otherwise make hasVenueNamed() true and skip this block.
        if (!VenueController.hasVenueNamed(venueName)) {
            // Only what the partner submitted: an empty city stays empty (the player
            // console then says "location not provided" instead of assuming a city).
            String sport = req.getSport() == null || req.getSport().trim().isEmpty()
                    ? "Multi-Sport" : req.getSport().trim();
            String area = req.getCity() == null ? "" : req.getCity().trim();
            int price = extractBasePrice(req.getSummary());
            VenueController.registerApprovedVenue(venueName, sport, area, price, "VENUE",
                    req.getLocationUrl(), req.getImageData(), req.getPhotos());
            System.out.println("Approved venue listing created: " + venueName);
        }

        // 2) Login account - create only if one does not already exist.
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
    }

    /** Pulls the "Base price: Rs.<n>/hr" value the onboarding form puts in summary. */
    private static int extractBasePrice(String summary) {
        return extractRupees(summary, "Base price");
    }

    /** Generic "<key>: Rs.<n>" extractor for the pipe-delimited summaries (0 when absent). */
    public static int extractRupees(String summary, String key) {
        String value = summaryField(summary, key);
        if (value.isEmpty()) {
            return 0;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(value.replace(",", ""));
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignore) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * Player-facing bio for a coach: the bio the coach wrote in the KYC form.
     * When none was written, a factual one-liner is composed from the facts
     * they DID provide (level, experience, certificate) - never invented.
     */
    public static String coachBioFrom(VerificationModel req) {
        String written = summaryField(req.getSummary(), "Bio");
        if (!written.isEmpty()) {
            return written;
        }
        StringBuilder sb = new StringBuilder();
        String level = summaryField(req.getSummary(), "Level");
        String exp = summaryField(req.getSummary(), "Experience");
        String cert = summaryField(req.getSummary(), "Certificate");
        String sport = req.getSport() == null ? "" : req.getSport().trim();
        if (!level.isEmpty()) {
            sb.append(level).append(" level ");
        }
        sb.append(sport.isEmpty() ? "coach" : sport + " coach");
        if (!exp.isEmpty()) {
            sb.append(" with ").append(exp).append(" of coaching experience");
        }
        if (!cert.isEmpty()) {
            sb.append(" \u2022 ").append(cert);
        }
        return sb.toString().trim();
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
