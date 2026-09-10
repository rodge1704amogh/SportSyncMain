package com.sport.view.Homepage;

import com.sport.view.PlayerView.SupportView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SportsView implements Runnable {

    private static final String[][] SPORTS = {
            {"🏏", "Cricket", "Nets • Box Cricket • Turf"},
            {"⚽", "Football", "5-a-side • 7-a-side Turf"},
            {"🏸", "Badminton", "Wooden & Synthetic Courts"},
            {"🏊", "Swimming", "Half-Olympic Pools"},
            {"🏀", "Basketball", "Indoor Synthetic Courts"},
            {"🎾", "Tennis", "Hard & Clay Courts"}
    };

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        page.getChildren().add(headerRow());
        page.getChildren().add(hero());
        page.getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(sportsCard(), venuesCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(stepsCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new SportsView().run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - Sports");
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        row.getChildren().addAll(back, PremiumUI.spacer(),
                PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName().toUpperCase(), "#58a6ff"));
        return row;
    }

    /** "N SPORTS • M VENUES" from the live catalog (never a fixed number). */
    private static String catalogBadge() {
        java.util.LinkedHashSet<String> sports = new java.util.LinkedHashSet<>();
        int venues = 0;
        try {
            for (com.sport.model.VenueModel.VenueModel v : com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v == null) {
                    continue;
                }
                venues++;
                if (v.getSport() != null) {
                    for (String s : v.getSport().split("[,/\u2022|]")) {
                        if (!s.trim().isEmpty()) {
                            sports.add(s.trim().toLowerCase());
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return sports.size() + (sports.size() == 1 ? " SPORT" : " SPORTS") + " \u2022 " + venues + (venues == 1 ? " VENUE" : " VENUES");
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("SPORTS", "#58a6ff"),
                PremiumUI.badge(catalogBadge(), PremiumUI.GREEN),
                PremiumUI.badge("LIVE CATALOG", PremiumUI.GOLD)
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title("Pick a sport, we do the rest", 32),
                PremiumUI.subtitle(
                        "Tap a sport to jump straight into live venue availability — every SportSync venue is verified and rated by players."
                )
        );
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard("6", "Sports to play", PremiumUI.BLUE),
                PremiumUI.statCard("3", "Pro venues", PremiumUI.GREEN),
                PremiumUI.statCard("07 AM – 11 PM", "Daily availability", PremiumUI.PURPLE),
                PremiumUI.statCard("₹400+", "Rates starting at", PremiumUI.GOLD)
        );
        return row;
    }

    private VBox sportsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Browse by sport", "All venues →", () -> new ExploreView().run());

        HBox grid = new HBox(14);
        grid.setAlignment(Pos.TOP_LEFT);

        for (String[] sport : SPORTS) {
            grid.getChildren().add(sportTile(sport[0], sport[1], sport[2]));
        }

        card.getChildren().addAll(header, grid);
        return card;
    }

    private VBox sportTile(String icon, String name, String blurb) {
        VBox tile = PremiumUI.card();
        tile.setPadding(new Insets(16));
        tile.setPrefWidth(238);
        tile.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                + " -fx-background-radius: 14px; -fx-border-radius: 14px; -fx-cursor: hand;");

        Label ic = new Label(icon);
        ic.setFont(Font.font("Segoe UI", 30));

        Label title = PremiumUI.title(name, 18);
        Label sub = PremiumUI.small(blurb);

        Label action = PremiumUI.small("Browse venues →");
        action.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px; -fx-font-weight: bold;");

        tile.getChildren().addAll(ic, title, sub, action);
        tile.setOnMouseClicked(e -> new ExploreView(name).run());
        return tile;
    }

    private VBox venuesCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("🔥 Venues players are booking today", "Explore all →", () -> new ExploreView().run());

        VBox list = new VBox(12);
        // Live catalog: every admin-verified venue with its own application data.
        // Venues that actually have bookable hours come first, then the newest listings.
        java.util.List<com.sport.controller.ListingController.ListingProfile.Venue> profiles = new java.util.ArrayList<>();
        for (com.sport.model.VenueModel.VenueModel v :
                com.sport.controller.VenueController.VenueController.getAllVenues()) {
            com.sport.controller.ListingController.ListingProfile.Venue profile =
                    com.sport.controller.ListingController.ListingProfile.venue(v.getId());
            if (profile != null) {
                profiles.add(profile);
            }
        }
        profiles.sort((x, y) -> x.openSlots != y.openSlots
                ? Integer.compare(y.openSlots, x.openSlots) : Integer.compare(y.id, x.id));
        int shown = 0;
        for (com.sport.controller.ListingController.ListingProfile.Venue profile : profiles) {
            if (shown >= 5) {
                break;
            }
            String sportText = profile.has(profile.sport) ? profile.sport : "Venue";
            if (profile.has(profile.venueType)) {
                sportText += " • " + profile.venueType;
            }
            java.util.List<String> meta = new java.util.ArrayList<>();
            meta.add(profile.price > 0 ? "₹" + profile.price + "/hr" : "Price on request");
            String where = profile.locationLabel();
            if (where != null && !where.isEmpty()) {
                meta.add(where);
            }
            meta.add(profile.openSlots > 0 ? profile.openSlots + " open hours" : "No hours published yet");
            String status = profile.openSlots > 0 ? "LIVE" : (profile.verified ? "VERIFIED" : "NEW");
            list.getChildren().add(venueRow(emojiFor(profile.sport), profile.name, sportText,
                    String.join(" • ", meta), status, profile.id));
            shown++;
        }
        if (shown == 0) {
            list.getChildren().add(PremiumUI.small("No verified venues yet - they appear here the moment the admin approves a partner."));
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    /** Emoji from the SPORTS table for a venue's sport; generic pin when the sport isn't one of the tiles. */
    private static String emojiFor(String sport) {
        String s = sport == null ? "" : sport.toLowerCase();
        for (String[] row : SPORTS) {
            if (!s.isEmpty() && s.contains(row[1].toLowerCase())) {
                return row[0];
            }
        }
        if (s.contains("gaming")) {
            return "🎮";
        }
        return "📍";
    }

    private VBox venueRow(String icon, String name, String sports, String meta, String status, int venueId) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label ic = new Label(icon);
        ic.setAlignment(Pos.CENTER);
        ic.setPrefSize(48, 48);
        ic.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        ic.setStyle("-fx-background-color: #21262d; -fx-background-radius: 14px;");

        VBox info = new VBox(5);
        info.getChildren().addAll(
                PremiumUI.title(name, 17),
                PremiumUI.small(sports + " • " + meta)
        );

        Button open = PremiumUI.ghostButton("View & Book →");
        open.setOnAction(e -> new VenueDetailView(venueId).run());

        line.getChildren().addAll(ic, info, PremiumUI.spacer(), PremiumUI.badge(status, "#3fb950"), open);
        row.getChildren().add(line);
        return row;
    }

    private VBox stepsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Booking in 3 Steps", 20);

        card.getChildren().addAll(
                title,
                stepRow("1", "Pick a sport or venue and choose your slot"),
                stepRow("2", "Pay instantly — UPI ready, confirmation in seconds"),
                stepRow("3", "Carry your digital pass to venue check-in")
        );

        return card;
    }

    private HBox stepRow(String step, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));

        Label num = new Label(step);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(24, 24);
        num.setStyle("-fx-background-color: #58a6ff; -fx-text-fill: white;"
                + " -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 12px;");

        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(num, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button coaches = actionButton("Find Coaches");
        coaches.setOnAction(e -> new CoachesView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, coaches, tournaments, bookings, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
