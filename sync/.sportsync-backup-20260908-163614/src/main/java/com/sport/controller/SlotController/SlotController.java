package com.sport.controller.SlotController;

import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.PlayerDao.PlayerDao;
import com.sport.dao.SlotDao.SlotDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.model.SlotModel.SlotModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;

public class SlotController {

    public static final String PARTNER = "PARTNER";
    public static final String COACH = "COACH";

    /** Result of a publish attempt: the slot when it went live, otherwise the reason it was refused. */
    public static final class PublishResult {
        public final SlotModel slot;
        public final String error;
        public final int playersNotified;
        public final boolean emailQueued;

        PublishResult(SlotModel slot, String error, int playersNotified, boolean emailQueued) {
            this.slot = slot;
            this.error = error;
            this.playersNotified = playersNotified;
            this.emailQueued = emailQueued;
        }

        public boolean ok() {
            return slot != null;
        }
    }

    /**
     * Publishes a new slot for a partner (venue) or coach and notifies every player
     * via the in-app notification center (and e-mail when configured).
     *
     * The controller itself is the guard: the same provider can never publish the
     * same day + start time twice, an hour that is already booked cannot be
     * re-offered, and a start time that has already passed is refused - whichever
     * screen (or test) calls it. The publish + duplicate check run under one lock so
     * two clicks / two consoles cannot slip the same hour through together.
     *
     * @return the created SlotModel, or {@code null} when the slot was refused
     *         (use {@link #publish} to get the reason)
     */
    public static SlotModel addSlot(String providerType, String providerName,
                                    String date, String timeSlot, String duration, String sport) {
        return publish(providerType, providerName, date, timeSlot, duration, sport).slot;
    }

    /** Same as {@link #addSlot} but reports why a slot was refused and how many players were told. */
    public static PublishResult publish(String providerType, String providerName,
                                        String date, String timeSlot, String duration, String sport) {
        String type = COACH.equalsIgnoreCase(providerType) ? COACH : PARTNER;
        String name = providerName == null ? "" : providerName.trim();
        String day = date == null ? "" : date.trim();
        String start = timeSlot == null ? "" : timeSlot.trim();
        String dur = duration == null || duration.trim().isEmpty() ? "1 hour" : duration.trim();
        String sp = sport == null ? "" : sport.trim();

        if (name.isEmpty()) {
            return new PublishResult(null, "Your account has no venue / coach name yet - complete onboarding first.", 0, false);
        }
        if (day.isEmpty() || dayMonthKey(day).isEmpty()) {
            return new PublishResult(null, "Please pick a valid date.", 0, false);
        }
        if (start.isEmpty() || normStart(start).isEmpty()) {
            return new PublishResult(null, "Please pick a start time.", 0, false);
        }
        java.time.LocalDate slotDay = null;
        try {
            String key = dateKeyForSlot(day);
            if (!key.isEmpty()) {
                slotDay = java.time.LocalDate.parse(key);
            }
        } catch (Exception ignore) {
            slotDay = null;
        }
        if (slotDay != null && isStartTimeInPast(start, slotDay)) {
            return new PublishResult(null, slotDay.isBefore(java.time.LocalDate.now())
                    ? "You cannot publish a slot for a past date."
                    : "That start time has already passed today - pick a later hour.", 0, false);
        }

        SlotModel slot;
        synchronized (PUBLISH_LOCK) {
            String conflict = slotConflict(type, name, day, start);
            if (conflict != null) {
                return new PublishResult(null, conflict, 0, false);
            }
            String slotId = generateSlotId();
            String addedAt = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
            slot = new SlotModel(slotId, type, name, day, start, dur, sp, addedAt);
            SlotDao.add(slot);
        }

        String message = broadcastSlotNotification(slot);
        boolean mailed = notifyPlayersByEmail(slot, message);
        return new PublishResult(slot, null, playerAudienceSize(), mailed);
    }

    private static final Object PUBLISH_LOCK = new Object();

