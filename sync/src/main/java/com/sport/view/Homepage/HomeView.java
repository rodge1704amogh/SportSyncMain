package com.sport.view.Homepage;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class HomeView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(34);
        content.setPadding(new Insets(0, 0, 45, 0));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        content.getChildren().add(heroSection());
        content.getChildren().add(searchSection());
        content.getChildren().add(trendingSection());
        content.getChildren().add(ecosystemSection());
        content.getChildren().add(advancedFeaturesSection());
        content.getChildren().add(callToActionSection());

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private HBox heroSection() {
        HBox hero = new HBox(30);
        hero.setPadding(new Insets(52, 60, 45, 60));
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #101827, #0d1117);" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 0 0 1 0;"
        );

        VBox left = new VBox(18);
        left.setPrefWidth(660);
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label badge = PremiumUI.badge("LIVE IN PUNE • PREMIUM SPORTS BOOKING", PremiumUI.BLUE);

        Label title = PremiumUI.title("Book venues. Find coaches. Join tournaments.", 42);
        title.setStyle("-fx-text-fill: #f0f6fc; -fx-line-spacing: 2px;");

        Label subtitle = PremiumUI.subtitle("SportSync is a smart sports venue booking and management platform for players, coaches, venue partners and administrators — built as a complete JavaFX commercial-style application.");

        HBox actions = new HBox(14);

        Button explore = PremiumUI.primaryButton("Explore Venues");
        explore.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView().run()));

        Button login = PremiumUI.blueButton(AppSession.isPlayerLoggedIn() ? "Player Dashboard" : "Player Login");
        login.setOnAction(e -> openPlayerPortal());

        Button tournaments = PremiumUI.ghostButton("View Tournaments");
        tournaments.setOnAction(e -> AuthGuard.requirePlayer(() -> new TournamentsView().run()));

        actions.getChildren().addAll(explore, login, tournaments);

        FlowPane stats = new FlowPane(16, 16);
        stats.setAlignment(Pos.CENTER_LEFT);
        stats.getChildren().addAll(
                PremiumUI.statCard(com.sport.controller.StatsController.PlatformStats.venueLabel(), "Verified venues", PremiumUI.BLUE),
                PremiumUI.statCard(com.sport.controller.StatsController.PlatformStats.bookingsLabel(), "Slots booked", PremiumUI.GREEN),
                PremiumUI.statCard(com.sport.controller.StatsController.PlatformStats.coachesLabel(), "Certified coaches", PremiumUI.PURPLE),
                PremiumUI.statCard(com.sport.controller.StatsController.PlatformStats.ratingLabel() + "★", "Average rating", PremiumUI.GOLD)
        );

        left.getChildren().addAll(badge, title, subtitle, actions, stats);

        VBox right = PremiumUI.glassCard();
        right.setPrefWidth(360);
        right.setMinWidth(280);
        right.setMaxWidth(390);

        Label live = PremiumUI.badge("LIVE MATCHDAY PANEL", PremiumUI.GREEN);
        Label cardTitle = PremiumUI.title("Today in Pune", 25);
        Label cardSub = PremiumUI.subtitle("Peak demand is high between 6 PM and 10 PM. Book early to lock better rates.");

        VBox insight1 = insight("🔥", "Football turfs filling fast", "Baner and Hinjawadi have 72% evening occupancy.");
        VBox insight2 = insight("🏸", "Badminton morning slots open", "Kothrud has 8 courts available before 8 AM.");
        VBox insight3 = insight("🏆", "Tournament registrations live", "Pune Turf Cup has only 4 team slots left.");

        Button quick = PremiumUI.primaryButton("Open Smart Search");
        quick.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView().run()));

        right.getChildren().addAll(live, cardTitle, cardSub, insight1, insight2, insight3, quick);

        hero.getChildren().addAll(left, PremiumUI.spacer(), right);
        return hero;
    }

    private VBox insight(String icon, String title, String desc) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-radius: 12px;"
        );

        Label t = new Label(icon + " " + title);
        t.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label d = PremiumUI.small(desc);

        box.getChildren().addAll(t, d);
        return box;
    }

    private VBox searchSection() {
        VBox section = new VBox(16);
        section.setPadding(new Insets(0, 60, 0, 60));

        VBox card = PremiumUI.glassCard();
        card.setPadding(new Insets(24));

        Label title = PremiumUI.title("What do you want to play today?", 22);
        Label sub = PremiumUI.subtitle("Search by sport, venue, coach or Pune locality.");

        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);

        TextField search = PremiumUI.searchField("Try: football in Baner, badminton in Kothrud, cricket nets...");
        search.setPrefWidth(520);
        search.setMinWidth(180);
        HBox.setHgrow(search, Priority.ALWAYS);
        search.setMaxWidth(Double.MAX_VALUE);

        Button searchBtn = PremiumUI.primaryButton("Search");
        searchBtn.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView(search.getText()).run()));

        Button coachBtn = PremiumUI.ghostButton("Find Coach");
        coachBtn.setOnAction(e -> AuthGuard.requirePlayer(() -> new CoachesView().run()));

        row.getChildren().addAll(search, searchBtn, coachBtn);

        FlowPane chips = new FlowPane(10, 10);
        chips.setAlignment(Pos.CENTER_LEFT);
        chips.getChildren().addAll(
                sportChip("⚽ Football"),
                sportChip("🏏 Cricket"),
                sportChip("🏸 Badminton"),
                sportChip("🎾 Tennis"),
                sportChip("�� Swimming"),
                sportChip("🎮 Gaming")
        );

        card.getChildren().addAll(title, sub, row, chips);
        section.getChildren().add(card);
        return section;
    }

    private Button sportChip(String text) {
        Button chip = PremiumUI.ghostButton(text);
        chip.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView(text).run()));
        return chip;
    }

    private VBox trendingSection() {
        VBox section = new VBox(18);
        section.setPadding(new Insets(0, 60, 0, 60));

        section.getChildren().add(PremiumUI.sectionHeader("Trending venues near you", "View all →", () -> AuthGuard.requirePlayer(() -> new ExploreView().run())));

        FlowPane cards = new FlowPane(18, 18);
        cards.setAlignment(Pos.CENTER_LEFT);

        ArrayList<BusinessModel> venues = BusinessController.getAllBusinesses();
        int shown = 0;
        for (BusinessModel venue : venues) {
            if (shown >= 6) {
                break; // keep the home row tidy; the full list lives in Explore
            }
            cards.getChildren().add(venueCard(venue));
            shown++;
        }

        section.getChildren().add(cards);
        return section;
    }

    private VBox venueCard(BusinessModel venue) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(340);
        card.setMinWidth(280);
        card.setMaxWidth(360);

        StackPane image = createVenueImage(venue.getId(), 320, 135, firstPhotoOf(venue));

        Label name = PremiumUI.title(venue.getBusinessName(), 18);
        Label meta = PremiumUI.subtitle("📍 Pune • Verified venue • Owner: " + venue.getOwnerName());
        Label rating = new Label("⭐ " + venueRatingText(venue.getBusinessName()) + " • Live slots • Instant confirmation");
        rating.setStyle("-fx-text-fill: " + PremiumUI.GOLD + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox bottom = new HBox(10);
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label price = new Label(realPriceFor(venue));
        price.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 17px; -fx-font-weight: bold;");

        Button book = PremiumUI.primaryButton("View & Book");
        int venueId = venue.getId();
        book.setOnAction(e -> AuthGuard.requirePlayer(() -> new VenueDetailView(venueId).run()));

        bottom.getChildren().addAll(price, PremiumUI.spacer(), book);

        card.getChildren().addAll(image, name, meta, rating, bottom);
        applyHoverEffect(card);
        return card;
    }


    /** Real rating text for a venue card (matched by name), else "New listing". */
    private String venueRatingText(String businessName) {
        try {
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && v.getName().equalsIgnoreCase(businessName) && v.getRating() > 0) {
                    return String.format(java.util.Locale.US, "%.1f", v.getRating()) + " rating";
                }
            }
        } catch (Exception ignore) {
        }
        return "New listing";
    }

    private String firstPhotoOf(com.sport.model.BusinessModel.BusinessModel b) {
        if (b == null) {
            return null;
        }
        if (b.getPhotos() != null && !b.getPhotos().isEmpty()) {
            return b.getPhotos().get(0);
        }
        return b.getImageData();
    }

    private StackPane createVenueImage(int venueId, double width, double height, String uploadedPhoto) {
        StackPane imageBox = new StackPane();
        imageBox.setPrefSize(width, height);
        imageBox.setMaxWidth(Double.MAX_VALUE);
        imageBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #2d5a4a);" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;" +
                "-fx-border-color: #30363d;"
        );

        javafx.scene.image.ImageView imageView = null;

        // Prefer the partner's uploaded photo.
        if (uploadedPhoto != null && uploadedPhoto.startsWith("data:image")) {
            try {
                String b64 = uploadedPhoto.substring(uploadedPhoto.indexOf(',') + 1);
                byte[] bytes = java.util.Base64.getDecoder().decode(b64);
                javafx.scene.image.Image img = new javafx.scene.image.Image(new java.io.ByteArrayInputStream(bytes));
                imageView = new javafx.scene.image.ImageView(img);
            } catch (Exception ignore) {
                imageView = null;
            }
        }

        String imagePath = getVenueImagePath(venueId);

        try {
            if (imageView == null) {
                java.io.InputStream stream = getClass().getResourceAsStream(imagePath);
                if (stream != null) {
                    javafx.scene.image.Image img = new javafx.scene.image.Image(stream);
                    imageView = new javafx.scene.image.ImageView(img);
                }
            }

            if (imageView != null) {
                imageView.setFitWidth(width);
                imageView.setFitHeight(height);
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);

                imageView.setStyle("-fx-background-radius: 14px;");
                imageBox.getChildren().add(imageView);

                Label overlay = new Label(getVenueImageBadge(venueId));
                overlay.setStyle(
                        "-fx-background-color: rgba(13,17,23,0.72);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 5 10;" +
                        "-fx-background-radius: 14px;"
                );
                StackPane.setAlignment(overlay, Pos.TOP_LEFT);
                StackPane.setMargin(overlay, new Insets(10));

                Label verified = new Label("VERIFIED");
                verified.setStyle(
                        "-fx-background-color: rgba(35,134,54,0.88);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 5 10;" +
                        "-fx-background-radius: 14px;"
                );
                StackPane.setAlignment(verified, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(verified, new Insets(10));

                imageBox.getChildren().addAll(overlay, verified);
                return imageBox;
            }
        } catch (Exception e) {
            System.out.println("Could not load venue image: " + imagePath + " because " + e.getMessage());
        }

        Label fallback = new Label("🏟️");
        fallback.setFont(Font.font("Segoe UI", FontWeight.BOLD, 42));
        fallback.setStyle("-fx-text-fill: white;");
        imageBox.getChildren().add(fallback);
        return imageBox;
    }

    private String getVenueImagePath(int venueId) {
        String path = com.sport.view.Shared.VenueImages.pathFor(venueId);
        return path == null ? "/assets/images/download-1.jpg" : path;
    }

    private String getVenueImageBadge(int venueId) {
        if (venueId == 1) {
            return "FOOTBALL TURF";
        }

        if (venueId == 2) {
            return "BADMINTON COURT";
        }

        if (venueId == 3) {
            return "CRICKET HUB";
        }

        return "SPORTS VENUE";
    }

    /** Real hourly price for a venue card, from the live catalog (id then name). */
    private String realPriceFor(com.sport.model.BusinessModel.BusinessModel business) {
        try {
            com.sport.model.VenueModel.VenueModel byId =
                    com.sport.controller.VenueController.VenueController.getVenueById(business.getId());
            if (byId != null && byId.getPrice() > 0) {
                return "₹" + byId.getPrice() + "/hr";
            }
            for (com.sport.model.VenueModel.VenueModel v :
                    com.sport.controller.VenueController.VenueController.getAllVenues()) {
                if (v.getName() != null && v.getName().equalsIgnoreCase(business.getBusinessName())
                        && v.getPrice() > 0) {
                    return "₹" + v.getPrice() + "/hr";
                }
            }
        } catch (Exception ignore) {
        }
        return "Pricing on view";
    }

    private VBox ecosystemSection() {
        VBox section = new VBox(18);
        section.setPadding(new Insets(0, 60, 0, 60));

        section.getChildren().add(PremiumUI.sectionHeader("One platform for the complete sports ecosystem", null, null));

        FlowPane row = new FlowPane(18, 18);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(
                ecosystemCard("Players", "Book venues, pay securely, track bookings and discover tournaments.", AppSession.isPlayerLoggedIn() ? "Open Player Dashboard" : "Open Player Portal", PremiumUI.GREEN, () -> openPlayerPortal()),
                ecosystemCard("Coaches", "Manage KYC, students, availability, sessions and coaching earnings.", "Coach Login", "#1f6feb", () -> new com.sport.view.CoachView.CoachLoginView().run()),
                ecosystemCard("Partners", "List venues, manage slots, pricing, bookings and business revenue.", "Partner Login", PremiumUI.PURPLE, () -> new com.sport.view.BusinessView.PartnerLoginView().run()),
                ecosystemCard("Admins", "Verify coaches, venues, users and monitor platform activity.", "Admin Console", PremiumUI.RED, () -> new com.sport.view.AdminView.AdminLoginView().run())
        );

        section.getChildren().add(row);
        return section;
    }

    private VBox ecosystemCard(String role, String desc, String buttonText, String color, Runnable action) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(260);
        card.setMinWidth(240);
        card.setMaxWidth(285);

        Label badge = PremiumUI.badge(role.toUpperCase(), color);
        Label title = PremiumUI.title(role, 22);
        Label subtitle = PremiumUI.subtitle(desc);

        Button button = new Button(buttonText);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 9px;" +
                "-fx-cursor: hand;"
        );
        button.setOnAction(e -> action.run());

        card.getChildren().addAll(badge, title, subtitle, button);
        applyHoverEffect(card);
        return card;
    }

    private VBox advancedFeaturesSection() {
        VBox section = new VBox(18);
        section.setPadding(new Insets(0, 60, 0, 60));

        section.getChildren().add(PremiumUI.sectionHeader("Advanced SportSync features", null, null));

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);

        // Let the three columns share the available width and shrink so the grid
        // never forces horizontal overflow on smaller screens.
        for (int c = 0; c < 3; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            cc.setMinWidth(240);
            grid.getColumnConstraints().add(cc);
        }

        grid.add(featureCard("Smart Search", "Filter venues by sport, area, price, availability and popularity."), 0, 0);
        grid.add(featureCard("Protected Access", "Important Player features are available only after login."), 1, 0);
        grid.add(featureCard("Digital Booking Pass", "Confirmed bookings generate a presentation-ready booking receipt."), 2, 0);
        grid.add(featureCard("Role Dashboards", "Separate dashboards for Player, Coach, Partner and Admin workflows."), 0, 1);
        grid.add(featureCard("Verification Flow", "Coach and Partner verification requests are reviewed by Admin."), 1, 1);
        grid.add(featureCard("DAO Ready", "Current demo data is separated through DAO and ready for Firebase later."), 2, 1);

        section.getChildren().add(grid);
        return section;
    }

    private VBox featureCard(String title, String desc) {
        VBox card = PremiumUI.card();
        card.setMinWidth(0);
        card.setMaxWidth(Double.MAX_VALUE);
        Label icon = PremiumUI.badge("PREMIUM", PremiumUI.BLUE);
        Label t = PremiumUI.title(title, 18);
        Label d = PremiumUI.subtitle(desc);
        card.getChildren().addAll(icon, t, d);
        applyHoverEffect(card);
        return card;
    }

    private VBox callToActionSection() {
        VBox section = new VBox(16);
        section.setPadding(new Insets(10, 60, 0, 60));

        VBox card = PremiumUI.glassCard();
        card.setAlignment(Pos.CENTER_LEFT);

        Label title = PremiumUI.title("Ready to play smarter?", 30);
        Label sub = PremiumUI.subtitle("Login as a Player to unlock premium discovery, bookings, notifications, payments and booking history.");

        HBox actions = new HBox(12);

        Button login = PremiumUI.primaryButton(AppSession.isPlayerLoggedIn() ? "Go to Player Dashboard" : "Login as Player");
        login.setOnAction(e -> openPlayerPortal());

        Button explore = PremiumUI.ghostButton("Explore Premium Venues");
        explore.setOnAction(e -> AuthGuard.requirePlayer(() -> new ExploreView().run()));

        actions.getChildren().addAll(login, explore);

        card.getChildren().addAll(title, sub, actions);
        section.getChildren().add(card);
        return section;
    }


    private void openPlayerPortal() {
        if (AppSession.isPlayerLoggedIn()) {
            new com.sport.view.PlayerView.PlayerDashboardView().run();
        } else {
            new com.sport.view.PlayerView.PlayerLoginView().run();
        }
    }

    public static void applyHoverEffect(Pane card) {
        String original = card.getStyle();
        if (original == null) {
            original = "";
        }

        card.setStyle(original + "; -fx-cursor: hand;");
        // Hover scale animation removed: cards no longer change size on mouse-over.
    }
}