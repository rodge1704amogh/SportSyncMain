package com.sport.view.BusinessView;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.BusinessController.PartnerStats;
import com.sport.controller.SlotController.SlotController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.view.Shared.AddSlotCard;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.ArrayList;

public class PartnerSlotsView extends VBox implements Runnable {

    public PartnerSlotsView() {
        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(AddSlotCard.build(SlotController.PARTNER, providerName(), this::refreshSlots), addedSlotsCard(), heatCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(peakCard(), rulesCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new PartnerMainLayout("SLOTS").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Partner Dashboard");
        back.setOnAction(e -> new PartnerDashboardView().run());

        Label session = PremiumUI.badge("PARTNER SESSION • " + AppSession.getDisplayName().toUpperCase(), "#d29922");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("SLOTS & AVAILABILITY", "#d29922"),
                PremiumUI.badge(PartnerStats.openSlotCount() + " SLOTS OPEN", PremiumUI.BLUE),
                PremiumUI.badge(PartnerStats.activeSlotDays() + " ACTIVE DAYS", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Publish hours, fill the calendar", 32);
        Label subtitle = PremiumUI.subtitle(
                "Open hours feed straight into player search — the heatmap below shows where demand is hot and where you can push promos."
        );

        HBox actions = new HBox(12);
        Button pricing = PremiumUI.primaryButton("Adjust Pricing Rules");
        pricing.setOnAction(e -> new PartnerPricingView().run());
        Button bookings = PremiumUI.ghostButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        actions.getChildren().addAll(pricing, bookings);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(PartnerStats.mySlots().size()), "Published slots", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(PartnerStats.activeSlotDays()), "Active slot days", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(PartnerStats.bookingCount()), "Bookings received", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(PartnerStats.venueCount()), "Venues", PremiumUI.GOLD)
        );
        return row;
    }

    /** Replaces the fabricated heatmap: shows the slot/booking summary per venue. */
    private VBox heatCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Slots By Venue (live)", "Bookings →", () -> new PartnerBookingsView().run());
        card.getChildren().add(header);

        ArrayList<BusinessModel> businesses = PartnerStats.myBusinesses();
        if (businesses.isEmpty()) {
            Label empty = PremiumUI.small("No venues yet. Publish slots above and they appear here as players book.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        VBox list = new VBox(12);
        for (BusinessModel bz : businesses) {
            String name = bz.getBusinessName() == null ? "Venue" : bz.getBusinessName();
            int slots = 0;
            for (SlotModel s : PartnerStats.mySlots()) {
                if (s.getProviderName() != null && s.getProviderName().equalsIgnoreCase(name)) {
                    slots++;
                }
            }
            int bookings = 0;
            for (com.sport.model.PlayerModel.BookingModel b : PartnerStats.myBookings()) {
                if (b.getVenueName() != null && b.getVenueName().equalsIgnoreCase(name)) {
                    bookings++;
                }
            }
            list.getChildren().add(venueSlots("📍 " + name,
                    slotChip(slots + " slots", slots > 0 ? "LIVE" : "NONE", slots > 0 ? "#3fb950" : "#8b949e"),
                    slotChip(bookings + " bookings", bookings > 0 ? "BOOKED" : "WAITING", bookings > 0 ? "#58a6ff" : "#d29922")));
        }
        card.getChildren().add(list);
        return card;
    }

    private String providerName() {
        BusinessModel business = BusinessController.getBusinessByEmail(AppSession.getEmail());
        if (business != null && business.getBusinessName() != null && !business.getBusinessName().trim().isEmpty()) {
            return business.getBusinessName();
        }
        return AppSession.getDisplayName();
    }

    private void refreshSlots() {
        new PartnerSlotsView().run();
    }

    private VBox addedSlotsCard() {
        VBox card = PremiumUI.card();

        ArrayList<SlotModel> mine = SlotController.getSlotsForProvider(SlotController.PARTNER, providerName());
        ArrayList<SlotModel> passed = new ArrayList<>();
        for (SlotModel s : SlotController.getSlotsForProviderIncludingExpired(SlotController.PARTNER, providerName())) {
            if (SlotController.isExpired(s)) {
                passed.add(s);
            }
        }

        card.getChildren().add(PremiumUI.title("Published slots (upcoming)", 20));
        Label rule = PremiumUI.small("Hours are discarded from this list and from the player app automatically once their start time passes"
                + (passed.isEmpty() ? "." : " - " + passed.size() + " passed hour" + (passed.size() == 1 ? "" : "s") + " under History below."));
        rule.setWrapText(true);
        card.getChildren().add(rule);

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No slots coming up. Use the form above to add one - players get notified instantly.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            appendHistory(card, passed);
            return card;
        }

        for (SlotModel s : mine) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                    + " -fx-background-radius: 10px; -fx-border-radius: 10px;");

            Label info = PremiumUI.title(
                    (s.getSport() == null || s.getSport().trim().isEmpty() ? "Slot" : s.getSport())
                            + "  •  " + s.getDate() + "  •  " + s.getTimeSlot()
                            + "  •  " + s.getDuration(), 14);
            info.setWrapText(true);
            HBox.setHgrow(info, Priority.ALWAYS);

            Label tag = com.sport.view.Shared.WaitlistDemandCard.slotStateBadge(
                    s.getProviderName() == null ? providerName() : s.getProviderName(), s.getDate(), s.getTimeSlot(), PremiumUI.GREEN);
            tag.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

            row.getChildren().addAll(info, tag);
            card.getChildren().add(row);
        }
        appendHistory(card, passed);
        return card;
    }

    /** Muted one-liners for hours whose time has passed: PLAYED (was booked) or EXPIRED (never booked). */
    private void appendHistory(VBox card, ArrayList<SlotModel> passed) {
        if (passed.isEmpty()) {
            return;
        }
        Label hist = PremiumUI.small("History - passed hours (" + passed.size() + ")");
        hist.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
        card.getChildren().add(hist);
        int shown = 0;
        for (SlotModel s : passed) {
            if (shown++ >= 5) {
                Label more = PremiumUI.small("\u2026 and " + (passed.size() - 5) + " more");
                more.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
                card.getChildren().add(more);
                break;
            }
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 10, 6, 10));
            row.setStyle("-fx-background-color: #0d1117; -fx-border-color: #21262d; -fx-background-radius: 10px; -fx-border-radius: 10px;");
            Label info = PremiumUI.small((s.getSport() == null || s.getSport().trim().isEmpty() ? "Slot" : s.getSport())
                    + "  \u2022  " + s.getDate() + "  \u2022  " + s.getTimeSlot() + "  \u2022  " + s.getDuration());
            info.setWrapText(true);
            HBox.setHgrow(info, Priority.ALWAYS);
            String state = SlotController.stateOf(s);
            Label tag = PremiumUI.badge(state, "PLAYED".equals(state) ? PremiumUI.BLUE : PremiumUI.MUTED);
            tag.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            row.getChildren().addAll(info, tag);
            card.getChildren().add(row);
        }
    }

    private VBox venueSlots(String venue, Region... chips) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        Label name = PremiumUI.title(venue, 16);

        HBox chipRow = new HBox(8);
        chipRow.getChildren().addAll(chips);

        row.getChildren().addAll(name, chipRow);
        return row;
    }

    private Region slotChip(String hours, String level, String color) {
        HBox chip = new HBox(8);
        chip.setAlignment(Pos.CENTER);
        chip.setPadding(new Insets(9, 12, 9, 12));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: " + color + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");

        VBox text = new VBox(1);
        text.setAlignment(Pos.CENTER);
        Label h = PremiumUI.title(hours, 13);
        Label l = PremiumUI.small(level);
        text.getChildren().addAll(h, l);

        chip.getChildren().addAll(dot, text);
        return chip;
    }

    private Region legendChip(String level, String color) {
        HBox chip = new HBox(6);
        chip.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px;");
        Label l = PremiumUI.small(level);

        chip.getChildren().addAll(dot, l);
        return chip;
    }

    /**
     * Real busiest hours derived from THIS partner's published slots and the
     * bookings they have received (not invented demand figures).
     */
    private VBox peakCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Your Busiest Hours", 20);
        Label desc = PremiumUI.small("Computed from the slots you published and the bookings you received.");
        card.getChildren().addAll(title, desc);

        java.util.LinkedHashMap<String, Integer> slotCount = new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String, Integer> bookedCount = new java.util.LinkedHashMap<>();
        for (SlotModel s : PartnerStats.mySlots()) {
            String hour = s.getTimeSlot() == null ? "-" : s.getTimeSlot().trim();
            slotCount.merge(hour, 1, Integer::sum);
            bookedCount.putIfAbsent(hour, 0);
        }
        for (com.sport.model.PlayerModel.BookingModel b : PartnerStats.myBookings()) {
            String ts = b.getTimeSlot() == null ? "" : b.getTimeSlot().trim();
            if (!ts.isEmpty()) {
                String start = ts.contains("-") ? ts.substring(0, ts.indexOf('-')).trim() : ts;
                String key = start.toUpperCase();
                bookedCount.merge(key, 1, Integer::sum);
                slotCount.putIfAbsent(key, 0);
            }
        }

        if (slotCount.isEmpty()) {
            Label empty = PremiumUI.small("No slots published yet. Open hours above - busiest times appear here as players book.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        for (java.util.Map.Entry<String, Integer> e : slotCount.entrySet()) {
            String hour = e.getKey();
            int slots = e.getValue();
            int booked = bookedCount.getOrDefault(hour, 0);
            String label = booked > 0
                    ? (booked + " booked / " + slots + " open")
                    : (slots + " open - no bookings yet");
            String color = booked > 0 ? "#3fb950" : "#d29922";
            card.getChildren().add(demandRow(hour, label, color));
        }
        return card;
    }

    private HBox demandRow(String window, String demand, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label w = PremiumUI.title(window, 14);
        Label d = PremiumUI.badge(demand, color);

        row.getChildren().addAll(w, PremiumUI.spacer(), d);
        return row;
    }

    private VBox rulesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Your Slot Inventory", 20);

        ArrayList<SlotModel> slots = PartnerStats.mySlots();
        int openHours = 0;
        int bookedSlots = 0;
        java.util.LinkedHashMap<String, Boolean> days = new java.util.LinkedHashMap<>();
        for (SlotModel sl : slots) {
            String owner = sl.getProviderName() == null ? providerName() : sl.getProviderName();
            boolean booked = com.sport.controller.PlayerController.BookingController.isSlotBooked(owner, sl.getDate(), sl.getTimeSlot());
            if (booked) {
                bookedSlots++;
            } else {
                openHours += SlotController.durationHours(sl.getDuration());
            }
            if (sl.getDate() != null && !sl.getDate().trim().isEmpty()) {
                days.put(sl.getDate().trim().toLowerCase(), true);
            }
        }

        card.getChildren().addAll(
                title,
                ruleRow("Published slots", String.valueOf(slots.size())),
                ruleRow("Booked (locked) slots", String.valueOf(bookedSlots)),
                ruleRow("Active slot days", String.valueOf(days.size())),
                ruleRow("Open slot hours", openHours + " hrs"),
                ruleRow("Venues live", String.valueOf(PartnerStats.venueCount())),
                ruleRow("Players notified per publish", String.valueOf(SlotController.playerAudienceSize())),
                ruleRow("E-mail alerts", SlotController.emailBroadcastEnabled() ? "ON" : "OFF")
        );

        Label how = PremiumUI.small("Each hour can be booked once. A booked hour stays locked and cannot be re-published; "
                + "publishing the same hour twice is refused.");
        how.setWrapText(true);
        card.getChildren().add(how);

        return card;
    }

    private HBox ruleRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Partner Dashboard");
        dashboard.setOnAction(e -> new PartnerDashboardView().run());
        Button venues = actionButton("Venue Manager");
        venues.setOnAction(e -> new PartnerVenuesView().run());
        Button bookings = actionButton("Incoming Bookings");
        bookings.setOnAction(e -> new PartnerBookingsView().run());
        Button pricing = actionButton("Pricing Rules");
        pricing.setOnAction(e -> new PartnerPricingView().run());

        card.getChildren().addAll(title, dashboard, venues, bookings, pricing);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
