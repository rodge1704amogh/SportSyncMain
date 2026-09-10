package com.sport.view.PlayerView;

import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Homepage.BookingsView;
import com.sport.view.Homepage.ExploreView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PlayerBookingConfirmationView implements Runnable {

    private final BookingModel booking;

    public PlayerBookingConfirmationView(BookingModel booking) {
        this.booking = booking;
    }

    @Override
    public void run() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.getChildren().addAll(
                PremiumUI.badge("PAYMENT SUCCESSFUL", PremiumUI.GREEN),
                PremiumUI.spacer(),
                PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName().toUpperCase(), "#58a6ff")
        );
        page.getChildren().add(topRow);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(passCard(), nextStepsCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(statusCard(), actionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new PlayerBookingConfirmationView(booking).run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - Booking Confirmed");
    }

    private VBox passCard() {
        VBox card = PremiumUI.glassCard();
        card.setPadding(new Insets(28));

        HBox head = new HBox(16);
        head.setAlignment(Pos.CENTER_LEFT);

        Label check = new Label("✓");
        check.setAlignment(Pos.CENTER);
        check.setPrefSize(56, 56);
        check.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        check.setStyle("-fx-background-color: #238636; -fx-text-fill: white; -fx-background-radius: 30px;");

        // Tournament entry fee? The pass is a team entry, not a venue slot.
        com.sport.model.TournamentModel.TournamentRegistrationModel entry =
                com.sport.controller.TournamentController.TournamentController.registrationForBooking(booking.getBookingId());

        VBox headText = new VBox(4);
        headText.getChildren().addAll(
                PremiumUI.title(entry != null ? "Team entry confirmed!" : "Booking confirmed!", 30),
                PremiumUI.small(entry != null
                        ? "Team " + entry.getTeamName() + " is in. Show this pass to the organizer on match day."
                        : "Your slot is locked. Show this pass at the venue counter.")
        );

        head.getChildren().addAll(check, headText);

        Label idLabel = PremiumUI.title(entry != null ? entry.getRegistrationId() : booking.getBookingId(), 26);
        idLabel.setStyle("-fx-text-fill: #58a6ff; -fx-letter-spacing: 2px;");
        Label idCaption = PremiumUI.small(entry != null
                ? "ENTRY ID • SPORTSYNC TEAM PASS • payment ref " + booking.getBookingId()
                : "BOOKING ID • SPORTSYNC DIGITAL PASS");

        card.getChildren().addAll(head, idLabel, idCaption);
        if (entry != null) {
            card.getChildren().addAll(
                    detailRow("Tournament", safe(entry.getTournamentName())),
                    detailRow("Team", safe(entry.getTeamName())
                            + (entry.getTeamSize() > 0 ? " (" + entry.getTeamSize() + " players)" : "")),
                    detailRow("Entry status", safe(entry.getStatus()).replace('_', ' ')));
        }
        card.getChildren().addAll(
                detailRow(entry != null ? "Hosted at" : "Venue",
                        entry != null ? safe(hostVenue(entry)) : safe(booking.getVenueName())),
                detailRow("Sport", safe(booking.getSport())),
                detailRow("Date", safe(booking.getBookingDate())),
                detailRow(entry != null ? "Reporting time" : "Time slot", safe(booking.getTimeSlot()))
        );
        if (entry == null) {
            // slot bookings only - a team entry has no hourly duration / head-count booking
            card.getChildren().addAll(
                    detailRow("Duration", booking.getDurationHours() + " hour(s)"),
                    detailRow("Players", String.valueOf(booking.getPlayerCount())));
        } else {
            card.getChildren().add(detailRow("Organizer", safe(organizerOf(entry))));
        }

        return card;
    }

    private HBox detailRow(String key, String value) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label k = PremiumUI.small(key);
        Label v = PremiumUI.title(value, 14);
        v.setWrapText(true);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private String organizerOf(com.sport.model.TournamentModel.TournamentRegistrationModel entry) {
        com.sport.model.TournamentModel.TournamentModel t =
                com.sport.controller.TournamentController.TournamentController.getById(entry.getTournamentId());
        return t == null ? "" : t.getOrganizerName();
    }

    private String hostVenue(com.sport.model.TournamentModel.TournamentRegistrationModel entry) {
        com.sport.model.TournamentModel.TournamentModel t =
                com.sport.controller.TournamentController.TournamentController.getById(entry.getTournamentId());
        return t == null ? booking.getVenueName().replaceFirst("^Tournament - ", "") : t.getVenue();
    }

    private VBox statusCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Payment", 20);

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 34);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        String payment = booking.getPaymentStatus() == null ? "PENDING" : booking.getPaymentStatus().toUpperCase();
        String paymentColor = "PAID".equals(payment) ? "#3fb950" : "#d29922";
        String status = booking.getStatus() == null ? "PENDING" : booking.getStatus().toUpperCase();
        String statusColor = status.contains("CANCEL") ? "#f85149" : status.contains("PENDING") ? "#d29922" : "#3fb950";

        card.getChildren().addAll(
                title,
                amount,
                PremiumUI.badge(status, statusColor),
                PremiumUI.badge(payment.replace('_', ' ') + " \u2022 SECURE CHECKOUT", paymentColor)
        );

        // Delivery of the pass: live status of the e-mail (sent / sending / failed / e-mail off).
        Label mail = PremiumUI.small(mailLine());
        mail.setWrapText(true);
        mail.setId("pass-mail-status");
        card.getChildren().add(mail);
        if (com.sport.dao.EmailDao.EmailApiClient.isConfigured()) {
            // The e-mail goes out on a background thread - poll a few times so the line settles to SENT/FAILED.
            javafx.animation.Timeline poll = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1.5), ev -> {
                        if (mail.getScene() == null) {
                            return;
                        }
                        mail.setText(mailLine());
                    }));
            poll.setCycleCount(10);
            poll.play();
        }

        return card;
    }

    private String mailLine() {
        String to = booking.getPlayerEmail() == null || !booking.getPlayerEmail().contains("@") ? "" : " to " + booking.getPlayerEmail();
        return "In-app pass posted to your notifications \u2022 "
                + com.sport.controller.NotificationController.NotificationController.passMailLabel(booking.getBookingId()) + to + ".";
    }

    private VBox nextStepsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("What happens next", 20);

        card.getChildren().addAll(
                title,
                stepRow("1", "Carry this booking ID to the venue counter"),
                stepRow("2", "Arrive 10 minutes early for check-in"),
                stepRow("3", "Free cancellation up to 12 hours before the slot")
        );

        return card;
    }

    private HBox stepRow(String step, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));

        Label num = new Label(step);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(24, 24);
        num.setStyle("-fx-background-color: #238636; -fx-text-fill: white;"
                + " -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 12px;");

        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(num, t);
        return row;
    }

    private VBox actionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Keep going", 20);

        Button bookings = PremiumUI.primaryButton("View My Bookings");
        bookings.setMaxWidth(Double.MAX_VALUE);
        bookings.setOnAction(e -> new BookingsView().run());

        Button another = PremiumUI.blueButton("Book Another Venue");
        another.setMaxWidth(Double.MAX_VALUE);
        another.setOnAction(e -> new ExploreView().run());

        Button dashboard = PremiumUI.ghostButton("Player Dashboard →");
        dashboard.setMaxWidth(Double.MAX_VALUE);
        dashboard.setOnAction(e -> new PlayerDashboardView().run());

        Button help = PremiumUI.ghostButton("Something wrong? Help & Support →");
        help.setMaxWidth(Double.MAX_VALUE);
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, bookings, another, dashboard, help);
        return card;
    }

    private String safe(String value) {
        return value == null ? "—" : value;
    }
}
