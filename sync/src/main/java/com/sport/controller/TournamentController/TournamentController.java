package com.sport.controller.TournamentController;

import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.TournamentDao.TournamentDao;
import com.sport.dao.TournamentDao.TournamentFirestoreDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.TournamentModel.TournamentRegistrationModel;
import com.sport.dao.TournamentDao.TournamentRegistrationDao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class TournamentController {

    private static boolean seedAttempted = false;

    /** Result of a validated create/register call: either a value or a human-readable reason. */
    public static final class Outcome<T> {
        public final T value;
        public final String error;

        private Outcome(T value, String error) {
            this.value = value;
            this.error = error;
        }

        public boolean ok() {
            return error == null;
        }

        static <T> Outcome<T> ok(T v) {
            return new Outcome<>(v, null);
        }

        static <T> Outcome<T> fail(String why) {
            return new Outcome<>(null, why);
        }
    }

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    /** Date formats organizers may type ("14 Sep 2026", "14/09/2026", "2026-09-14", "Sun, 14 Sep 2026"). */
    private static final String[] DATE_PATTERNS = {
            "d MMM yyyy", "dd MMM yyyy", "d MMMM yyyy", "EEE, d MMM yyyy", "EEE, dd MMM yyyy",
            "d/M/yyyy", "dd/MM/yyyy", "d-M-yyyy", "dd-MM-yyyy", "yyyy-MM-dd"
    };

    /** Parses an organizer-typed date; null when it isn't a real calendar date. */
    public static java.time.LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String t = text.trim().replaceAll("\\s+", " ");
        for (String p : DATE_PATTERNS) {
            try {
                return java.time.LocalDate.parse(t, DateTimeFormatter.ofPattern(p, java.util.Locale.ENGLISH));
            } catch (Exception ignore) {
                // next pattern
            }
        }
        return null;
    }

    /** Canonical date text stored on tournaments ("Sun, 14 Sep 2026"). */
    public static String formatDate(java.time.LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", java.util.Locale.ENGLISH));
    }

    /** Numeric entry fee in rupees ("Free" / blank / "₹1,000" / "Rs. 500" → 0 / 0 / 1000 / 500). */
    public static int feeRupees(String entryFee) {
        if (entryFee == null) {
            return 0;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(entryFee.replace(",", ""));
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** Legacy signature kept for older callers; delegates to the validated version and returns null on failure. */
    public static TournamentModel createTournament(String organizerEmail, String organizerName, String organizerRole,
                                                   String name, String sport, String format, String venue,
                                                   String date, String slot, int maxTeams,
                                                   String entryFee, String prizes) {
        Outcome<TournamentModel> r = publish(organizerEmail, organizerName, organizerRole, name, sport, format,
                venue, date, slot, maxTeams, entryFee, prizes);
        return r.value;
    }

    /**
     * Validates and publishes a tournament. Every check reflects the live data:
     * the organizer must be logged in, the venue must be a listed venue (a partner
     * may only host at a venue they own), the date must be a real date today or
     * later, and the name must be unique for that organizer.
     */
    public static synchronized Outcome<TournamentModel> publish(String organizerEmail, String organizerName,
                                                                String organizerRole, String name, String sport,
                                                                String format, String venue, String date,
                                                                String slot, int maxTeams, String entryFee,
                                                                String prizes) {
        return publish(organizerEmail, organizerName, organizerRole, name, sport, format, venue, date, slot,
                maxTeams, entryFee, prizes, null, null);
    }

    /**
     * Full publish: {@code registrationDeadline} = last day teams may enter (blank = the day before the
     * tournament; same-day tournaments close entry on the day itself), {@code endDate} = last day of a
     * multi-day event (blank = single day). Both are validated against the tournament date.
     */
    public static synchronized Outcome<TournamentModel> publish(String organizerEmail, String organizerName,
                                                                String organizerRole, String name, String sport,
                                                                String format, String venue, String date,
                                                                String slot, int maxTeams, String entryFee,
                                                                String prizes, String registrationDeadline,
                                                                String endDate) {
        if (organizerEmail == null || organizerEmail.trim().isEmpty()) {
            return Outcome.fail("Please log in again - the organizer account is missing.");
        }
        if (name == null || name.trim().length() < 3) {
            return Outcome.fail("Give the tournament a name (at least 3 characters).");
        }
        if (sport == null || sport.trim().isEmpty()) {
            return Outcome.fail("Pick the sport.");
        }
        String venueName = venue == null ? "" : venue.replaceFirst("(?i)^my venue\\s*[•\\-:]\\s*", "").trim();
        if (venueName.isEmpty()) {
            return Outcome.fail("Pick the venue that hosts the tournament.");
        }
        if (!isKnownVenue(venueName)) {
            return Outcome.fail("\"" + venueName + "\" is not a listed venue. Choose one from the catalog.");
        }
        String role = organizerRole == null ? "PLAYER" : organizerRole.trim().toUpperCase();
        if ("PARTNER".equals(role) && !partnerOwnsVenue(organizerEmail, venueName)) {
            return Outcome.fail("Partners can only host tournaments at their own venue.");
        }
        java.time.LocalDate day = parseDate(date);
        if (day == null) {
            return Outcome.fail("Enter a real date, e.g. 14 Sep " + java.time.LocalDate.now().getYear() + ".");
        }
        if (day.isBefore(java.time.LocalDate.now())) {
            return Outcome.fail("The tournament date has already passed - pick today or a later date.");
        }
        java.time.LocalDate deadline = null;
        if (registrationDeadline != null && !registrationDeadline.trim().isEmpty()) {
            deadline = parseDate(registrationDeadline);
            if (deadline == null) {
                return Outcome.fail("Enter a real registration deadline, e.g. 12 Sep " + java.time.LocalDate.now().getYear() + ".");
            }
            if (deadline.isBefore(java.time.LocalDate.now())) {
                return Outcome.fail("The registration deadline has already passed - pick today or a later day.");
            }
            if (deadline.isAfter(day)) {
                return Outcome.fail("Registration must close on or before the tournament date (" + formatDate(day) + ").");
            }
        }
        java.time.LocalDate last = null;
        if (endDate != null && !endDate.trim().isEmpty()) {
            last = parseDate(endDate);
            if (last == null) {
                return Outcome.fail("Enter a real end date, e.g. 15 Sep " + java.time.LocalDate.now().getYear() + ".");
            }
            if (last.isBefore(day)) {
                return Outcome.fail("The end date cannot be before the tournament date (" + formatDate(day) + ").");
            }
            if (last.isAfter(day.plusDays(60))) {
                return Outcome.fail("A tournament can run for at most 60 days.");
            }
        }
        if (maxTeams < 2) {
            return Outcome.fail("A tournament needs at least 2 team slots.");
        }
        if (maxTeams > 256) {
            return Outcome.fail("Team slots are capped at 256.");
        }
        for (TournamentModel existing : getTournamentsByOrganizer(organizerEmail)) {
            if (existing.getName() != null && existing.getName().equalsIgnoreCase(name.trim())
                    && !STATUS_CANCELLED.equalsIgnoreCase(existing.getStatus())) {
                return Outcome.fail("You already have a tournament called \"" + name.trim() + "\" (" + existing.getTournamentId() + ").");
            }
        }

        TournamentModel tournament = new TournamentModel(
                generateTournamentId(),
                name.trim(),
                sport.trim(),
                format == null || format.trim().isEmpty() ? "Knockout" : format.trim(),
                venueName,
                formatDate(day),
                slot == null || slot.trim().isEmpty() ? "Morning" : slot.trim(),
                maxTeams,
                feeRupees(entryFee) <= 0 ? "Free" : "\u20B9" + String.format(java.util.Locale.forLanguageTag("en-IN"), "%,d", feeRupees(entryFee)),
                prizes == null ? "" : prizes.trim(),
                organizerEmail.trim().toLowerCase(),
                organizerName == null || organizerName.trim().isEmpty() ? "Organizer" : organizerName.trim(),
                role,
                STATUS_OPEN,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
        tournament.setRegistrationDeadline(deadline == null ? null : formatDate(deadline));
        tournament.setEndDate(last == null || last.isEqual(day) ? null : formatDate(last));

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.add(tournament);
        }

        TournamentDao.add(tournament);

        // Notify every console (players, coaches, partners) - same pattern as slot broadcasts.
        broadcastTournamentNotification(tournament);

        return Outcome.ok(tournament);
    }

    // ------------------------------------------------------------------
    //  Edit (organizer only; before the event starts)
    // ------------------------------------------------------------------

    /**
     * Organizer edits the schedule/capacity/prizes of a tournament that has not started. Rules: date/end/deadline
     * validated like {@link #publish}; capacity cannot drop below the teams already in; venue/sport/name stay fixed
     * (cancel + re-publish for those). When the date, time, deadline or prizes change, every captain and the
     * organizer are told in-app and by e-mail; the platform-wide "new tournament" alert is NOT re-sent.
     */
    public static synchronized Outcome<TournamentModel> editTournament(String tournamentId, String byEmail, String date,
                                                                       String slot, String registrationDeadline,
                                                                       String endDate, int maxTeams, String prizes) {
        TournamentModel t = getById(tournamentId);
        if (t == null) {
            return Outcome.fail("Tournament not found.");
        }
        if (byEmail == null || t.getOrganizerEmail() == null || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim())) {
            return Outcome.fail("Only the organizer can edit this tournament.");
        }
        String stored = t.getStatus() == null ? STATUS_OPEN : t.getStatus().toUpperCase();
        if (STATUS_CANCELLED.equals(stored)) {
            return Outcome.fail("A cancelled tournament cannot be edited.");
        }
        if (STATUS_COMPLETED.equals(stored) || hasEnded(t)) {
            return Outcome.fail("This tournament has ended - it is history now.");
        }
        if (isRunning(t)) {
            return Outcome.fail("The tournament is under way - the schedule can no longer change.");
        }
        java.time.LocalDate day = parseDate(date);
        if (day == null) {
            return Outcome.fail("Enter a real date, e.g. 14 Sep " + java.time.LocalDate.now().getYear() + ".");
        }
        if (day.isBefore(java.time.LocalDate.now())) {
            return Outcome.fail("The tournament date has already passed - pick today or a later date.");
        }
        java.time.LocalDate deadline = null;
        if (registrationDeadline != null && !registrationDeadline.trim().isEmpty()) {
            deadline = parseDate(registrationDeadline);
            if (deadline == null) {
                return Outcome.fail("Enter a real registration deadline.");
            }
            if (deadline.isAfter(day)) {
                return Outcome.fail("Registration must close on or before the tournament date (" + formatDate(day) + ").");
            }
        }
        java.time.LocalDate last = null;
        if (endDate != null && !endDate.trim().isEmpty()) {
            last = parseDate(endDate);
            if (last == null) {
                return Outcome.fail("Enter a real end date.");
            }
            if (last.isBefore(day)) {
                return Outcome.fail("The end date cannot be before the tournament date (" + formatDate(day) + ").");
            }
            if (last.isAfter(day.plusDays(60))) {
                return Outcome.fail("A tournament can run for at most 60 days.");
            }
        }
        int in = teamsIn(t.getTournamentId());
        if (maxTeams < in) {
            return Outcome.fail(in + " teams are already in - team slots cannot go below " + in + ".");
        }
        if (maxTeams < 2) {
            return Outcome.fail("A tournament needs at least 2 team slots.");
        }
        if (maxTeams > 256) {
            return Outcome.fail("Team slots are capped at 256.");
        }

        String newDate = formatDate(day);
        String newSlot = slot == null || slot.trim().isEmpty() ? t.getSlot() : slot.trim();
        String newDeadline = deadline == null ? null : formatDate(deadline);
        String newEnd = last == null || last.isEqual(day) ? null : formatDate(last);
        String newPrizes = prizes == null ? "" : prizes.trim();

        ArrayList<String> changes = new ArrayList<>();
        if (!newDate.equals(t.getDate())) {
            changes.add("date " + t.getDate() + " \u2192 " + newDate);
        }
        if (!newSlot.equalsIgnoreCase(t.getSlot() == null ? "" : t.getSlot())) {
            changes.add("time " + t.getSlot() + " \u2192 " + newSlot);
        }
        if (!java.util.Objects.equals(newEnd, t.getEndDate())) {
            changes.add(newEnd == null ? "now a one-day event" : "ends " + newEnd);
        }
        if (!java.util.Objects.equals(newDeadline, t.getRegistrationDeadline())) {
            changes.add("entries close " + (newDeadline == null ? "the day before" : newDeadline));
        }
        if (maxTeams != t.getMaxTeams()) {
            changes.add("team slots " + t.getMaxTeams() + " \u2192 " + maxTeams);
        }
        if (!newPrizes.equals(t.getPrizes() == null ? "" : t.getPrizes())) {
            changes.add("prizes updated");
        }
        if (changes.isEmpty()) {
            return Outcome.fail("Nothing changed.");
        }

        t.setDate(newDate);
        t.setSlot(newSlot);
        t.setEndDate(newEnd);
        t.setRegistrationDeadline(newDeadline);
        t.setMaxTeams(maxTeams);
        t.setPrizes(newPrizes);
        // a new (later) deadline re-opens entries that the old deadline had closed (unless results are already in)
        if (STATUS_CLOSED.equals(stored) && t.isCloseAnnounced() && !registrationWindowPassed(t)
                && !FixtureController.hasResults(t.getTournamentId())) {
            t.setStatus(STATUS_OPEN);
            t.setCloseAnnounced(false);
            com.sport.dao.TournamentDao.FixtureDao.removeForTournament(t.getTournamentId());
        }
        TournamentDao.update(t);
        // the fee bookings of registered teams carry the old date/time - keep them in step
        for (TournamentRegistrationModel r : registrationsFor(t.getTournamentId())) {
            if (holdsPlace(r) && r.getBookingId() != null) {
                com.sport.model.PlayerModel.BookingModel b =
                        com.sport.controller.PlayerController.BookingController.getBookingById(r.getBookingId());
                if (b != null) {
                    b.setBookingDate(newDate);
                    b.setTimeSlot(newSlot);
                    com.sport.dao.PlayerDao.BookingDao.update(b);
                }
            }
        }

        String summary = String.join(", ", changes);
        ArrayList<String> captains = new ArrayList<>();
        for (TournamentRegistrationModel r : registrationsFor(t.getTournamentId())) {
            if (holdsPlace(r) && r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                captains.add(r.getPlayerEmail());
                NotificationDao.add(withAction(new NotificationModel(
                        "TRN-EDIT-" + r.getRegistrationId() + "-" + System.currentTimeMillis(), "TOURNAMENT UPDATED",
                        t.getName() + " changed: " + summary + ". Your team " + r.getTeamName() + " stays registered - now "
                                + t.getDate() + " (" + t.getSlot() + ") at " + t.getVenue() + ".",
                        "Just now", "#58a6ff", r.getPlayerEmail(), false), t.getTournamentId()));
            }
        }
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-EDIT-ORG-" + t.getTournamentId() + "-" + System.currentTimeMillis(), "TOURNAMENT UPDATED",
                t.getName() + " (" + t.getTournamentId() + ") updated: " + summary + ". " + captains.size()
                        + " registered captain" + (captains.size() == 1 ? "" : "s") + " notified.",
                "Just now", "#58a6ff", t.getOrganizerEmail(), false), t.getTournamentId()));
        emailTournamentEvent(t, "Tournament updated \u2022 " + t.getName(),
                t.getName() + " has changed: " + summary + ". New schedule: " + t.getDate()
                        + (t.getEndDate() == null ? "" : " - " + t.getEndDate()) + " (" + t.getSlot() + ") at " + t.getVenue() + ".",
                t.getOrganizerEmail(), captains);
        return Outcome.ok(t);
    }

    /** True when the organizer may still edit (not cancelled / completed / running). */
    public static boolean isEditable(TournamentModel t) {
        if (t == null) {
            return false;
        }
        String stored = t.getStatus() == null ? STATUS_OPEN : t.getStatus().toUpperCase();
        return !STATUS_CANCELLED.equals(stored) && !STATUS_COMPLETED.equals(stored) && !hasEnded(t) && !isRunning(t);
    }

    // ------------------------------------------------------------------
    //  Lifecycle: registration window, end date, automatic close / completion
    // ------------------------------------------------------------------

    /** Tournament day (null when unreadable). */
    public static java.time.LocalDate dayOf(TournamentModel t) {
        return t == null ? null : parseDate(t.getDate());
    }

    /** Last day of the event: the end date when set, otherwise the tournament date. */
    public static java.time.LocalDate lastDayOf(TournamentModel t) {
        java.time.LocalDate day = dayOf(t);
        if (t == null || day == null) {
            return day;
        }
        java.time.LocalDate end = t.getEndDate() == null || t.getEndDate().trim().isEmpty() ? null : parseDate(t.getEndDate());
        return end == null || end.isBefore(day) ? day : end;
    }

    /**
     * Last day on which teams may register. Explicit deadline when the organizer set one; otherwise the
     * day before the tournament, or the tournament day itself when the event is today/tomorrow (so a
     * cup published for tomorrow still takes entries today).
     */
    public static java.time.LocalDate registrationClosesOn(TournamentModel t) {
        java.time.LocalDate day = dayOf(t);
        if (t == null || day == null) {
            return null;
        }
        if (t.getRegistrationDeadline() != null && !t.getRegistrationDeadline().trim().isEmpty()) {
            java.time.LocalDate d = parseDate(t.getRegistrationDeadline());
            if (d != null) {
                return d.isAfter(day) ? day : d;
            }
        }
        java.time.LocalDate dayBefore = day.minusDays(1);
        return dayBefore.isBefore(java.time.LocalDate.now()) ? day : dayBefore;
    }

    /** True once the registration window has passed (deadline day is inclusive). */
    public static boolean registrationWindowPassed(TournamentModel t) {
        java.time.LocalDate closes = registrationClosesOn(t);
        return closes != null && closes.isBefore(java.time.LocalDate.now());
    }

    /** True once the whole event is over (the day after its last day, or after the tournament day). */
    public static boolean hasEnded(TournamentModel t) {
        java.time.LocalDate last = lastDayOf(t);
        return last != null && last.isBefore(java.time.LocalDate.now());
    }

    /** True while the event is running (multi-day tournaments between date and end date, inclusive). */
    public static boolean isRunning(TournamentModel t) {
        java.time.LocalDate day = dayOf(t);
        java.time.LocalDate last = lastDayOf(t);
        java.time.LocalDate today = java.time.LocalDate.now();
        return day != null && last != null && !today.isBefore(day) && !today.isAfter(last);
    }

    /** Days until entries close (0 = closes today, negative = closed). */
    public static long daysUntilClose(TournamentModel t) {
        java.time.LocalDate closes = registrationClosesOn(t);
        return closes == null ? Long.MAX_VALUE : java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), closes);
    }

    /** Short human line for cards: "Entries close in 3 days (12 Sep 2026)" / "Entries closed" / "Ends 15 Sep". */
    public static String registrationWindowLabel(TournamentModel t) {
        java.time.LocalDate closes = registrationClosesOn(t);
        if (closes == null) {
            return "";
        }
        long days = daysUntilClose(t);
        if (days < 0) {
            return "Entries closed " + formatDate(closes);
        }
        if (days == 0) {
            return "Entries close today (" + formatDate(closes) + ")";
        }
        return "Entries close in " + days + (days == 1 ? " day" : " days") + " (" + formatDate(closes) + ")";
    }

    /**
     * Applies the calendar to every tournament: past the registration deadline -> stored CLOSED (organizer
     * + captains told once); past the last day -> COMPLETED (organizer + captains told once) and unpaid
     * entries released. Safe to call from any thread and as often as needed - it only writes when
     * something actually changes. Called on every board read, so lists are always up to date even if
     * the app was closed while the dates passed.
     */
    /** How long an unpaid team entry keeps its seat - override with -Dsportsync.entry.hold.minutes=N (default 30). */
    public static final long ENTRY_HOLD_MS = Math.max(1, Long.getLong("sportsync.entry.hold.minutes", 30L)) * 60 * 1000L;

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", java.util.Locale.ENGLISH);

    /** Millis left on an unpaid entry's seat hold (0 when expired, -1 when not a pending entry / unreadable). */
    public static long holdMillisLeft(TournamentRegistrationModel r) {
        if (r == null || !"PENDING_PAYMENT".equalsIgnoreCase(r.getStatus()) || r.getRegisteredAt() == null) {
            return -1;
        }
        LocalDateTime at = parseStamp(r.getRegisteredAt());
        if (at == null) {
            return -1;
        }
        long left = ENTRY_HOLD_MS - java.time.Duration.between(at, LocalDateTime.now()).toMillis();
        return Math.max(0, left);
    }

    /** Reads a "dd MMM yyyy, hh:mm a" stamp written by any of the app's formatters (default locale or English). */
    public static LocalDateTime parseStamp(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String v = raw.trim().replace('\u202f', ' ').replace('\u00a0', ' ');
        for (DateTimeFormatter f : new DateTimeFormatter[]{
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"),
                STAMP,
                DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", java.util.Locale.ENGLISH)}) {
            try {
                return LocalDateTime.parse(v, f);
            } catch (Exception ignore) {
            }
        }
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2}) (\\w{3}) (\\d{4}), (\\d{1,2}):(\\d{2}) ?([AaPp][Mm])?").matcher(v);
            if (m.find()) {
                int hh = Integer.parseInt(m.group(4));
                if (m.group(6) != null) {
                    String ap = m.group(6).toLowerCase(java.util.Locale.ROOT);
                    if (hh == 12) {
                        hh = 0;
                    }
                    if (ap.equals("pm")) {
                        hh += 12;
                    }
                }
                java.time.LocalDate d = parseDate(m.group(1) + " " + m.group(2) + " " + m.group(3));
                return d == null ? null : d.atTime(hh, Integer.parseInt(m.group(5)));
            }
        } catch (Exception ignore) {
        }
        return null;
    }

    /** Human "hold" line for pending entries: "seat held 23 min more" / "seat hold expired". */
    public static String holdLabel(TournamentRegistrationModel r) {
        long left = holdMillisLeft(r);
        if (left < 0) {
            return "";
        }
        if (left == 0) {
            return "seat hold expired";
        }
        long min = Math.max(1, left / 60000L);
        return "seat held " + min + " min more";
    }

    /**
     * Releases unpaid entries whose hold ran out: the seat goes back to the pool, the fee booking is
     * cancelled (nothing was paid) and the captain + organizer are told. Returns how many were released.
     */
    public static synchronized int releaseExpiredHolds() {
        int released = 0;
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r == null || holdMillisLeft(r) != 0) {
                continue;
            }
            r.setStatus("EXPIRED");
            TournamentRegistrationDao.update(r);
            releaseBooking(r);
            released++;
            TournamentModel t = getById(r.getTournamentId());
            if (t == null) {
                continue;
            }
            if (r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                NotificationDao.add(withAction(new NotificationModel(
                        "TRN-HOLD-" + r.getRegistrationId(), "ENTRY RELEASED",
                        "The seat held for " + r.getTeamName() + " in " + t.getName() + " was released - the entry fee was not paid within "
                                + (ENTRY_HOLD_MS / 60000L) + " minutes. " + seatsLeft(t) + " of " + t.getMaxTeams()
                                + " team slots are open; register again if you still want to play.",
                        "Just now", "#d29922", r.getPlayerEmail(), false), t.getTournamentId()));
            }
            if (t.getOrganizerEmail() != null && t.getOrganizerEmail().contains("@")) {
                NotificationDao.add(withAction(new NotificationModel(
                        "TRN-HOLD-ORG-" + r.getRegistrationId(), "UNPAID ENTRY RELEASED",
                        r.getTeamName() + " did not pay the entry fee for " + t.getName() + " in time - the seat is open again ("
                                + seatsLeft(t) + " of " + t.getMaxTeams() + " free).",
                        "Just now", "#8b949e", t.getOrganizerEmail(), false), t.getTournamentId()));
            }
            ArrayList<String> captain = new ArrayList<>();
            if (r.getPlayerEmail() != null) {
                captain.add(r.getPlayerEmail());
            }
            emailTournamentEvent(t, "Entry released \u2022 " + t.getName(),
                    "The seat held for team " + r.getTeamName() + " was released because the entry fee was not paid within "
                            + (ENTRY_HOLD_MS / 60000L) + " minutes. You can register again while slots are open.",
                    null, captain);
        }
        return released;
    }

    private static boolean lifecycleRunning = false;

    /** Runs the lifecycle sweep once; re-entrant calls made while it runs (e.g. from the draw engine) are no-ops. */
    public static synchronized int applyLifecycle() {
        if (lifecycleRunning) {
            return 0;
        }
        lifecycleRunning = true;
        try {
            return applyLifecycleOnce();
        } finally {
            lifecycleRunning = false;
        }
    }

    private static int applyLifecycleOnce() {
        int changes = releaseExpiredHolds();
        for (TournamentModel t : new ArrayList<>(getAllTournaments())) {
            if (t == null) {
                continue;
            }
            String stored = t.getStatus() == null ? STATUS_OPEN : t.getStatus().toUpperCase();
            if (STATUS_CANCELLED.equals(stored)) {
                continue;
            }
            boolean changed = false;
            if (hasEnded(t)) {
                if (!STATUS_COMPLETED.equals(stored)) {
                    t.setStatus(STATUS_COMPLETED);
                    changed = true;
                    // an entry that never paid cannot be honoured any more - release it without a refund
                    for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
                        if (r != null && t.getTournamentId().equalsIgnoreCase(r.getTournamentId())
                                && "PENDING_PAYMENT".equalsIgnoreCase(r.getStatus())) {
                            r.setStatus("EXPIRED");
                            TournamentRegistrationDao.update(r);
                            releaseBooking(r);
                        }
                    }
                }
                if (!t.isCompletionAnnounced()) {
                    t.setCompletionAnnounced(true);
                    if (!t.isCloseAnnounced()) {
                        t.setCloseAnnounced(true);
                    }
                    changed = true;
                    announceCompleted(t);
                }
            } else if (registrationWindowPassed(t)) {
                if (STATUS_OPEN.equals(stored)) {
                    t.setStatus(STATUS_CLOSED);
                    changed = true;
                }
                if (!t.isCloseAnnounced()) {
                    t.setCloseAnnounced(true);
                    changed = true;
                    announceEntriesClosed(t);
                }
            }
            if (changed) {
                TournamentDao.update(t);
                changes++;
            }
            // Entries closed (by deadline, by the organizer, or the event is running) and no draw yet -> make it.
            String effNow = effectiveStatus(t);
            if ((STATUS_CLOSED.equals(effNow) || "LIVE".equals(effNow))
                    && !FixtureController.hasDraw(t.getTournamentId())
                    && FixtureController.confirmedTeams(t.getTournamentId()).size() >= 2) {
                FixtureController.Outcome<ArrayList<com.sport.model.TournamentModel.FixtureModel>> draw =
                        FixtureController.generate(t.getTournamentId());
                if (draw.ok()) {
                    changes++;
                }
            }
        }
        return changes;
    }

    private static void announceEntriesClosed(TournamentModel t) {
        int in = teamsIn(t.getTournamentId());
        String when = registrationClosesOn(t) == null ? "" : " on " + formatDate(registrationClosesOn(t));
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-AUTOCLOSE-" + t.getTournamentId(), "ENTRIES CLOSED",
                t.getName() + " (" + t.getTournamentId() + "): the registration window ended" + when + ". "
                        + in + " of " + t.getMaxTeams() + " team slots filled. Match day " + t.getDate() + " (" + t.getSlot() + ").",
                "Just now", "#d29922", t.getOrganizerEmail(), false), t.getTournamentId()));
        ArrayList<String> captains = new ArrayList<>();
        for (TournamentRegistrationModel r : registrationsFor(t.getTournamentId())) {
            if (holdsPlace(r) && r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                captains.add(r.getPlayerEmail());
                NotificationDao.add(withAction(new NotificationModel(
                        "TRN-LINEUP-" + r.getRegistrationId(), "LINE-UP CONFIRMED",
                        "Entries for " + t.getName() + " are closed - " + in + " teams are in. Your team " + r.getTeamName()
                                + " plays on " + t.getDate() + " (" + t.getSlot() + ") at " + t.getVenue() + ". The draw follows in a moment.",
                        "Just now", "#58a6ff", r.getPlayerEmail(), false), t.getTournamentId()));
            }
        }
        emailTournamentEvent(t, "Entries closed \u2022 " + t.getName(),
                "Registration for " + t.getName() + " has closed" + when + " with " + in + " of " + t.getMaxTeams()
                        + " team slots filled. Match day: " + t.getDate() + " (" + t.getSlot() + ") at " + t.getVenue() + ".",
                t.getOrganizerEmail(), captains);
    }

    private static void announceCompleted(TournamentModel t) {
        int in = teamsIn(t.getTournamentId());
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-DONE-" + t.getTournamentId(), "TOURNAMENT COMPLETED",
                t.getName() + " (" + t.getTournamentId() + ") has ended" + (t.getEndDate() == null ? "" : " (" + t.getDate() + " - " + t.getEndDate() + ")")
                        + ". " + in + " teams took part. It has been moved to your history.",
                "Just now", "#8b949e", t.getOrganizerEmail(), false), t.getTournamentId()));
        ArrayList<String> captains = new ArrayList<>();
        for (TournamentRegistrationModel r : registrationsFor(t.getTournamentId())) {
            if ("CONFIRMED".equalsIgnoreCase(r.getStatus()) && r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                captains.add(r.getPlayerEmail());
                NotificationDao.add(withAction(new NotificationModel(
                        "TRN-DONE-" + r.getRegistrationId(), "TOURNAMENT COMPLETED",
                        "Thanks for playing " + t.getName() + " with " + r.getTeamName() + "! The tournament has ended and moved to your history.",
                        "Just now", "#8b949e", r.getPlayerEmail(), false), t.getTournamentId()));
            }
        }
        emailTournamentEvent(t, "Tournament completed \u2022 " + t.getName(),
                t.getName() + " at " + t.getVenue() + " has ended. " + in + " teams took part. Thank you for being part of it.",
                t.getOrganizerEmail(), captains);
    }

    /** Venues an organizer may pick: partners see only their own listing(s); everyone else sees the whole catalog. */
    public static java.util.List<String> venueOptionsFor(String role, String email) {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        try {
            if ("PARTNER".equalsIgnoreCase(role)) {
                com.sport.model.BusinessModel.BusinessModel b =
                        com.sport.controller.BusinessController.BusinessController.getBusinessByEmail(email);
                if (b != null && b.getBusinessName() != null && !b.getBusinessName().trim().isEmpty()) {
                    out.add(b.getBusinessName().trim());
                }
                for (com.sport.model.VenueModel.VenueModel v :
                        com.sport.controller.VenueController.VenueController.getAllVenues()) {
                    if (b != null && v.getName() != null && v.getName().equalsIgnoreCase(b.getBusinessName())) {
                        out.add(v.getName().trim());
                    }
                }
                return new ArrayList<>(out);
            }
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && !v.getName().trim().isEmpty()) {
                    out.add(v.getName().trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Venue options unavailable: " + e.getMessage());
        }
        return new ArrayList<>(out);
    }

    /** Sports an organizer may pick: every sport listed by a verified venue or coach (deduplicated, first-seen order). */
    public static java.util.List<String> sportOptions() {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        try {
            out.addAll(com.sport.controller.ListingController.ListingProfile.venueSports());
            for (com.sport.model.CoachModel.CoachModel c :
                    com.sport.controller.CoachController.CoachController.getAllCoaches()) {
                if (c.getSport() != null && !c.getSport().trim().isEmpty()) {
                    out.add(c.getSport().trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Sport options unavailable: " + e.getMessage());
        }
        return new ArrayList<>(out);
    }

    private static boolean isKnownVenue(String venueName) {
        try {
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && v.getName().equalsIgnoreCase(venueName)) {
                    return true;
                }
            }
            for (com.sport.model.BusinessModel.BusinessModel b :
                    com.sport.controller.BusinessController.BusinessController.getAllBusinesses()) {
                if (b.getBusinessName() != null && b.getBusinessName().equalsIgnoreCase(venueName)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return true; // catalog unreachable - don't block the organizer on our own outage
        }
        return false;
    }

    private static boolean partnerOwnsVenue(String email, String venueName) {
        for (String v : venueOptionsFor("PARTNER", email)) {
            if (v.equalsIgnoreCase(venueName)) {
                return true;
            }
        }
        return false;
    }

    /** Pushes a "new tournament" alert to every role and emails the network. */
    private static void broadcastTournamentNotification(TournamentModel t) {
        String organizer = t.getOrganizerName() == null || t.getOrganizerName().trim().isEmpty()
                ? "A partner" : t.getOrganizerName().trim();

        String message = organizer + " just organized a new "
                + (t.getSport() == null ? "" : t.getSport().trim() + " ")
                + "tournament — " + t.getName()
                + " at " + t.getVenue()
                + " on " + t.getDate() + (t.getEndDate() == null ? "" : " - " + t.getEndDate()) + " (" + t.getSlot() + ")."
                + " Format: " + t.getFormat() + " • Entry: " + t.getEntryFee()
                + (registrationClosesOn(t) == null ? "" : " • Entries close " + formatDate(registrationClosesOn(t)))
                + ". Open SportSync to register your team.";

        NotificationModel fresh = new NotificationModel(
                t.getTournamentId(),
                "NEW TOURNAMENT",
                message,
                "Just now",
                "#8957e5",
                NotificationDao.ALL_ROLES,
                false
        );
        fresh.setActionType("TOURNAMENT");
        fresh.setActionRef(t.getTournamentId());
        NotificationDao.add(fresh);

        notifyNetworkByEmail(t, message);
    }

    private static void notifyNetworkByEmail(TournamentModel t, String message) {
        if (!EmailApiClient.isConfigured()) {
            lastEmailEvent = "New tournament \u2022 e-mail off (in-app only)";
            return; // demo without email configured — the in-app alert still appears
        }
        lastEmailEvent = "New tournament \u2022 network e-mail queued";

        new Thread(() -> {
            try {
                String subject = "New tournament on SportSync • " + t.getName();
                String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;"
                        + "padding:28px;border-radius:14px;\">"
                        + "<h2 style=\"color:#8957e5;margin:0 0 8px 0;\">🏆 New tournament announced</h2>"
                        + "<p style=\"color:#c9d1d9;\">" + message + "</p>"
                        + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync notifications</p></div>";

                java.util.ArrayList<String> recipients = new java.util.ArrayList<>();

                for (com.sport.model.PlayerModel.PlayerModel p :
                        com.sport.dao.PlayerDao.PlayerDao.getAll()) {
                    if (p.getEmail() != null && p.getEmail().contains("@")) {
                        recipients.add(p.getEmail());
                    }
                }
                for (com.sport.model.CoachModel.CoachModel c :
                        com.sport.dao.CoachDao.CoachDao.getAll()) {
                    if (c.getEmail() != null && c.getEmail().contains("@")) {
                        recipients.add(c.getEmail());
                    }
                }
                for (com.sport.model.BusinessModel.BusinessModel b :
                        com.sport.dao.BusinessDao.BusinessDao.getAll()) {
                    if (b.getEmail() != null && b.getEmail().contains("@")) {
                        recipients.add(b.getEmail());
                    }
                }

                for (String to : recipients) {
                    EmailApiClient.send(to, subject, body);
                }
            } catch (Exception e) {
                System.out.println("Tournament notification email failed: " + e.getMessage());
            }
        }).start();
    }

    public static ArrayList<TournamentModel> getAllTournaments() {
        if (TournamentFirestoreDao.isAvailable()) {
            ArrayList<TournamentModel> fromCloud = TournamentFirestoreDao.getAll();

            if (!fromCloud.isEmpty()) {
                return fromCloud;
            }
        }

        // Same idea as the venue/coach demo lists: seed the three demo cups once when the store
        // (cloud or local) is empty, so every login has something to see and test against.
        if (!seedAttempted && TournamentDao.getAll().isEmpty()
                && !Boolean.getBoolean("sportsync.noseed")) {
            seedAttempted = true;
            System.out.println("Seeding tournaments with demo cups...");
            seedDemoTournaments();
        }

        return TournamentDao.getAll();
    }

    private static void seedDemoTournaments() {
        String created = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        java.time.LocalDate today = java.time.LocalDate.now();

        TournamentModel[] demos = {
                new TournamentModel("TRN-DEMO1", "Pune Turf Cup 2026", "Football", "Knockout",
                        "Turf Arena Baner", formatDate(today.plusDays(6)), "Evening 7 PM", 16, "\u20B9500",
                        "Winner Rs. 20,000 + trophy • Runner-up Rs. 10,000",
                        "rajesh@turfarena.com", "Rajesh Patil", "PARTNER", "OPEN", created),
                new TournamentModel("TRN-DEMO2", "Monsoon Box Cricket League", "Cricket", "Round Robin",
                        "Greenfield Cricket Hub", formatDate(today.plusDays(14)), "Morning 9 AM", 8, "\u20B9200",
                        "Winner Rs. 8,000 • free venue slots for a month",
                        "abhishek@coach.com", "Abhishek Kulkarni", "COACH", "OPEN", created),
                new TournamentModel("TRN-DEMO3", "Smash Open Badminton Championship", "Badminton", "Knockout",
                        "Smash Point Kothrud", formatDate(today.plusDays(21)), "Morning 9 AM", 32, "Free",
                        "Winner pro racket + goodies hamper",
                        "aarav@example.com", "Aarav Sharma", "PLAYER", "OPEN", created),
        };

        for (TournamentModel demo : demos) {
            if (TournamentFirestoreDao.isAvailable()) {
                TournamentFirestoreDao.add(demo);
            }
            TournamentDao.add(demo);
        }
    }

    public static ArrayList<TournamentModel> getTournamentsByOrganizer(String organizerEmail) {
        ArrayList<TournamentModel> result = new ArrayList<>();
        String clean = organizerEmail == null ? "" : organizerEmail.trim().toLowerCase();

        for (TournamentModel tournament : getAllTournaments()) {
            if (tournament.getOrganizerEmail() != null && tournament.getOrganizerEmail().equalsIgnoreCase(clean)) {
                result.add(tournament);
            }
        }

        return result;
    }

    public static boolean closeRegistration(String tournamentId) {
        if (tournamentId == null || tournamentId.trim().isEmpty()) {
            return false;
        }
        TournamentModel t = getById(tournamentId.trim());
        if (t != null && (STATUS_CANCELLED.equalsIgnoreCase(t.getStatus()) || STATUS_COMPLETED.equalsIgnoreCase(t.getStatus()))) {
            return false;
        }

        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.closeRegistration(tournamentId.trim());
        }

        TournamentDao.closeRegistration(tournamentId.trim());
        if (t != null) {
            t.setStatus(STATUS_CLOSED);
            com.sport.controller.NotificationController.Notify.tournamentClosed(t, false);
            if (!FixtureController.hasDraw(t.getTournamentId())
                    && FixtureController.confirmedTeams(t.getTournamentId()).size() >= 2) {
                FixtureController.generate(t.getTournamentId());
            }
        }
        return true;
    }

    /** Organizer cancels the tournament: every confirmed team is withdrawn and told. Returns false if not the organizer. */
    /**
     * Cancels a tournament: the organizer (matching e-mail) or - with {@code byEmail == null} - a logged-in admin
     * acting for the platform. Every live team entry is withdrawn, its fee booking released/refund-flagged and the
     * captain notified.
     */
    public static synchronized boolean cancelTournament(String tournamentId, String byEmail) {
        TournamentModel t = getById(tournamentId);
        if (t == null) {
            return false;
        }
        boolean adminOverride = byEmail == null && com.sport.view.Shared.AppSession.isAdminLoggedIn();
        if (!adminOverride && (byEmail == null || t.getOrganizerEmail() == null
                || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim()))) {
            return false;
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(t.getStatus())) {
            return true;
        }
        if (STATUS_COMPLETED.equalsIgnoreCase(t.getStatus()) || hasEnded(t)) {
            return false; // a finished tournament is history - it cannot be cancelled
        }
        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.setStatus(t.getTournamentId(), STATUS_CANCELLED);
        }
        TournamentDao.setStatus(t.getTournamentId(), STATUS_CANCELLED);
        t.setStatus(STATUS_CANCELLED);
        com.sport.dao.TournamentDao.FixtureDao.removeForTournament(t.getTournamentId());
        String who = adminOverride ? "SportSync" : "the organizer";
        ArrayList<String> captains = new ArrayList<>();
        boolean anyRefund = false;
        for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
            if (!"WITHDRAWN".equalsIgnoreCase(r.getStatus()) && !"EXPIRED".equalsIgnoreCase(r.getStatus())) {
                r.setStatus("WITHDRAWN");
                TournamentRegistrationDao.update(r);
                boolean refund = releaseBooking(r);
                anyRefund |= refund;
                if (r.getPlayerEmail() != null && !r.getPlayerEmail().isEmpty()) {
                    captains.add(r.getPlayerEmail());
                    NotificationDao.add(withAction(new NotificationModel(
                            "TRN-CXL-" + r.getRegistrationId(), "TOURNAMENT CANCELLED",
                            t.getName() + " (" + t.getTournamentId() + ") was cancelled by " + who + ". Your team "
                                    + r.getTeamName() + " has been withdrawn"
                                    + (refund ? "; the entry fee will be refunded to the original payment method." : "."),
                            "Just now", "#f85149", r.getPlayerEmail(), false), t.getTournamentId()));
                }
            }
        }
        emailTournamentEvent(t, "Tournament cancelled \u2022 " + t.getName(),
                t.getName() + " on " + t.getDate() + " at " + t.getVenue() + " was cancelled by " + who + ". Registered teams have been withdrawn"
                        + (anyRefund ? "; paid entry fees are being refunded to the original payment method." : "."),
                adminOverride ? t.getOrganizerEmail() : null, captains);
        if (adminOverride && t.getOrganizerEmail() != null && !t.getOrganizerEmail().isEmpty()) {
            NotificationDao.add(withAction(new NotificationModel(
                    "TRN-CXL-ORG-" + t.getTournamentId(), "TOURNAMENT CANCELLED",
                    "SportSync cancelled your tournament " + t.getName() + " (" + t.getTournamentId()
                            + "). All registered teams were withdrawn and notified.",
                    "Just now", "#f85149", t.getOrganizerEmail(), false), t.getTournamentId()));
        }
        return true;
    }

    /** Home-page headline: {title, description} built from the live board - never a canned sentence. */
    public static String[] headline() {
        Board b = board();
        TournamentModel pick = null;
        int pickLeft = Integer.MAX_VALUE;
        int openCount = 0;
        for (TournamentModel t : b.tournaments) {
            if (!"OPEN".equals(b.effectiveStatus(t))) {
                continue;
            }
            openCount++;
            int left = b.seatsLeft(t);
            if (left < pickLeft) {
                pickLeft = left;
                pick = t;
            }
        }
        if (pick == null) {
            return new String[]{"No open tournaments right now",
                    "Organize one from the Tournaments page - players, coaches and partners can all host."};
        }
        String more = openCount > 1 ? " " + (openCount - 1) + " more open for entry." : "";
        return new String[]{openCount + (openCount == 1 ? " tournament" : " tournaments") + " taking entries",
                pick.getName() + " has " + pickLeft + " of " + pick.getMaxTeams() + " team slot" + (pickLeft == 1 ? "" : "s")
                        + " left (" + pick.getDate() + ")." + more};
    }

    /** Cancels the fee booking behind an entry; returns true when a paid fee is now flagged for refund. */
    private static boolean releaseBooking(TournamentRegistrationModel r) {
        if (r.getBookingId() == null) {
            return false;
        }
        com.sport.model.PlayerModel.BookingModel b =
                com.sport.controller.PlayerController.BookingController.getBookingById(r.getBookingId());
        if (b == null) {
            return false;
        }
        boolean refund = "PAID".equalsIgnoreCase(b.getPaymentStatus());
        b.setStatus("CANCELLED");
        if (refund) {
            b.setPaymentStatus("REFUND_PENDING");
        }
        com.sport.dao.PlayerDao.BookingDao.update(b);
        return refund;
    }

    /** Organizer re-opens entry (e.g. after closing it by mistake). Only OPEN↔CLOSED; cancelled stays cancelled. */
    public static synchronized boolean reopenRegistration(String tournamentId, String byEmail) {
        TournamentModel t = getById(tournamentId);
        if (t == null || byEmail == null || t.getOrganizerEmail() == null
                || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim())
                || STATUS_CANCELLED.equalsIgnoreCase(t.getStatus())
                || STATUS_COMPLETED.equalsIgnoreCase(t.getStatus())
                || registrationWindowPassed(t) || hasEnded(t)) {
            return false; // the calendar closed it - only a new deadline could reopen it
        }
        if (FixtureController.hasResults(t.getTournamentId())) {
            return false; // results are in - the line-up is final
        }
        com.sport.dao.TournamentDao.FixtureDao.removeForTournament(t.getTournamentId());
        t.setCloseAnnounced(false);
        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.setStatus(t.getTournamentId(), STATUS_OPEN);
        }
        TournamentDao.setStatus(t.getTournamentId(), STATUS_OPEN);
        t.setStatus(STATUS_OPEN);
        com.sport.controller.NotificationController.Notify.tournamentClosed(t, true);
        return true;
    }

    public static TournamentModel getById(String tournamentId) {
        if (tournamentId == null) {
            return null;
        }
        for (TournamentModel t : getAllTournaments()) {
            if (tournamentId.equalsIgnoreCase(t.getTournamentId())) {
                return t;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    //  Team registrations (real records, one per team)
    // ------------------------------------------------------------------

    /**
     * One consistent read of tournaments + registrations. Views fetch a board
     * once (off the FX thread) and derive every count from it, so rendering a
     * list costs two reads instead of two per row - important in cloud mode.
     */
    public static final class Board {
        public final ArrayList<TournamentModel> tournaments;
        public final ArrayList<TournamentRegistrationModel> registrations;

        Board(ArrayList<TournamentModel> tournaments, ArrayList<TournamentRegistrationModel> registrations) {
            this.tournaments = tournaments == null ? new ArrayList<>() : tournaments;
            this.registrations = registrations == null ? new ArrayList<>() : registrations;
        }

        public TournamentModel get(String tournamentId) {
            if (tournamentId == null) {
                return null;
            }
            for (TournamentModel t : tournaments) {
                if (t != null && tournamentId.equalsIgnoreCase(t.getTournamentId())) {
                    return t;
                }
            }
            return null;
        }

        public ArrayList<TournamentModel> byOrganizer(String email) {
            ArrayList<TournamentModel> out = new ArrayList<>();
            if (email == null) {
                return out;
            }
            for (TournamentModel t : tournaments) {
                if (t != null && t.getOrganizerEmail() != null && t.getOrganizerEmail().equalsIgnoreCase(email.trim())) {
                    out.add(t);
                }
            }
            return out;
        }

        /** Registrations for a tournament (all statuses), newest first. */
        public ArrayList<TournamentRegistrationModel> registrationsFor(String tournamentId) {
            ArrayList<TournamentRegistrationModel> out = new ArrayList<>();
            if (tournamentId == null) {
                return out;
            }
            for (TournamentRegistrationModel r : registrations) {
                if (r != null && tournamentId.equalsIgnoreCase(r.getTournamentId())) {
                    out.add(r);
                }
            }
            return out;
        }

        /** Teams that hold a place: CONFIRMED, or PENDING_PAYMENT (fee checkout in progress). */
        public int teamsIn(String tournamentId) {
            int n = 0;
            for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
                if (holdsPlace(r)) {
                    n++;
                }
            }
            return n;
        }

        public int seatsLeft(TournamentModel t) {
            return t == null ? 0 : Math.max(0, t.getMaxTeams() - teamsIn(t.getTournamentId()));
        }

        /** Teams holding a place across several tournaments (organizer stats). */
        public int teamsAcross(java.util.Collection<TournamentModel> list) {
            int n = 0;
            for (TournamentModel t : list) {
                n += teamsIn(t.getTournamentId());
            }
            return n;
        }

        /** The player's registration for this tournament (any status except WITHDRAWN), else null. */
        public TournamentRegistrationModel mine(String tournamentId, String playerEmail) {
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return null;
            }
            for (TournamentRegistrationModel r : registrationsFor(tournamentId)) {
                if (playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())
                        && !"WITHDRAWN".equalsIgnoreCase(r.getStatus())
                        && !"EXPIRED".equalsIgnoreCase(r.getStatus())) { // a released hold no longer counts as "in"
                    return r;
                }
            }
            return null;
        }

        /** Every registration of a player across tournaments (for "My entries"), newest first. */
        public ArrayList<TournamentRegistrationModel> by(String playerEmail) {
            ArrayList<TournamentRegistrationModel> out = new ArrayList<>();
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return out;
            }
            for (TournamentRegistrationModel r : registrations) {
                if (r != null && playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())) {
                    out.add(r);
                }
            }
            return out;
        }

        /**
         * The effective state players see, derived from stored status + live data:
         * CANCELLED, PAST (date gone by), CLOSED, FULL (all seats taken), else OPEN.
         */
        public String effectiveStatus(TournamentModel t) {
            if (t == null) {
                return STATUS_CLOSED;
            }
            String stored = t.getStatus() == null ? STATUS_OPEN : t.getStatus().toUpperCase();
            if (STATUS_CANCELLED.equals(stored)) {
                return STATUS_CANCELLED;
            }
            if (STATUS_COMPLETED.equals(stored) || hasEnded(t)) {
                return "PAST"; // finished (end date / tournament day gone by) - history only
            }
            if (isRunning(t)) {
                return "LIVE"; // match day(s) in progress - no more entries
            }
            if (STATUS_CLOSED.equals(stored) || registrationWindowPassed(t)) {
                return STATUS_CLOSED;
            }
            if (seatsLeft(t) <= 0) {
                return "FULL";
            }
            return STATUS_OPEN;
        }

        /** Whether a given player can register right now; the reason when not, null when they can. */
        public String blocker(TournamentModel t, String playerEmail) {
            if (t == null) {
                return "Tournament not found.";
            }
            if (playerEmail == null || playerEmail.trim().isEmpty()) {
                return "Log in as a player to register a team.";
            }
            if (t.getOrganizerEmail() != null && t.getOrganizerEmail().equalsIgnoreCase(playerEmail.trim())) {
                return "You are the organizer of this tournament.";
            }
            String eff = effectiveStatus(t);
            if ("PAST".equals(eff)) {
                return "This tournament has ended.";
            }
            if ("LIVE".equals(eff)) {
                return "The tournament is under way - entries are closed.";
            }
            if (STATUS_CANCELLED.equals(eff)) {
                return "The organizer cancelled this tournament.";
            }
            if (STATUS_CLOSED.equals(eff)) {
                return registrationWindowPassed(t)
                        ? "Registration closed on " + formatDate(registrationClosesOn(t)) + "."
                        : "Entry is closed for this tournament.";
            }
            TournamentRegistrationModel mine = mine(t.getTournamentId(), playerEmail);
            if (mine != null) {
                return "PENDING_PAYMENT".equalsIgnoreCase(mine.getStatus())
                        ? "Your entry for team " + mine.getTeamName() + " is waiting for payment."
                        : "Your team " + mine.getTeamName() + " is already registered (" + mine.getRegistrationId() + ").";
            }
            if ("FULL".equals(eff)) {
                return "All " + t.getMaxTeams() + " team slots are taken.";
            }
            return null;
        }
    }

    /** A fresh, consistent read of everything tournament-related. */
    /** Effective status from the current data, without running the lifecycle sweep (cheap, safe on the FX thread). */
    public static String snapshotStatus(TournamentModel t) {
        return snapshot().effectiveStatus(t);
    }

    /** The current data without running the lifecycle sweep (used by code that runs inside the sweep). */
    static Board snapshot() {
        return new Board(new ArrayList<>(getAllTournaments()), TournamentRegistrationDao.getAll());
    }

    public static Board board() {
        try {
            applyLifecycle();
        } catch (Exception e) {
            System.out.println("Tournament lifecycle skipped: " + e.getMessage());
        }
        return new Board(new ArrayList<>(getAllTournaments()), TournamentRegistrationDao.getAll());
    }

    /** Tournaments players should see: everything that is not finished (OPEN / FULL / CLOSED / LIVE / CANCELLED-recent). */
    public static ArrayList<TournamentModel> activeTournaments(Board b) {
        ArrayList<TournamentModel> out = new ArrayList<>();
        for (TournamentModel t : b.tournaments) {
            if (t == null) {
                continue;
            }
            String eff = b.effectiveStatus(t);
            if ("PAST".equals(eff)) {
                continue;
            }
            if (STATUS_CANCELLED.equals(eff) && hasEnded(t)) {
                continue;
            }
            out.add(t);
        }
        return out;
    }

    /** Finished / cancelled tournaments (history). */
    public static ArrayList<TournamentModel> pastTournaments(Board b) {
        ArrayList<TournamentModel> out = new ArrayList<>();
        for (TournamentModel t : b.tournaments) {
            if (t == null) {
                continue;
            }
            String eff = b.effectiveStatus(t);
            if ("PAST".equals(eff) || (STATUS_CANCELLED.equals(eff) && hasEnded(t))) {
                out.add(t);
            }
        }
        return out;
    }

    public static ArrayList<TournamentRegistrationModel> registrationsFor(String tournamentId) {
        return board().registrationsFor(tournamentId);
    }

    public static int teamsIn(String tournamentId) {
        return board().teamsIn(tournamentId);
    }

    public static int seatsLeft(TournamentModel t) {
        return board().seatsLeft(t);
    }

    public static boolean holdsPlace(TournamentRegistrationModel r) {
        String st = r == null || r.getStatus() == null ? "" : r.getStatus().toUpperCase();
        return st.equals("CONFIRMED") || st.equals("PENDING_PAYMENT");
    }

    public static TournamentRegistrationModel myRegistration(String tournamentId, String playerEmail) {
        return board().mine(tournamentId, playerEmail);
    }

    public static ArrayList<TournamentRegistrationModel> registrationsBy(String playerEmail) {
        return board().by(playerEmail);
    }

    public static String effectiveStatus(TournamentModel t) {
        return board().effectiveStatus(t);
    }

    public static String registrationBlocker(TournamentModel t, String playerEmail) {
        return board().blocker(t, playerEmail);
    }

    /**
     * Registers a team. Free tournaments confirm immediately; paid ones create a
     * PENDING_PAYMENT entry plus an UNPAID booking that the secure checkout turns
     * into CONFIRMED via {@link #confirmPayment(String)}. Capacity and duplicate
     * checks run under the lock so two players can't take the last seat.
     */
    public static synchronized Outcome<TournamentRegistrationModel> registerTeam(String tournamentId, String teamName,
                                                                                int teamSize, String playerName,
                                                                                String playerEmail) {
        Board board = board();
        TournamentModel t = board.get(tournamentId);
        String blocker = board.blocker(t, playerEmail);
        if (blocker != null) {
            return Outcome.fail(blocker);
        }
        if (teamName == null || teamName.trim().length() < 2) {
            return Outcome.fail("Give your team a name (at least 2 characters).");
        }
        for (TournamentRegistrationModel r : board.registrationsFor(tournamentId)) {
            if (holdsPlace(r) && r.getTeamName() != null && r.getTeamName().equalsIgnoreCase(teamName.trim())) {
                return Outcome.fail("A team called \"" + teamName.trim() + "\" is already in - pick another name.");
            }
        }
        int fee = feeRupees(t.getEntryFee());
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        TournamentRegistrationModel reg = new TournamentRegistrationModel(
                generateRegistrationId(), t.getTournamentId(), t.getName(), teamName.trim(),
                playerName == null || playerName.trim().isEmpty() ? "Player" : playerName.trim(),
                playerEmail.trim().toLowerCase(), t.getEntryFee(), now,
                fee > 0 ? "PENDING_PAYMENT" : "CONFIRMED");
        reg.setTeamSize(Math.max(0, teamSize));
        if (fee > 0) {
            com.sport.model.PlayerModel.BookingModel booking =
                    com.sport.controller.PlayerController.BookingController.createPendingBooking(
                            reg.getPlayerName(), reg.getPlayerEmail(),
                            "Tournament - " + t.getName(), t.getSport(), t.getDate(), t.getSlot(),
                            1, Math.max(1, teamSize), fee);
            reg.setBookingId(booking.getBookingId());
        }
        TournamentRegistrationDao.add(reg);
        if (fee <= 0) {
            notifyRegistered(t, reg);
        }
        return Outcome.ok(reg);
    }

    /** Called by the secure checkout after the entry fee was paid: confirms the team and its booking. */
    public static synchronized TournamentRegistrationModel confirmPayment(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return null;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && bookingId.trim().equalsIgnoreCase(r.getBookingId())) {
                TournamentModel tt = getById(r.getTournamentId());
                if (tt != null && !"CONFIRMED".equalsIgnoreCase(r.getStatus())
                        && (hasEnded(tt) || isRunning(tt) || STATUS_CANCELLED.equalsIgnoreCase(tt.getStatus()))) {
                    // Too late: the event started/ended or was cancelled while the fee was unpaid.
                    r.setStatus("EXPIRED");
                    TournamentRegistrationDao.update(r);
                    releaseBooking(r);
                    return null;
                }
                com.sport.controller.PlayerController.BookingController.markBookingPaid(bookingId.trim());
                if (!"CONFIRMED".equalsIgnoreCase(r.getStatus())) {
                    r.setStatus("CONFIRMED");
                    TournamentRegistrationDao.update(r);
                    TournamentModel t = getById(r.getTournamentId());
                    if (t != null) {
                        notifyRegistered(t, r);
                    }
                }
                return r;
            }
        }
        return null;
    }

    /** True when this booking is a tournament entry fee (used by the checkout to route the confirmation). */
    public static TournamentRegistrationModel registrationForBooking(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && bookingId.equalsIgnoreCase(r.getBookingId())) {
                return r;
            }
        }
        return null;
    }

    /** Player withdraws their team (frees the seat; a paid entry is marked for refund). */
    public static synchronized boolean withdraw(String registrationId, String playerEmail) {
        if (registrationId == null || playerEmail == null) {
            return false;
        }
        for (TournamentRegistrationModel r : TournamentRegistrationDao.getAll()) {
            if (r != null && registrationId.equalsIgnoreCase(r.getRegistrationId())
                    && playerEmail.trim().equalsIgnoreCase(r.getPlayerEmail())) {
                if ("WITHDRAWN".equalsIgnoreCase(r.getStatus())) {
                    return true;
                }
                r.setStatus("WITHDRAWN");
                TournamentRegistrationDao.update(r);
                boolean refund = releaseBooking(r);
                TournamentModel t = getById(r.getTournamentId());
                if (t != null && FixtureController.hasDraw(t.getTournamentId()) && !FixtureController.hasResults(t.getTournamentId())) {
                    // nothing played yet - redraw without the withdrawn team so nobody faces a ghost
                    com.sport.dao.TournamentDao.FixtureDao.removeForTournament(t.getTournamentId());
                    if (FixtureController.confirmedTeams(t.getTournamentId()).size() >= 2) {
                        FixtureController.generate(t.getTournamentId());
                    }
                }
                if (t != null && t.getOrganizerEmail() != null) {
                    NotificationDao.add(withAction(new NotificationModel(
                            "TRN-WD-" + r.getRegistrationId(), "TEAM WITHDREW",
                            r.getTeamName() + " withdrew from " + t.getName() + " (" + t.getTournamentId() + "). "
                                    + seatsLeft(t) + " of " + t.getMaxTeams() + " team slots are now open.",
                            "Just now", "#d29922", t.getOrganizerEmail(), false), t.getTournamentId()));
                    ArrayList<String> captain = new ArrayList<>();
                    if (r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                        captain.add(r.getPlayerEmail());
                    }
                    emailTournamentEvent(t, "Team withdrawn \u2022 " + t.getName(),
                            "Team " + r.getTeamName() + " has withdrawn from " + t.getName() + " (" + t.getDate() + "). "
                                    + seatsLeft(t) + " of " + t.getMaxTeams() + " team slots are open again"
                                    + (refund ? ". The paid entry fee is marked for refund." : "."),
                            t.getOrganizerEmail(), captain);
                }
                return true;
            }
        }
        return false;
    }

    private static void notifyRegistered(TournamentModel t, TournamentRegistrationModel reg) {
        int left = seatsLeft(t);
        ArrayList<String> captain = new ArrayList<>();
        if (reg.getPlayerEmail() != null && reg.getPlayerEmail().contains("@")) {
            captain.add(reg.getPlayerEmail());
        }
        emailTournamentEvent(t, "Team entry confirmed \u2022 " + t.getName(),
                "Team " + reg.getTeamName() + " (captain " + reg.getPlayerName() + ") is confirmed for " + t.getName()
                        + " on " + t.getDate() + " (" + t.getSlot() + ") at " + t.getVenue() + ". Entry id " + reg.getRegistrationId()
                        + ". " + teamsIn(t.getTournamentId()) + " of " + t.getMaxTeams() + " team slots are now filled"
                        + (left == 0 ? " - the tournament is full." : "."),
                t.getOrganizerEmail(), captain);
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-REG-" + reg.getRegistrationId(), "TEAM REGISTERED",
                reg.getTeamName() + " (" + reg.getPlayerName() + ") registered for " + t.getName()
                        + " - " + teamsIn(t.getTournamentId()) + " of " + t.getMaxTeams() + " teams in"
                        + (left == 0 ? ". The tournament is now FULL." : ", " + left + " slot" + (left == 1 ? "" : "s") + " left."),
                "Just now", "#3fb950", t.getOrganizerEmail(), false), t.getTournamentId()));
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-OK-" + reg.getRegistrationId(), "ENTRY CONFIRMED",
                "Your team " + reg.getTeamName() + " is confirmed for " + t.getName() + " on " + t.getDate()
                        + " (" + t.getSlot() + ") at " + t.getVenue() + ". Entry id " + reg.getRegistrationId() + ".",
                "Just now", "#3fb950", reg.getPlayerEmail(), false), t.getTournamentId()));
    }

    /** Delivery log for the console status line: subject -> recipients queued (0 when e-mail is off). */
    private static volatile String lastEmailEvent = null;

    public static String lastEmailEvent() {
        return lastEmailEvent;
    }

    /** True when tournament announcements also go out by e-mail. */
    public static boolean emailEnabled() {
        return EmailApiClient.isConfigured();
    }

    /**
     * Sends one tournament e-mail to the organizer (when given) and every captain in the list, on a
     * background thread. Silently a no-op when e-mail is not configured - the in-app notices are
     * always posted by the caller first.
     */
    static void emailTournamentEvent(TournamentModel t, String subject, String message, String organizerEmail,
                                     java.util.List<String> captains) {
        java.util.LinkedHashSet<String> to = new java.util.LinkedHashSet<>();
        if (organizerEmail != null && organizerEmail.contains("@")) {
            to.add(organizerEmail.trim().toLowerCase());
        }
        if (captains != null) {
            for (String c : captains) {
                if (c != null && c.contains("@")) {
                    to.add(c.trim().toLowerCase());
                }
            }
        }
        if (to.isEmpty()) {
            return;
        }
        if (!EmailApiClient.isConfigured()) {
            lastEmailEvent = subject + " \u2022 e-mail off (" + to.size() + " in-app only)";
            return;
        }
        lastEmailEvent = subject + " \u2022 " + to.size() + " e-mail(s) queued";
        final String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;"
                + "padding:28px;border-radius:14px;\">"
                + "<h2 style=\"color:#8957e5;margin:0 0 8px 0;\">" + esc(subject) + "</h2>"
                + "<p style=\"color:#c9d1d9;\">" + esc(message) + "</p>"
                + "<div style=\"background:#161b22;border:1px solid #30363d;border-radius:12px;padding:14px;margin-top:12px;\">"
                + "<p style=\"margin:4px 0;\"><span style=\"color:#8b949e;\">Tournament:</span> <b>" + esc(t.getName()) + "</b> (" + esc(t.getTournamentId()) + ")</p>"
                + "<p style=\"margin:4px 0;\"><span style=\"color:#8b949e;\">When:</span> <b>" + esc(t.getDate())
                + (t.getEndDate() == null || t.getEndDate().isEmpty() ? "" : " - " + esc(t.getEndDate())) + " \u2022 " + esc(t.getSlot()) + "</b></p>"
                + "<p style=\"margin:4px 0;\"><span style=\"color:#8b949e;\">Venue:</span> <b>" + esc(t.getVenue()) + "</b></p>"
                + "<p style=\"margin:4px 0;\"><span style=\"color:#8b949e;\">Entries close:</span> <b>"
                + (registrationClosesOn(t) == null ? "-" : formatDate(registrationClosesOn(t))) + "</b></p>"
                + "</div>"
                + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">Open SportSync \u2192 Tournaments for the live line-up. SportSync notifications</p></div>";
        Thread th = new Thread(() -> {
            for (String r : to) {
                try {
                    EmailApiClient.send(r, subject, body);
                } catch (Exception e) {
                    System.out.println("Tournament e-mail failed for " + r + ": " + e.getMessage());
                }
            }
        }, "tournament-mail");
        th.setDaemon(true);
        th.start();
    }

    private static String esc(String v) {
        return v == null ? "" : v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Tags a tournament notification with the "View Tournament" deep-link. */
    private static NotificationModel withAction(NotificationModel n, String tournamentId) {
        n.setActionType("TOURNAMENT");
        n.setActionRef(tournamentId == null ? "" : tournamentId);
        return n;
    }

    private static String generateRegistrationId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder("REG-");
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private static String generateTournamentId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return "TRN-" + code;
    }
}
