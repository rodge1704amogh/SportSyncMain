package com.sport.view.Homepage;

import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
import com.sport.view.PlayerView.SupportView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class CoachesView implements Runnable {

    private static final String ACCENT = "#a371f7";

    private final ArrayList<CoachModel> coachCache = new ArrayList<>();
    private final HBox statsBox = new HBox(16);
    private final FlowPane sportChips = new FlowPane(8, 8);
    private final TextField searchField = PremiumUI.searchField("Search coach, sport or area...");
    private VBox listBox;

    private String filterSport = "All";

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        try {
            coachCache.addAll(CoachController.getAllCoaches());
        } catch (Exception e) {
            System.out.println("Coach marketplace load failed: " + e.getMessage());
        }

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        listBox = new VBox(12);

        page.getChildren().add(headerRow());
        page.getChildren().add(hero());
        page.getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below

        VBox marketCard = PremiumUI.card();
        marketCard.getChildren().addAll(
                PremiumUI.title("Coach marketplace", 20),
                searchField,
                sportChips,
                listBox
        );
        searchField.setPrefWidth(300);
        searchField.setOnAction(e -> renderList());
        left.getChildren().add(marketCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(whyCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new CoachesView().run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - Coach Marketplace");

        populateStats();
        buildSportChips();
        renderList();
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

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("COACH MARKETPLACE", ACCENT),
                PremiumUI.badge("KYC-VERIFIED COACHES", PremiumUI.GREEN),
                PremiumUI.badge("ADMIN-APPROVED NETWORK", PremiumUI.GOLD)
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title("Train with the best", 32),
                PremiumUI.subtitle(
                        "Browse admin-verified coaching profiles — check level, experience, pricing and specialty, then book a 1-on-1 session in a couple of taps."
                )
        );
        return hero;
    }

    private void populateStats() {
        int count = coachCache.size();
        int sports = 0;
        double ratingSum = 0;
        int rated = 0;
        int minPrice = Integer.MAX_VALUE;

        ArrayList<String> seen = new ArrayList<>();
        for (CoachModel coach : coachCache) {
            if (coach.getSport() != null && !seen.contains(coach.getSport())) {
                seen.add(coach.getSport());
                sports++;
            }
            if (coach.getRating() > 0) {
                ratingSum += coach.getRating();
                rated++;
            }
            if (coach.getPricePerSession() > 0 && coach.getPricePerSession() < minPrice) {
                minPrice = coach.getPricePerSession();
            }
        }

        String avg = rated == 0 ? "—" : String.format("%.1f★", ratingSum / rated);
        String from = minPrice == Integer.MAX_VALUE ? "—" : "₹" + minPrice;

        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(count), "Coaches on network", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(sports), "Sports covered", ACCENT),
                PremiumUI.statCard(avg, "Avg rating", PremiumUI.GOLD),
                PremiumUI.statCard(from, "Sessions from", PremiumUI.GREEN)
        );
    }

    private void buildSportChips() {
        ToggleGroup group = new ToggleGroup();
        sportChips.getChildren().clear();

        ArrayList<String> options = new ArrayList<>();
        options.add("All");
        for (CoachModel coach : coachCache) {
            String sport = coach.getSport();
            if (sport != null && !sport.isBlank() && !options.contains(sport)) {
                options.add(sport);
            }
        }

        for (int i = 0; i < options.size(); i++) {
            String text = options.get(i);
            ToggleButton chip = new ToggleButton(text);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
            }

            chip.setOnAction(e -> {
                filterSport = text;
                for (javafx.scene.Node node : sportChips.getChildren()) {
                    if (node instanceof ToggleButton) {
                        styleChip((ToggleButton) node, node == chip);
                    }
                }
                renderList();
            });

            sportChips.getChildren().add(chip);
        }
    }

    private void renderList() {
        if (listBox == null) {
            return;
        }

        String query = searchField.getText() == null ? "" : searchField.getText().toLowerCase().trim();
        listBox.getChildren().clear();

        int shown = 0;
        for (CoachModel coach : coachCache) {
            String combined = (safe(coach.getName()) + " " + safe(coach.getSport())
                    + " " + safe(coach.getLocation())).toLowerCase();

            if (!query.isEmpty() && !combined.contains(query)) {
                continue;
            }

            if (!"All".equals(filterSport) && !safe(coach.getSport()).equalsIgnoreCase(filterSport)) {
                continue;
            }

            listBox.getChildren().add(coachRow(coach));
            shown++;
        }

        if (shown == 0) {
            listBox.getChildren().add(PremiumUI.subtitle(
                    coachCache.isEmpty()
                            ? "No coaches on the network yet — coaches appear here after KYC verification."
                            : "No coaches matched your search or filter."));
        }
    }

    private VBox coachRow(CoachModel coach) {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label initialsLabel = new Label(initials(coach.getName()));
        initialsLabel.setAlignment(Pos.CENTER);
        initialsLabel.setPrefSize(52, 52);
        initialsLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        initialsLabel.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: " + ACCENT + ";" +
                "-fx-background-radius: 28px;"
        );

        javafx.scene.layout.StackPane avatar = new javafx.scene.layout.StackPane();
        avatar.setPrefSize(52, 52);
        avatar.setMinSize(52, 52);
        avatar.setMaxSize(52, 52);
        String coachPhoto = com.sport.controller.CoachController.CoachController.avatarForEmail(coach.getEmail());
        if (coachPhoto != null) {
            avatar.getChildren().add(com.sport.util.ImageUtil.circularAvatar(coachPhoto, 52));
        } else {
            avatar.getChildren().add(initialsLabel);
        }

        VBox info = new VBox(5);
        Label name = PremiumUI.title(safe(coach.getName()), 17);
        com.sport.controller.ListingController.ListingProfile.Coach profile =
                com.sport.controller.ListingController.ListingProfile.coach(coach.getId());
        java.util.List<String> bits = new java.util.ArrayList<>();
        bits.add((safe(coach.getSport()).isEmpty() ? "Coach" : safe(coach.getSport()) + " Coach"));
        String where = profile != null && profile.has(profile.location) ? profile.location : safe(coach.getLocation());
        if (!where.isEmpty()) {
            bits.add("📍 " + where);
        }
        if (profile != null && profile.has(profile.level)) {
            bits.add(profile.level);
        }
        if (profile != null && profile.has(profile.experience)) {
            bits.add(profile.experience + " exp");
        }
        Label meta = PremiumUI.small(String.join(" • ", bits));
        meta.setWrapText(true);
        String bioText = safe(coach.getBio());
        Label bio = PremiumUI.small(bioText.isEmpty() ? "No bio provided yet." : bioText);
        bio.setWrapText(true);
        bio.setMaxWidth(430);
        info.getChildren().addAll(name, meta, bio);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        boolean hasFee = coach.getPricePerSession() > 0;
        Label price = PremiumUI.title(hasFee ? "₹" + coach.getPricePerSession() : "Fee not set", hasFee ? 18 : 14);
        price.setStyle("-fx-text-fill: " + (hasFee ? PremiumUI.GREEN : PremiumUI.MUTED) + ";");
        Label per = PremiumUI.small(hasFee ? "per session" : "ask the coach");
        Label rating = coach.getRating() > 0
                ? PremiumUI.badge("⭐ " + coach.getRating(), PremiumUI.GOLD)
                : PremiumUI.badge("NEW", PremiumUI.MUTED);

        Button view = PremiumUI.ghostButton("View Profile →");
        view.setOnAction(e -> new CoachProfileView(coach.getId()).run());

        right.getChildren().addAll(price, per, rating, view);

        line.getChildren().addAll(avatar, info, PremiumUI.spacer(), right);
        card.getChildren().add(line);
        return card;
    }

    private VBox whyCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Why SportSync Coaches", 20);

        card.getChildren().addAll(
                title,
                whyRow("Every coach is KYC-verified by admins", PremiumUI.GREEN),
                whyRow("Ratings from real completed sessions", PremiumUI.GOLD),
                whyRow("Digital pass + progress tracking", ACCENT)
        );

        return card;
    }

    private HBox whyRow(String text, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(dot, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button explore = actionButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, explore, tournaments, bookings, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        chip.setStyle(selected
                ? "-fx-background-color: #a371f7; -fx-text-fill: white; -fx-background-radius: 14; -fx-padding: 7 14 7 14; -fx-font-size: 12px; -fx-font-weight: bold;"
                : "-fx-background-color: #161b22; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 7 14 7 14; -fx-font-size: 12px;");
    }

    private String initials(String name) {
        String clean = safe(name);
        if (clean.isBlank()) {
            return "CO";
        }
        String[] parts = clean.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
