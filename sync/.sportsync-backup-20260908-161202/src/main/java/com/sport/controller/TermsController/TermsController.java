package com.sport.controller.TermsController;

import com.sport.dao.TermsDao.TermsDao;
import com.sport.dao.TermsDao.TermsFirestoreDao;
import com.sport.model.TermsModel.TermsAcceptanceModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Terms &amp; Conditions for the three console logins.
 *
 * <p>Each role (PLAYER / COACH / PARTNER) has its own clause set - a player agrees
 * to booking, payment and conduct rules; a coach to KYC, session and payout rules;
 * a partner to listing, slot, refund and settlement rules. Wherever a clause
 * depends on how the platform actually behaves (cancellation cut-off, waitlist
 * claim window, payment gateway mode, admin verification) the text is generated
 * from the live rule rather than typed by hand, so the terms can never drift
 * from the code.
 *
 * <p>Acceptance is recorded per account (role + email) with the terms version:
 * a user who already accepted the current version is not asked again; when the
 * version changes (clauses edited) the checkbox re-appears for everyone.
 */
public final class TermsController {

    public static final String PLAYER = "PLAYER";
    public static final String COACH = "COACH";
    public static final String PARTNER = "PARTNER";

    /** Bump when the clause text materially changes - every account must accept again. */
    public static final String VERSION = "1.0";

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    private TermsController() {
    }

    /* ------------------------------------------------------------------ */
    /* Role helpers                                                        */
    /* ------------------------------------------------------------------ */