    /** Players that receive slot broadcasts (everyone with an e-mail address on record). */
    public static int playerAudienceSize() {
        int n = 0;
        try {
            for (PlayerModel p : PlayerDao.getAll()) {
                if (p != null && p.getEmail() != null && p.getEmail().contains("@")) {
                    n++;
                }
            }
        } catch (Exception ignore) {
        }
        return n;
    }

    /** True when slot broadcasts also go out by e-mail (Brevo key + sender configured). */
    public static boolean emailBroadcastEnabled() {
        return EmailApiClient.isConfigured();
    }

    /** Every stored slot, including ones whose hour has already passed (admin / audit views). */
    public static ArrayList<SlotModel> getAllSlots() {
        return SlotDao.getAll();
    }

    /** Only slots whose start time is still ahead - what players and consoles work with. */
    public static ArrayList<SlotModel> getActiveSlots() {
        ArrayList<SlotModel> out = new ArrayList<>();
        for (SlotModel s : SlotDao.getAll()) {
            if (s != null && !isExpired(s)) {
                out.add(s);
            }
        }
        return out;
    }

    /** Slots whose hour has passed (kept for history; never bookable). */
    public static ArrayList<SlotModel> getExpiredSlots() {
        ArrayList<SlotModel> out = new ArrayList<>();
        for (SlotModel s : SlotDao.getAll()) {
            if (s != null && isExpired(s)) {
                out.add(s);
            }
        }
        return out;
    }

    /**
     * The moment the slot starts (local clock). Null when the date/time text cannot be read - such a
     * slot is treated as NOT expired so a formatting quirk never hides a live hour.
     */
    public static java.time.LocalDateTime startOf(String date, String timeSlot) {
        try {
            String key = dateKeyForSlot(date);
            if (key == null || key.length() != 10) {
                return null;
            }
            java.time.LocalDate day = java.time.LocalDate.parse(key);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("(\\d{1,2}):(\\d{2})\\s*(am|pm)?")
                    .matcher(timeSlot == null ? "" : timeSlot.trim().toLowerCase(java.util.Locale.ROOT));
            if (!m.find()) {
                return null;
            }
            int hh = Integer.parseInt(m.group(1));
            int mm = Integer.parseInt(m.group(2));
            String ap = m.group(3);
            if (ap != null) {
                if (hh == 12) {
                    hh = 0;
                }
                if ("pm".equals(ap)) {
                    hh += 12;
                }
            }
            if (hh > 23 || mm > 59) {
                return null;
            }
            return day.atTime(hh, mm);
        } catch (Exception e) {
            return null;
        }
    }

    public static java.time.LocalDateTime startOf(SlotModel s) {
        return s == null ? null : startOf(s.getDate(), s.getTimeSlot());
    }

    /** End instant = start + duration (90 minutes -> 1 h 30 min, "2 hours" -> 2 h). */
    public static java.time.LocalDateTime endOf(SlotModel s) {
        java.time.LocalDateTime start = startOf(s);
        return start == null ? null : start.plusMinutes(durationMinutes(s.getDuration()));
    }

    /** Duration in minutes ("90 minutes" -> 90, "2 hours" -> 120, unknown -> 60). */
    public static int durationMinutes(String duration) {
        if (duration == null) {
            return 60;
        }
        String d = duration.trim().toLowerCase(java.util.Locale.ROOT);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*(min|mins|minute|minutes|hr|hrs|hour|hours)?").matcher(d);
        int minutes = 0;
        boolean any = false;
        while (m.find()) {
            int value = Integer.parseInt(m.group(1));
            String unit = m.group(2);
            minutes += unit != null && unit.startsWith("min") ? value : value * 60;
            any = true;
        }
        return any && minutes > 0 ? minutes : 60;
    }

    /**
     * A slot is expired once its START time has passed: an hour that already began can no longer be
     * booked, so it is discarded from every player list and console counter automatically. The check
     * is made against the live clock on every read - no timer, no stale flag.
     */
    public static boolean isExpired(SlotModel s) {
        return s != null && isExpired(s.getDate(), s.getTimeSlot());
    }

    public static boolean isExpired(String date, String timeSlot) {
        java.time.LocalDateTime start = startOf(date, timeSlot);
        return start != null && !start.isAfter(java.time.LocalDateTime.now());
    }

