package com.sport.view.Shared;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Remembers how to rebuild the player page that is currently on screen, so the
 * navbar's "Refresh" button and "Live" toggle (the same controls the coach and
 * partner consoles have) can re-run it from fresh data.
 *
 * Usage inside a page's {@code run()} - before the navbar is built:
 * <pre>
 *   PageRegistry.showing(() -> new ExploreView(query).run());          // display page
 *   PageRegistry.showing(() -> new ProfileView().run(), false);        // form page: Refresh only, Live paused
 * </pre>
 * {@link com.sport.view.Homepage.Homepage#show} commits the registration; a page
 * that never registers (e.g. the payment page) simply shows no controls.
 */
public final class PageRegistry {

    private static Runnable pendingFactory;
    private static boolean pendingLiveSafe;
    private static boolean pending;

    private static Runnable current;
    private static boolean currentLiveSafe;

    private static boolean liveWanted;
    private static String liveOwner = "";
    private static String lastUpdated;
    private static long lastUpdatedAt;

    private PageRegistry() {
    }

    /** Register the factory that rebuilds the page about to be shown (Live allowed). */
    public static void showing(Runnable factory) {
        showing(factory, true);
    }

    /** @param liveSafe false for pages with forms - Refresh stays available, Live is paused there. */
    public static void showing(Runnable factory, boolean liveSafe) {
        pendingFactory = factory;
        pendingLiveSafe = liveSafe;
        pending = factory != null;
    }

    /** True between a page's {@link #showing} call and the scene swap (the navbar is built in between). */
    public static boolean isPending() {
        return pending;
    }

    public static boolean isPendingLiveSafe() {
        return pending && pendingLiveSafe;
    }

    /** Called by Homepage.show: commits the pending registration or forgets the previous page. */
    public static void onShow() {
        if (pending) {
            current = pendingFactory;
            currentLiveSafe = pendingLiveSafe;
        } else {
            current = null;
            currentLiveSafe = false;
        }
        pending = false;
        pendingFactory = null;
    }

    public static boolean hasCurrent() {
        return current != null;
    }

    public static boolean isCurrentLiveSafe() {
        return current != null && currentLiveSafe;
    }

    /** Rebuilds the current page from fresh data (no-op when nothing is registered). */
    public static void rerunCurrent() {
        Runnable factory = current;
        if (factory == null) {
            return;
        }
        lastUpdated = "Updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
        lastUpdatedAt = System.currentTimeMillis();
        try {
            factory.run();
        } catch (Exception e) {
            System.out.println("Page refresh failed: " + e.getMessage());
        }
    }

    /** "Updated hh:mm:ss" if a refresh happened in the last {@code withinMs}, else null. */
    public static String recentUpdateLabel(long withinMs) {
        if (lastUpdated == null || System.currentTimeMillis() - lastUpdatedAt > withinMs) {
            return null;
        }
        return lastUpdated;
    }

    /** Live preference survives navigation between player pages (per logged-in user). */
    public static boolean isLiveWanted() {
        String who = AppSession.getEmail() == null ? "" : AppSession.getEmail();
        return liveWanted && liveOwner.equalsIgnoreCase(who);
    }

    public static void setLiveWanted(boolean on) {
        liveWanted = on;
        liveOwner = AppSession.getEmail() == null ? "" : AppSession.getEmail();
    }
}
