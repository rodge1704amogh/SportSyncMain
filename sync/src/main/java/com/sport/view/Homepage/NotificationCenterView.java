package com.sport.view.Homepage;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.NotificationFeed;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Player notification centre. The list itself is the shared
 * {@link NotificationFeed}: filters, search, per-notification mark-read /
 * dismiss, one-tap actions (Book Now, My Bookings, View Waitlist, View
 * Tournament, View Ticket...) and a live poll that picks up new notifications
 * without leaving the page.
 */
public class NotificationCenterView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        String email = AppSession.getEmail();

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getChildren().addAll(back, PremiumUI.spacer(),
                PremiumUI.badge("PLAYER \u2022 " + AppSession.getDisplayName().toUpperCase(), PremiumUI.BLUE));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("NOTIFICATION CENTER", PremiumUI.BLUE),
                PremiumUI.badge("LIVE", "#3fb950"),
                PremiumUI.badge("ONE-TAP ACTIONS", PremiumUI.PURPLE)
        );

        Label title = PremiumUI.title("Notification Center", 30);
        Label subtitle = PremiumUI.subtitle(
                "Booking passes and cancellations, waitlist offers, new venue & coach slots, tournaments, "
                        + "support replies and account updates - each with a one-tap action.");
        subtitle.setWrapText(true);

        NotificationFeed feed = new NotificationFeed("PLAYER", email, PremiumUI.BLUE, Navbar::refreshBell);

        content.getChildren().addAll(top, badges, title, subtitle, feed);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new NotificationCenterView().run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root, "SportSync - Notifications");
    }
}