    /** Human state of a published slot: EXPIRED / BOOKED / OPEN (booked = has a live booking). */
    public static String stateOf(SlotModel s) {
        if (s == null) {
            return "";
        }
        if (isExpired(s)) {
            return isBooked(s.getProviderType(), s.getProviderName(), s.getDate(), s.getTimeSlot()) ? "PLAYED" : "EXPIRED";
        }
        return isBooked(s.getProviderType(), s.getProviderName(), s.getDate(), s.getTimeSlot()) ? "BOOKED" : "OPEN";
    }

    /** A provider's live (not yet started) slots - console lists, counters, conflict checks. */
    public static ArrayList<SlotModel> getSlotsForProvider(String providerType, String providerName) {
        ArrayList<SlotModel> out = new ArrayList<>();
        for (SlotModel s : SlotDao.getByProvider(providerType, providerName)) {
            if (s != null && !isExpired(s)) {
                out.add(s);
            }
        }
        return out;
    }

    /** A provider's full history including hours that have passed (for "recent activity" views). */
    public static ArrayList<SlotModel> getSlotsForProviderIncludingExpired(String providerType, String providerName) {
        return SlotDao.getByProvider(providerType, providerName);
    }

    /**
     * Coaching slots a coach has actually published. Matches by the coach's
     * name (case-insensitive, trimmed) so it works regardless of display-name
     * variations. Only COACH-typed slots are returned.
     */
    public static ArrayList<SlotModel> getCoachSlots(String coachName) {
        ArrayList<SlotModel> result = new ArrayList<>();
        if (coachName == null || coachName.trim().isEmpty()) {
            return result;
        }
        String name = coachName.trim().toLowerCase(java.util.Locale.ROOT);
        for (SlotModel s : getActiveSlots()) {
            if (s == null) {
                continue;
            }
            if (!COACH.equalsIgnoreCase(s.getProviderType())) {
                continue;
            }
            String pn = s.getProviderName() == null ? "" : s.getProviderName().trim().toLowerCase(java.util.Locale.ROOT);
            if (pn.equals(name) || pn.contains(name) || name.contains(pn) && !pn.isEmpty()) {
                result.add(s);
            }
        }
        return result;
    }

    /** True when the coach has published at least one slot (any date). */
    public static boolean coachHasAnySlots(String coachName) {
        return !getCoachSlots(coachName).isEmpty();
    }

    /** Venue slots a partner has published (matched by venue/business name). */
    public static ArrayList<SlotModel> getVenueSlots(String venueName) {
        ArrayList<SlotModel> result = new ArrayList<>();
        if (venueName == null || venueName.trim().isEmpty()) {
            return result;
        }
        String name = venueName.trim().toLowerCase(java.util.Locale.ROOT);
        for (SlotModel s : getActiveSlots()) {
            if (s == null) {
                continue;
            }
            if (!PARTNER.equalsIgnoreCase(s.getProviderType())) {
                continue;
            }
            String pn = s.getProviderName() == null ? "" : s.getProviderName().trim().toLowerCase(java.util.Locale.ROOT);
            if (pn.equals(name) || pn.contains(name) || (name.contains(pn) && !pn.isEmpty())) {
                result.add(s);
            }
        }
        return result;
    }

    /** True when the venue has published at least one slot (any date). */
    public static boolean venueHasAnySlots(String venueName) {
        return !getVenueSlots(venueName).isEmpty();
    }

