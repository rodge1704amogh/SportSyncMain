package com.sport.view.Homepage;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import com.sport.view.Shared.WeatherCardView;
import com.sport.view.Shared.LocationMapView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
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

        final BusinessModel business = BusinessController.getBusinessById(businessId) != null
                ? BusinessController.getBusinessById(businessId)
                : new BusinessModel(1, "Turf Arena Baner", "Rajesh Patil", "rajesh@turfarena.com", "9876543210", 2, "password123");

        VenueModel venue = VenueController.getVenueById(businessId);
        int basePrice = venue != null ? venue.getPrice() : basePriceFor(businessId);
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
                heroCard(business, sportLabel, basePrice),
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

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
        Homepage.mystage.setTitle("SportSync - " + business.getBusinessName());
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

    private VBox heroCard(BusinessModel business, String sportLabel, int basePrice) {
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
                        "⭐ 4.8 (412 reviews) • Managed by " + business.getOwnerName()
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

        card.getChildren().add(PremiumUI.small("2. Pick a slot (evening = peak rate)"));
        buildSlotChips(basePrice);
        card.getChildren().add(slotChips);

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
                refreshTotal();
            });

            dateChips.getChildren().add(chip);
        }
    }

    private void buildSlotChips(int basePrice) {
        ToggleGroup group = new ToggleGroup();
        slotChips.getChildren().clear();

        String[][] slots = {
                {"06:00 AM", String.valueOf(basePrice)},
                {"09:00 AM", String.valueOf(basePrice)},
                {"12:00 PM", String.valueOf(basePrice)},
                {"05:00 PM", String.valueOf((int) Math.round(basePrice * 1.25 / 25.0) * 25)},
                {"07:00 PM", String.valueOf((int) Math.round(basePrice * 1.25 / 25.0) * 25)},
                {"09:00 PM", String.valueOf((int) Math.round(basePrice * 1.25 / 25.0) * 25)}
        };

        for (int i = 0; i < slots.length; i++) {
            String label = slots[i][0] + "  •  ₹" + slots[i][1];
            int price = Integer.parseInt(slots[i][1]);
            String slotTime = slots[i][0];

            ToggleButton chip = new ToggleButton(label);
            chip.setToggleGroup(group);
            styleChip(chip, i == 3);
            if (i == 3) {
                group.selectToggle(chip);
                selectedSlot = slotTime;
                slotPrice = price;
            }

            chip.setOnAction(e -> {
                selectedSlot = slotTime;
                slotPrice = price;
                restyle(slotChips, chip);
                refreshTotal();
            });

            slotChips.getChildren().add(chip);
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
            new PaymentView(venueName(), sportFor(businessId), selectedDate, selectedSlot,
                    selectedDuration, players, slotPrice * selectedDuration, "VENUE_DETAIL").run();
        });

        card.getChildren().addAll(top, summaryLine, checkout);
        return card;
    }

    private String venueName() {
        BusinessModel business = BusinessController.getBusinessById(businessId);
        return business != null ? business.getBusinessName() : "Turf Arena Baner";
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
        return "Football / Box Cricket";
    }
}
