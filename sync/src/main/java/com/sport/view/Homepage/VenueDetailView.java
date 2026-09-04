package com.sport.view.Homepage;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.util.ImageUtil;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import com.sport.view.Shared.WeatherCardView;
import com.sport.view.Shared.LocationMapView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class VenueDetailView implements Runnable {

    private static final String ACCENT = "#58a6ff";

    private final int businessId;

    private String selectedDate;
    private String selectedSlot;
    private int slotPrice;
    private int selectedDuration = 1;
    private int players = 6;
    private int venueBasePrice;
    private Label slotStatusLabel;

    private final FlowPane dateChips = new FlowPane(8, 8);
    private final FlowPane slotChips = new FlowPane(8, 8);
    private final FlowPane durationChips = new FlowPane(8, 8);
    private final Label totalLabel = PremiumUI.title("—", 26);
    private final Label summaryLine = PremiumUI.small("Pick a date and slot to see the total");
    private final Button checkout = PremiumUI.primaryButton("Proceed to Secure Checkout →");

    public VenueDetailView() {
        this.businessId = 1;
    }

    public VenueDetailView(int businessId) {
        this.businessId = businessId;
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        // Sport-adaptive splash (~1.6s): a themed animation matched to the
        // venue's sport (football, cricket, badminton, ...), then the page.
        // Brand-new/unknown sports get a generic arena splash but still show
        // their own sport name, so every venue adapts automatically.
        com.sport.view.Shared.SportSplashView.play(
                sportFor(businessId), venueName(), com.sport.view.Shared.SportSplashView.VIEW,
                this::showVenue);
    }

    private void showVenue() {
        VenueModel venue = VenueController.getVenueById(businessId);

        // Resolve identity from the venue catalog first (Firestore-aware); only fall
        // back to the business account, and synthesise one from the venue if it is missing
        // so newly approved venues (e.g. Legacy Arena) never render as "Turf Arena Baner".
        BusinessModel resolved = BusinessController.getBusinessById(businessId);
        String venueTitle = (venue != null && venue.getName() != null && !venue.getName().trim().isEmpty())
                ? venue.getName().trim()
                : (resolved != null ? resolved.getBusinessName() : "Venue #" + businessId);
        String venueArea = (venue != null && venue.getArea() != null && !venue.getArea().trim().isEmpty())
                ? venue.getArea().trim() : "Pune";
        final BusinessModel business;
        if (resolved != null) {
            business = resolved;
        } else {
            business = new BusinessModel(businessId, venueTitle, "Venue Partner", "", "", 1, "password123");
        }
        int basePrice = venue != null ? venue.getPrice() : basePriceFor(businessId);
        this.venueBasePrice = basePrice;
        String sportLabel = venue != null ? venue.getSport() : sportFor(businessId);

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        page.getChildren().add(headerRow(business));

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(
                photoGalleryCard(venue),
                heroCard(business, sportLabel, basePrice, venue != null ? venue.getRating() : 0),
                bookingCard(basePrice),
                summaryCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(
                new WeatherCardView(businessId),
        new LocationMapView(businessId),
                venueFactsCard(business),
                priceCard(basePrice),
                policiesCard(),
                quickActionsCard());

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - " + venueTitle);
    }

    private HBox headerRow(BusinessModel business) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        row.getChildren().addAll(back, PremiumUI.spacer(),
                PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName().toUpperCase(), ACCENT));
        return row;
    }

    /**
     * Gallery of the photos the partner uploaded at onboarding. Shown as soon as
     * the venue is approved and slots are added (photos come from the approved
     * venue/business record). If none exist, nothing is rendered.
     */
    private VBox photoGalleryCard(VenueModel venue) {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(16));

        java.util.List<String> photos = VenueController.photosFor(venue);
        if (photos == null || photos.isEmpty()) {
            card.getChildren().clear();
            card.setManaged(false);
            card.setVisible(false);
            return card;
        }

        card.getChildren().add(PremiumUI.title("Venue photos", 18));
        card.getChildren().add(PremiumUI.small("Photos shared by the venue partner."));

        javafx.scene.layout.FlowPane strip = new javafx.scene.layout.FlowPane(10, 10);
        for (String data : photos) {
            javafx.scene.image.ImageView img = ImageUtil.imageViewFromData(data, 230, 160);
            img.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 10;");
            strip.getChildren().add(img);
        }
        card.getChildren().add(strip);
        return card;
    }

    private VBox heroCard(BusinessModel business, String sportLabel, int basePrice, double venueRating) {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge(sportLabel.toUpperCase(), ACCENT),
                PremiumUI.badge("VERIFIED VENUE", PremiumUI.GREEN),
                PremiumUI.badge("₹" + basePrice + "/HR BASE", PremiumUI.GOLD)
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title(business.getBusinessName(), 34),
                PremiumUI.subtitle(
                        (venueRating > 0
                                ? String.format(java.util.Locale.ROOT, "⭐ %.1f player rating", venueRating)
                                : "⭐ New venue — be one of the first to book")
                        + (business != null && business.getOwnerName() != null && !business.getOwnerName().trim().isEmpty()
                                && !"Venue Partner".equals(business.getOwnerName())
                            ? " • Managed by " + business.getOwnerName() : "")
                        + " • Floodlights, parking, changing rooms and digital-pass check-in."
                )
        );
        return hero;
    }

    private VBox bookingCard(int basePrice) {
        VBox card = PremiumUI.card();

        card.getChildren().add(PremiumUI.title("Build your booking", 20));

        card.getChildren().add(PremiumUI.small("1. Pick a date"));
        buildDateChips();
        card.getChildren().add(dateChips);

        card.getChildren().add(PremiumUI.small("2. Pick a slot (only hours this venue has published)"));
        card.getChildren().add(slotChips);

        slotStatusLabel = new Label("Pick a date to see this venue's published hours.");
        slotStatusLabel.setWrapText(true);
        slotStatusLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
        card.getChildren().add(slotStatusLabel);
        buildSlotChips(basePrice);

        card.getChildren().add(PremiumUI.small("3. Duration"));
        buildDurationChips();
        card.getChildren().add(durationChips);

        card.getChildren().add(PremiumUI.small("4. Players"));
        card.getChildren().add(playerStepper());

        return card;
    }

    private void buildDateChips() {
        ToggleGroup group = new ToggleGroup();
        dateChips.getChildren().clear();

        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE, dd MMM");

        for (int i = 0; i < 6; i++) {
            LocalDate day = LocalDate.now().plusDays(i);
            String label = i == 0 ? "Today • " + day.format(format) : day.format(format);

            ToggleButton chip = new ToggleButton(label);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
                selectedDate = label;
            }

            chip.setOnAction(e -> {
                selectedDate = label;
                restyle(dateChips, chip);
                buildSlotChips(venueBasePrice);
                refreshTotal();
            });

            dateChips.getChildren().add(chip);
        }
    }

    /**
     * Builds the slot chips STRICTLY from the hours the venue partner published
     * (SlotController) for the selected date. Hours the partner never published
     * are not offered. Booked published hours are disabled via
     * {@link #applySlotAvailability()}. When nothing is published/bookable the
     * area shows an honest "No slots available / All booked" message.
     */
    private void buildSlotChips(int basePrice) {
        ToggleGroup group = new ToggleGroup();
        slotChips.getChildren().clear();

        java.util.List<com.sport.model.SlotModel.SlotModel> published = (selectedDate == null)
                ? java.util.Collections.emptyList()
                : com.sport.controller.SlotController.SlotController.getVenueSlotsForDate(venueName(), selectedDate);

        int index = 0;
        for (com.sport.model.SlotModel.SlotModel s : published) {
            String start = s.getTimeSlot() == null ? "" : s.getTimeSlot().trim();
            if (start.isEmpty()) {
                continue;
            }
            int price = basePrice > 0 ? basePrice : 0;
            String range = com.sport.controller.SlotController.SlotController.slotRangeLabel(s);
            String label = range + "  •  ₹" + price;
            final String slotTime = start;

            ToggleButton chip = new ToggleButton(label);
            chip.setToggleGroup(group);
            chip.setUserData(slotTime);
            styleChip(chip, false);

            chip.setOnAction(e -> {
                selectedSlot = slotTime;
                slotPrice = price;
                applySlotAvailability();
                refreshTotal();
            });

            slotChips.getChildren().add(chip);
            index++;
        }

        applySlotAvailability();
        updateSlotStatus(published);
    }

    /** Honest availability line under the slots for the currently picked date. */
    private void updateSlotStatus(java.util.List<com.sport.model.SlotModel.SlotModel> published) {
        if (slotStatusLabel == null) {
            return;
        }
        boolean venueHasAny = com.sport.controller.SlotController.SlotController.venueHasAnySlots(venueName());

        if (published.isEmpty()) {
            if (!venueHasAny) {
                slotStatusLabel.setText("This venue hasn't published any booking hours yet. Please check back later.");
            } else {
                slotStatusLabel.setText("No slots published on " + selectedDate
                        + ". Pick another date — all hours on this date are booked or unavailable.");
            }
            slotStatusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        } else {
            long open = published.stream()
                    .filter(s -> !BookingController.isSlotBooked(venueName(), selectedDate,
                            s.getTimeSlot() == null ? "" : s.getTimeSlot().trim()))
                    .count();
            if (open <= 0) {
                slotStatusLabel.setText("All published hours on " + selectedDate + " are booked. Pick a sold-out hour and Join Waitlist below.");
                slotStatusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            } else {
                slotStatusLabel.setText(open + " published hour(s) open on " + selectedDate + ".");
                slotStatusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
            }
        }
        slotStatusLabel.setWrapText(true);
    }

    /**
     * Marks sold-out slots visually but keeps them SELECTABLE, so a player can
     * still pick a booked hour and join its waitlist. Checkout stays guarded
     * server-side via BookingController.isSlotBooked.
     */
    private void applySlotAvailability() {
        for (javafx.scene.Node node : slotChips.getChildren()) {
            if (!(node instanceof ToggleButton)) {
                continue;
            }
            ToggleButton chip = (ToggleButton) node;
            Object data = chip.getUserData();
            String slotTime = data instanceof String ? (String) data : chip.getText().split("•")[0].trim();

            boolean booked = BookingController.isSlotBooked(venueName(), selectedDate, slotTime);

            if (booked) {
                if (!chip.getText().contains("SOLD OUT")) {
                    chip.setText(chip.getText() + "  •  SOLD OUT");
                }
                chip.setStyle("-fx-background-color: #21262d; -fx-text-fill: #f85149;"
                        + " -fx-border-color: #f85149; -fx-background-radius: 14; -fx-border-radius: 14;"
                        + " -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
            } else {
                styleChip(chip, chip.isSelected());
            }
        }
    }

    private void buildDurationChips() {
        ToggleGroup group = new ToggleGroup();
        durationChips.getChildren().clear();

        String[] options = {"1 hour", "2 hours", "3 hours"};

        for (int i = 0; i < options.length; i++) {
            int hours = i + 1;
            ToggleButton chip = new ToggleButton(options[i]);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
            }

            chip.setOnAction(e -> {
                selectedDuration = hours;
                restyle(durationChips, chip);
                refreshTotal();
            });

            durationChips.getChildren().add(chip);
        }
    }

    private HBox playerStepper() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Button minus = PremiumUI.ghostButton("−");
        Button plus = PremiumUI.ghostButton("+");
        Label count = PremiumUI.title(players + " players", 16);
        count.setPrefWidth(110);
        count.setAlignment(Pos.CENTER);

        minus.setOnAction(e -> {
            if (players > 1) {
                players--;
                count.setText(players + " players");
                refreshTotal(); // keep the booking summary/checkout total in sync live
            }
        });
        plus.setOnAction(e -> {
            if (players < 22) {
                players++;
                count.setText(players + " players");
                refreshTotal(); // keep the booking summary/checkout total in sync live
            }
        });

        box.getChildren().addAll(minus, count, plus, PremiumUI.spacer(),
                PremiumUI.small("Max 22 per slot (demo policy)"));
        return box;
    }

    private void restyle(FlowPane pane, ToggleButton active) {
        for (javafx.scene.Node node : pane.getChildren()) {
            if (node instanceof ToggleButton) {
                styleChip((ToggleButton) node, node == active);
            }
        }
    }

    private void refreshTotal() {
        if (selectedSlot == null || selectedDate == null) {
            return;
        }
        int total = slotPrice * selectedDuration;
        totalLabel.setText("₹" + total);
        totalLabel.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");
        summaryLine.setText(selectedDate + " • " + selectedSlot + " • "
                + selectedDuration + "h • " + players + " players");
        checkout.setText("Proceed to Secure Checkout →  ₹" + total);
    }

    private VBox summaryCard() {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(20));

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getChildren().addAll(PremiumUI.title("Booking total", 20), PremiumUI.spacer(), totalLabel);

        checkout.setMaxWidth(Double.MAX_VALUE);
        checkout.setOnAction(e -> {
            if (selectedSlot == null || selectedDate == null) {
                summaryLine.setText("Pick a date and slot first.");
                summaryLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }

            // The hour must be one the venue partner PUBLISHED, and still free.
            boolean published = false;
            for (com.sport.model.SlotModel.SlotModel s
                    : com.sport.controller.SlotController.SlotController.getVenueSlotsForDate(venueName(), selectedDate)) {
                String start = s.getTimeSlot() == null ? "" : s.getTimeSlot().trim();
                if (start.equalsIgnoreCase(selectedSlot == null ? "" : selectedSlot.trim())) {
                    published = true;
                    break;
                }
            }
            if (!published) {
                summaryLine.setText("Please pick a booking hour this venue has published.");
                summaryLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                buildSlotChips(venueBasePrice);
                return;
            }

            // Double-booking guard (server-side logic): refuse an already-booked slot.
            if (BookingController.isSlotBooked(venueName(), selectedDate, selectedSlot)) {
                applySlotAvailability();
                summaryLine.setText("Sorry, that slot was just booked. Please pick another slot.");
                summaryLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }

            new PaymentView(venueName(), sportFor(businessId), selectedDate, selectedSlot,
                    selectedDuration, players, slotPrice * selectedDuration, "VENUE_DETAIL").run();
        });

        Button waitlistBtn = new Button("Join Waitlist (notify me if this sells out)");
        waitlistBtn.setMaxWidth(Double.MAX_VALUE);
        waitlistBtn.setStyle(
                "-fx-background-color: #21262d; -fx-text-fill: #d29922; -fx-font-weight: bold;"
                        + " -fx-font-size: 13px; -fx-padding: 11 18; -fx-background-radius: 8px;"
                        + " -fx-border-color: #d29922; -fx-border-radius: 8px; -fx-cursor: hand;");
        waitlistBtn.setOnAction(e -> openJoinWaitlist());

        card.getChildren().addAll(top, summaryLine, checkout, waitlistBtn);
        return card;
    }

    /** Join-waitlist modal: queue a sold-out slot; option for zero-touch auto-booking. */
    private void openJoinWaitlist() {
        com.sport.view.Shared.WaitlistJoinDialog.open(
                venueName(), sportFor(businessId), selectedDate, selectedSlot,
                selectedDuration, players, slotPrice * selectedDuration, null);
    }

    private String venueName() {
        // Prefer the venue catalog (Firestore-aware, drives the photos) so newly
        // added venues like Legacy Arena resolve to their real name.
        VenueModel venue = VenueController.getVenueById(businessId);
        if (venue != null && venue.getName() != null && !venue.getName().trim().isEmpty()) {
            return venue.getName().trim();
        }
        BusinessModel business = BusinessController.getBusinessById(businessId);
        if (business != null && business.getBusinessName() != null && !business.getBusinessName().trim().isEmpty()) {
            return business.getBusinessName().trim();
        }
        return "Venue #" + businessId;
    }

    private VBox venueFactsCard(BusinessModel business) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Venue Details", 20);

        card.getChildren().addAll(
                title,
                factRow("Owner", business.getOwnerName()),
                factRow("Contact", business.getPhone()),
                factRow("Email", business.getEmail()),
                factRow("Locations", String.valueOf(business.getVenueCount()))
        );

        return card;
    }

    private HBox factRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value == null ? "—" : value, 14);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox priceCard(int basePrice) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Rate Card", 20);
        int peak = (int) Math.round(basePrice * 1.25 / 25.0) * 25;

        card.getChildren().addAll(
                title,
                factRow("Morning / Day", "₹" + basePrice + " / hr"),
                factRow("Evening peak", "₹" + peak + " / hr"),
                factRow("Digital pass", "Free"),
                factRow("Cancellation", "Free 12h before slot")
        );

        return card;
    }

    private VBox policiesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Good To Know", 20);

        card.getChildren().addAll(
                title,
                knowRow("Payment confirms your slot instantly", PremiumUI.GREEN),
                knowRow("Carry the digital pass to check-in", ACCENT),
                knowRow("Refunds for venue-side cancellations", "#d29922")
        );

        return card;
    }

    private HBox knowRow(String text, String color) {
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

        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button explore = actionButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new com.sport.view.PlayerView.SupportView().run());

        card.getChildren().addAll(title, bookings, tournaments, explore, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        chip.setStyle(selected
                ? "-fx-background-color: #1f6feb; -fx-text-fill: white; -fx-background-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-font-weight: bold;"
                : "-fx-background-color: #161b22; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
    }

    private int basePriceFor(int id) {
        if (id == 2) {
            return 400;
        }
        if (id == 3) {
            return 1200;
        }
        if (id == 4) {
            return 700;
        }
        if (id == 5) {
            return 550;
        }
        if (id == 6) {
            return 250;
        }
        return 900;
    }

    private String sportFor(int id) {
        // Resolve the real sport from the venue catalog so new venues don't
        // fall back to the seeded id-1 (Football) label.
        VenueModel venue = VenueController.getVenueById(id);
        if (venue != null && venue.getSport() != null && !venue.getSport().trim().isEmpty()) {
            return venue.getSport().trim();
        }
        if (id == 2) {
            return "Badminton";
        }
        if (id == 3) {
            return "Cricket";
        }
        if (id == 4) {
            return "Tennis";
        }
        if (id == 5) {
            return "Swimming";
        }
        if (id == 6) {
            return "Gaming";
        }
        return "Sport";
    }
}