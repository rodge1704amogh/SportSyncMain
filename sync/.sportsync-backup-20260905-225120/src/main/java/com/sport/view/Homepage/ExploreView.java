package com.sport.view.Homepage;

import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.view.Shared.PlayerNavigation;

import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import com.sport.view.Shared.AiVenueSearchView;
import com.sport.view.Shared.SportSplashView;
import java.util.List;

public class ExploreView implements Runnable {
    private String initialQuery = "";
    private final AiVenueSearchView aiSearchBar = new AiVenueSearchView();

    public ExploreView() {
    }

    public ExploreView(String initialQuery) {
        this.initialQuery = initialQuery == null ? "" : initialQuery.replace("⚽", "").replace("🏏", "").replace("🏸", "").trim();
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        Label title = PremiumUI.title("Explore Premium Sports Venues", 31);
        Label subtitle = PremiumUI.subtitle("Search and filter verified venues across Pune by sport, area, rating and budget.");

        VBox filterCard = PremiumUI.glassCard();

        HBox filters = new HBox(12);
        filters.setAlignment(Pos.CENTER_LEFT);

        TextField search = PremiumUI.searchField("Search venue, sport or locality...");
        search.setPrefWidth(330);
        search.setText(initialQuery);

        ComboBox<String> sportFilter = new ComboBox<>(FXCollections.observableArrayList("All Sports", "Football", "Cricket", "Badminton", "Tennis", "Swimming", "Gaming"));
        sportFilter.setValue("All Sports");
        styleCombo(sportFilter);

        ComboBox<String> areaFilter = new ComboBox<>(FXCollections.observableArrayList("All Areas", "Baner", "Kothrud", "Hinjawadi", "Viman Nagar", "Kalyani Nagar"));
        areaFilter.setValue("All Areas");
        styleCombo(areaFilter);

        ComboBox<String> budgetFilter = new ComboBox<>(FXCollections.observableArrayList("Any Budget", "Under ₹500", "₹500 - ₹1000", "Above ₹1000"));
        budgetFilter.setValue("Any Budget");
        styleCombo(budgetFilter);

        Button apply = PremiumUI.primaryButton("Apply Filters");
        Button reset = PremiumUI.ghostButton("Reset");

        filters.getChildren().addAll(search, sportFilter, areaFilter, budgetFilter, apply, reset);

        Label hint = PremiumUI.small("Tip: Try searching 'football Baner', 'badminton under 500', or 'cricket Hinjawadi'.");

        filterCard.getChildren().addAll(filters, hint);

        HBox summary = new HBox(16);
        summary.getChildren().addAll(
                PremiumUI.statCard("12", "Open venues", PremiumUI.BLUE),
                PremiumUI.statCard("38", "Slots today", PremiumUI.GREEN),
                PremiumUI.statCard("4.8★", "Avg rating", PremiumUI.GOLD),
                PremiumUI.statCard("Instant", "Confirmation", PremiumUI.PURPLE)
        );

        VBox resultList = new VBox(16);

        Runnable refresh = () -> populateResults(resultList, search.getText(), sportFilter.getValue(), areaFilter.getValue(), budgetFilter.getValue());

        search.setOnAction(e -> refresh.run());
        apply.setOnAction(e -> refresh.run());
        reset.setOnAction(e -> {
            search.clear();
            sportFilter.setValue("All Sports");
            areaFilter.setValue("All Areas");
            budgetFilter.setValue("Any Budget");
            refresh.run();
        });

        refresh.run();

        content.getChildren().addAll(back, title, subtitle, aiSearchBar, filterCard, summary, PremiumUI.sectionHeader("Recommended venues", null, null), resultList);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private void populateResults(VBox resultList, String query, String sport, String area, String budget) {
        resultList.getChildren().clear();

        List<VenueItem> venues = getVenues();
        String q = query == null ? "" : query.toLowerCase().trim();

        int count = 0;

        for (VenueItem venue : venues) {
            if (!q.isEmpty()) {
                String combined = (venue.name + " " + venue.sport + " " + venue.area).toLowerCase();
                if (!combined.contains(q)) {
                    continue;
                }
            }

            if (sport != null && !"All Sports".equals(sport) && !venue.sport.toLowerCase().contains(sport.toLowerCase())) {
                continue;
            }

            if (area != null && !"All Areas".equals(area) && !venue.area.equalsIgnoreCase(area)) {
                continue;
            }

            if (budget != null && !"Any Budget".equals(budget)) {
                if ("Under ₹500".equals(budget) && venue.price >= 500) {
                    continue;
                }
                if ("₹500 - ₹1000".equals(budget) && (venue.price < 500 || venue.price > 1000)) {
                    continue;
                }
                if ("Above ₹1000".equals(budget) && venue.price <= 1000) {
                    continue;
                }
            }

            resultList.getChildren().add(venueCard(venue));
            count++;
        }

        if (count == 0) {
            resultList.getChildren().add(emptyState());
        }
    }

    private VBox venueCard(VenueItem venue) {
        VBox card = PremiumUI.card();

        HBox top = new HBox(18);
        top.setAlignment(Pos.CENTER_LEFT);

        StackPane icon = createVenueImage(venue.id, venue.icon, venue.photo);

        VBox info = new VBox(6);

        HBox badges = new HBox(8);
        badges.getChildren().addAll(
                PremiumUI.badge(venue.sport.toUpperCase(), PremiumUI.BLUE),
                PremiumUI.badge("VERIFIED", PremiumUI.GREEN),
                PremiumUI.badge(venue.slots + " SLOTS", PremiumUI.GOLD)
        );

        Label name = PremiumUI.title(venue.name, 21);
        Label meta = PremiumUI.subtitle("📍 " + venue.area + ", Pune • " + venue.distance + " km away • ⭐ " + venue.rating + " rating");
        Label amenities = PremiumUI.small("Amenities: floodlights, parking, changing room, drinking water, digital pass enabled.");

        info.getChildren().addAll(badges, name, meta, amenities);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox action = new VBox(10);
        action.setAlignment(Pos.CENTER_RIGHT);
        action.setMinWidth(190);

        Label price = new Label("₹" + venue.price + "/hr");
        price.setFont(Font.font("Segoe UI", FontWeight.BOLD, 23));
        price.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        Button book = PremiumUI.primaryButton("Book Slots");
        book.setOnAction(e -> SportSplashView.play(venue.sport, venue.name, SportSplashView.BOOK,
                () -> new VenueDetailView(venue.id).run()));

        Button details = PremiumUI.ghostButton("View Details");
        details.setOnAction(e -> SportSplashView.play(venue.sport, venue.name, SportSplashView.VIEW,
                () -> new VenueDetailView(venue.id).run()));

        action.getChildren().addAll(price, book, details);

        top.getChildren().addAll(icon, info, spacer, action);
        card.getChildren().add(top);

        HomeView.applyHoverEffect(card);
        return card;
    }

    private VBox emptyState() {
        VBox box = PremiumUI.glassCard();
        box.setAlignment(Pos.CENTER_LEFT);

        Label title = PremiumUI.title("No venues matched your filters", 22);
        Label subtitle = PremiumUI.subtitle("Try changing the sport, area or budget filters. More demo venues can be added through the Business module later.");

        Button reset = PremiumUI.ghostButton("Show all venues");
        reset.setOnAction(e -> new ExploreView().run());

        box.getChildren().addAll(title, subtitle, reset);
        return box;
    }


    private StackPane createVenueImage(int venueId, String fallbackIcon, String uploadedPhoto) {
        StackPane imageBox = new StackPane();
        imageBox.setPrefSize(115, 92);
        imageBox.setMinSize(115, 92);
        imageBox.setMaxSize(115, 92);
        imageBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #2d5a4a);" +
                "-fx-background-radius: 16px;" +
                "-fx-border-radius: 16px;" +
                "-fx-border-color: #30363d;"
        );

        javafx.scene.image.ImageView imageView = null;

        // Prefer the partner-uploaded photo.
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

        // Otherwise fall back to the bundled demo asset.
        if (imageView == null) {
            String imagePath = getVenueImagePath(venueId);
            try {
                java.io.InputStream stream = getClass().getResourceAsStream(imagePath);
                if (stream != null) {
                    javafx.scene.image.Image img = new javafx.scene.image.Image(stream);
                    imageView = new javafx.scene.image.ImageView(img);
                }
            } catch (Exception e) {
                System.out.println("Could not load explore venue image: " + imagePath + " because " + e.getMessage());
            }
        }

        if (imageView != null) {
            imageView.setFitWidth(115);
            imageView.setFitHeight(92);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            imageBox.getChildren().add(imageView);

            Label badge = new Label(getVenueShortBadge(venueId));
            badge.setStyle(
                    "-fx-background-color: rgba(13,17,23,0.72);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 9px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 4 8;" +
                    "-fx-background-radius: 12px;"
            );
            StackPane.setAlignment(badge, Pos.BOTTOM_LEFT);
            StackPane.setMargin(badge, new Insets(8));
            imageBox.getChildren().add(badge);
            return imageBox;
        }

        Label fallback = new Label(fallbackIcon == null ? "🏟️" : fallbackIcon);
        fallback.setFont(Font.font("Segoe UI", FontWeight.BOLD, 34));
        fallback.setStyle("-fx-text-fill: white;");
        imageBox.getChildren().add(fallback);
        return imageBox;
    }

