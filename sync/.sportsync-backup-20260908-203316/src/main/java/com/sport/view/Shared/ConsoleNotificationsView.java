package com.sport.view.Shared;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Role-aware notification center embedded inside the Coach, Partner and Admin
 * consoles (it drops into the console page holder). The list is the shared
 * {@link NotificationFeed}, so a coach gets "Open Session Center" on a new
 * session, a partner "Open Bookings" / "View Demand", an admin "Open Ticket" /
 * "Open Verification Desk" - every card marks itself read individually and can
 * be dismissed, and the feed keeps polling for new items while it is open.
 */
public class ConsoleNotificationsView extends VBox {

    private final String role;
    private final String accent;
    private final NotificationFeed feed;

    public ConsoleNotificationsView(String role) {
        this(role, null);
    }

    /** @param onChange invoked whenever the unread count may have changed (hosts refresh their bell). */
    public ConsoleNotificationsView(String role, Runnable onChange) {
        this.role = role == null ? "COACH" : role.toUpperCase();
        this.accent = "PARTNER".equals(this.role) ? "#d29922"
                : "ADMIN".equals(this.role) ? "#3fb950" : "#a371f7";

        setSpacing(22);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        feed = new NotificationFeed(this.role, AppSession.getEmail(), accent, onChange);
        getChildren().addAll(header(), feed);
    }

    /** Re-reads the feed (called by the console's Refresh / Live re-render). */
    public void refresh() {
        feed.refresh();
    }

    private VBox header() {
        String who = "PARTNER".equals(role) ? "Partner" : "ADMIN".equals(role) ? "Admin" : "Coach";
        String what = "PARTNER".equals(role)
                ? "New bookings and cancellations at your venues, waitlist demand, slot broadcasts, tournament entries, "
                        + "support replies and your application status - each with a one-tap action."
                : "ADMIN".equals(role)
                ? "New KYC applications, support tickets, cancellations that need refunds, tournaments and platform "
                        + "activity from every console - each with a one-tap action."
                : "New session bookings and cancellations, waitlist demand for your hours, tournaments, support replies "
                        + "and your KYC status - each with a one-tap action.";

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge(who.toUpperCase() + " WORKSPACE", accent),
                PremiumUI.badge("LIVE", "#3fb950"),
                PremiumUI.badge("ONE-TAP ACTIONS", PremiumUI.PURPLE)
        );

        Label title = PremiumUI.title("Notification Center", 30);
        Label subtitle = PremiumUI.subtitle(what);
        subtitle.setWrapText(true);

        VBox box = new VBox(10);
        box.getChildren().addAll(badges, title, subtitle);
        return box;
    }
}