    /** Published venue slots for the given booking date (dd MMM tolerant). */
    public static ArrayList<SlotModel> getVenueSlotsForDate(String venueName, String bookingDate) {        ArrayList<SlotModel> result = new ArrayList<>();
        String day = dayMonthKey(bookingDate);
        if (day.isEmpty()) {
            return result;
        }
        for (SlotModel s : getVenueSlots(venueName)) {
            if (dayMonthKey(s.getDate()).equals(day)) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Published slots for the coach on the given booking date. The booking
     * screen uses "EEE, dd MMM yyyy" while coaches type free dates such as
     * "Sat, 05 Sep" or "5 Sep", so we compare on the normalised "dd MMM"
     * day+month token (year is ignored - a slot is for that calendar day).
     */
    public static ArrayList<SlotModel> getCoachSlotsForDate(String coachName, String bookingDate) {
        ArrayList<SlotModel> result = new ArrayList<>();
        String day = dayMonthKey(bookingDate);
        if (day.isEmpty()) {
            return result;
        }
        for (SlotModel s : getCoachSlots(coachName)) {
            if (dayMonthKey(s.getDate()).equals(day)) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Checks whether a provider may publish a new slot at the given date+start.
     * Blocks two cases so an hour can never be double-offered:
     *   1. the provider already PUBLISHED a slot for the same day+start time
     *      (including one that has since been booked), and
     *   2. that day+start is already covered by a confirmed BOOKING
     *      (a coach session or venue booking made against a slot).
     *
     * @return null if the slot is allowed, otherwise a user-facing reason.
     */
    public static String slotConflict(String providerType, String providerName,
                                      String date, String startTime) {
        if (providerName == null || providerName.trim().isEmpty()
                || date == null || date.trim().isEmpty() || startTime == null || startTime.trim().isEmpty()) {
            return null;
        }
        String day = dayMonthKey(date);
        String start = normStart(startTime);
        if (day.isEmpty() || start.isEmpty()) {
            return null;
        }

        boolean coach = COACH.equalsIgnoreCase(providerType);

        // 1) An existing published slot (booked or not) on the same day+start.
        for (SlotModel s : getSlotsForProviderIncludingExpired(providerType, providerName)) {
            if (s == null || s.getTimeSlot() == null) {
                continue;
            }
            if (dayMonthKey(s.getDate()).equals(day)
                    && normStart(s.getTimeSlot()).equals(start)) {
                return coach
                        ? "You already published a slot at this date and time"
                        + (isBooked(providerType, providerName, date, startTime) ? " (it is already booked)." : ".")
                        : "This venue already has a published slot at this date and time"
                        + (isBooked(providerType, providerName, date, startTime) ? " (it is already booked)." : ".");
            }
        }

        // 2) A confirmed booking already covers that day+start.
        if (isBooked(providerType, providerName, date, startTime)) {
            return coach
                    ? "That hour is already booked by a player — you cannot reuse it."
                    : "That hour is already booked — you cannot add it again.";
        }
        return null;
    }

    private static boolean isBooked(String providerType, String providerName, String date, String startTime) {
        try {
            if (COACH.equalsIgnoreCase(providerType)) {
                return com.sport.controller.PlayerController.BookingController
                        .isCoachSlotBooked(providerName, date, startTime);
            }
            return com.sport.controller.PlayerController.BookingController
                    .isSlotBooked(providerName, date, startTime);
        } catch (Exception e) {
            return false;
        }
    }

    /** Normalises a start time ("06:00 AM", "6:00 am") to "6:00 am" for matching. */
    private static String normStart(String slot) {
        if (slot == null) {
            return "";
        }
        String s = slot.trim().toLowerCase(java.util.Locale.ROOT);
        int dash = s.indexOf('-');
        if (dash >= 0) {
            s = s.substring(0, dash).trim();
        }
        s = s.replaceAll("\\s+", " ");
        if (s.length() > 1 && s.charAt(0) == '0' && Character.isDigit(s.charAt(1))) {
            s = s.substring(1);
        }
        return s.trim();
    }

    /**
     * True when the given start time (e.g. "06:00 AM") is already in the past
     * for the machine's local TODAY. Used to stop publishing a slot at an hour
     * that has already elapsed. Future dates always return false.
     */
    public static boolean isStartTimeInPast(String start12, java.time.LocalDate slotDate) {
        if (start12 == null || slotDate == null) {
            return false;
        }
        java.time.LocalDate today = java.time.LocalDate.now();
        if (slotDate.isBefore(today)) {
            return true;
        }
        if (!slotDate.isEqual(today)) {
            return false; // a future day - any time of day is fine
        }
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(\\d{1,2}):(\\d{2})\\s*(am|pm)?")
                .matcher(start12.trim().toLowerCase(java.util.Locale.ROOT));
        if (!m.find()) {
            return false;
        }
        int hh = Integer.parseInt(m.group(1));
        int mm = Integer.parseInt(m.group(2));
        String ap = m.group(3);
        if (ap != null) {
            if (hh == 12) {
                hh = 0;
            }
            if ("pm".equals(ap)) {
                hh += 12;
            }
        }
        java.time.LocalTime start = java.time.LocalTime.of(hh % 24, mm);
        return !start.isAfter(java.time.LocalTime.now());
    }

    /**
     * Turns a free-form date ("Sat, 05 Sep 2026", "05/09", "5 Sep", "Sep 5")
     * into a lowercase "dd mmm" key such as "05 sep" used for matching.
     */
    public static String dayMonthKey(String raw) {
        if (raw == null) {
            return "";
        }
        String d = raw.trim().toLowerCase(java.util.Locale.ROOT);
        // normalise separators (incl. the "•" used in the venue date chips)
        d = d.replace('•', ' ').replace('/', ' ').replace('-', ' ').replace(',', ' ');
        d = d.replaceAll("\\s+", " ").trim();
        // drop a leading "today"/"tomorrow" word, then a leading weekday token
        d = d.replaceAll("^(today|tomorrow|tonight)\\s+", "");
        d = d.replaceAll("^(mon|tue|wed|thu|fri|sat|sun)[a-z]*[,.]?\\s*", "");
        d = d.replaceAll("\\s+", " ").trim();
        String[] parts = d.split(" ");
        String dayNum = "";
        String mon = "";
        for (String p : parts) {
            if (p.matches("\\d{1,2}") && dayNum.isEmpty()) {
                dayNum = String.format(java.util.Locale.ROOT, "%02d", Integer.parseInt(p));
            } else if (p.matches("[a-z]{3,}") && mon.isEmpty()) {
                mon = monthAbbr(p);
            }
        }
        if (dayNum.isEmpty() || mon.isEmpty()) {
            return "";
        }
        return dayNum + " " + mon;
    }

    /**
     * Year-aware normalised date key ("yyyy-MM-dd") for a free-form slot date,
     * used to build waitlist / booking compound keys so that
     * "Today • Fri, 04 Sep", "Fri, 04 Sep 2026" and "04/09/2026" all map to
     * the same slot. If the text carries no 4-digit year, the year is inferred
     * as the next occurrence of that day/month (today or later), which is what
     * a booking chip always means. Returns "" when no day+month can be found.
     */
    public static String dateKeyForSlot(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        int day;
        int month;
        Integer year = null;

        // Already ISO ("2026-09-04")? Use it as-is.
        java.util.regex.Matcher iso = java.util.regex.Pattern
                .compile("\\b(20\\d{2})-(\\d{1,2})-(\\d{1,2})\\b").matcher(raw);
        // Numeric Indian-style "04/09/2026", "04-09-26", "4/9" (day first).
        java.util.regex.Matcher numeric = java.util.regex.Pattern
                .compile("\\b(\\d{1,2})[/-](\\d{1,2})(?:[/-](\\d{2,4}))?\\b").matcher(raw);

        if (iso.find()) {
            year = Integer.parseInt(iso.group(1));
            month = Integer.parseInt(iso.group(2));
            day = Integer.parseInt(iso.group(3));
        } else if (numeric.find()) {
            day = Integer.parseInt(numeric.group(1));
            month = Integer.parseInt(numeric.group(2));
            if (numeric.group(3) != null) {
                int y = Integer.parseInt(numeric.group(3));
                year = y < 100 ? 2000 + y : y;
            }
        } else {
            String dayMonth = dayMonthKey(raw); // "dd mmm" or ""
            if (dayMonth.isEmpty()) {
                return "";
            }
            day = Integer.parseInt(dayMonth.substring(0, 2));
            month = monthNumber(dayMonth.substring(3));
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b(20\\d{2})\\b").matcher(raw);
            if (m.find()) {
                year = Integer.parseInt(m.group(1));
            }
        }
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            return "";
        }

        java.time.LocalDate today = java.time.LocalDate.now();
        if (year == null) {
            year = today.getYear();
            try {
                java.time.LocalDate candidate = java.time.LocalDate.of(year, month, day);
                if (candidate.isBefore(today.minusDays(1))) {
                    year++; // e.g. it's Dec 30 and the chip says "02 Jan" -> next year
                }
            } catch (java.time.DateTimeException ignore) {
                // e.g. 29 Feb in a non-leap year - fall through and let the
                // final construction below handle/clamp it.
            }
        }

        try {
            return java.time.LocalDate.of(year, month, day).toString(); // yyyy-MM-dd
        } catch (java.time.DateTimeException e) {
            // Invalid combination (31 Apr etc.) - still give a stable key so
            // callers never crash; it just won't match a real date.
            return String.format(java.util.Locale.ROOT, "%04d-%02d-%02d", year, month, day);
        }
    }

    private static int monthNumber(String abbr) {
        switch (abbr) {
            case "jan": return 1;
            case "feb": return 2;
            case "mar": return 3;
            case "apr": return 4;
            case "may": return 5;
            case "jun": return 6;
            case "jul": return 7;
            case "aug": return 8;
            case "sep": return 9;
            case "oct": return 10;
            case "nov": return 11;
            case "dec": return 12;
            default: return 0;
        }
    }

    private static String monthAbbr(String month) {
        String m = month.length() >= 3 ? month.substring(0, 3) : month;
        switch (m) {
            case "jan": return "jan";
            case "feb": return "feb";
            case "mar": return "mar";
            case "apr": return "apr";
            case "may": return "may";
            case "jun": return "jun";
            case "jul": return "jul";
            case "aug": return "aug";
            case "sep": return "sep";
            case "oct": return "oct";
            case "nov": return "nov";
            case "dec": return "dec";
            default: return m;
        }
    }

    /**
     * Expands a published slot's start time + duration into the bookable
     * hour-range label used by the booking UI, e.g. "06:00 AM - 07:00 AM".
     */
    public static String slotRangeLabel(SlotModel s) {
        String start = s.getTimeSlot() == null ? "" : s.getTimeSlot().trim();
        int hours = durationHours(s.getDuration());
        String end = addHours(start, hours);
        if (end.isEmpty()) {
            return start;
        }
        return start + " - " + end;
    }

    /** Duration in whole hours (90 minutes -> 1, "2 hours" -> 2). */
    public static int durationHours(String duration) {
        if (duration == null) {
            return 1;
        }
        String d = duration.trim().toLowerCase(java.util.Locale.ROOT);
        int hours = 0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*(min|mins|minute|minutes|hr|hrs|hour|hours)?").matcher(d);
        boolean any = false;
        while (m.find()) {
            int value = Integer.parseInt(m.group(1));
            String unit = m.group(2);
            if (unit != null && unit.startsWith("min")) {
                hours += Math.max(1, (int) Math.round(value / 60.0));
            } else {
                hours += value;
            }
            any = true;
        }
        return any && hours > 0 ? hours : 1;
    }

    private static String addHours(String start12, int hours) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2}):(\\d{2})\\s*(am|pm)?").matcher(start12.toLowerCase(java.util.Locale.ROOT));
        if (!m.find()) {
            return "";
        }
        int hh = Integer.parseInt(m.group(1));
        int mm = Integer.parseInt(m.group(2));
        String ap = m.group(3);
        if (ap != null) {
            if (hh == 12) {
                hh = 0;
            }
            if ("pm".equals(ap)) {
                hh += 12;
            }
        }
        hh += Math.max(1, hours);
        hh = hh % 24;
        int out12 = hh % 12;
        if (out12 == 0) {
            out12 = 12;
        }
        String suffix = hh < 12 ? "AM" : "PM";
        return String.format(java.util.Locale.ROOT, "%02d:%02d %s", out12, mm, suffix);
    }

