package com.sport.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * Newest-first ordering for every list the app shows.
 *
 * <p>The DAOs return records in insertion order (oldest first). Every list
 * screen wants the opposite, so this helper sorts by the record's timestamp
 * string when it has one (bookedAt / createdAt / submittedAt / addedAt, all
 * written as {@code dd MMM yyyy, hh:mm a}), and falls back to "later in the
 * list = newer" when a stamp is missing or unparseable. For models without a
 * timestamp (players, coaches, partners, venues) the auto-increment id is used.
 * Sorting is stable and never throws - a bad date simply sorts as old.
 */
public final class Recency {

    private static final DateTimeFormatter[] DATE_TIME = {
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH),
    };
    private static final DateTimeFormatter[] DATE_ONLY = {
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH),
    };

    private Recency() {
    }

    /** Epoch millis for a stored timestamp string, or -1 when it cannot be read. */
    public static long toEpochMillis(String stamp) {
        if (stamp == null) {
            return -1L;
        }
        String s = stamp.trim();
        if (s.isEmpty()) {
            return -1L;
        }
        // Normalise "am"/"pm" and narrow no-break spaces some JDKs emit before AM/PM.
        s = s.replace('\u202f', ' ').replace('\u00a0', ' ').replaceAll("\\s+", " ");
        if (s.matches("\\d{10,}")) {                       // raw epoch (seconds or millis)
            long v = Long.parseLong(s);
            return v < 100000000000L ? v * 1000L : v;
        }
        String upper = s.replaceAll("(?i)\\b(am|pm)$", "").trim()
                + (s.toLowerCase(Locale.ENGLISH).endsWith("am") ? " AM"
                : s.toLowerCase(Locale.ENGLISH).endsWith("pm") ? " PM" : "");
        for (DateTimeFormatter f : DATE_TIME) {
            try {
                return LocalDateTime.parse(upper, f).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            } catch (Exception ignored) {
                // try next pattern
            }
        }
        for (DateTimeFormatter f : DATE_ONLY) {
            try {
                return LocalDate.parse(upper, f).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
            } catch (Exception ignored) {
                // try next pattern
            }
        }
        return -1L;
    }

    /**
     * Copy of {@code items} ordered newest first by the timestamp returned by
     * {@code stampOf}; records without a readable stamp keep their relative
     * order and come after the stamped ones.
     */
    public static <T> ArrayList<T> newestFirst(List<T> items, Function<T, String> stampOf) {
        ArrayList<T> out = new ArrayList<>();
        if (items == null) {
            return out;
        }
        ArrayList<Keyed<T>> keyed = new ArrayList<>();
        int index = 0;
        for (T item : items) {
            if (item == null) {
                continue;
            }
            long ts;
            try {
                ts = toEpochMillis(stampOf.apply(item));
            } catch (Exception e) {
                ts = -1L;
            }
            keyed.add(new Keyed<>(item, ts, index++));
        }
        // Stable sort: newer stamp first; equal / missing stamps keep the DAO's
        // own order (the local stores already prepend new records, Firestore
        // returns them in document order), so same-minute records never flip.
        keyed.sort((a, b) -> Long.compare(b.ts, a.ts));
        for (Keyed<T> k : keyed) {
            out.add(k.item);
        }
        return out;
    }

    /** Copy of {@code items} ordered by numeric id, highest (newest) first. */
    public static <T> ArrayList<T> newestFirstById(List<T> items, ToIntFunction<T> idOf) {
        ArrayList<T> out = new ArrayList<>();
        if (items == null) {
            return out;
        }
        for (T item : items) {
            if (item != null) {
                out.add(item);
            }
        }
        out.sort((a, b) -> Integer.compare(safeId(idOf, b), safeId(idOf, a)));
        return out;
    }

    /** Copy of {@code items} in reverse insertion order (latest appended first). */
    public static <T> ArrayList<T> latestInsertedFirst(List<T> items) {
        ArrayList<T> out = new ArrayList<>();
        if (items == null) {
            return out;
        }
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i) != null) {
                out.add(items.get(i));
            }
        }
        return out;
    }

    /**
     * Human relative time for an epoch-millis stamp: "Just now", "5 min ago",
     * "3 h ago", "Yesterday", "4 days ago", then the calendar date. Never throws.
     */
    public static String ago(long epochMillis) {
        if (epochMillis <= 0) {
            return "";
        }
        long diff = System.currentTimeMillis() - epochMillis;
        if (diff < 0) {
            diff = 0;
        }
        long minutes = diff / 60000L;
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + " min ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        }
        long days = hours / 24;
        if (days == 1) {
            return "Yesterday";
        }
        if (days < 7) {
            return days + " days ago";
        }
        return java.time.Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
    }

    /** First {@code max} elements of a list (never throws on short lists). */
    public static <T> List<T> head(List<T> items, int max) {
        if (items == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(items.subList(0, Math.max(0, Math.min(max, items.size()))));
    }

    private static <T> int safeId(ToIntFunction<T> idOf, T item) {
        try {
            return idOf.applyAsInt(item);
        } catch (Exception e) {
            return Integer.MIN_VALUE;
        }
    }

    private static final class Keyed<T> {
        final T item;
        final long ts;
        final int index;

        Keyed(T item, long ts, int index) {
            this.item = item;
            this.ts = ts;
            this.index = index;
        }
    }
}
