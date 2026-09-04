package com.sport.view.Homepage;

import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.PlayerView.SupportView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class BookingsView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        ArrayList<BookingModel> bookings = getPlayerBookings();

        int confirmed = 0;
        int pending = 0;
        int paidValue = 0;

        for (BookingModel booking : bookings) {
            String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                continue; // refunded - not a live pass, not pending payment
            }
            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                confirmed++;
                paidValue += booking.getAmount();
            } else {
                pending++;
            }
        }

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(bookings.size()), "Total bookings", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(confirmed), "Confirmed passes", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(pending), "Pending payment", "#d29922"),
                PremiumUI.statCard("₹" + paidValue, "Paid booking value", PremiumUI.GOLD)
        );

        VBox listCard = PremiumUI.card();
        HBox listHeader = PremiumUI.sectionHeader("Your bookings", "Explore more →", () -> new ExploreView().run());

        VBox list = new VBox(12);
        if (bookings.isEmpty()) {
            list.getChildren().add(emptyState());
        } else {
            for (BookingModel booking : bookings) {
                list.getChildren().add(bookingCard(booking));
            }
        }
        listCard.getChildren().addAll(listHeader, list);

        page.getChildren().add(headerRow());
        page.getChildren().add(hero());
        page.getChildren().add(stats);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().add(listCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(nextGameCard(bookings), paymentHealthCard(confirmed, pending), supportCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - My Bookings");
    }

    private ArrayList<BookingModel> getPlayerBookings() {
        ArrayList<BookingModel> all = BookingController.getAllBookings();
        ArrayList<BookingModel> result = new ArrayList<>();

        String currentEmail = AppSession.getEmail();
        String currentName = AppSession.getDisplayName();

        for (BookingModel booking : all) {
            boolean emailMatches = booking.getPlayerEmail() != null
                    && !booking.getPlayerEmail().isBlank()
                    && booking.getPlayerEmail().equalsIgnoreCase(currentEmail);

            boolean nameMatches = booking.getPlayerName() != null
                    && booking.getPlayerName().equalsIgnoreCase(currentName);

            if (emailMatches || nameMatches) {
                result.add(booking);
            }
        }

        return result;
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
                PremiumUI.badge("MY BOOKINGS", "#58a6ff"),
                PremiumUI.badge("DIGITAL PASSES", PremiumUI.GREEN),
                PremiumUI.badge("LIVE FROM FIRESTORE", PremiumUI.BLUE)
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title("Every slot you've ever locked", 32),
                PremiumUI.subtitle(
                        "Upcoming reservations, pending payments and confirmed venue passes — pay pending slots and carry your digital pass to check-in."
                )
        );
        return hero;
    }

    private VBox bookingCard(BookingModel booking) {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(getSportIcon(booking.getSport()));
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(48, 48);
        icon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        icon.setStyle("-fx-background-color: #21262d; -fx-background-radius: 14px;");

        VBox info = new VBox(5);
        Label venue = PremiumUI.title(booking.getVenueName(), 17);
        Label meta = PremiumUI.small(booking.getSport() + " • " + booking.getBookingDate() + " • " + booking.getTimeSlot());
        Label id = PremiumUI.small("ID: " + booking.getBookingId() + " • Players: " + booking.getPlayerCount());
        info.getChildren().addAll(venue, meta, id);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(150);

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 18);
        amount.setWrapText(false);
        amount.setMinWidth(Region.USE_PREF_SIZE);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-weight: bold;");

        String payment = booking.getPaymentStatus() == null ? "PENDING" : booking.getPaymentStatus().toUpperCase();
        String paymentColor = "PAID".equals(payment) ? "#3fb950" : ("FAILED".equals(payment) ? "#f85149" : "#d29922");
        String status = booking.getStatus() == null ? "PENDING" : booking.getStatus().toUpperCase();

        Label statusBadge = PremiumUI.badge(status + " • " + payment, paymentColor);
        statusBadge.setWrapText(false);
        statusBadge.setMinWidth(Region.USE_PREF_SIZE);

        right.getChildren().addAll(amount, statusBadge);

        if ("PAID".equalsIgnoreCase(payment)) {
            Button pass = PremiumUI.ghostButton("View Pass");
            pass.setMaxWidth(Double.MAX_VALUE);
            pass.setOnAction(e -> {
                javafx.scene.control.Alert passAlert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                passAlert.setTitle("SportSync Digital Pass");
                passAlert.setHeaderText(booking.getVenueName());
                passAlert.setContentText("Booking ID: " + booking.getBookingId()
                        + "\nSport: " + booking.getSport()
                        + "\nDate: " + booking.getBookingDate()
                        + "\nSlot: " + booking.getTimeSlot()
                        + "\nPlayers: " + booking.getPlayerCount()
                        + "\nAmount: ₹" + booking.getAmount()
                        + "\nStatus: " + booking.getStatus() + " • " + booking.getPaymentStatus()
                        + "\n\nShow this pass at venue check-in.");
                passAlert.showAndWait();
            });
            right.getChildren().add(pass);
        } else {
            Button pay = PremiumUI.primaryButton("Pay Now");
            pay.setMaxWidth(Double.MAX_VALUE);
            pay.setOnAction(e -> new PaymentView(booking).run());
            right.getChildren().add(pay);
        }

        if (!"CANCELLED".equals(status)) {
            Button cancel = PremiumUI.ghostButton("Cancel Booking");
            cancel.setMaxWidth(Double.MAX_VALUE);
            cancel.setStyle(cancel.getStyle() + "; -fx-text-fill: #f85149; -fx-border-color: #f85149;");
            cancel.setOnAction(e -> {
                BookingController.cancelBooking(booking.getBookingId());
                com.sport.controller.WaitlistController.WaitlistController.process();
                new BookingsView().run();
            });
            right.getChildren().add(cancel);
        }

        line.getChildren().addAll(icon, info, PremiumUI.spacer(), right);
        card.getChildren().add(line);
        return card;
    }

    private VBox emptyState() {
        VBox box = PremiumUI.glassCard();
        box.setPadding(new Insets(24));

        box.getChildren().addAll(
                PremiumUI.title("No bookings yet", 20),
                PremiumUI.subtitle("Book a venue to generate your first SportSync digital pass.")
        );

        Button explore = PremiumUI.primaryButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        box.getChildren().add(explore);
        return box;
    }

    private VBox nextGameCard(ArrayList<BookingModel> bookings) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Next Game", 20);

        if (bookings.isEmpty()) {
            card.getChildren().addAll(title, PremiumUI.subtitle("Nothing scheduled — explore venues and lock your next slot."));
            return card;
        }

        BookingModel next = bookings.get(0);
        card.getChildren().addAll(
                title,
                PremiumUI.title(next.getVenueName(), 18),
                PremiumUI.small(next.getSport() + " • " + next.getBookingDate() + " • " + next.getTimeSlot()),
                PremiumUI.badge(next.getStatus() + " • " + next.getPaymentStatus(), PremiumUI.GREEN)
        );
        return card;
    }

    private VBox paymentHealthCard(int paid, int pending) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Payment Health", 20);

        int total = paid + pending;
        int pct = total == 0 ? 0 : (paid * 100 / total);

        HBox track = new HBox();
        track.setPrefHeight(10);
        track.setMaxWidth(Double.MAX_VALUE);
        track.setStyle("-fx-background-color: #21262d; -fx-background-radius: 10px;");

        Region fill = new Region();
        fill.setPrefWidth(Math.max(6, 320 * pct / 100.0));
        fill.setStyle("-fx-background-color: #3fb950; -fx-background-radius: 10px;");
        track.getChildren().add(fill);

        card.getChildren().addAll(
                title,
                PremiumUI.small(paid + " paid • " + pending + " pending"),
                track,
                PremiumUI.small(pct + "% of your bookings are fully paid")
        );
        return card;
    }

    private VBox supportCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Booking Issue?", 20);
        Label desc = PremiumUI.subtitle("Payment stuck or pass not showing? Raise a ticket — the admin team answers fast.");

        Button help = PremiumUI.blueButton("Help & Support");
        help.setMaxWidth(Double.MAX_VALUE);
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, desc, help);
        return card;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button explore = actionButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button coaches = actionButton("Find Coaches");
        coaches.setOnAction(e -> new CoachesView().run());

        card.getChildren().addAll(title, explore, tournaments, coaches);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private String getSportIcon(String sport) {
        String lower = sport == null ? "" : sport.toLowerCase();
        if (lower.contains("football")) {
            return "⚽";
        }
        if (lower.contains("cricket")) {
            return "🏏";
        }
        if (lower.contains("badminton")) {
            return "🏸";
        }
        if (lower.contains("coach")) {
            return "👨‍🏫";
        }
        return "🏟️";
    }
}