    /** Posts the in-app broadcast to every player and returns the message text (reused for e-mail). */
    private static String broadcastSlotNotification(SlotModel slot) {
        String entity = COACH.equalsIgnoreCase(slot.getProviderType()) ? "coach" : "venue";
        String type = COACH.equalsIgnoreCase(slot.getProviderType()) ? "COACH SLOT OPENED" : "NEW VENUE SLOT";
        String color = COACH.equalsIgnoreCase(slot.getProviderType()) ? "#a371f7" : "#3fb950";

        String sportPart = (slot.getSport() == null || slot.getSport().trim().isEmpty())
                ? "" : " for " + slot.getSport().trim();
        String message = (slot.getProviderName() == null ? "A " + entity : slot.getProviderName())
                + " just opened a new " + slot.getDuration().toLowerCase()
                + " slot" + sportPart + " on " + slot.getDate() + " at " + slot.getTimeSlot()
                + ". Open the app to grab it before it fills up.";

        NotificationModel note = new NotificationModel(
                slot.getSlotId(),
                type,
                message,
                "Just now",
                color,
                NotificationDao.ALL_PLAYERS,
                false
        );
        // Attach an in-app "Book Now" deep action.
        boolean isCoach = COACH.equalsIgnoreCase(slot.getProviderType());
        note.setActionType(isCoach ? "COACH_SLOT" : "VENUE_SLOT");
        // Venue: jump to Explore pre-searched for the venue/sport; coach: open coaches.
        String sport = (slot.getSport() == null || slot.getSport().trim().isEmpty())
                ? "" : slot.getSport().trim();
        note.setActionRef(isCoach ? sport
                : (slot.getProviderName() == null ? sport : slot.getProviderName().trim()));

        NotificationDao.add(note);
        return message;
    }

