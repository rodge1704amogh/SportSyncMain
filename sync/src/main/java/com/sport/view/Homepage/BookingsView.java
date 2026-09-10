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

        int cancelled = 0;
        for (BookingModel booking : bookings) {
            String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                cancelled++;
            } else if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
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
                PremiumUI.statCard(cancelled > 0 ? String.valueOf(cancelled) : "₹" + paidValue,
                        cancelled > 0 ? "Cancelled" : "Paid booking value", cancelled > 0 ? PremiumUI.RED : PremiumUI.GOLD)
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
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().add(listCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(
                com.sport.view.Shared.MyWaitlistsCard.build(AppSession.getEmail(), () -> new BookingsView().run()),
                nextGameCard(bookings), paymentHealthCard(confirmed, pending), supportCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new BookingsView().run());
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

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 18);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        String payment = booking.getPaymentStatus() == null ? "PENDING" : booking.getPaymentStatus().toUpperCase();
        String paymentColor = "PAID".equals(payment) ? "#3fb950" : ("FAILED".equals(payment) ? "#f85149" : "#d29922");
        String status = booking.getStatus() == null ? "PENDING" : booking.getStatus().toUpperCase();
        if (status.contains("CANCEL")) {
            paymentColor = payment.contains("REFUND") ? "#a371f7" : "#f85149";
            card.setOpacity(0.72);
        }

        String badgeText = status + " • " + payment;
        if (status.contains("CANCEL") && "UNPAID".equals(payment)) {
            badgeText = "RELEASED • NOT PAID"; // an abandoned / expired checkout - nothing was charged
        }
        right.getChildren().addAll(amount, PremiumUI.badge(badgeText, paymentColor));
        if (BookingController.isCheckoutHold(booking)) {
            Label hold = PremiumUI.small("\u23F3 " + BookingController.checkoutHoldLabel(booking) + " - pay to confirm");
            hold.setStyle("-fx-text-fill: #d29922; -fx-font-size: 11px;");
            right.getChildren().add(hold);
        }

        if ("PAID".equalsIgnoreCase(payment)) {
            Button pass = PremiumUI.ghostButton("View Pass");
            pass.setOnAction(e -> {
                javafx.scene.control.Alert passAlert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                com.sport.view.Shared.AppTheme.own(passAlert);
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
        } else if (!status.contains("CANCEL")) {
            Button pay = PremiumUI.primaryButton(BookingController.isCheckoutHold(booking) ? "Complete payment" : "Pay Now");
            pay.setOnAction(e -> new PaymentView(booking).run());
            right.getChildren().add(pay);
        }

        // Cancel: only future, non-cancelled bookings. Frees the slot for the waitlist instantly.
        if (!status.contains("CANCEL") && !com.sport.controller.PlayerController.PlayerStats.hasOccurred(booking)) {
            Button cancel = PremiumUI.ghostButton("Cancel booking");
            cancel.setStyle(cancel.getStyle() + "-fx-text-fill: #f85149;");
            cancel.setOnAction(e -> confirmCancel(booking));
            right.getChildren().add(cancel);
        }

        line.getChildren().addAll(icon, info, PremiumUI.spacer(), right);
        card.getChildren().add(line);
        return card;
    }

    /** Confirmation + hand-off: the freed hour goes to the waitlist head the moment the player confirms. */
    private void confirmCancel(BookingModel booking) {
        int waiting = com.sport.controller.WaitlistController.WaitlistController
                .queueCount(booking.getVenueName(), booking.getBookingDate(), booking.getTimeSlot());
        boolean paid = "PAID".equalsIgnoreCase(booking.getPaymentStatus());
        javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        com.sport.view.Shared.AppTheme.own(confirm);
        confirm.setTitle("Cancel booking");
        confirm.setHeaderText("Cancel " + booking.getVenueName() + " on " + booking.getBookingDate() + " at " + booking.getTimeSlot() + "?");
        confirm.setContentText((paid ? "Your payment of \u20b9" + booking.getAmount() + " will be marked for refund. " : "")
                + (waiting > 0 ? waiting + " player" + (waiting == 1 ? " is" : "s are") + " waiting for this hour - it will be handed to the first in line automatically."
                               : "The hour goes back on sale immediately.")
                + "\nThis cannot be undone.");
        java.util.Optional<javafx.scene.control.ButtonType> answer = confirm.showAndWait();
        if (!answer.isPresent() || answer.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }
        com.sport.controller.PlayerController.BookingController.CancelResult r =
                com.sport.controller.PlayerController.BookingController.cancelBooking(
                        booking.getBookingId(), "PLAYER", AppSession.getEmail(), null);
        javafx.scene.control.Alert done = new javafx.scene.control.Alert(
                r.ok() ? javafx.scene.control.Alert.AlertType.INFORMATION : javafx.scene.control.Alert.AlertType.WARNING);
        com.sport.view.Shared.AppTheme.own(done);
        done.setTitle(r.ok() ? "Booking cancelled" : "Couldn't cancel");
        done.setHeaderText(r.ok() ? booking.getBookingId() + " is cancelled" : "Not cancelled");
        done.setContentText(r.ok()
                ? (r.refundFlagged ? "Refund of \u20b9" + booking.getAmount() + " is being processed. " : "")
                    + (r.seatOfferedToWaitlist ? "The slot was handed to the next player on the waitlist."
                                               : "The slot is open for booking again.")
                : r.error);
        done.showAndWait();
        if (r.ok()) {
            new BookingsView().run();
        }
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
