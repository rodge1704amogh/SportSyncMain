package com.sport.view.Homepage;

import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.PlayerView.PlayerDashboardView;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Navbar {

    public static HBox getNavbar() {
        HBox navbar = new HBox(14);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(12, 28, 12, 28));
        navbar.setStyle(
                "-fx-background-color: #080c14;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 0 0 1 0;"
        );

        Label logo = new Label("◉ SportSync");
        logo.setMinWidth(120);
        logo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        logo.setStyle("-fx-text-fill: #58a6ff; -fx-cursor: hand;");
        logo.setOnMouseClicked(e -> new HomeView().run());

        TextField search = PremiumUI.searchField("Search venues, sports, coaches...");
        search.setPrefWidth(330);
        search.setMaxWidth(370);
        search.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView(search.getText()).run()));

        Button home = compactButton("Home");
        home.setOnAction(e -> new HomeView().run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button notifications = iconButton("🔔");
        notifications.setOnAction(e -> AuthGuard.requirePlayer(() -> new NotificationCenterView().run()));

        navbar.getChildren().addAll(logo, search, home, spacer, notifications);

        if (AppSession.isLoggedIn()) {
            Button profile = compactButton(AppSession.getRole() + " • " + AppSession.getDisplayName());
            profile.setOnAction(e -> openCurrentRoleDashboard());

            Button logout = logoutButton();
            logout.setOnAction(e -> {
                AppSession.logout();
                new HomeView().run();
            });

            navbar.getChildren().addAll(profile, logout);
        } else {
            Button player = roleButton("Player", PremiumUI.GREEN);
            player.setOnAction(e -> new PlayerLoginView().run());

            Button coach = roleButton("Coach", "#1f6feb");
            coach.setOnAction(e -> new CoachLoginView().run());

            Button partner = roleButton("Partner", PremiumUI.PURPLE);
            partner.setOnAction(e -> new PartnerLoginView().run());

            Button admin = roleButton("Admin", PremiumUI.RED);
            admin.setOnAction(e -> new AdminLoginView().run());

            navbar.getChildren().addAll(player, coach, partner, admin);
        }

        Button menu = hamburgerButton();
        ContextMenu dropdown = buildMenu();
        menu.setOnAction(e -> {
            if (dropdown.isShowing()) {
                dropdown.hide();
            } else {
                dropdown.show(menu, Side.BOTTOM, 0, 8);
            }
        });

        // Top-right compact menu button
        navbar.getChildren().add(menu);
return navbar;
    }

    private static ContextMenu buildMenu() {
        ContextMenu menu = new ContextMenu();
        menu.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;" +
                "-fx-padding: 8;"
        );

        menu.getItems().add(headerItem("SPORTSYNC MENU"));

        menu.getItems().add(menuItem("🏠  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("🔎  Explore Venues", () -> AuthGuard.requirePlayer(() -> new ExploreView().run())));
        menu.getItems().add(menuItem("🏅  Sports", () -> AuthGuard.requirePlayer(() -> new SportsView().run())));
        menu.getItems().add(menuItem("👨‍🏫  Coaches", () -> AuthGuard.requirePlayer(() -> new CoachesView().run())));
        menu.getItems().add(menuItem("🏆  Tournaments", () -> AuthGuard.requirePlayer(() -> new TournamentsView().run())));
        menu.getItems().add(menuItem("📋  My Bookings", () -> AuthGuard.requirePlayer(() -> new BookingsView().run())));
        menu.getItems().add(menuItem("🔔  Notifications", () -> AuthGuard.requirePlayer(() -> new NotificationCenterView().run())));
        menu.getItems().add(menuItem("👤  Profile", () -> AuthGuard.requirePlayer(() -> new ProfileView().run())));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("ROLE DASHBOARDS"));

        menu.getItems().add(menuItem("🟢  Player Dashboard", () -> {
            if ("PLAYER".equalsIgnoreCase(AppSession.getRole())) {
                new PlayerDashboardView().run();
            } else {
                new PlayerLoginView().run();
            }
        }));

        menu.getItems().add(menuItem("🔵  Coach Console", () -> {
            if ("COACH".equalsIgnoreCase(AppSession.getRole())) {
                new com.sport.view.CoachView.CoachDashboardView().run();
            } else {
                new CoachLoginView().run();
            }
        }));

        menu.getItems().add(menuItem("🟣  Partner Console", () -> {
            if ("PARTNER".equalsIgnoreCase(AppSession.getRole())) {
                new com.sport.view.BusinessView.PartnerDashboardView().run();
            } else {
                new PartnerLoginView().run();
            }
        }));

        menu.getItems().add(menuItem("🔴  Admin Control Room", () -> {
            if ("ADMIN".equalsIgnoreCase(AppSession.getRole())) {
                new com.sport.view.AdminView.AdminDashboardView().run();
            } else {
                new AdminLoginView().run();
            }
        }));

        menu.getItems().add(new SeparatorMenuItem());

        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));

        if (AppSession.isLoggedIn()) {
            menu.getItems().add(menuItem("🚪  Logout", () -> {
                AppSession.logout();
                new HomeView().run();
            }));
        } else {
            menu.getItems().add(menuItem("🔐  Login / Choose Portal", () -> new AuthView().run()));
        }

        return menu;
    }

    private static CustomMenuItem headerItem(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: #8b949e;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 12 4 12;"
        );

        CustomMenuItem item = new CustomMenuItem(label);
        item.setHideOnClick(false);
        item.setDisable(true);
        return item;
    }

    private static MenuItem menuItem(String text, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setStyle(
                "-fx-text-fill: #c9d1d9;" +
                "-fx-font-size: 13px;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-padding: 9 20 9 14;"
        );
        item.setOnAction(e -> action.run());
        return item;
    }

    private static void openCurrentRoleDashboard() {
        String role = AppSession.getRole();

        if ("PLAYER".equalsIgnoreCase(role)) {
            new PlayerDashboardView().run();
        } else if ("COACH".equalsIgnoreCase(role)) {
            new com.sport.view.CoachView.CoachDashboardView().run();
        } else if ("PARTNER".equalsIgnoreCase(role)) {
            new com.sport.view.BusinessView.PartnerDashboardView().run();
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            new com.sport.view.AdminView.AdminDashboardView().run();
        } else {
            new AuthView().run();
        }
    }

    private static Button compactButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-text-fill: #58a6ff;" +
                "-fx-border-color: #30363d;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private static Button iconButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-border-color: #30363d;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 13;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private static Button hamburgerButton() {
        Button button = new Button("☰");
        button.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #8957e5);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 14;" +
                "-fx-background-radius: 12px;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private static Button logoutButton() {
        Button button = new Button("Logout");
        button.setStyle(
                "-fx-background-color: #6e7681;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 13;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        return button;
    }

    private static Button roleButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 16px;" +
                "-fx-padding: 7 13;" +
                "-fx-cursor: hand;"
        );
        return button;
    }
}