    /** Canonical role token (PARTNER for BUSINESS); PLAYER when unknown. */
    public static String normalizeRole(String role) {
        String r = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);
        if (r.equals(COACH)) {
            return COACH;
        }
        if (r.equals(PARTNER) || r.equals("BUSINESS")) {
            return PARTNER;
        }
        return PLAYER;
    }

    public static String titleFor(String role) {
        switch (normalizeRole(role)) {
            case COACH:
                return "Coach Terms & Conditions";
            case PARTNER:
                return "Venue Partner Terms & Conditions";
            default:
                return "Player Terms & Conditions";
        }
    }

    /** Short line shown next to the checkbox so the user sees what they are agreeing to before opening the full text. */
    public static String summaryFor(String role) {
        switch (normalizeRole(role)) {
            case COACH:
                return "KYC accuracy, honouring published sessions, cancellation notice and simulated payouts.";
            case PARTNER:
                return "Accurate listings, honouring published slots and prices, refunds and simulated settlements.";
            default:
                return "Booking and payment rules, cancellation and refund policy, waitlist offers and venue conduct.";
        }
    }

    /* ------------------------------------------------------------------ */
    /* Live facts the clauses are built from                               */
    /* ------------------------------------------------------------------ */

    /** True when the Razorpay keys are TEST keys (rzp_test_...) or absent, i.e. no real money can move. */
    public static boolean paymentsAreTestMode() {
        try {
            java.lang.reflect.Field f = com.sport.dao.PaymentDao.Razorpay.class.getDeclaredField("KEY_ID");
            f.setAccessible(true);
            Object v = f.get(null);
            String key = v == null ? "" : v.toString().trim();
            return key.isEmpty() || key.startsWith("rzp_test_");
        } catch (Throwable t) {
            return true;
        }
    }

    /** Waitlist claim window in minutes - the same constant the waitlist engine uses. */
    public static long waitlistOfferMinutes() {
        try {
            return com.sport.controller.WaitlistController.WaitlistController.offerMinutes();
        } catch (Throwable t) {
            return 10;
        }
    }

    /** Whether e-mail notifications are configured (drives the "we notify you by ..." clause). */
    public static boolean emailConfigured() {
        try {
            return com.sport.dao.EmailDao.EmailApiClient.isConfigured();
        } catch (Throwable t) {
            return false;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Clauses                                                             */
    /* ------------------------------------------------------------------ */

    /** {heading, body} pairs for the role - the full text shown in the dialog. */
    public static List<String[]> clausesFor(String role) {
        List<String[]> out = new ArrayList<>();
        String pay = paymentsAreTestMode()
                ? "Payments run through the Razorpay TEST gateway: no real money is charged or settled. Never enter real card details."
                : "Payments are processed by Razorpay. Only pay the amount shown at checkout; SportSync never asks for card details outside the secure page.";
        String notify = emailConfigured()
                ? "You are notified in the app and by e-mail."
                : "You are notified in the app (bell / Notifications page); e-mail is sent when the operator has configured it.";
        long win = waitlistOfferMinutes();

        switch (normalizeRole(role)) {
            case COACH:
                out.add(new String[]{"1. Profile & KYC",
                        "You confirm that your name, sport, experience, certificates, pricing and availability are accurate. "
                        + "Your console goes live only after the SportSync admin approves your KYC application; edits to an approved "
                        + "profile are re-verified before they are published."});
                out.add(new String[]{"2. Sessions you publish",
                        "Publish only hours you can actually deliver. Every published slot is immediately visible and bookable by players; "
                        + "a slot you have already published for that day and hour cannot be published twice, and hours already in the past are refused."});
                out.add(new String[]{"3. Cancellations & no-shows",
                        "Give reasonable notice before cancelling a confirmed session. A cancelled paid session is flagged for refund to the player. "
                        + "A session that has already started can no longer be cancelled in the app. Repeated late cancellations or no-shows may lead to suspension."});
                out.add(new String[]{"4. Waitlists",
                        "When your hour is fully booked, players may join a waitlist. If the booking is cancelled the first player in the queue is "
                        + "booked automatically (or offered the hour for " + win + " minutes). You agree to honour such automatic bookings."});
                out.add(new String[]{"5. Earnings & payouts",
                        "Earnings are calculated from completed, paid sessions only; cancelled sessions never count. " + pay
                        + " Payouts are settled by the SportSync admin outside the app."});
                out.add(new String[]{"6. Notifications & conduct",
                        notify + " Maintain professional, respectful conduct with students. SportSync may suspend accounts for misconduct or false information."});
                break;
            case PARTNER:
                out.add(new String[]{"1. Verification of your listing",
                        "Your business and venue details - name, sport, address / Google Maps link, photos, amenities and hourly price - must be "
                        + "accurate and submitted through venue onboarding. The listing goes live only after admin approval, and later edits are "
                        + "re-verified before players see them."});
                out.add(new String[]{"2. Slots & pricing",
                        "Publish only hours and prices you will honour. Published hours are bookable instantly at the hourly rate shown in your "
                        + "Pricing page (the same rate every day - the app applies no hidden surcharges). Duplicate or past hours are refused."});
                out.add(new String[]{"3. Bookings, cancellations & refunds",
                        "Honour every confirmed booking. If you cancel a paid booking it is flagged for refund and the player is informed; a booking "
                        + "that has already started cannot be cancelled in the app. Refunds for venue-side issues are your responsibility."});
                out.add(new String[]{"4. Waitlists",
                        "When an hour is full, players queue for it. On cancellation the first player is booked automatically (or offered the hour "
                        + "for " + win + " minutes). You agree to accept such automatic bookings like any other."});
                out.add(new String[]{"5. Revenue & settlement",
                        "Revenue figures are computed from bookings players actually paid for; cancelled bookings are excluded. " + pay
                        + " Settlements to your bank account are handled outside the app; you are responsible for taxes on real-world operations."});
                out.add(new String[]{"6. Facility, safety & notifications",
                        "The venue must match its listed amenities and meet basic safety standards; misleading or unsafe listings may be removed. " + notify});
                break;
            default:
                out.add(new String[]{"1. Bookings & payment",
                        "A booking is confirmed only after payment succeeds; unpaid bookings stay pending and hold no slot. " + pay});
                out.add(new String[]{"2. Cancellations & refunds",
                        "You may cancel a booking from My Bookings until its start time; after the slot has started it can no longer be cancelled. "
                        + "A cancelled paid booking is flagged for refund and you are informed of the status. Venues and coaches may apply their own "
                        + "no-show rules shown before you pay."});
                out.add(new String[]{"3. Waitlists",
                        "If an hour is full you may join its waitlist. When it frees up you are either booked automatically (auto-book) or offered the "
                        + "hour for " + win + " minutes; an unclaimed offer passes to the next player. Automatic bookings are real bookings and follow the same rules."});
                out.add(new String[]{"4. Tournaments",
                        "Registering a team reserves seats only once the entry fee is paid. Organizers may close or cancel registration; you are notified and refunds follow clause 2."});
                out.add(new String[]{"5. Conduct & account",
                        "Follow venue rules, arrive on time and treat staff, coaches and other players with respect; a venue may refuse entry for unsafe or abusive behaviour. "
                        + "Keep your password private - you are responsible for bookings made under your account. " + notify});
                out.add(new String[]{"6. Data",
                        "SportSync stores your profile, bookings, waitlists, tickets and notifications to run the service. This is a demonstration build: data may be reset."});
                break;
        }
        return out;
    }

    /** Plain-text version of the terms (for e-mail, logs, tests). */
    public static String textFor(String role) {
        StringBuilder sb = new StringBuilder(titleFor(role).toUpperCase(Locale.ROOT)).append("  (v").append(VERSION).append(")\n\n");
        for (String[] c : clausesFor(role)) {
            sb.append(c[0]).append('\n').append(c[1]).append("\n\n");
        }
        return sb.toString().trim();
    }

    /* ------------------------------------------------------------------ */
    /* Acceptance                                                          */
    /* ------------------------------------------------------------------ */

    /** True when this account has accepted the CURRENT version of its role's terms. */
    public static boolean hasAccepted(String role, String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String r = normalizeRole(role);
        TermsAcceptanceModel rec = TermsDao.find(r, email);
        if (rec == null && TermsFirestoreDao.isAvailable()) {
            rec = TermsFirestoreDao.find(r, email);
            if (rec != null) {
                TermsDao.put(rec);
            }
        }
        return rec != null && VERSION.equals(rec.getVersion());
    }

    /** Record acceptance of the current version for this account (idempotent). */
    public static TermsAcceptanceModel accept(String role, String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String r = normalizeRole(role);
        String clean = email.trim().toLowerCase(Locale.ROOT);
        TermsAcceptanceModel existing = TermsDao.find(r, clean);
        if (existing != null && VERSION.equals(existing.getVersion())) {
            return existing;
        }
        long now = System.currentTimeMillis();
        TermsAcceptanceModel rec = new TermsAcceptanceModel(r, clean, VERSION, LocalDateTime.now().format(STAMP), now);
        TermsDao.put(rec);
        if (TermsFirestoreDao.isAvailable()) {
            TermsFirestoreDao.save(rec);
        }
        return rec;
    }

    /** The stored acceptance (any version) or null. */
    public static TermsAcceptanceModel acceptanceFor(String role, String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return TermsDao.find(normalizeRole(role), email);
    }

    /** "Accepted v1.0 on 07 Sep 2026, 10:12 AM" / "Not accepted yet" - for profile pages. */
    public static String acceptanceLabel(String role, String email) {
        TermsAcceptanceModel rec = acceptanceFor(role, email);
        if (rec == null) {
            return "Not accepted yet";
        }
        String when = rec.getAcceptedAt() == null ? "" : " on " + rec.getAcceptedAt();
        return (VERSION.equals(rec.getVersion()) ? "Accepted v" : "Accepted older v") + rec.getVersion() + when;
    }
}
