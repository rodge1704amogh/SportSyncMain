package com.sport.view.Homepage;

import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PlayerNavigation;

import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class NotificationCenterView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        String email = AppSession.getEmail();
        ArrayList<NotificationModel> notifications = NotificationDao.getForPlayer(email);
        int unread = NotificationDao.unreadCount(email);

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        Label title = PremiumUI.title("Notification Center", 30);
        Label subtitle = PremiumUI.subtitle("Booking updates, new slots from venues and coaches, and tournament alerts.");

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(unread), "Unread alerts", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(notifications.size()), "Total notifications", PremiumUI.GREEN),
                PremiumUI.statCard("Live", "Slot broadcasts", PremiumUI.GOLD),
                PremiumUI.statCard("On", "Email alerts", PremiumUI.PURPLE)
        );

        Button markAll = PremiumUI.ghostButton("Mark all read");
        markAll.setOnAction(e -> {
            NotificationDao.markAllRead(email);
            new NotificationCenterView().run();
        });

        HBox listHeader = new HBox(12);
        listHeader.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        listHeader.getChildren().addAll(PremiumUI.title("Latest activity", 20), PremiumUI.spacer(), markAll);

        VBox list = new VBox(14);
        if (notifications.isEmpty()) {
            Label empty = PremiumUI.subtitle("No notifications yet. New venue and coach slots will show up here.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            for (NotificationModel n : notifications) {
                list.getChildren().add(notification(n));
            }
        }

        content.getChildren().addAll(back, title, subtitle, stats, listHeader, list);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private VBox notification(NotificationModel n) {
        String type = n.getType();
        String message = n.getMessage();
        String time = n.getTimeLabel();
        String color = n.getColor() == null ? PremiumUI.BLUE : n.getColor();
        boolean read = n.isRead();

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
        HBox.setHgrow(text, Priority.ALWAYS);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button mark = PremiumUI.ghostButton(read ? "Read ✓" : "Mark Read");
        mark.setDisable(read);
        if (!read) {
            mark.setOnAction(e -> {
                mark.setText("Read ✓");
                mark.setDisable(true);
            });
        }

        HBox actions = new HBox(10);
        actions.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        actions.getChildren().add(mark);

        // "Book Now" deep action for new slot notifications.
        if (n.getActionType() != null && !n.getActionType().trim().isEmpty()) {
            Button book = PremiumUI.primaryButton(
                    "WAITLIST".equalsIgnoreCase(n.getActionType()) ? "View Waitlist"
                            : "MY_BOOKINGS".equalsIgnoreCase(n.getActionType()) ? "My Bookings" : "Book Now");
            book.setStyle("-fx-background-color:#238636;-fx-text-fill:white;-fx-font-weight:bold;"
                    + "-fx-background-radius:9px;-fx-padding:8 18;-fx-cursor:hand;");
            book.setOnAction(e -> openBooking(n.getActionType(), n.getActionRef()));
            actions.getChildren().add(book);
        }

        row.getChildren().addAll(dot, text, spacer, actions);
        card.getChildren().add(row);
        return card;
    }

    /** Routes a "Book Now" notification to the right booking screen. */
    private void openBooking(String actionType, String actionRef) {
        String q = actionRef == null ? "" : actionRef.trim();
        if ("WAITLIST".equalsIgnoreCase(actionType)) {
            AuthGuard.requirePlayer(() -> new com.sport.view.PlayerView.PlayerDashboardView().run());
        } else if ("MY_BOOKINGS".equalsIgnoreCase(actionType)) {
            AuthGuard.requirePlayer(() -> new BookingsView().run());
        } else if ("COACH_SLOT".equalsIgnoreCase(actionType)) {
            AuthGuard.requirePlayer(() -> new CoachesView().run());
        } else {
            AuthGuard.requirePlayer(() -> new ExploreView(q).run());
        }
    }
}
