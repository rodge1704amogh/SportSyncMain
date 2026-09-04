package com.sport.view.Shared;

import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.NotificationModel.NotificationModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

/**
 * Role-aware notification center embedded inside the Coach and Partner consoles
 * (not a full page — it drops into the console page holder). Shows the same feed
 * the player sees, filtered to the logged-in role: new slots, new tournaments, etc.
 */
public class ConsoleNotificationsView extends VBox {

    private final String role;
    private final String accent;
    private VBox listBox;
    private Label statUnread;

    private Runnable onAfterRead;

    public ConsoleNotificationsView(String role) {
        this(role, null);
    }

    public ConsoleNotificationsView(String role, Runnable onAfterRead) {
        this.onAfterRead = onAfterRead;
        this.role = role == null ? "COACH" : role.toUpperCase();
        this.accent = "PARTNER".equals(this.role) ? "#d29922" : "#a371f7";

        setSpacing(22);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().addAll(header(), stats(), listSection());
        refresh();
    }

    private VBox header() {
        String who = "PARTNER".equals(role) ? "Partner" : "Coach";

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge(who.toUpperCase() + " WORKSPACE", accent),
                PremiumUI.badge("LIVE NETWORK ALERTS", PremiumUI.PURPLE)
        );

        Label title = PremiumUI.title("Notification Center", 30);
        Label subtitle = PremiumUI.subtitle(
                "New venue & coach slots and freshly organized tournaments from across SportSync land here instantly.");

        VBox box = new VBox(10);
        box.getChildren().addAll(badges, title, subtitle);
        return box;
    }

    private HBox stats() {
        statUnread = new Label();
        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                unreadCard(),
                PremiumUI.statCard("Live", "Slot & tournament alerts", PremiumUI.PURPLE),
                PremiumUI.statCard("Network", "All consoles", PremiumUI.BLUE),
                PremiumUI.statCard("On", "Email alerts", PremiumUI.GREEN)
        );
        return stats;
    }

    private VBox unreadCard() {
        // Wrapped so refresh() can update the value without rebuilding everything.
        VBox card = PremiumUI.statCard("0", "Unread alerts", accent);
        statUnread = (Label) card.getChildren().get(0);
        return card;
    }

    private VBox listSection() {
        Button markAll = PremiumUI.ghostButton("Mark all read");
        markAll.setOnAction(e -> {
            NotificationDao.markAllRead(role, AppSession.getEmail());
            refresh();
            if (onAfterRead != null) {
                onAfterRead.run();
            }
        });

        HBox listHeader = new HBox(12);
        listHeader.setAlignment(Pos.CENTER_LEFT);
        listHeader.getChildren().addAll(PremiumUI.title("Latest activity", 20), PremiumUI.spacer(), markAll);

        listBox = new VBox(14);

        VBox wrap = new VBox(16);
        wrap.getChildren().addAll(listHeader, listBox);
        return wrap;
    }

    private void refresh() {
        String email = AppSession.getEmail();
        ArrayList<NotificationModel> notifications = NotificationDao.getForRole(role, email);
        int unread = NotificationDao.unreadCount(role, email);

        if (statUnread != null) {
            statUnread.setText(String.valueOf(unread));
        }

        listBox.getChildren().clear();

        if (notifications.isEmpty()) {
            Label empty = PremiumUI.subtitle("No notifications yet. New slots and tournaments will show up here.");
            empty.setWrapText(true);
            listBox.getChildren().add(empty);
            return;
        }

        for (NotificationModel n : notifications) {
            listBox.getChildren().add(card(
                    n.getId(), n.getType(), n.getMessage(), n.getTimeLabel(),
                    n.getColor() == null ? PremiumUI.BLUE : n.getColor(),
                    n.isRead()));
        }
    }

    private VBox card(String id, String type, String message, String time, String color, boolean read) {
        VBox card = PremiumUI.card();
        if (read) {
            card.setStyle(card.getStyle() + " -fx-opacity: 0.75;");
        }

        HBox row = new HBox(14);

        Label dot = new Label(read ? "○" : "●");
        dot.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        dot.setStyle("-fx-text-fill: " + color + ";");

        VBox text = new VBox(5);
        Label header = new Label(type);
        header.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label msg = PremiumUI.subtitle(message);
        msg.setWrapText(true);
        Label timestamp = PremiumUI.small(time);
        text.getChildren().addAll(header, msg, timestamp);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button mark = PremiumUI.ghostButton(read ? "Read ✓" : "Mark Read");
        mark.setDisable(read);
        if (!read) {
            final String notifId = id;
            mark.setOnAction(e -> {
                // Mark ONLY this notification read (persisted), then refresh
                // the unread stat + list live - not the whole feed.
                NotificationDao.markRead(notifId, role, AppSession.getEmail());
                refresh();
                if (onAfterRead != null) {
                    onAfterRead.run();
                }
            });
        }

        row.getChildren().addAll(dot, text, spacer, mark);
        card.getChildren().add(row);
        return card;
    }
}
