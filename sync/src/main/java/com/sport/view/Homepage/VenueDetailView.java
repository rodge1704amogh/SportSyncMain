package com.sport.view.Homepage;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.util.ImageUtil;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import com.sport.view.Shared.WeatherCardView;
import com.sport.view.Shared.LocationMapView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
    private com.sport.controller.ListingController.ListingProfile.Venue profile;
    private Label slotStatusLabel;

    private final FlowPane dateChips = new FlowPane(8, 8);
    private final FlowPane slotChips = new FlowPane(8, 8);
    private final FlowPane durationChips = new FlowPane(8, 8);
    private final Label totalLabel = PremiumUI.title("—", 26);
    private final Label summaryLine = PremiumUI.small("Pick a date and slot to see the total");
    private final Button checkout = PremiumUI.primaryButton("Proceed to Secure Checkout →");
    /** Booked slot the player tapped (waitlist candidate); null when a free slot is selected. */
    private String waitlistSlot;
    private final Button waitlistBtn = PremiumUI.ghostButton("\u23f3 Join Waitlist");
    private final Label waitlistLine = PremiumUI.small("");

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

        // Every fact on this page comes from the approved application / live catalog - nothing is assumed.
        final com.sport.controller.ListingController.ListingProfile.Venue profile =
                com.sport.controller.ListingController.ListingProfile.venue(businessId);
        if (profile == null) {
            new ExploreView().run(); // listing no longer exists (e.g. removed) - back to the catalog
            return;
        }
        this.profile = profile;
        VenueModel venue = VenueController.getVenueById(profile.id);
        int basePrice = profile.price;
        this.venueBasePrice = basePrice;
        String sportLabel = profile.has(profile.sport) ? profile.sport : "Venue";

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        page.getChildren().add(headerRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(
                photoGalleryCard(venue),
                heroCard(sportLabel, basePrice),
                bookingCard(basePrice),
                summaryCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(
                new WeatherCardView(profile.locationLabel(), profile.sport, profile.venueType),
                new LocationMapView(profile.geocodeQuery(), profile.locationLabel(), profile.locationUrl),
                venueFactsCard(),
                priceCard(basePrice),
                policiesCard(),
                quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new VenueDetailView(businessId).run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - " + profile.name);
    }

    private HBox headerRow() {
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

    private VBox heroCard(String sportLabel, int basePrice) {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().add(PremiumUI.badge(sportLabel.toUpperCase(), ACCENT));
        if (profile.verified) {
            badges.getChildren().add(PremiumUI.badge("VERIFIED VENUE", PremiumUI.GREEN));
        }
        if (profile.has(profile.venueType)) {
            badges.getChildren().add(PremiumUI.badge(profile.venueType.toUpperCase(), PremiumUI.PURPLE));
        }
        badges.getChildren().add(basePrice > 0
                ? PremiumUI.badge("₹" + basePrice + "/HR BASE", PremiumUI.GOLD)
                : PremiumUI.badge("PRICE NOT SET", PremiumUI.MUTED));

        // Second line: only facts that exist on the application / live data.
        java.util.List<String> bits = new java.util.ArrayList<>();
        bits.add(profile.rating > 0
                ? String.format(java.util.Locale.US, "⭐ %.1f rating", profile.rating)
                : "⭐ New listing • no ratings yet");
        if (profile.has(profile.ownerName)) {
            bits.add("Managed by " + profile.ownerName);
        }
        if (profile.has(profile.locationLabel())) {
            bits.add("📍 " + profile.locationLabel());
        }
        if (profile.publishedSlots > 0) {
            bits.add(profile.openSlots + " of " + profile.publishedSlots + " published hours open");
        }
        Label line = PremiumUI.subtitle(String.join(" • ", bits));
        line.setWrapText(true);

        hero.getChildren().addAll(badges, PremiumUI.title(profile.name, 34), line);

        String amenities = profile.has(profile.amenities) ? profile.amenities : null;
        if (amenities != null) {
            Label am = PremiumUI.small("Amenities: " + amenities);
            am.setWrapText(true);
            hero.getChildren().add(am);
        }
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
        startSlotPolling();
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
            if (com.sport.controller.SlotController.SlotController.isExpired(s)) {
                continue; // the hour has started - discarded automatically, never offered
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
                waitlistSlot = null;
                waitlistBtn.setVisible(false);
                waitlistBtn.setManaged(false);
                waitlistLine.setText("");
                restyle(slotChips, chip);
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
                    .filter(s -> !com.sport.controller.WaitlistController.WaitlistController.isSlotHeld(venueName(), selectedDate,
                            s.getTimeSlot() == null ? "" : s.getTimeSlot().trim()))
                    .count();
            if (open <= 0) {
                slotStatusLabel.setText("All published hours on " + selectedDate + " are booked. Try another date.");
                slotStatusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            } else {
                slotStatusLabel.setText(open + " published hour(s) open on " + selectedDate + ".");
                slotStatusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
            }
        }
        slotStatusLabel.setWrapText(true);
    }

    /**
     * Marks any slot that is already booked for the currently selected date as
     * disabled ("BOOKED"), so another player cannot book the same slot again.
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

            // Booked slots stay clickable: tapping one arms the waitlist for that hour.
            chip.setDisable(false);
            if (booked && heldByMe(slotTime)) {
                chip.setSelected(false);
                String base = chip.getText().split("\u2022")[0].trim();
                chip.setText(base + "  \u2022  BOOKED BY YOU");
                chip.setStyle("-fx-background-color: #0f2a3a; -fx-text-fill: #58a6ff;"
                        + " -fx-border-color: #1f6feb; -fx-background-radius: 14; -fx-border-radius: 14;"
                        + " -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-cursor: hand;");
                chip.setTooltip(new javafx.scene.control.Tooltip("This is your booking. Cancel it from My Bookings to free the hour."));
                chip.setOnAction(e -> {
                    chip.setSelected(false);
                    selectedSlot = null;
                    refreshTotal();
                    waitlistLine.setText("You already hold " + base + " on " + selectedDate + ". Manage it under My Bookings.");
                    waitlistLine.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px;");
                    waitlistBtn.setVisible(false);
                    waitlistBtn.setManaged(false);
                });
                if (slotTime.equals(selectedSlot)) {
                    selectedSlot = null;
                    refreshTotal();
                }
            } else if (booked) {
                chip.setSelected(false);
                long[] q = com.sport.controller.WaitlistController.WaitlistController
                        .slotSummary(venueName(), selectedDate, slotTime);
                int waiting = (int) (q[0] + q[1]);
                int myPos = AppSession.getEmail() == null ? -1 : com.sport.controller.WaitlistController.WaitlistController
                        .positionFor(venueName(), selectedDate, slotTime, AppSession.getEmail());
                String base = chip.getText().split("\u2022")[0].trim();
                chip.setText(base + "  \u2022  FULL"
                        + (q[1] > 0 ? " \u2022 held " + Math.max(1, q[2] / 60000L) + " min" : "")
                        + (waiting > 0 ? " \u2022 " + waiting + " waiting" : "")
                        + (myPos > 0 ? " \u2022 you're #" + myPos : ""));
                chip.setStyle("-fx-background-color: #2a1f1f; -fx-text-fill: #f0883e;"
                        + " -fx-border-color: #6e3b1f; -fx-background-radius: 14; -fx-border-radius: 14;"
                        + " -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-cursor: hand;");
                chip.setTooltip(new javafx.scene.control.Tooltip("This hour is booked. Tap to join the waitlist - "
                        + "we hold it for you the moment it opens up."));
                chip.setOnAction(e -> {
                    chip.setSelected(false);
                    waitlistSlot = slotTime;
                    selectedSlot = null;
                    refreshTotal();
                    waitlistLine.setText(base + " on " + selectedDate + " is full"
                            + (waiting > 0 ? " (" + waiting + " already waiting)" : "")
                            + ". Join the waitlist and we'll hold it for you when it opens.");
                    waitlistLine.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 12px;");
                    waitlistBtn.setVisible(true);
                    waitlistBtn.setManaged(true);
                });
                if (slotTime.equals(selectedSlot)) {
                    selectedSlot = null;
                    refreshTotal();
                }
            } else if (com.sport.controller.WaitlistController.WaitlistController.isSlotHeld(venueName(), selectedDate, slotTime)) {
                // Freed, but reserved for the waitlist player who was offered it - nobody else can take it yet.
                chip.setSelected(false);
                long[] q = com.sport.controller.WaitlistController.WaitlistController.slotSummary(venueName(), selectedDate, slotTime);
                String base = chip.getText().split("\u2022")[0].trim();
                chip.setText(base + "  \u2022  HELD for waitlist \u2022 " + Math.max(1, q[2] / 60000L) + " min");
                chip.setStyle("-fx-background-color: #1f2a1f; -fx-text-fill: #3fb950;"
                        + " -fx-border-color: #2ea043; -fx-background-radius: 14; -fx-border-radius: 14;"
                        + " -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-cursor: hand;");
                chip.setTooltip(new javafx.scene.control.Tooltip("A waitlisted player has this hour on hold. "
                        + "If they pass, it goes to the next in line - join the queue to be next."));
                chip.setOnAction(e -> {
                    chip.setSelected(false);
                    waitlistSlot = slotTime;
                    selectedSlot = null;
                    refreshTotal();
                    waitlistLine.setText(base + " on " + selectedDate + " is on hold for a waitlisted player."
                            + " Join the queue to be next if they pass.");
                    waitlistLine.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                    waitlistBtn.setVisible(true);
                    waitlistBtn.setManaged(true);
                });
                if (slotTime.equals(selectedSlot)) {
                    selectedSlot = null;
                    refreshTotal();
                }
            } else if (slotTime.equals(waitlistSlot)) {
                // The slot the player was waiting on is free again: clear the waitlist prompt.
                waitlistSlot = null;
                waitlistBtn.setVisible(false);
                waitlistBtn.setManaged(false);
                waitlistLine.setText("Good news - " + slotTime + " just opened up. Pick it and book.");
                waitlistLine.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        }
    }

    /** Re-checks availability every few seconds so FULL / HELD / open states follow other users' actions. */
    private javafx.animation.Timeline slotPoll;
    private String lastSlotFingerprint;

    /** True when the signed-in player owns the live booking for this hour. */
    private boolean heldByMe(String slotTime) {
        String me = AppSession.getEmail();
        if (me == null || me.isEmpty()) {
            return false;
        }
        for (com.sport.model.PlayerModel.BookingModel b : com.sport.controller.PlayerController.PlayerStats.myBookings()) {
            if (b == null || b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL")) {
                continue;
            }
            if (b.getVenueName() != null && b.getVenueName().trim().equalsIgnoreCase(venueName().trim())
                    && com.sport.controller.WaitlistController.WaitlistController.slotKey(venueName(), b.getBookingDate(), b.getTimeSlot())
                       .equalsIgnoreCase(com.sport.controller.WaitlistController.WaitlistController.slotKey(venueName(), selectedDate, slotTime))) {
                return true;
            }
        }
        return false;
    }

    /** Rebuilds the hour chips from live data (FULL -> open, open -> FULL, HELD countdown) keeping the pick. */
    private void refreshSlotChipsLive() {
        String keep = selectedSlot;
        buildSlotChips(venueBasePrice);
        if (keep == null) {
            return;
        }
        for (javafx.scene.Node n : slotChips.getChildren()) {
            if (n instanceof ToggleButton && keep.equals(((ToggleButton) n).getUserData())) {
                ToggleButton chip = (ToggleButton) n;
                if (!chip.getText().contains("FULL") && !chip.getText().contains("HELD")) {
                    selectedSlot = keep;
                    chip.setSelected(true);
                    restyle(slotChips, chip);
                    refreshTotal();
                }
            }
        }
    }

    private void startSlotPolling() {
        if (slotPoll != null) {
            return;
        }
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", 5));
        slotPoll = new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.seconds(seconds), ev -> {
            if (slotChips.getScene() == null) {
                slotPoll.stop();
                slotPoll = null;
                return;
            }
            new Thread(() -> {
                String fp;
                try {
                    // minute bucket so "held N min" countdowns tick even when nothing else changed
                    fp = com.sport.view.Shared.LiveRefresh.fingerprint() + "|m" + (System.currentTimeMillis() / 60000L);
                } catch (Exception ex) {
                    return;
                }
                javafx.application.Platform.runLater(() -> {
                    if (lastSlotFingerprint != null && !lastSlotFingerprint.equals(fp)) {
                        refreshSlotChipsLive();
                    }
                    lastSlotFingerprint = fp;
                });
            }, "venue-slot-live").start();
        }));
        slotPoll.setCycleCount(javafx.animation.Animation.INDEFINITE);
        slotPoll.play();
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
            }
        });
        plus.setOnAction(e -> {
            if (players < 22) {
                players++;
                count.setText(players + " players");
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

            // The hour may have started while this page was open: never send it to payment.
            if (BookingController.slotHasPassed(selectedDate, selectedSlot)) {
                selectedSlot = null;
                buildSlotChips(venueBasePrice);
                refreshTotal();
                summaryLine.setText("That hour has already started and is no longer bookable. Please pick another slot.");
                summaryLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            // Double-booking guard (server-side logic): refuse an already-booked slot.
            if (BookingController.isSlotBooked(venueName(), selectedDate, selectedSlot)) {
                applySlotAvailability();
                summaryLine.setText("Sorry, that slot was just booked. Please pick another slot.");
                summaryLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }

            final String payVenue = venueName();
            final String paySport = sportLabel();
            final String payDate = selectedDate;
            final String paySlot = selectedSlot;
            final int payDuration = selectedDuration;
            final int payPlayers = players;
            final int payAmount = slotPrice * selectedDuration;
            com.sport.view.Shared.SportSplashView.play(paySport, payVenue, com.sport.view.Shared.SportSplashView.BOOK,
                    () -> new PaymentView(payVenue, paySport, payDate, paySlot,
                            payDuration, payPlayers, payAmount, "VENUE_DETAIL").run());
        });

        // ---- Waitlist (shown when the player taps a FULL slot) ----
        waitlistBtn.setMaxWidth(Double.MAX_VALUE);
        waitlistBtn.setVisible(false);
        waitlistBtn.setManaged(false);
        waitlistLine.setWrapText(true);
        waitlistBtn.setOnAction(e -> {
            final String slot = waitlistSlot;
            if (slot == null || selectedDate == null) {
                waitlistLine.setText("Tap a FULL hour above to join its waitlist.");
                waitlistLine.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            final int price = venueBasePrice > 0 ? venueBasePrice : slotPrice;
            AuthGuard.requirePlayer(() -> com.sport.view.Shared.WaitlistJoinDialog.open(
                    venueName(), sportLabel(), selectedDate, slot,
                    selectedDuration, players, price * selectedDuration,
                    () -> {
                        int pos = com.sport.controller.WaitlistController.WaitlistController
                                .positionFor(venueName(), selectedDate, slot, AppSession.getEmail());
                        waitlistLine.setText("You're on the waitlist for " + slot + " on " + selectedDate
                                + (pos > 0 ? " (position #" + pos + ")" : "")
                                + ". Track it under My Dashboard \u2192 My Waitlists.");
                        waitlistLine.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px; -fx-font-weight: bold;");
                        waitlistBtn.setVisible(false);
                        waitlistBtn.setManaged(false);
                        applySlotAvailability();
                    }));
        });

        card.getChildren().addAll(top, summaryLine, checkout, waitlistLine, waitlistBtn);
        return card;
    }

    /** Catalog name of this venue - bookings, slots and waitlists are keyed by it. */
    private String venueName() {
        return profile != null ? profile.name : "";
    }

    private String sportLabel() {
        return profile != null && profile.has(profile.sport) ? profile.sport : "Venue";
    }

    private VBox venueFactsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Venue Details", 20);
        Label sub = PremiumUI.small("As submitted in the partner's verified application.");

        card.getChildren().addAll(title, sub,
                factRow("Owner", profile.ownerName),
                factRow("Contact", profile.phone),
                factRow("Email", profile.email),
                factRow("Sport", profile.sport),
                factRow("Venue type", profile.venueType),
                factRow("Ownership", profile.ownership),
                factRow("Area", profile.area),
                factRow("Address", profile.address),
                factRow("Verified since", profile.verifiedOn),
                factRow("Published hours", profile.publishedSlots > 0
                        ? profile.openSlots + " open / " + profile.publishedSlots + " total" : "None yet"),
                factRow("Bookings so far", String.valueOf(profile.completedBookings))
        );
        if (profile.has(profile.locationUrl)) {
            Button maps = PremiumUI.ghostButton("Open in Google Maps →");
            maps.setMaxWidth(Double.MAX_VALUE);
            maps.setOnAction(e -> Homepage.openUrl(profile.locationUrl));
            card.getChildren().add(maps);
        }
        return card;
    }

    private HBox factRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        k.setMinWidth(Label.USE_PREF_SIZE);
        boolean missing = value == null || value.trim().isEmpty();
        Label v = PremiumUI.title(missing ? "Not provided" : value.trim(), 14);
        if (missing) {
            v.setStyle("-fx-text-fill: " + PremiumUI.MUTED + "; -fx-font-size: 13px;");
        }
        v.setWrapText(true);
        v.setMaxWidth(230);
        v.setAlignment(Pos.CENTER_RIGHT);
        v.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox priceCard(int basePrice) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Rate Card", 20);

        card.getChildren().addAll(
                title,
                factRow("Base price", basePrice > 0 ? "₹" + basePrice + " / hr" : "Not set by partner yet"),
                factRow("Billing", "Base price × hours booked"),
                factRow("Digital pass", "Free"),
                factRow("Payment", "Secure checkout, instant confirmation")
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

}
