package com.sport.view.Shared;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.SlotController.SlotController;
import com.sport.controller.SupportController.SupportController;
import com.sport.controller.TournamentController.TournamentController;
import com.sport.controller.VerificationController.VerificationController;
import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.PlayerDao.FirebaseService;
import com.sport.dao.VenueDao.VenueDao;
import com.sport.dao.VenueDao.VenueFirestoreDao;
import com.sport.dao.WaitlistDao.WaitlistDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.model.SupportModel.SupportModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.VenueModel.VenueModel;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.model.WaitlistModel.WaitlistModel;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Top-bar control for the coach / partner consoles: a manual <b>Refresh</b>
 * button plus a <b>Live</b> switch.
 *
 * <ul>
 *   <li><b>Refresh</b> re-runs the console's page factory, so the current page
 *       is rebuilt from the controllers/DAOs (local store + Firestore when
 *       connected). Nothing is cached in the views, so a rebuild always shows
 *       the current data.</li>
 *   <li><b>Live</b> polls a cheap fingerprint of every data source the console
 *       renders (bookings, slots, waitlists, notifications, tournaments,
 *       tickets, verification requests, venue catalog). The fingerprint is
 *       computed on a background thread; only when it differs from the last one
 *       is the page rebuilt on the FX thread, so an idle console never flickers
 *       and a typing user is not interrupted for nothing.</li>
 * </ul>
 *
 * The control belongs to one login: it stops itself when the console scene
 * goes away, when {@link AppSession} changes (logout / other user) or when
 * {@link #stop()} is called. Poll interval is 5 s by default and can be tuned
 * with {@code -Dsportsync.live.seconds=N}.
 */
public final class LiveRefresh {

    /** Poll interval in seconds ({@code -Dsportsync.live.seconds}). */
    public static final int DEFAULT_INTERVAL_SECONDS = 5;

    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sportsync-live-refresh");
        t.setDaemon(true);
        return t;
    });

    private final Runnable rerender;
    private final String ownerRole;
    private final String ownerEmail;

    private final Button refreshButton;
    private final ToggleButton liveToggle;
    private final Label status;
    private final HBox node;

    private Timeline poller;
    private String lastFingerprint;
    private final AtomicBoolean checking = new AtomicBoolean(false);
    private volatile boolean stopped = false;
    private int consecutiveFailures = 0;

    /**
     * @param rerender rebuilds the console's current page (called on the FX thread)
     */
    public LiveRefresh(Runnable rerender) {
        this.rerender = rerender;
        this.ownerRole = AppSession.getRole() == null ? "" : AppSession.getRole();
        this.ownerEmail = AppSession.getEmail() == null ? "" : AppSession.getEmail();

        refreshButton = new Button("\u21BB  Refresh");
        refreshButton.setMnemonicParsing(false);
        refreshButton.setTooltip(new Tooltip("Reload this page from the latest data"));
        refreshButton.setStyle(buttonStyle(false));
        refreshButton.setOnAction(e -> refreshNow());

        liveToggle = new ToggleButton("\u25CF Live");
        liveToggle.setMnemonicParsing(false);
        liveToggle.setTooltip(new Tooltip("Auto-refresh this page whenever the data changes"));
        liveToggle.setStyle(toggleStyle(false));
        liveToggle.selectedProperty().addListener((obs, was, on) -> {
            liveToggle.setStyle(toggleStyle(on));
            if (on) {
                startPolling();
            } else {
                stopPolling();
                setStatus("Live off", PremiumUI.MUTED);
            }
        });

        status = PremiumUI.small("");
        status.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

        node = new HBox(8, refreshButton, liveToggle, status);
        node.setAlignment(Pos.CENTER_LEFT);

        // Stop automatically when the console is replaced by another scene.
        node.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                stop();
            }
        });
    }

    /** The bar fragment to place in the console's top bar. */
    public HBox getNode() {
        return node;
    }

    public Button getRefreshButton() {
        return refreshButton;
    }

    public ToggleButton getLiveToggle() {
        return liveToggle;
    }

    public boolean isLive() {
        return liveToggle.isSelected();
    }

    /** Programmatic switch (used by tests and by the sidebar shortcut). */
    public void setLive(boolean on) {
        liveToggle.setSelected(on);
    }

    /** Lets a host show its own status text (e.g. "Updated 10:02:11 AM" after a page rebuild). */
    public void showStatus(String text, String color) {
        setStatus(text == null ? "" : text, color == null ? PremiumUI.MUTED : color);
    }

    private boolean compact = false;

    /**
     * Narrow-bar variant (player navbar): icon-only Refresh, "Live" toggle, and the
     * status text lives in the toggle's tooltip instead of a label. Buttons never
     * truncate; the bar's search field absorbs the shrink instead.
     */
    public LiveRefresh compact() {
        compact = true;
        refreshButton.setText("\u21BB");
        refreshButton.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        liveToggle.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        status.setManaged(false);
        status.setVisible(false);
        node.setSpacing(6);
        return this;
    }

    // ------------------------------------------------------------------
    //  Manual refresh
    // ------------------------------------------------------------------

    /** Rebuilds the current page immediately and remembers the data fingerprint. */
    public void refreshNow() {
        if (stopped || !sessionStillOwner()) {
            stop();
            return;
        }
        spin();
        rerender.run();
        final String source = FirebaseService.isAvailable() ? "cloud" : "local";
        setStatus("Updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")) + " \u2022 " + source,
                PremiumUI.GREEN);
        // Take the fingerprint after the rebuild so Live doesn't immediately re-render the same data.
        POOL.submit(() -> {
            String fp = fingerprint();
            Platform.runLater(() -> lastFingerprint = fp);
        });
    }

    // ------------------------------------------------------------------
    //  Live polling
    // ------------------------------------------------------------------

    private void startPolling() {
        if (stopped) {
            return;
        }
        stopPolling();
        int seconds = Integer.getInteger("sportsync.live.seconds", DEFAULT_INTERVAL_SECONDS);
        if (seconds < 1) {
            seconds = 1;
        }
        setStatus("Live \u2022 every " + seconds + "s", PremiumUI.GREEN);
        poller = new Timeline(new KeyFrame(Duration.seconds(seconds), e -> tick()));
        poller.setCycleCount(Animation.INDEFINITE);
        poller.play();
        tick(); // first comparison right away
    }

    private void stopPolling() {
        if (poller != null) {
            poller.stop();
            poller = null;
        }
    }

    /** One poll: fingerprint off the FX thread, re-render on it only when something changed. */
    void tick() {
        if (stopped || !sessionStillOwner()) {
            stop();
            return;
        }
        if (!checking.compareAndSet(false, true)) {
            return; // previous check still running (slow cloud round-trip)
        }
        POOL.submit(() -> {
            String fp;
            try {
                fp = fingerprint();
            } catch (Throwable t) {
                fp = null;
            } finally {
                checking.set(false);
            }
            final String current = fp;
            Platform.runLater(() -> {
                if (stopped || !liveToggle.isSelected()) {
                    return;
                }
                if (current == null) {
                    // A transient read failure (cloud hiccup, list mutated mid-copy): retry next tick,
                    // only complain when it keeps happening.
                    if (++consecutiveFailures >= 3) {
                        setStatus("Live \u2022 data source unreachable, retrying", PremiumUI.GOLD);
                    }
                    return;
                }
                consecutiveFailures = 0;
                if (lastFingerprint == null) {
                    lastFingerprint = current; // baseline for the page that is already showing
                    return;
                }
                if (!current.equals(lastFingerprint)) {
                    if (!sessionStillOwner()) {
                        stop();
                        return;
                    }
                    if (userIsTyping()) {
                        // Don't wipe a half-filled form; the change is picked up on a later tick.
                        setStatus("Live \u2022 new data waiting (paused while you type)", PremiumUI.GOLD);
                        return;
                    }
                    lastFingerprint = current;
                    spin();
                    rerender.run();
                    setStatus("Live \u2022 updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")),
                            PremiumUI.GREEN);
                }
            });
        });
    }

    /** Stops polling for good (logout, scene change, console disposed). */
    public void stop() {
        stopped = true;
        stopPolling();
    }

    /** True while the keyboard focus sits in a text input that already has content. */
    private boolean userIsTyping() {
        javafx.scene.Scene scene = node.getScene();
        if (scene == null) {
            return false;
        }
        javafx.scene.Node focus = scene.getFocusOwner();
        if (focus instanceof javafx.scene.control.TextInputControl) {
            String text = ((javafx.scene.control.TextInputControl) focus).getText();
            return text != null && !text.trim().isEmpty();
        }
        return false;
    }

    private boolean sessionStillOwner() {
        return AppSession.isLoggedIn()
                && ownerRole.equalsIgnoreCase(AppSession.getRole() == null ? "" : AppSession.getRole())
                && ownerEmail.equalsIgnoreCase(AppSession.getEmail() == null ? "" : AppSession.getEmail());
    }

    // ------------------------------------------------------------------
    //  Fingerprint of everything the consoles render
    // ------------------------------------------------------------------

    /**
     * A compact, order-independent digest of the data behind the coach and
     * partner consoles. Cheap to compute (one pass over each list, no I/O
     * beyond what the DAOs already do) and stable while nothing changes.
     */
    public static String fingerprint() {
        StringBuilder sb = new StringBuilder(256);
        long h;

        h = 17;
        int n = 0;
        for (BookingModel b : safe(BookingController.getAllBookings())) {
            if (b == null) {
                continue;
            }
            n++;
            h = mix(h, b.getBookingId(), b.getStatus(), b.getPaymentStatus(), b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
        }
        sb.append("B").append(n).append(':').append(h);

        h = 17;
        n = 0;
        for (SlotModel s : safe(SlotController.getActiveSlots())) { // expired hours drop out on their own
            if (s == null) {
                continue;
            }
            n++;
            h = mix(h, s.getSlotId(), s.getProviderName(), s.getDate(), s.getTimeSlot(), s.getDuration());
        }
        sb.append("|S").append(n).append(':').append(h);

        h = 17;
        n = 0;
        for (WaitlistModel w : safe(WaitlistDao.getAll())) {
            if (w == null) {
                continue;
            }
            n++;
            h = mix(h, w.getId(), w.getStatus(), String.valueOf(w.getPosition()), w.getBookingId());
        }
        sb.append("|W").append(n).append(':').append(h);

        h = 17;
        n = 0;
        String role = AppSession.getRole();
        String email = AppSession.getEmail();
        for (NotificationModel m : safe(NotificationDao.getForRole(role == null ? "" : role, email == null ? "" : email))) {
            if (m == null) {
                continue;
            }
            n++;
            h = mix(h, m.getId(), m.getMessage(), String.valueOf(m.isReadFor(email)), String.valueOf(m.getCreatedAt()));
        }
        sb.append("|N").append(n).append(':').append(h);

        h = 17;
        n = 0;
        for (TournamentModel t : safe(TournamentController.getAllTournaments())) {
            if (t == null) {
                continue;
            }
            n++;
            h = mix(h, t.getTournamentId(), t.getStatus(), t.getDate(), t.getSlot(), t.getEndDate(), t.getRegistrationDeadline());
        }
        sb.append("|T").append(n).append(':').append(h).append('@').append(java.time.LocalDate.now()); // day roll-over closes entries

        h = 17;
        n = 0;
        for (com.sport.model.TournamentModel.TournamentRegistrationModel r
                : safe(com.sport.dao.TournamentDao.TournamentRegistrationDao.getAll())) {
            if (r == null) {
                continue;
            }
            n++;
            h = mix(h, r.getRegistrationId(), r.getStatus(), r.getTournamentId());
        }
        sb.append("|R").append(n).append(':').append(h);

        h = 17;
        n = 0;
        for (SupportModel t : safe(SupportController.getAllTickets())) {
            if (t == null) {
                continue;
            }
            n++;
            h = mix(h, t.getTicketId(), t.getStatus());
        }
        sb.append("|H").append(n).append(':').append(h);

        h = 17;
        n = 0;
        for (VerificationModel v : safe(VerificationController.getAllRequests())) {
            if (v == null) {
                continue;
            }
            n++;
            h = mix(h, v.getEmail(), v.getStatus(), v.getChangesRequestedAt(), v.getSubmittedAt());
        }
        sb.append("|V").append(n).append(':').append(h);

        // Venue catalog: read the store directly (VenueController.getAllVenues()
        // also runs the business->catalog sync, which is too heavy for a poll).
        h = 17;
        n = 0;
        List<VenueModel> venues = VenueFirestoreDao.isAvailable() ? VenueFirestoreDao.getAll() : VenueDao.getAll();
        for (VenueModel v : safe(venues)) {
            if (v == null) {
                continue;
            }
            n++;
            h = mix(h, v.getName(), String.valueOf(v.getPrice()), v.getStatus(), v.getArea());
        }
        sb.append("|C").append(n).append(':').append(h);

        return sb.toString();
    }

    private static <T> List<T> safe(List<T> list) {
        return list == null ? java.util.Collections.emptyList() : new java.util.ArrayList<>(list);
    }

    /** Order-independent combine: each record contributes its own hash, summed. */
    private static long mix(long acc, String... parts) {
        long rec = 1125899906842597L;
        for (String p : parts) {
            rec = 31 * rec + (p == null ? 0 : p.hashCode());
        }
        return acc + rec * 0x9E3779B97F4A7C15L;
    }

    // ------------------------------------------------------------------
    //  Visuals
    // ------------------------------------------------------------------

    private void spin() {
        RotateTransition rt = new RotateTransition(Duration.millis(420), refreshButton);
        rt.setByAngle(360);
        rt.play();
    }

    private void setStatus(String text, String color) {
        status.setText(text);
        status.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");
        if (compact) {
            String tip = text == null || text.trim().isEmpty()
                    ? "Auto-refresh this page whenever the data changes" : text;
            liveToggle.setTooltip(new Tooltip(tip));
        }
    }

    private static String buttonStyle(boolean hot) {
        return "-fx-background-color: " + (hot ? "#1f6feb" : "#21262d") + ";"
                + "-fx-text-fill: " + (hot ? "white" : "#c9d1d9") + ";"
                + "-fx-border-color: #30363d;"
                + "-fx-font-family: 'Segoe UI';"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 14;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-radius: 10px;"
                + "-fx-cursor: hand;";
    }

    private static String toggleStyle(boolean on) {
        return "-fx-background-color: " + (on ? "#1a3a2a" : "#21262d") + ";"
                + "-fx-text-fill: " + (on ? PremiumUI.GREEN : "#8b949e") + ";"
                + "-fx-border-color: " + (on ? PremiumUI.GREEN : "#30363d") + ";"
                + "-fx-font-family: 'Segoe UI';"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 14;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-radius: 10px;"
                + "-fx-cursor: hand;";
    }
}
