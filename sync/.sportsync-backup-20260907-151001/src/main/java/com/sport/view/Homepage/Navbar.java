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

    private static final String PLAYER_ACCENT = "#58a6ff";
    private static final String COACH_ACCENT = "#a371f7";
    private static final String PARTNER_ACCENT = "#d29922";
    private static final String ADMIN_ACCENT = "#3fb950";
    private static final String MUTED = "#8b949e";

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

        navbar.getChildren().add(logo);

        boolean browsingRole = !AppSession.isLoggedIn()
                || "PLAYER".equalsIgnoreCase(AppSession.getRole());

        if (browsingRole) {
            TextField search = PremiumUI.searchField("Search venues, sports, coaches...");
            search.setPrefWidth(330);
            search.setMaxWidth(370);
            search.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView(search.getText()).run()));
            navbar.getChildren().add(search);
        }

        Button home = compactButton("Home");
        home.setOnAction(e -> new HomeView().run());
        navbar.getChildren().add(home);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        navbar.getChildren().add(spacer);

        if (!AppSession.isLoggedIn()) {
            navbar.getChildren().add(bellButton());

            Button player = roleButton("Player", PremiumUI.GREEN);
            player.setOnAction(e -> new PlayerLoginView().run());

            Button coach = roleButton("Coach", "#1f6feb");
            coach.setOnAction(e -> new CoachLoginView().run());

            Button partner = roleButton("Partner", PremiumUI.PURPLE);
            partner.setOnAction(e -> new PartnerLoginView().run());

            Button admin = roleButton("Admin", PremiumUI.RED);
            admin.setOnAction(e -> new AdminLoginView().run());

            navbar.getChildren().addAll(player, coach, partner, admin);
        } else {
            String role = AppSession.getRole();

            if ("PLAYER".equalsIgnoreCase(role)) {
                navbar.getChildren().add(bellButton());

                Button bookings = quickButton("📋 Bookings", PLAYER_ACCENT);
                bookings.setOnAction(e -> new BookingsView().run());
                navbar.getChildren().add(bookings);
            } else if ("COACH".equalsIgnoreCase(role)) {
                Button console = quickButton("🎓 My Console", COACH_ACCENT);
                console.setOnAction(e -> new com.sport.view.CoachView.CoachDashboardView().run());
                navbar.getChildren().add(console);
            } else if ("PARTNER".equalsIgnoreCase(role)) {
                Button console = quickButton("🏟 My Console", PARTNER_ACCENT);
                console.setOnAction(e -> new com.sport.view.BusinessView.PartnerDashboardView().run());
                navbar.getChildren().add(console);
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                Button console = quickButton("🛡 Control Room", ADMIN_ACCENT);
                console.setOnAction(e -> new com.sport.view.AdminView.AdminDashboardView().run());
                navbar.getChildren().add(console);
            }

            Button profile = compactButton(AppSession.getRole() + " • " + AppSession.getDisplayName());
            profile.setOnAction(e -> openCurrentRoleDashboard());

            Button logout = logoutButton();
            logout.setOnAction(e -> {
                AppSession.logout();
                new HomeView().run();
            });

            navbar.getChildren().addAll(profile, logout);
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

        navbar.getChildren().add(menu);

        return navbar;
    }

    private static Button bellButton() {
        Button notifications = iconButton("🔔");
        notifications.setOnAction(e -> AuthGuard.requirePlayer(() -> new NotificationCenterView().run()));
        return notifications;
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

        String role = AppSession.getRole();

        if (!AppSession.isLoggedIn()) {
            buildGuestMenu(menu);
        } else if ("PLAYER".equalsIgnoreCase(role)) {
            buildPlayerMenu(menu);
        } else if ("COACH".equalsIgnoreCase(role)) {
            buildCoachMenu(menu);
        } else if ("PARTNER".equalsIgnoreCase(role)) {
            buildPartnerMenu(menu);
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            buildAdminMenu(menu);
        } else {
            buildGuestMenu(menu);
        }

        return menu;
    }

    private static void buildGuestMenu(ContextMenu menu) {
        menu.getItems().add(headerItem("DISCOVER SPORTSYNC", MUTED));

        menu.getItems().add(menuItem("🏠  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("🔎  Explore Venues", () -> AuthGuard.requirePlayer(() -> new ExploreView().run())));
        menu.getItems().add(menuItem("🏅  Sports", () -> AuthGuard.requirePlayer(() -> new SportsView().run())));
        menu.getItems().add(menuItem("👨‍🏫  Coaches", () -> AuthGuard.requirePlayer(() -> new CoachesView().run())));
        menu.getItems().add(menuItem("🏆  Tournaments", () -> AuthGuard.requirePlayer(() -> new TournamentsView().run())));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("CHOOSE YOUR PORTAL", MUTED));

        menu.getItems().add(menuItem("🟢  Player Login", () -> new PlayerLoginView().run()));
        menu.getItems().add(menuItem("🔵  Coach Portal", () -> new CoachLoginView().run()));
        menu.getItems().add(menuItem("🟣  Partner Portal", () -> new PartnerLoginView().run()));
        menu.getItems().add(menuItem("🔴  Admin Control", () -> new AdminLoginView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("MORE", MUTED));

        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));
        menu.getItems().add(menuItem("🔐  Login / Choose Portal", () -> new AuthView().run()));
    }

    private static void buildPlayerMenu(ContextMenu menu) {
        menu.getItems().add(headerItem("PLAYER WORKSPACE • " + AppSession.getDisplayName().toUpperCase(), PLAYER_ACCENT));

        menu.getItems().add(menuItem("🎮  Player Dashboard", () -> new PlayerDashboardView().run()));
        menu.getItems().add(menuItem("🔎  Explore Venues", () -> new ExploreView().run()));
        menu.getItems().add(menuItem("🏅  Sports", () -> new SportsView().run()));
        menu.getItems().add(menuItem("👨‍🏫  Coaches", () -> new CoachesView().run()));
        menu.getItems().add(menuItem("🏆  Tournaments", () -> new TournamentsView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("MY ACCOUNT", MUTED));

        menu.getItems().add(menuItem("📋  My Bookings", () -> new BookingsView().run()));
        menu.getItems().add(menuItem("🔔  Notifications", () -> new NotificationCenterView().run()));
        menu.getItems().add(menuItem("👤  Profile", () -> new ProfileView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("PLATFORM", MUTED));

        menu.getItems().add(menuItem("🏠  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(menuItem("🚪  Logout", () -> {
            AppSession.logout();
            new HomeView().run();
        }));
    }

    private static void buildCoachMenu(ContextMenu menu) {
        menu.getItems().add(headerItem("COACH WORKSPACE • " + AppSession.getDisplayName().toUpperCase(), COACH_ACCENT));

        menu.getItems().add(menuItem("🎓  Coach Dashboard", () -> new com.sport.view.CoachView.CoachDashboardView().run()));
        menu.getItems().add(menuItem("📅  Session Command Center", () -> new com.sport.view.CoachView.CoachSessionsView().run()));
        menu.getItems().add(menuItem("🧑‍🎓  Student Progress", () -> new com.sport.view.CoachView.CoachStudentsView().run()));
        menu.getItems().add(menuItem("🕒  Availability Calendar", () -> new com.sport.view.CoachView.CoachAvailabilityView().run()));
        menu.getItems().add(menuItem("💼  Earnings & Payouts", () -> new com.sport.view.CoachView.CoachEarningsView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("VERIFICATION", MUTED));

        menu.getItems().add(menuItem("📝  KYC Verification Form", () -> new com.sport.view.CoachView.CoachKYCFormView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("PLATFORM", MUTED));

        menu.getItems().add(menuItem("🏠  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(menuItem("🚪  Logout", () -> {
            AppSession.logout();
            new HomeView().run();
        }));
    }

    private static void buildPartnerMenu(ContextMenu menu) {
        menu.getItems().add(headerItem("PARTNER WORKSPACE • " + AppSession.getDisplayName().toUpperCase(), PARTNER_ACCENT));

        menu.getItems().add(menuItem("🏟  Partner Dashboard", () -> new com.sport.view.BusinessView.PartnerDashboardView().run()));
        menu.getItems().add(menuItem("📍  Venue Manager", () -> new com.sport.view.BusinessView.PartnerVenuesView().run()));
        menu.getItems().add(menuItem("📥  Incoming Bookings", () -> new com.sport.view.BusinessView.PartnerBookingsView().run()));
        menu.getItems().add(menuItem("🕒  Slots & Availability", () -> new com.sport.view.BusinessView.PartnerSlotsView().run()));
        menu.getItems().add(menuItem("💲  Pricing Rules", () -> new com.sport.view.BusinessView.PartnerPricingView().run()));
        menu.getItems().add(menuItem("💼  Revenue & Payouts", () -> new com.sport.view.BusinessView.PartnerRevenueView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("GROWTH", MUTED));

        menu.getItems().add(menuItem("➕  Venue Onboarding", () -> new com.sport.view.BusinessView.PartnerOnboardingView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("PLATFORM", MUTED));

        menu.getItems().add(menuItem("��  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(menuItem("🚪  Logout", () -> {
            AppSession.logout();
            new HomeView().run();
        }));
    }

    private static void buildAdminMenu(ContextMenu menu) {
        menu.getItems().add(headerItem("CONTROL ROOM • " + AppSession.getDisplayName().toUpperCase(), ADMIN_ACCENT));

        menu.getItems().add(menuItem("🛡  Admin Console (Overview, Users, Listings, Bookings, Analytics, Support, Verification)", () -> new com.sport.view.AdminView.AdminDashboardView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(headerItem("PLATFORM", MUTED));

        menu.getItems().add(menuItem("🏠  Home", () -> new HomeView().run()));
        menu.getItems().add(menuItem("ℹ️  About SportSync", () -> new AboutView().run()));

        menu.getItems().add(new SeparatorMenuItem());
        menu.getItems().add(menuItem("🚪  Logout", () -> {
            AppSession.logout();
            new HomeView().run();
        }));
    }

    private static CustomMenuItem headerItem(String text, String accent) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle(
                "-fx-text-fill: " + accent + ";" +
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

    private static Button quickButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-border-color: " + color + ";" +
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
