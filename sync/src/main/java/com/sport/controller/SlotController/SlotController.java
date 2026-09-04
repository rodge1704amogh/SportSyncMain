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

    /** Standard bookable start-hour grid offered when a provider publishes slots. */
    public static final String[] STANDARD_TIMES = {
            "06:00 AM", "07:00 AM", "08:00 AM", "09:00 AM", "12:00 PM",
            "05:00 PM", "06:00 PM", "07:00 PM", "08:00 PM", "09:00 PM"
    };

    /** How many standard hours a provider can still publish on the given day. */
    public static int openHourCount(String providerType, String providerName, java.time.LocalDate date) {
        int n = 0;
        for (String t : STANDARD_TIMES) {
            if (isHourPublishable(providerType, providerName, date, t)) {
                n++;
            }
        }
        return n;
    }

    /** The standard hours a provider can still publish on the given day. */
    public static ArrayList<String> openHoursForDate(String providerType, String providerName, java.time.LocalDate date) {
        ArrayList<String> out = new ArrayList<>();
        for (String t : STANDARD_TIMES) {
            if (isHourPublishable(providerType, providerName, date, t)) {
                out.add(t);
            }
        }
        return out;
    }

    /** True when the provider can still publish this standard hour on the given day. */
    public static boolean isHourPublishable(String providerType, String providerName,
                                            java.time.LocalDate date, String startTime) {
        if (date == null || startTime == null || date.isBefore(java.time.LocalDate.now())) {
            return false;
        }
        if (isStartTimeInPast(startTime, date)) {
            return false;
        }
        String dateStr = date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        return slotConflict(providerType, providerName, dateStr, startTime) == null;
    }

    /**
     * Publishes a new slot for a partner (venue) or coach and notifies every player
     * via the in-app notification center (and email when configured).
     *
     * @return the created SlotModel
     */
    public static SlotModel addSlot(String providerType, String providerName,
                                    String date, String timeSlot, String duration, String sport) {

        String slotId = generateSlotId();
        String addedAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        SlotModel slot = new SlotModel(
                slotId,
                providerType,
                providerName,
                date,
                timeSlot,
                duration,
                sport,
                addedAt
        );

        SlotDao.add(slot);

        broadcastSlotNotification(slot);

        return slot;
    }

    public static ArrayList<SlotModel> getAllSlots() {
        return SlotDao.getAll();
    }

    public static ArrayList<SlotModel> getSlotsForProvider(String providerType, String providerName) {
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
        for (SlotModel s : SlotDao.getAll()) {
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
        for (SlotModel s : SlotDao.getAll()) {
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
        for (SlotModel s : getSlotsForProvider(providerType, providerName)) {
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
     * Resolves a free-form slot date to a unique, year-aware "yyyy-MM-dd" key.
     * Venue date chips carry no year ("Fri, 04 Sep", "Today • Fri, 04 Sep")
     * while coach/partner slot dates carry a full year ("Fri, 04 Sep 2026").
     * A year parsed from the raw text wins; otherwise the current year is
     * assumed, rolling into next year when that day+month has already passed
     * (covers the December -> January chip window).
     */
    public static String dateKeyForSlot(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        int year = -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b(20\\d{2})\\b").matcher(raw);
        if (m.find()) {
            year = Integer.parseInt(m.group(1));
        }
        String dm = dayMonthKey(raw);
        if (dm.isEmpty()) {
            return raw.trim();
        }
        try {
            String[] p = dm.split(" ");
            int day = Integer.parseInt(p[0]);
            int month = java.time.Month.valueOf(p[1].toUpperCase(java.util.Locale.ROOT)).getValue();
            int y = year > 0 ? year : java.time.LocalDate.now().getYear();
            java.time.LocalDate d = java.time.LocalDate.of(y, month, day);
            if (year <= 0 && d.isBefore(java.time.LocalDate.now())) {
                d = java.time.LocalDate.of(y + 1, month, day);
            }
            return d.toString();
        } catch (Exception e) {
            return dm;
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

    private static void broadcastSlotNotification(SlotModel slot) {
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

        notifyPlayersByEmail(slot, message);
    }

    private static void notifyPlayersByEmail(SlotModel slot, String message) {
        if (!EmailApiClient.isConfigured()) {
            return; // demo without email configured - in-app notification still works
        }

        new Thread(() -> {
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
                                + "<p style=\"color:#c9d1d9;\">" + message + "</p>"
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
        }).start();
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
