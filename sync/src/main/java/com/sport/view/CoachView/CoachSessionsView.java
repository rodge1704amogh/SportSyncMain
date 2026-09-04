package com.sport.view.CoachView;

import com.sport.controller.CoachController.CoachStats;
import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SlotModel.SlotModel;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class CoachSessionsView extends VBox implements Runnable {

    public CoachSessionsView() {
        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsRow());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(bookedSessionsCard(), weekSessionsCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(todayFocusCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);
    }

    @Override
    public void run() {
        new CoachMainLayout("SESSIONS").run();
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
                PremiumUI.badge("SESSION COMMAND CENTER", "#a371f7"),
                PremiumUI.badge(CoachStats.sessionCount() + " BOOKED • " + CoachStats.mySlots().size() + " SLOTS OPEN", PremiumUI.BLUE),
                PremiumUI.badge("LIVE DATA", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Run your week like a pro", 32);
        Label subtitle = PremiumUI.subtitle(
                "Track every training batch, venue, registration count and session status from one command center — synced with your SportSync coaching calendar."
        );

        HBox actions = new HBox(12);
        Button schedule = PremiumUI.primaryButton("Manage Availability");
        schedule.setOnAction(e -> new CoachAvailabilityView().run());
        Button roster = PremiumUI.blueButton("Student Progress");
        roster.setOnAction(e -> new CoachStudentsView().run());
        actions.getChildren().addAll(schedule, roster);

        hero.getChildren().addAll(badges, title, subtitle, actions);
        return hero;
    }

    private HBox statsRow() {
        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(CoachStats.sessionCount()), "Booked sessions", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(CoachStats.athleteCount()), "Athletes", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(CoachStats.totalAthleteSessions()), "Athlete-sessions", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(CoachStats.mySlots().size()), "Open slots", PremiumUI.GOLD),
                PremiumUI.statCard("₹" + CoachStats.avgPerSession(), "Avg per session", PremiumUI.GREEN)
        );
        return row;
    }

    /** Live list of 1-on-1 sessions players have booked with this coach. */
    private VBox bookedSessionsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("New Bookings (live)", "Availability →",
                () -> new CoachAvailabilityView().run());

        VBox list = new VBox(10);
        ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentCoach();

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small(
                    "No new session bookings yet. When a player books a session it will appear here instantly.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        } else {
            mine.sort((a, b) -> {
                String da = a.getBookedAt() == null ? "" : a.getBookedAt();
                String db = b.getBookedAt() == null ? "" : b.getBookedAt();
                return db.compareTo(da);
            });

            for (BookingModel b : mine) {
                if (b.getStatus() != null && b.getStatus().toUpperCase().contains("CANCEL")) {
                    continue; // refunded/cancelled - not an active booking
                }
                VBox row = PremiumUI.card();
                row.setPadding(new Insets(12, 14, 12, 14));

                HBox line = new HBox(10);
                line.setAlignment(Pos.CENTER_LEFT);

                Label player = PremiumUI.title(
                        (b.getPlayerName() == null ? "Player" : b.getPlayerName()), 14);
                player.setPrefWidth(180);
                player.setWrapText(true);

                VBox det = new VBox(3);
                Label d = PremiumUI.title(
                        safe(b.getSport()) + " • " + safe(b.getBookingDate()) + " • " + safe(b.getTimeSlot()), 13);
                d.setWrapText(true);
                Label s = PremiumUI.small(b.getPlayerCount() + " player(s) • "
                        + (b.getPaymentStatus() == null ? "PAID" : b.getPaymentStatus().toUpperCase()));
                det.getChildren().addAll(d, s);
                HBox.setHgrow(det, Priority.ALWAYS);
                det.setMaxWidth(Double.MAX_VALUE);

                Label amt = PremiumUI.title("\u20b9" + b.getAmount(), 16);
                amt.setWrapText(false);
                amt.setMinWidth(Region.USE_PREF_SIZE);
                amt.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-weight: bold;");

                line.getChildren().addAll(player, det, amt);
                row.getChildren().add(line);
                list.getChildren().add(row);
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private VBox weekSessionsCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Your Published Slots", "Availability ->", () -> new CoachAvailabilityView().run());

        VBox list = new VBox(12);

        ArrayList<SlotModel> slots = CoachStats.mySlots();
        if (slots.isEmpty()) {
            Label empty = PremiumUI.small("No coaching slots published yet. Use Availability to publish one - players are notified instantly.");
            empty.setWrapText(true);

            Button add = PremiumUI.primaryButton("Publish a Slot");
            add.setMaxWidth(Double.MAX_VALUE);
            add.setOnAction(e -> new CoachAvailabilityView().run());

            list.getChildren().addAll(empty, add);
        } else {
            for (SlotModel s : slots) {
                String sport = s.getSport() == null || s.getSport().isBlank() ? "Coaching" : s.getSport();
                int waiting = com.sport.controller.WaitlistController.WaitlistController.queueCount(
                        "Coach Session • " + AppSession.getDisplayName(),
                        s.getDate(),
                        com.sport.controller.SlotController.SlotController.slotRangeLabel(s));
                list.getChildren().add(sessionRow("🕒", sport + " session",
                        safe(s.getDuration()) + " - open for booking",
                        safe(s.getDate()) + "  •  " + safe(s.getTimeSlot()),
                        waiting > 0 ? waiting + " WAITING" : "LIVE",
                        waiting > 0 ? "#d29922" : "#3fb950"));
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox sessionRow(String icon, String name, String venue, String time, String status, String statusColor) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setPrefSize(48, 48);
        iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        iconLabel.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 14px;");

        VBox info = new VBox(5);
        Label title = PremiumUI.title(name, 17);
        Label meta = PremiumUI.small(venue + "  •  " + time);
        info.getChildren().addAll(title, meta);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        Label statusBadge = PremiumUI.badge(status, statusColor);

        Button openRoster = PremiumUI.ghostButton("Booked athletes");
        openRoster.setOnAction(e -> new CoachStudentsView().run());

        right.getChildren().addAll(statusBadge, openRoster);

        line.getChildren().addAll(iconLabel, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }


    private VBox todayFocusCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Latest Booked Session", 20);

        ArrayList<BookingModel> mine = BookingController.getBookingsForCurrentCoach();
        mine.sort((a, b) -> {
            String da = a.getBookedAt() == null ? "" : a.getBookedAt();
            String db = b.getBookedAt() == null ? "" : b.getBookedAt();
            return db.compareTo(da);
        });

        if (mine.isEmpty()) {
            Label empty = PremiumUI.subtitle("No sessions booked yet. Publish slots from Availability to start receiving bookings.");
            empty.setWrapText(true);
            Button open = PremiumUI.blueButton("Manage Availability");
            open.setMaxWidth(Double.MAX_VALUE);
            open.setOnAction(e -> new CoachAvailabilityView().run());
            card.getChildren().addAll(title, empty, open);
            return card;
        }

        BookingModel b = null;
        for (BookingModel x : mine) {
            if (x.getStatus() == null || !x.getStatus().toUpperCase().contains("CANCEL")) {
                b = x;
                break;
            }
        }
        if (b == null) {
            Label none = PremiumUI.subtitle("No active sessions. Publish slots from Availability to start receiving bookings.");
            none.setWrapText(true);
            card.getChildren().addAll(title, none);
            return card;
        }
        Label venue = PremiumUI.title(
                (b.getPlayerName() == null ? "Player" : b.getPlayerName()) + " • " + safe(b.getSport()), 18);
        Label meta = PremiumUI.small(safe(b.getBookingDate()) + "  •  " + safe(b.getTimeSlot())
                + "  •  " + Math.max(1, b.getPlayerCount()) + " player(s)");
        Label status = PremiumUI.badge(
                (b.getPaymentStatus() == null ? "PAID" : b.getPaymentStatus().toUpperCase())
                        + "  •  ₹" + b.getAmount(), "#3fb950");

        card.getChildren().addAll(title, venue, meta, status);
        return card;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button dashboard = actionButton("Coach Dashboard");
        dashboard.setOnAction(e -> new CoachDashboardView().run());
        Button students = actionButton("Student Progress");
        students.setOnAction(e -> new CoachStudentsView().run());
        Button availability = actionButton("Availability Calendar");
        availability.setOnAction(e -> new CoachAvailabilityView().run());
        Button earnings = actionButton("Earnings & Payouts");
        earnings.setOnAction(e -> new CoachEarningsView().run());
        Button kyc = actionButton("KYC Verification Form");
        kyc.setOnAction(e -> new CoachKYCFormView().run());

        card.getChildren().addAll(title, dashboard, students, availability, earnings, kyc);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}