    private String getVenueImagePath(int venueId) {
        String path = com.sport.view.Shared.VenueImages.pathFor(venueId);
        return path == null ? "/assets/images/download-1.jpg" : path;
    }

    private String getVenueShortBadge(int venueId) {
        if (venueId == 1) {
            return "TURF";
        }

        if (venueId == 2) {
            return "COURT";
        }

        if (venueId == 3) {
            return "CRICKET";
        }

        return "VENUE";
    }

    private List<VenueItem> getVenues() {
        ArrayList<VenueItem> list = new ArrayList<>();

        for (VenueModel venue : VenueController.getAllVenues()) {
            java.util.List<String> photos = VenueController.photosFor(venue);
            String photo = photos.isEmpty() ? null : photos.get(0);
            list.add(new VenueItem(
                    venue.getId(),
                    venue.getName(),
                    venue.getSport(),
                    venue.getArea(),
                    venue.getPrice(),
                    venue.getRating(),
                    venue.getDistanceKm(),
                    venue.getSlots(),
                    venue.getIcon(),
                    photo));
        }

        return list;
    }

    private void styleCombo(ComboBox<String> combo) {
        combo.setPrefWidth(155);
        combo.setStyle(
                "-fx-background-color: " + PremiumUI.SURFACE_2 + ";" +
                "-fx-text-fill: " + PremiumUI.TEXT + ";" +
                "-fx-border-color: " + PremiumUI.BORDER + ";" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 4;"
        );
    }

    private static class VenueItem {
        int id;
        String name;
        String sport;
        String area;
        int price;
        double rating;
        double distance;
        int slots;
        String icon;
        String photo; // partner-uploaded photo (base64 data-URL) or null

        VenueItem(int id, String name, String sport, String area, int price, double rating,
                  double distance, int slots, String icon, String photo) {
            this.id = id;
            this.name = name;
            this.sport = sport;
            this.area = area;
            this.price = price;
            this.rating = rating;
            this.distance = distance;
            this.slots = slots;
            this.icon = icon;
            this.photo = photo;
        }
    }
}
