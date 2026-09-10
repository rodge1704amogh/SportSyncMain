package com.sport.view.CoachView;

import com.sport.controller.CoachController.CoachStats;
import com.sport.controller.SlotController.SlotController;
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

public class CoachAvailabilityView extends VBox implements Runnable {

    public CoachAvailabilityView() {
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
        left.getChildren().addAll(
                AddSlotCard.build(SlotController.COACH, AppSession.getDisplayName(), this::refreshSlots),
                addedSlotsCard(),
                weekCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(primeTimeCard(), policyCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("AVAILABILITY").run();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("← Coach Dashboard");
        back.setOnAction(e -> new CoachDashboardView().run());

        Label session = PremiumUI.badge("COACH SESSION • " + AppSession.getDisplayName().toUpperCase(), "#a371f7");

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("AVAILABILITY CALENDAR", "#a371f7"),
                PremiumUI.badge("4 TRAINING DAYS", PremiumUI.BLUE),
                PremiumUI.badge("22 HOURS / WEEK", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Own your weekly windows", 32);
        Label subtitle = PremiumUI.subtitle(
                "Publish the hours you coach — players see open slots instantly on SportSync and bookings land straight into your session plan."
        );

        HBox actions = new HBox(12);
        Button sessions = PremiumUI.primaryButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button earnings = PremiumUI.ghostButton("Earnings & Payouts");
        earnings.setOnAction(e -> new CoachEarningsView().run());
        actions.getChildren().addAll(sessions, earnings);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        ArrayList<SlotModel> slots = CoachStats.mySlots();
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(CoachStats.activeSlotDays()), "Active slot days", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(CoachStats.openSlotHours()), "Coaching hours offered", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(slots.size()), "Open slots for players", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(CoachStats.sessionCount()), "Sessions booked", PremiumUI.GOLD)
        );
        return row;
    }

    private String providerName() {
        return AppSession.getDisplayName();
    }

    private void refreshSlots() {
        new CoachAvailabilityView().run();
    }

    private VBox addedSlotsCard() {
        VBox card = PremiumUI.card();

        ArrayList<SlotModel> mine = SlotController.getSlotsForProvider(SlotController.COACH, providerName());
        ArrayList<SlotModel> passed = new ArrayList<>();
        for (SlotModel s : SlotController.getSlotsForProviderIncludingExpired(SlotController.COACH, providerName())) {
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
            Label empty = PremiumUI.small("No coaching slots coming up. Use the form above to publish one - players get notified instantly.");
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
                    (s.getSport() == null || s.getSport().trim().isEmpty() ? "Coaching" : s.getSport())
                            + "  •  " + s.getDate() + "  •  " + s.getTimeSlot()
                            + "  •  " + s.getDuration(), 14);
            info.setWrapText(true);
            HBox.setHgrow(info, Priority.ALWAYS);

            Label tag = com.sport.view.Shared.WaitlistDemandCard.slotStateBadge(
                    "Coach Session \u2022 " + (s.getProviderName() == null ? providerName() : s.getProviderName()),
                    s.getDate(), s.getTimeSlot(), "#a371f7");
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
            Label info = PremiumUI.small((s.getSport() == null || s.getSport().trim().isEmpty() ? "Coaching" : s.getSport())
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

    private VBox weekCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Published Slot Summary", "Sessions ->", () -> new CoachSessionsView().run());

        ArrayList<SlotModel> slots = CoachStats.mySlots();

        if (slots.isEmpty()) {
            Label empty = PremiumUI.small("No weekly windows published yet. Publish slots above - they are broadcast to every player instantly.");
            empty.setWrapText(true);
            card.getChildren().addAll(header, empty);
            return card;
        }

        VBox list = new VBox(10);
        java.util.LinkedHashMap<String, Integer> perDate = new java.util.LinkedHashMap<>();
        for (SlotModel s : slots) {
            String d = s.getDate() == null ? "Unscheduled" : s.getDate();
            perDate.merge(d, 1, Integer::sum);
        }
        int i=0;
        for (var e : perDate.entrySet()) {
            if (i++ >= 8) break;
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(12, 14, 12, 14));
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                    + " -fx-background-radius: 10px; -fx-border-radius: 10px;");
            Label name = PremiumUI.title(e.getKey(), 16);
            Label type = PremiumUI.badge(e.getValue() + " SLOT(S)", "#a371f7");
            row.getChildren().addAll(name, PremiumUI.spacer(), type);
            list.getChildren().add(row);
        }

        card.getChildren().addAll(header, list);
        return card;
    }


    private VBox primeTimeCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Bookings So Far", 20);
        Label desc = PremiumUI.small("Live session bookings players have made with you.");
        card.getChildren().addAll(title, desc);

        int sessions = CoachStats.sessionCount();
        int athletes = CoachStats.athleteCount();
        int hours = CoachStats.coachingHours();

        if (sessions == 0) {
            Label empty = PremiumUI.small("No bookings yet. Publish slots and they appear here as players book.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
        } else {
            card.getChildren().add(demandRow("Booked sessions", sessions + "", "#3fb950"));
            card.getChildren().add(demandRow("Athletes", athletes + "", "#58a6ff"));
            card.getChildren().add(demandRow("Coaching hours", hours + "", "#a371f7"));
            card.getChildren().add(demandRow("Open slots", CoachStats.mySlots().size() + "", "#d29922"));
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

    /**
     * Live snapshot of the coach's published availability - real counts derived
     * from their slots and booked sessions (no made-up cancellation/peak-pricing rules).
     */
    private VBox policyCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Your Availability Snapshot", 20);

        long rate = CoachStats.pricePerSession();
        card.getChildren().addAll(
                title,
                policyRow("Published slots", String.valueOf(CoachStats.mySlots().size())),
                policyRow("Booked (locked) slots", String.valueOf(CoachStats.bookedSlotCount())),
                policyRow("Active slot days", String.valueOf(CoachStats.activeSlotDays())),
                policyRow("Open slot hours", String.valueOf(CoachStats.openSlotHours()) + " hrs"),
                policyRow("Your rate / session", rate > 0 ? ("₹" + rate) : "Not set"),
                policyRow("Sports covered", CoachStats.sportsCovered().isEmpty()
                        ? "\u2014" : String.join(", ", CoachStats.sportsCovered())),
                policyRow("Players notified per publish", String.valueOf(SlotController.playerAudienceSize())),
                policyRow("E-mail alerts", SlotController.emailBroadcastEnabled() ? "ON" : "OFF")
        );

        Label how = PremiumUI.small("Each session hour can be booked by one student. A booked hour stays locked and cannot be "
                + "re-published; publishing the same hour twice is refused.");
        how.setWrapText(true);
        card.getChildren().add(how);

        return card;
    }

    private HBox policyRow(String key, String value) {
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

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button sessions = actionButton("Session Command Center");
        sessions.setOnAction(e -> new CoachSessionsView().run());
        Button students = actionButton("Student Progress");
        students.setOnAction(e -> new CoachStudentsView().run());

        card.getChildren().addAll(title, dashboard, sessions, students);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