    private static boolean notifyPlayersByEmail(SlotModel slot, String message) {
        if (!EmailApiClient.isConfigured()) {
            return false; // demo without email configured - in-app notification still works
        }
        if (message == null) {
            message = slot.getProviderName() + " opened a new slot on " + slot.getDate() + " at " + slot.getTimeSlot() + ".";
        }
        final String text = message;

        Thread t = new Thread(() -> {
            String subject = "New " + (COACH.equalsIgnoreCase(slot.getProviderType())
                    ? "coaching" : "venue") + " slot on SportSync";
            try {
                for (PlayerModel player : PlayerDao.getAll()) {
                    String to = player.getEmail();
                    if (to != null && to.contains("@")) {
                        String bookHref = "sportsync://book?type="
                                + (COACH.equalsIgnoreCase(slot.getProviderType()) ? "coach" : "venue")
                                + "&q=" + java.net.URLEncoder.encode(
                                    (slot.getProviderName() == null ? "" : slot.getProviderName()), "UTF-8");
                        String bookButton = "<div style=\"margin:20px 0;\">"
                                + "<a href=\"" + bookHref + "\""
                                + " style=\"display:inline-block;background:#238636;color:#ffffff;"
                                + "text-decoration:none;font-weight:bold;padding:13px 26px;border-radius:10px;"
                                + "font-size:15px;\">Book Now</a></div>";
                        String body = "<div style=\"font-family:Segoe UI,Arial,sans-serif;background:#0d1117;color:#c9d1d9;"
                                + "padding:28px;border-radius:14px;\">"
                                + "<h2 style=\"color:#3fb950;margin:0 0 8px 0;\">New slot available</h2>"
                                + "<p style=\"color:#c9d1d9;\">" + text + "</p>"
                                + bookButton
                                + "<p style=\"color:#8b949e;font-size:12px;margin:6px 0 0 0;\">Tap the button or open the SportSync app and go to "
                                + (COACH.equalsIgnoreCase(slot.getProviderType()) ? "Find a Coach" : "Explore Venues")
                                + " - this slot books on a first-come basis.</p>"
                                + "<p style=\"color:#8b949e;font-size:12px;margin-top:16px;\">SportSync notifications</p></div>";
                        EmailApiClient.send(to, subject, body);
                    }
                }
            } catch (Exception e) {
                System.out.println("Slot notification email failed: " + e.getMessage());
            }
        }, "slot-mail");
        t.setDaemon(true);
        t.start();
        return true;
    }

    private static String generateSlotId() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("SLT-");
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
