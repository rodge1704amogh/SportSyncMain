package com.sport.view.Homepage;

import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.view.Shared.PlayerNavigation;

import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
        Label subtitle = PremiumUI.subtitle("Search and filter admin-verified venues by sport, area, rating and budget.");

        VBox filterCard = PremiumUI.glassCard();

        HBox filters = new HBox(12);
        filters.setAlignment(Pos.CENTER_LEFT);

        TextField search = PremiumUI.searchField("Search venue, sport or locality...");
        search.setPrefWidth(330);
        search.setText(initialQuery);

        // Filter options come from the live catalog (every approved venue's own sport / area) - never a fixed list.
        java.util.List<String> sportOptions = new ArrayList<>();
        sportOptions.add("All Sports");
        sportOptions.addAll(com.sport.controller.ListingController.ListingProfile.venueSports());
        ComboBox<String> sportFilter = new ComboBox<>(FXCollections.observableArrayList(sportOptions));
        sportFilter.setValue("All Sports");
        styleCombo(sportFilter);

        java.util.List<String> areaOptions = new ArrayList<>();
        areaOptions.add("All Areas");
        areaOptions.addAll(com.sport.controller.ListingController.ListingProfile.venueAreas());
        ComboBox<String> areaFilter = new ComboBox<>(FXCollections.observableArrayList(areaOptions));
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
        summary.getChildren().addAll(liveStats());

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
        com.sport.view.Shared.PageRegistry.showing(() -> new ExploreView(initialQuery).run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    /** Catalog-wide numbers computed from the live venues, their published hours and bookings. */
    private java.util.List<javafx.scene.Node> liveStats() {
        int venues = 0;
        int openToday = 0;
        double ratingSum = 0;
        int rated = 0;
        String today = java.time.LocalDate.now().toString(); // dateKeyForSlot() yields the same yyyy-MM-dd form
        for (VenueModel v : VenueController.getAllVenues()) {
            venues++;
            if (v.getRating() > 0) {
                ratingSum += v.getRating();
                rated++;
            }
            try {
                for (com.sport.model.SlotModel.SlotModel s : com.sport.controller.SlotController.SlotController.getVenueSlots(v.getName())) {
                    if (today.equals(com.sport.controller.SlotController.SlotController.dateKeyForSlot(s.getDate()))
                            && com.sport.controller.PlayerController.BookingController.isSlotAvailable(v.getName(), s.getDate(), s.getTimeSlot())) {
                        openToday++;
                    }
                }
            } catch (Exception ignore) {
                // slot store unavailable - count stays as is
            }
        }
        String avg = rated == 0 ? "New" : String.format(java.util.Locale.US, "%.1f★", ratingSum / rated);
        java.util.List<javafx.scene.Node> cards = new ArrayList<>();
        cards.add(PremiumUI.statCard(String.valueOf(venues), venues == 1 ? "Verified venue" : "Verified venues", PremiumUI.BLUE));
        cards.add(PremiumUI.statCard(String.valueOf(openToday), "Open hours today", PremiumUI.GREEN));
        cards.add(PremiumUI.statCard(avg, rated == 0 ? "Ratings" : "Avg rating", PremiumUI.GOLD));
        cards.add(PremiumUI.statCard("Instant", "Confirmation", PremiumUI.PURPLE));
        return cards;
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

            if (area != null && !"All Areas".equals(area) && !areaMatches(venue, area)) {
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

    private boolean areaMatches(VenueItem venue, String wanted) {
        String w = wanted.trim().toLowerCase();
        if (venue.area != null && venue.area.trim().toLowerCase().equals(w)) {
            return true;
        }
        com.sport.controller.ListingController.ListingProfile.Venue profile =
                com.sport.controller.ListingController.ListingProfile.venueByListingName(venue.name);
        if (profile == null) {
            return false;
        }
        String label = profile.locationLabel();
        String addr = profile.address == null ? "" : profile.address;
        return (label != null && label.toLowerCase().contains(w)) || addr.toLowerCase().contains(w);
    }

    private VBox venueCard(VenueItem venue) {
        VBox card = PremiumUI.card();

        HBox top = new HBox(18);
        top.setAlignment(Pos.CENTER_LEFT);

        StackPane icon = createVenueImage(venue.id, venue.icon, venue.photo);

        VBox info = new VBox(6);

        HBox badges = new HBox(8);
        com.sport.controller.ListingController.ListingProfile.Venue profile =
                com.sport.controller.ListingController.ListingProfile.venueByListingName(venue.name);

        badges.getChildren().add(PremiumUI.badge(venue.sport == null || venue.sport.isEmpty() ? "VENUE" : venue.sport.toUpperCase(), PremiumUI.BLUE));
        if (profile == null || profile.verified) {
            badges.getChildren().add(PremiumUI.badge("VERIFIED", PremiumUI.GREEN));
        }
        if (profile != null && profile.has(profile.venueType)) {
            badges.getChildren().add(PremiumUI.badge(profile.venueType.toUpperCase(), PremiumUI.PURPLE));
        }
        int open = profile != null ? profile.openSlots : venue.slots;
        badges.getChildren().add(PremiumUI.badge(open > 0 ? open + " OPEN HOURS" : "NO HOURS YET", open > 0 ? PremiumUI.GOLD : PremiumUI.MUTED));

        Label name = PremiumUI.title(venue.name, 21);
        java.util.List<String> bits = new ArrayList<>();
        String where = profile != null ? profile.locationLabel() : venue.area;
        bits.add(where == null || where.trim().isEmpty() ? "📍 Location not provided" : "📍 " + where.trim());
        bits.add(venue.rating > 0 ? "⭐ " + venue.rating + " rating" : "⭐ New listing");
        if (profile != null && profile.has(profile.ownerName)) {
            bits.add("by " + profile.ownerName);
        }
        Label meta = PremiumUI.subtitle(String.join(" • ", bits));
        meta.setWrapText(true);
        info.getChildren().addAll(badges, name, meta);

        if (profile != null && profile.has(profile.amenities)) {
            Label amenities = PremiumUI.small("Amenities: " + profile.amenities);
            amenities.setWrapText(true);
            amenities.setMaxWidth(560);
            info.getChildren().add(amenities);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox action = new VBox(10);
        action.setAlignment(Pos.CENTER_RIGHT);
        action.setMinWidth(190);

        Label price = new Label(venue.price > 0 ? "₹" + venue.price + "/hr" : "Price on request");
        price.setFont(Font.font("Segoe UI", FontWeight.BOLD, venue.price > 0 ? 23 : 15));
        price.setStyle("-fx-text-fill: " + (venue.price > 0 ? PremiumUI.GREEN : PremiumUI.MUTED) + ";");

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
        Label subtitle = PremiumUI.subtitle("Try changing the sport, area or budget filters. New venues appear here as soon as the admin verifies a partner's application.");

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
