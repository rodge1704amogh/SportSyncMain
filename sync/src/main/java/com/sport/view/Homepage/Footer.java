package com.sport.view.Homepage;

import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class Footer {

    public static HBox getFooter() {
        HBox footer = new HBox(18);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(13, 30, 13, 30));
        footer.setStyle(
                "-fx-background-color: #080c14;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 1 0 0 0;"
        );

        Label copyright = new Label("© 2026 SportSync • JavaFX Smart Sports Venue Booking Platform");
        copyright.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");

        Label build = new Label("Build: Demo Pro");
        build.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: #58a6ff;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10;" +
                "-fx-background-radius: 14px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label session = new Label(AppSession.isLoggedIn()
                ? "Session: " + AppSession.getRole() + " • " + AppSession.getDisplayName()
                : "Guest Session");
        session.setStyle("-fx-text-fill: #6e7681; -fx-font-size: 12px;");

        Hyperlink browse = new Hyperlink("Browse Venues");
        browse.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px; -fx-border-color: transparent; -fx-cursor: hand;");
        browse.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView().run()));

        Hyperlink menu = new Hyperlink("Menu");
        menu.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px; -fx-border-color: transparent; -fx-cursor: hand;");
        menu.setOnAction(e -> new NavigationMenuView().run());

        footer.getChildren().addAll(copyright, build, spacer, session, browse, menu);
        return footer;
    }
}
