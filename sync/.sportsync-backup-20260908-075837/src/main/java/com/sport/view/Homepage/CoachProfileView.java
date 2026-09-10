package com.sport.view.Homepage;

import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
import com.sport.view.PlayerView.CoachSessionBookingView;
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
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachProfileView implements Runnable {

    private static final String ACCENT = "#a371f7";
    private com.sport.controller.ListingController.ListingProfile.Coach profile;

    private int coachId = 1;

    public CoachProfileView() {
    }

    public CoachProfileView(int coachId) {
        this.coachId = coachId;
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        final CoachModel coach = CoachController.getCoachById(coachId);
        if (coach == null) {
            new CoachesView().run(); // coach no longer listed - back to the marketplace
            return;
        }
        this.profile = com.sport.controller.ListingController.ListingProfile.coach(coachId);

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        page.getChildren().add(headerRow());
        page.getChildren().add(hero(coach));

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(aboutCard(coach), skillsCard(coach), availabilityCard(coach));

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(priceCard(coach), policiesCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new CoachProfileView(coachId).run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - " + coach.getName());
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

    private VBox hero(CoachModel coach) {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox top = new HBox(20);
        top.setAlignment(Pos.CENTER_LEFT);

        String coachPhoto = com.sport.controller.CoachController.CoachController.avatarForEmail(coach.getEmail());
        String initialsStyle =
                "-fx-background-color: linear-gradient(to bottom right, #8957e5, #1f6feb);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 60px;" +
                "-fx-font-size: 28px; -fx-font-weight: bold;";
        javafx.scene.layout.StackPane avatar = com.sport.util.ImageUtil.circularAvatarOrInitials(
                coachPhoto, initials(coach.getName()), 88, initialsStyle);

        VBox meta = new VBox(8);
        HBox badges = new HBox(9);
        String sportText = profile != null && profile.has(profile.sport) ? profile.sport : (coach.getSport() == null ? "" : coach.getSport());
        badges.getChildren().add(PremiumUI.badge((sportText.isEmpty() ? "COACH" : sportText.toUpperCase() + " COACH"), ACCENT));
        if (profile == null || profile.verified) {
            badges.getChildren().add(PremiumUI.badge("KYC VERIFIED", PremiumUI.GREEN));
        }
        if (profile != null && profile.has(profile.level)) {
            badges.getChildren().add(PremiumUI.badge(profile.level.toUpperCase(), PremiumUI.BLUE));
        }
        badges.getChildren().add(coach.getRating() > 0
                ? PremiumUI.badge("⭐ " + coach.getRating() + " RATED", PremiumUI.GOLD)
                : PremiumUI.badge("NEW COACH", PremiumUI.MUTED));

        java.util.List<String> bits = new java.util.ArrayList<>();
        if (profile != null && profile.has(profile.experience)) {
            bits.add(profile.experience + " experience");
        }
        String where = profile != null && profile.has(profile.location) ? profile.location : coach.getLocation();
        if (where != null && !where.trim().isEmpty()) {
            bits.add("📍 " + where.trim());
        }
        if (profile != null && profile.sessionsCoached > 0) {
            bits.add(profile.sessionsCoached + " session" + (profile.sessionsCoached == 1 ? "" : "s") + " booked on SportSync");
        }
        bits.add("1-on-1 sessions");
        Label sub = PremiumUI.subtitle(String.join(" • ", bits));
        sub.setWrapText(true);

        meta.getChildren().addAll(badges, PremiumUI.title(coach.getName(), 34), sub);

        top.getChildren().addAll(avatar, meta);
        hero.getChildren().add(top);
        return hero;
    }

    private VBox aboutCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        String bio = coach.getBio() == null ? "" : coach.getBio().trim();
        Label about = PremiumUI.subtitle(bio.isEmpty() ? "This coach hasn't written a bio yet." : bio);
        about.setWrapText(true);
        card.getChildren().addAll(PremiumUI.title("About the coach", 20), about);

        // Verified facts from the KYC application - shown only when provided.
        if (profile != null) {
            javafx.scene.layout.GridPane facts = new javafx.scene.layout.GridPane();
            facts.setHgap(18);
            facts.setVgap(6);
            int row = 0;
            row = factRow(facts, row, "Coaching level", profile.level);
            row = factRow(facts, row, "Experience", profile.experience);
            row = factRow(facts, row, "Certification", profile.certificate);
            row = factRow(facts, row, "Certificates on file", profile.certificateImages > 0 ? profile.certificateImages + " document(s) verified by admin" : null);
            row = factRow(facts, row, "Verified since", profile.verifiedOn);
            row = factRow(facts, row, "Contact", profile.phone);
            if (row > 0) {
                card.getChildren().add(facts);
            }
        }
        return card;
    }

    private int factRow(javafx.scene.layout.GridPane grid, int row, String key, String value) {
        if (value == null || value.trim().isEmpty()) {
            return row;
        }
        Label k = PremiumUI.small(key);
        k.setMinWidth(Label.USE_PREF_SIZE);
        Label v = PremiumUI.title(value.trim(), 13);
        v.setWrapText(true);
        grid.add(k, 0, row);
        grid.add(v, 1, row);
        return row + 1;
    }

    private VBox skillsCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        card.getChildren().add(PremiumUI.title("Typical focus areas for " + (coach.getSport() == null ? "this sport" : coach.getSport()), 20));
        card.getChildren().add(PremiumUI.small("Suggested by sport - confirm the exact session plan with the coach."));

        FlowPane chips = new FlowPane(8, 8);
        for (String skill : skillsFor(coach.getSport())) {
            chips.getChildren().add(skillChip(skill));
        }

        card.getChildren().add(chips);
        return card;
    }

    private Label skillChip(String text) {
        Label chip = new Label(text);
        chip.setPadding(new Insets(7, 14, 7, 14));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-text-fill: " + ACCENT + ";" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );
        return chip;
    }

    private String[] skillsFor(String sport) {
        String lower = sport == null ? "" : sport.toLowerCase();
        if (lower.contains("cricket")) {
            return new String[]{"Top-order batting", "Spin play", "Fast bowling", "Match temperament", "Video analysis"};
        }
        if (lower.contains("badminton")) {
            return new String[]{"Footwork drills", "Smash technique", "Shot selection", "Match strategy", "Agility"};
        }
        if (lower.contains("football")) {
            return new String[]{"Ball control", "Finishing", "Positioning", "Set pieces", "Fitness"};
        }
        return new String[]{"Technique", "Conditioning", "Game strategy", "Video review"};
    }

    private VBox availabilityCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        java.util.List<com.sport.model.SlotModel.SlotModel> slots =
                com.sport.controller.SlotController.SlotController.getCoachSlots(coach.getName());

        HBox header;
        if (slots.isEmpty()) {
            header = PremiumUI.sectionHeader("Availability", null, null);
        } else {
            header = PremiumUI.sectionHeader("Published hours (" + slots.size() + ")", "Book a slot →",
                    () -> new CoachSessionBookingView(coach.getId()).run());
        }
        card.getChildren().add(header);

        if (slots.isEmpty()) {
            // Coach has published no booking hours at all.
            Label none = PremiumUI.subtitle(
                    "No slots available yet. This coach hasn't published any booking hours — "
                            + "booking opens as soon as they add a slot, and you'll be notified.");
            none.setWrapText(true);
            card.getChildren().add(none);
            return card;
        }

        // Show the coach's real published hours; flag dates where every hour is booked.
        FlowPane chips = new FlowPane(10, 10);
        for (com.sport.model.SlotModel.SlotModel s : slots) {
            String range = com.sport.controller.SlotController.SlotController.slotRangeLabel(s);
            boolean booked = isSlotBooked(coach.getName(), s.getDate(), range);
            String title = (s.getDate() == null || s.getDate().trim().isEmpty() ? "Flexible" : s.getDate());
            String sub = range + " • " + (s.getDuration() == null ? "1 hour" : s.getDuration());
            if (booked) {
                chips.getChildren().add(availChip(title + "  (Booked)", sub, "#6b7280"));
            } else {
                chips.getChildren().add(availChip(title, sub, PremiumUI.GREEN));
            }
        }
        card.getChildren().add(chips);

        long openCount = slots.stream()
                .filter(s -> !isSlotBooked(coach.getName(), s.getDate(),
                        com.sport.controller.SlotController.SlotController.slotRangeLabel(s)))
                .count();
        Label note;
        if (openCount <= 0) {
            note = PremiumUI.small("All published hours are currently booked. Check back when the coach adds more.");
            note.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        } else {
            note = PremiumUI.small(openCount + " of " + slots.size() + " published hour(s) open for booking.");
            note.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
        }
        note.setWrapText(true);
        card.getChildren().add(note);
        return card;
    }

    private boolean isSlotBooked(String coachName, String slotDate, String range) {
        return com.sport.controller.PlayerController.BookingController
                .isCoachSlotBooked(coachName, slotDate, range);
    }

    private void openBookingFromCard() {
        CoachModel coach = CoachController.getCoachById(coachId);
        if (coach != null) {
            new CoachSessionBookingView(coach.getId()).run();
        }
    }

    private VBox availChip(String days, String hours, String color) {
        VBox chip = new VBox(2);
        chip.setPadding(new Insets(10, 14, 10, 14));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: " + color + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label d = PremiumUI.title(days, 14);
        Label h = PremiumUI.small(hours);
        chip.getChildren().addAll(d, h);
        return chip;
    }

    private VBox priceCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Pricing", 20);

        boolean hasFee = coach.getPricePerSession() > 0;
        Label perSession = PremiumUI.title(hasFee ? "₹" + coach.getPricePerSession() : "Fee not set", hasFee ? 32 : 22);
        perSession.setStyle("-fx-text-fill: " + (hasFee ? PremiumUI.GREEN : PremiumUI.MUTED) + ";");

        Label packLabel = PremiumUI.small(hasFee ? "per 1-on-1 session, as set by the coach" : "The coach hasn't set a session fee in their KYC form yet.");
        packLabel.setWrapText(true);
        Label packNote = PremiumUI.small(hasFee ? "Billed per session • pay securely at checkout" : "Booking opens once a fee is set.");

        boolean hasSlots = com.sport.controller.SlotController.SlotController.coachHasAnySlots(coach.getName());

        Button book = PremiumUI.primaryButton(!hasFee ? "Fee not set"
                : hasSlots ? "Book 1-on-1 Session • ₹" + coach.getPricePerSession() : "No slots available");
        book.setMaxWidth(Double.MAX_VALUE);
        if (!hasSlots || !hasFee) {
            book.setDisable(true);
        }
        book.setOnAction(e -> new CoachSessionBookingView(coach.getId()).run());

        Label slotNote;
        if (hasSlots) {
            slotNote = PremiumUI.small("per session • pick from the coach's published hours");
        } else {
            slotNote = PremiumUI.small("This coach hasn't published any booking hours yet.");
            slotNote.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        }

        card.getChildren().addAll(title, perSession, slotNote,
                packLabel, packNote, book);
        return card;
    }

    private VBox policiesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Good to know", 20);

        card.getChildren().addAll(
                title,
                policyRow("Free cancellation up to 12h before", PremiumUI.GREEN),
                policyRow("One free reschedule per booking", "#58a6ff"),
                policyRow("Progress report every 5 sessions", ACCENT)
        );

        return card;
    }

    private HBox policyRow(String text, String color) {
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

        Button coaches = actionButton("All Coaches");
        coaches.setOnAction(e -> new CoachesView().run());
        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, coaches, bookings, tournaments, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private String initials(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isBlank()) {
            return "CO";
        }
        String[] parts = clean.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }
}
