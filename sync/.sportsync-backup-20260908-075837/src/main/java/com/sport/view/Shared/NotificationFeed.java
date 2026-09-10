package com.sport.view.Shared;

import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.util.Recency;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The notification centre itself - shared by the player page and the coach /
 * partner / admin consoles. Everything is driven by the logged-in role/e-mail:
 *
 *  - stat cards (unread, total, actionable, category count) computed from the feed
 *  - filter chips: All / Unread / one chip per category present in the feed
 *  - search box over type + message
 *  - per card: relative time from createdAt, "Mark read" (this notification
 *    only, for this user only), "Dismiss", and the deep-link action button
 *    resolved by {@link NotificationActions}
 *  - "Mark all read" / "Clear read" for the whole feed
 *  - self-refreshing: polls the DAO every few seconds (same interval as the
 *    consoles' Live mode) and rebuilds only when the feed actually changed
 */
public class NotificationFeed extends VBox {

    private static final Map<String, String> CATEGORY_LABELS = new LinkedHashMap<>();

    static {
        CATEGORY_LABELS.put("BOOKINGS", "Bookings");
        CATEGORY_LABELS.put("WAITLIST", "Waitlist");
        CATEGORY_LABELS.put("SLOTS", "New slots");
        CATEGORY_LABELS.put("TOURNAMENTS", "Tournaments");
        CATEGORY_LABELS.put("SUPPORT", "Support");
        CATEGORY_LABELS.put("ACCOUNT", "Account & KYC");
        CATEGORY_LABELS.put("PAYMENTS", "Payments");
        CATEGORY_LABELS.put("GENERAL", "General");
    }

    private final String role;
    private final String email;
    private final String accent;
    private final Runnable onChange;

    private final VBox listBox = new VBox(14);
    private final FlowPane chips = new FlowPane(8, 8);
    private final HBox statsRow = new HBox(16);
    private final TextField search = PremiumUI.searchField("Search notifications...");
    private final Label footerStatus = PremiumUI.small("");
    private final ToggleGroup filterGroup = new ToggleGroup();

    private String filter = "ALL";
    private boolean showDismissed = false;
    private String lastSignature = "";
    private Timeline poller;

    /**
     * @param role     PLAYER / COACH / PARTNER / ADMIN
     * @param email    the logged-in user's e-mail
     * @param accent   colour used for the role's stat card
     * @param onChange called after any mark-read / dismiss so the host can refresh its bell badge (may be null)
     */
    public NotificationFeed(String role, String email, String accent, Runnable onChange) {
        this.role = role == null ? "PLAYER" : role.trim().toUpperCase(Locale.ROOT);
        this.email = email == null ? "" : email.trim();
        this.accent = accent == null ? PremiumUI.BLUE : accent;
        this.onChange = onChange;

        setSpacing(18);
        chips.setAlignment(Pos.CENTER_LEFT);
        search.setPrefWidth(280);
        search.setMaxWidth(320);
        search.textProperty().addListener((obs, was, now) -> rebuild(true));

        getChildren().addAll(statsRow, toolbar(), chips, listBox, footerStatus);
        rebuild(true);
        startPolling();

        // Stop polling when the page is replaced by another scene / page.
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                stopPolling();
            }
        });
    }

    /** Re-read the feed and rebuild the list (called by the host's Refresh / Live). */
    public void refresh() {
        rebuild(true);
    }

    /** Broad category a notification belongs to (drives the filter chips). */
    public static String categoryOf(NotificationModel n) {
        String t = n == null || n.getType() == null ? "" : n.getType().toUpperCase(Locale.ROOT);
        String a = n == null || n.getActionType() == null ? "" : n.getActionType().toUpperCase(Locale.ROOT);
        if (t.contains("WAITLIST") || t.contains("OFFER") || t.contains("MOVED UP") || t.contains("SLOT AVAILABLE")
                || t.contains("AUTO-BOOKED") || t.contains("PRICE ABOVE") || "WAITLIST".equals(a)) {
            return "WAITLIST";
        }
        if (t.contains("TOURNAMENT") || t.contains("TEAM") || t.contains("ENTRY") || "TOURNAMENT".equals(a)) {
            return "TOURNAMENTS";
        }
        if (t.contains("SUPPORT") || t.contains("TICKET") || "SUPPORT".equals(a)) {
            return "SUPPORT";
        }
        if (t.contains("KYC") || t.contains("VERIF") || t.contains("APPLICATION") || t.contains("ACCOUNT")
                || t.contains("WELCOME") || t.contains("PASSWORD") || t.contains("LISTING") || "KYC".equals(a)) {
            return "ACCOUNT";
        }
        if (t.contains("REFUND") || t.contains("PAYMENT") || t.contains("PAYOUT") || t.contains("REVENUE")
                || t.contains("EARNING") || "REVENUE".equals(a)) {
            return "PAYMENTS";
        }
        if (t.contains("SLOT") || t.contains("AVAILABILITY") || "VENUE_SLOT".equals(a) || "COACH_SLOT".equals(a)) {
            return "SLOTS";
        }
        if (t.contains("BOOK") || t.contains("SESSION") || t.contains("CANCEL") || "BOOKING".equals(a)
                || "MY_BOOKINGS".equals(a)) {
            return "BOOKINGS";
        }
        return "GENERAL";
    }

    // ------------------------------------------------------------------

    private HBox toolbar() {
        Button markAll = PremiumUI.ghostButton("Mark all read");
        markAll.setOnAction(e -> {
            NotificationDao.markAllRead(role, email);
            changed();
        });

        Button clearRead = PremiumUI.ghostButton("Clear read");
        clearRead.setTooltip(new javafx.scene.control.Tooltip("Hide every notification you have already read"));
        clearRead.setOnAction(e -> {
            NotificationDao.dismissAllRead(role, email);
            changed();
        });

        ToggleButton history = new ToggleButton("Show dismissed");
        history.setMnemonicParsing(false);
        history.setStyle(chipStyle(false, PremiumUI.MUTED));
        history.selectedProperty().addListener((obs, was, on) -> {
            showDismissed = on;
            history.setStyle(chipStyle(on, PremiumUI.MUTED));
            rebuild(true);
        });

        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getChildren().addAll(PremiumUI.title("Latest activity", 20), PremiumUI.spacer(), search, history, markAll, clearRead);
        return bar;
    }

    private ArrayList<NotificationModel> load() {
        try {
            return showDismissed ? NotificationDao.getHistoryForRole(role, email) : NotificationDao.getForRole(role, email);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static String signature(ArrayList<NotificationModel> all, String email) {
        StringBuilder sb = new StringBuilder();
        for (NotificationModel n : all) {
            sb.append(n.getId()).append(':').append(n.isReadFor(email) ? 'r' : 'u')
                    .append(n.isDismissedFor(email) ? 'd' : '-').append('|');
        }
        return sb.toString();
    }

    private void rebuild(boolean force) {
        ArrayList<NotificationModel> all = load();
        String sig = signature(all, email) + "#" + filter + "#" + showDismissed + "#" + search.getText();
        if (!force && sig.equals(lastSignature)) {
            return;
        }
        lastSignature = sig;

        int unread = 0;
        int actionable = 0;
        Map<String, Integer> perCategory = new LinkedHashMap<>();
        for (NotificationModel n : all) {
            if (!n.isReadFor(email)) {
                unread++;
            }
            if (NotificationActions.label(n) != null) {
                actionable++;
            }
            String c = categoryOf(n);
            perCategory.put(c, perCategory.getOrDefault(c, 0) + 1);
        }

        statsRow.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(unread), "Unread", accent),
                PremiumUI.statCard(String.valueOf(all.size()), showDismissed ? "Total incl. dismissed" : "In your feed", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(actionable), "With one-tap actions", "#3fb950"),
                PremiumUI.statCard(String.valueOf(perCategory.size()), "Categories", PremiumUI.PURPLE)
        );

        // Filter chips: All / Unread / each category that exists in this feed.
        chips.getChildren().clear();
        filterGroup.getToggles().clear();
        chips.getChildren().add(chip("All (" + all.size() + ")", "ALL"));
        chips.getChildren().add(chip("Unread (" + unread + ")", "UNREAD"));
        for (Map.Entry<String, String> cat : CATEGORY_LABELS.entrySet()) {
            Integer count = perCategory.get(cat.getKey());
            if (count != null && count > 0) {
                chips.getChildren().add(chip(cat.getValue() + " (" + count + ")", cat.getKey()));
            }
        }
        if (!"ALL".equals(filter) && !"UNREAD".equals(filter) && !perCategory.containsKey(filter)) {
            filter = "ALL"; // the last item of that category was dismissed
            for (javafx.scene.control.Toggle t : filterGroup.getToggles()) {
                if ("ALL".equals(t.getUserData())) {
                    t.setSelected(true);
                }
            }
        }

        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        listBox.getChildren().clear();
        int shown = 0;
        for (NotificationModel n : all) {
            if ("UNREAD".equals(filter) && n.isReadFor(email)) {
                continue;
            }
            if (!"ALL".equals(filter) && !"UNREAD".equals(filter) && !filter.equals(categoryOf(n))) {
                continue;
            }
            if (!q.isEmpty()) {
                String hay = ((n.getType() == null ? "" : n.getType()) + " " + (n.getMessage() == null ? "" : n.getMessage()))
                        .toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) {
                    continue;
                }
            }
            listBox.getChildren().add(card(n));
            shown++;
        }
        if (shown == 0) {
            Label empty = PremiumUI.subtitle(all.isEmpty()
                    ? "You're all caught up. Booking updates, waitlist offers, new slots, tournaments and support replies will show up here."
                    : "Nothing matches this filter.");
            empty.setWrapText(true);
            listBox.getChildren().add(empty);
        }
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", LiveRefresh.DEFAULT_INTERVAL_SECONDS));
        footerStatus.setText("Live feed \u2022 checks for new notifications every " + seconds + "s \u2022 "
                + shown + " shown");
    }

    private ToggleButton chip(String text, String key) {
        ToggleButton b = new ToggleButton(text);
        b.setMnemonicParsing(false);
        b.setUserData(key);
        b.setToggleGroup(filterGroup);
        boolean on = key.equals(filter);
        b.setSelected(on);
        b.setStyle(chipStyle(on, accent));
        b.selectedProperty().addListener((obs, was, sel) -> b.setStyle(chipStyle(sel, accent)));
        b.setOnAction(e -> {
            if (!b.isSelected()) {
                b.setSelected(true); // a ToggleGroup chip can't be "un-picked" - always one active filter
                return;
            }
            filter = key;
            rebuild(true);
        });
        return b;
    }

    private static String chipStyle(boolean on, String color) {
        return "-fx-background-color: " + (on ? color : "#161b22") + ";"
                + "-fx-text-fill: " + (on ? "white" : "#c9d1d9") + ";"
                + "-fx-border-color: " + (on ? color : "#30363d") + ";"
                + "-fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-font-weight: bold;"
                + "-fx-padding: 6 12; -fx-background-radius: 999px; -fx-border-radius: 999px; -fx-cursor: hand;";
    }

    private VBox card(NotificationModel n) {
        boolean read = n.isReadFor(email);
        boolean dismissed = n.isDismissedFor(email);
        String color = n.getColor() == null || n.getColor().trim().isEmpty() ? PremiumUI.BLUE : n.getColor();

        VBox card = PremiumUI.card();
        if (read) {
            card.setStyle(card.getStyle() + " -fx-opacity: 0.78;");
        }
        if (!read) {
            card.setStyle(card.getStyle() + " -fx-border-color: " + color + ";");
        }

        HBox row = new HBox(14);
        row.setAlignment(Pos.TOP_LEFT);

        Label dot = new Label(read ? "\u25CB" : "\u25CF");
        dot.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        dot.setStyle("-fx-text-fill: " + color + ";");
        dot.setMinWidth(Region.USE_PREF_SIZE);

        VBox text = new VBox(6);
        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        Label header = new Label(n.getType() == null || n.getType().isBlank() ? "UPDATE" : n.getType().toUpperCase(Locale.ROOT));
        header.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        head.getChildren().add(header);
        head.getChildren().add(PremiumUI.badge(CATEGORY_LABELS.getOrDefault(categoryOf(n), "General").toUpperCase(Locale.ROOT), PremiumUI.MUTED));
        if (!read) {
            head.getChildren().add(PremiumUI.badge("NEW", color));
        }
        if (dismissed) {
            head.getChildren().add(PremiumUI.badge("DISMISSED", PremiumUI.MUTED));
        }

        Label msg = PremiumUI.subtitle(n.getMessage() == null ? "" : n.getMessage());
        msg.setWrapText(true);

        String when = Recency.ago(n.getCreatedAt());
        if (when.isEmpty()) {
            when = n.getTimeLabel() == null ? "" : n.getTimeLabel();
        }
        Label timestamp = PremiumUI.small(when + (n.isPersonal() ? "  \u2022  for you" : "  \u2022  " + audienceLabel(n.getAudience())));

        text.getChildren().addAll(head, msg, timestamp);
        HBox.setHgrow(text, Priority.ALWAYS);

        // Actions: deep-link first (primary), then mark read / dismiss.
        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setMinWidth(Region.USE_PREF_SIZE);

        String actionLabel = NotificationActions.label(n);
        if (actionLabel != null) {
            Button go = PremiumUI.primaryButton(actionLabel + " \u2192");
            go.setStyle("-fx-background-color:" + (isDanger(color) ? "#21262d" : "#238636") + ";-fx-text-fill:white;-fx-font-weight:bold;"
                    + "-fx-background-radius:9px;-fx-padding:8 16;-fx-cursor:hand;"
                    + (isDanger(color) ? "-fx-border-color:#30363d;-fx-border-radius:9px;" : ""));
            go.setOnAction(e -> NotificationActions.open(n));
            actions.getChildren().add(go);
        }

        if (!read) {
            Button mark = PremiumUI.ghostButton("Mark read");
            mark.setOnAction(e -> {
                NotificationDao.markRead(n.getId(), email);
                changed();
            });
            actions.getChildren().add(mark);
        }
        if (!dismissed) {
            Button dismiss = PremiumUI.ghostButton("\u2715");
            dismiss.setTooltip(new javafx.scene.control.Tooltip("Dismiss this notification"));
            dismiss.setOnAction(e -> {
                NotificationDao.dismiss(n.getId(), email);
                changed();
            });
            actions.getChildren().add(dismiss);
        }

        row.getChildren().addAll(dot, text, actions);
        card.getChildren().add(row);
        return card;
    }

    private static boolean isDanger(String color) {
        String c = color == null ? "" : color.toLowerCase(Locale.ROOT);
        return c.equals("#f85149") || c.equals("#da3633") || c.equals("#8b949e");
    }

    private static String audienceLabel(String audience) {
        String a = audience == null ? "" : audience.trim().toUpperCase(Locale.ROOT);
        switch (a) {
            case NotificationDao.ALL_PLAYERS: return "all players";
            case NotificationDao.ALL_COACHES: return "all coaches";
            case NotificationDao.ALL_PARTNERS: return "all partners";
            case NotificationDao.ALL_ADMINS: return "admins";
            case NotificationDao.ALL_ROLES: return "everyone";
            default: return "broadcast";
        }
    }

    private void changed() {
        rebuild(true);
        if (onChange != null) {
            try {
                onChange.run();
            } catch (Exception ignore) {
            }
        }
    }

    // ---- live polling ---------------------------------------------------

    private void startPolling() {
        stopPolling();
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", LiveRefresh.DEFAULT_INTERVAL_SECONDS));
        poller = new Timeline(new KeyFrame(Duration.seconds(seconds), e -> {
            if (getScene() == null) {
                stopPolling();
                return;
            }
            if (!AppSession.isLoggedIn() || !email.equalsIgnoreCase(AppSession.getEmail() == null ? "" : AppSession.getEmail())) {
                stopPolling();
                return;
            }
            javafx.scene.Node focus = getScene().getFocusOwner();
            if (focus == search && search.getText() != null && !search.getText().isEmpty()) {
                return; // don't rebuild under the user's cursor
            }
            boolean before = lastSignature.isEmpty();
            String prev = lastSignature;
            rebuild(false);
            if (!before && !prev.equals(lastSignature) && onChange != null) {
                onChange.run();
            }
        }));
        poller.setCycleCount(Animation.INDEFINITE);
        poller.play();
    }

    private void stopPolling() {
        if (poller != null) {
            poller.stop();
            poller = null;
        }
    }

    /** Small helper for compact "latest N" previews (dashboard cards). */
    public static ArrayList<NotificationModel> latest(String role, String email, int max) {
        ArrayList<NotificationModel> out = new ArrayList<>();
        try {
            for (NotificationModel n : NotificationDao.getForRole(role, email)) {
                if (out.size() >= max) {
                    break;
                }
                out.add(n);
            }
        } catch (Exception ignore) {
        }
        return out;
    }

    /** Padding helper for hosts that embed the feed in a page. */
    public NotificationFeed padded() {
        setPadding(new Insets(0));
        return this;
    }
}
