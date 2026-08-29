package com.sport.view.PlayerView;

import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Homepage.BookingsView;
import com.sport.view.Homepage.CoachesView;
import com.sport.view.Homepage.ExploreView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.HomeView;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Homepage.NotificationCenterView;
import com.sport.view.Homepage.ProfileView;
import com.sport.view.Homepage.TournamentsView;
import com.sport.view.Homepage.VenueDetailView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class PlayerDashboardView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        content.getChildren().add(topActions());
        content.getChildren().add(heroSection());
        content.getChildren().add(metricsSection());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(
                upcomingBookingsSection(),
                recommendedVenuesSection(),
                activityTimelineSection()
        );

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(
                profileCard(),
                quickActionsSection(),
                rewardsCard(),
                notificationsCard()
        );

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private HBox topActions() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button home = PremiumUI.ghostButton("← Back to Home");
        home.setOnAction(e -> new HomeView().run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label session = PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName(), PremiumUI.GREEN);

        Button logout = PremiumUI.ghostButton("Logout");
        logout.setOnAction(e -> {
            AppSession.logout();
            new PlayerLoginView().run();
        });

        row.getChildren().addAll(home, spacer, session, logout);
        return row;
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(getInitials(AppSession.getDisplayName()));
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(86, 86);
        avatar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        avatar.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #238636, #1f6feb);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 50px;"
        );

        VBox text = new VBox(10);
        text.setPrefWidth(690);

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("PLAYER DASHBOARD", PremiumUI.GREEN),
                PremiumUI.badge("PUNE SPORTS NETWORK", PremiumUI.BLUE),
                PremiumUI.badge("PREMIUM MEMBER", PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Welcome back, " + AppSession.getDisplayName(), 34);
        Label subtitle = PremiumUI.subtitle(
                "Manage your bookings, discover venues, track payments, find coaches and register for tournaments from one complete SportSync player workspace."
        );

        HBox actions = new HBox(12);

        Button bookVenue = PremiumUI.primaryButton("+ Book New Venue");
        bookVenue.setOnAction(e -> new ExploreView().run());

        Button myBookings = PremiumUI.blueButton("View My Bookings");
        myBookings.setOnAction(e -> new BookingsView().run());

        Button findCoach = PremiumUI.ghostButton("Find Coach");
        findCoach.setOnAction(e -> new CoachesView().run());

        actions.getChildren().addAll(bookVenue, myBookings, findCoach);

        text.getChildren().addAll(badges, title, subtitle, actions);

        VBox nextCard = PremiumUI.card();
        nextCard.setPrefWidth(330);

        BookingModel latest = getLatestBooking();

        Label nextTitle = PremiumUI.title("Next Game", 20);

        if (latest != null) {
            Label venue = PremiumUI.title(latest.getVenueName(), 18);
            Label meta = PremiumUI.subtitle(latest.getSport() + " • " + latest.getBookingDate() + " • " + latest.getTimeSlot());
            Label status = PremiumUI.badge(latest.getStatus() + " • " + latest.getPaymentStatus(), PremiumUI.GREEN);

            Button openPass = PremiumUI.primaryButton("Open Booking Pass");
            openPass.setOnAction(e -> new BookingsView().run());

            nextCard.getChildren().addAll(nextTitle, venue, meta, status, openPass);
        } else {
            Label empty = PremiumUI.subtitle("No upcoming game found. Book a venue to create your first sports plan.");
            Button explore = PremiumUI.primaryButton("Explore Venues");
            explore.setOnAction(e -> new ExploreView().run());
            nextCard.getChildren().addAll(nextTitle, empty, explore);
        }

        row.getChildren().addAll(avatar, text, PremiumUI.spacer(), nextCard);
        hero.getChildren().add(row);

        return hero;
    }

    private HBox metricsSection() {
        ArrayList<BookingModel> bookings = getPlayerBookings();

        int confirmed = 0;
        int paidAmount = 0;

        for (BookingModel booking : bookings) {
            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                confirmed++;
                paidAmount += booking.getAmount();
            }
        }

        int rewardPoints = 420 + (confirmed * 40);
        int matchesPlayed = 18 + confirmed;

        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(bookings.size()), "Total bookings", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(confirmed), "Confirmed passes", PremiumUI.GREEN),
                PremiumUI.statCard("₹" + paidAmount, "Paid booking value", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(rewardPoints), "Reward points", PremiumUI.GOLD),
                PremiumUI.statCard(String.valueOf(matchesPlayed), "Matches played", PremiumUI.GREEN)
        );

        return row;
    }

    private VBox upcomingBookingsSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Upcoming Bookings", "View all →", () -> new BookingsView().run());

        VBox list = new VBox(12);
        ArrayList<BookingModel> bookings = getPlayerBookings();

        if (bookings.isEmpty()) {
            list.getChildren().add(emptyBookingState());
        } else {
            int count = 0;
            for (BookingModel booking : bookings) {
                list.getChildren().add(bookingRow(booking));
                count++;
                if (count >= 4) {
                    break;
                }
            }
        }

        card.getChildren().addAll(header, list);
        return card;
    }

    private VBox recommendedVenuesSection() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Recommended For You", "Explore →", () -> new ExploreView().run());

        HBox venues = new HBox(16);
        venues.getChildren().addAll(
                recommendedVenueCard(1, "Turf Arena Baner", "Football • Box Cricket", "₹900/hr", "2.4 km", "/assets/images/download-1.jpg"),
                recommendedVenueCard(2, "Smash Point Kothrud", "Badminton", "₹400/hr", "4.1 km", "/assets/images/images-3.jpg"),
                recommendedVenueCard(3, "Greenfield Cricket Hub", "Cricket Nets", "₹1,200/hr", "8.6 km", "/assets/images/images-4.jpg")
        );

        card.getChildren().addAll(header, venues);
        return card;
    }

    private VBox activityTimelineSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Recent Activity Timeline", 22);

        VBox list = new VBox(12);
        list.getChildren().addAll(
                activityRow("Booking created", "You created a new booking through SportSync checkout.", "Just now", PremiumUI.GREEN),
                activityRow("Payment completed", "Demo payment was marked as successful and booking pass was generated.", "Today", PremiumUI.BLUE),
                activityRow("Coach marketplace viewed", "You explored certified coaches available in Pune.", "Today", PremiumUI.PURPLE),
                activityRow("Reward points updated", "You earned points for recent booking activity.", "Yesterday", PremiumUI.GOLD)
        );

        card.getChildren().addAll(title, list);
        return card;
    }

    private VBox profileCard() {
        VBox card = PremiumUI.card();

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(getInitials(AppSession.getDisplayName()));
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(52, 52);
        avatar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        avatar.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: #58a6ff;" +
                "-fx-background-radius: 28px;"
        );

        VBox info = new VBox(4);
        Label name = PremiumUI.title(AppSession.getDisplayName(), 19);
        Label email = PremiumUI.small(AppSession.getEmail().isBlank() ? "player@sportsync.app" : AppSession.getEmail());
        info.getChildren().addAll(name, email);

        header.getChildren().addAll(avatar, info);

        card.getChildren().addAll(
                header,
                profileDetail("Preferred sport", "Football"),
                profileDetail("Location", "Pune, Maharashtra"),
                profileDetail("Member since", "2024"),
                profileDetail("Account type", "Premium Demo")
        );

        Button profileBtn = PremiumUI.primaryButton("Manage Profile");
        profileBtn.setMaxWidth(Double.MAX_VALUE);
        profileBtn.setOnAction(e -> new ProfileView().run());

        card.getChildren().add(profileBtn);
        return card;
    }

    private VBox quickActionsSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button explore = actionButton("Explore Venues", () -> new ExploreView().run());
        Button bookings = actionButton("My Bookings", () -> new BookingsView().run());
        Button coaches = actionButton("Find Coaches", () -> new CoachesView().run());
        Button tournaments = actionButton("Tournaments", () -> new TournamentsView().run());
        Button organize = actionButton("🏆 Organize Tournament", () -> new com.sport.view.Shared.TournamentOrganizerView("PLAYER").run());
        Button notifications = actionButton("Notifications", () -> new NotificationCenterView().run());
        Button help = actionButton("Get Help", () -> new SupportView().run());

        card.getChildren().addAll(title, explore, bookings, coaches, tournaments, notifications, help);
        return card;
    }

    private VBox rewardsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("SportSync Rewards", 20);

        int points = 420 + (getPlayerBookings().size() * 40);

        Label pointsLabel = PremiumUI.title(points + " pts", 32);
        pointsLabel.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label desc = PremiumUI.subtitle("Earn points for bookings, tournament participation and coach sessions.");

        VBox progress = new VBox(6);
        Label next = PremiumUI.small("Next milestone: 600 points unlocks priority booking badge.");

        HBox bar = new HBox();
        bar.setPrefHeight(10);
        bar.setStyle("-fx-background-color: #21262d; -fx-background-radius: 10px;");

        Region fill = new Region();
        fill.setPrefWidth(Math.min(300, points * 0.45));
        fill.setStyle("-fx-background-color: " + PremiumUI.GOLD + "; -fx-background-radius: 10px;");

        bar.getChildren().add(fill);
        progress.getChildren().addAll(bar, next);

        card.getChildren().addAll(title, pointsLabel, desc, progress);
        return card;
    }

    private VBox notificationsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Alerts & Reminders", 20);

        card.getChildren().addAll(
                title,
                alertRow("Upcoming booking", "Carry your booking ID at venue check-in.", PremiumUI.GREEN),
                alertRow("Coach slots open", "3 new badminton coaching slots available this weekend.", PremiumUI.BLUE),
                alertRow("Tournament reminder", "Pune Turf Cup registrations closing soon.", PremiumUI.GOLD)
        );

        Button open = PremiumUI.ghostButton("Open Notification Center");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new NotificationCenterView().run());

        card.getChildren().add(open);
        return card;
    }

    private VBox bookingRow(BookingModel booking) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(getSportIcon(booking.getSport()));
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(48, 48);
        icon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        icon.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 14px;"
        );

        VBox info = new VBox(5);

        Label venue = PremiumUI.title(booking.getVenueName(), 17);
        Label meta = PremiumUI.small(booking.getSport() + " • " + booking.getBookingDate() + " • " + booking.getTimeSlot());
        Label id = PremiumUI.badge("ID: " + booking.getBookingId(), PremiumUI.BLUE);

        info.getChildren().addAll(venue, meta, id);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox right = new VBox(6);
        right.setAlignment(Pos.CENTER_RIGHT);

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 18);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        Label status = PremiumUI.badge(booking.getStatus() + " • " + booking.getPaymentStatus(), PremiumUI.GREEN);

        Button view = PremiumUI.ghostButton("View");
        view.setOnAction(e -> new BookingsView().run());

        right.getChildren().addAll(amount, status, view);

        line.getChildren().addAll(icon, info, spacer, right);
        row.getChildren().add(line);

        return row;
    }

    private VBox emptyBookingState() {
        VBox box = PremiumUI.glassCard();

        Label title = PremiumUI.title("No bookings yet", 20);
        Label desc = PremiumUI.subtitle("Book a venue to generate your first SportSync digital pass.");

        Button explore = PremiumUI.primaryButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());

        box.getChildren().addAll(title, desc, explore);
        return box;
    }

    private VBox recommendedVenueCard(int venueId, String name, String sport, String price, String distance, String imagePath) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(225);

        StackPane image = venueImage(imagePath, sport);
        Label venueName = PremiumUI.title(name, 16);
        Label meta = PremiumUI.small(sport + " • " + distance + " away");

        HBox bottom = new HBox(8);
        bottom.setAlignment(Pos.CENTER_LEFT);

        Label priceLabel = new Label(price);
        priceLabel.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        Button book = PremiumUI.primaryButton("Book");
        book.setOnAction(e -> new VenueDetailView(venueId).run());

        bottom.getChildren().addAll(priceLabel, PremiumUI.spacer(), book);

        card.getChildren().addAll(image, venueName, meta, bottom);
        return card;
    }

    private StackPane venueImage(String imagePath, String labelText) {
        StackPane imageBox = new StackPane();
        imageBox.setPrefSize(190, 105);
        imageBox.setMaxWidth(Double.MAX_VALUE);
        imageBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #2d5a4a);" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;" +
                "-fx-border-color: #30363d;"
        );

        try {
            java.io.InputStream stream = getClass().getResourceAsStream(imagePath);

            if (stream != null) {
                javafx.scene.image.Image img = new javafx.scene.image.Image(stream);
                javafx.scene.image.ImageView view = new javafx.scene.image.ImageView(img);
                view.setFitWidth(210);
                view.setFitHeight(105);
                view.setPreserveRatio(false);
                view.setSmooth(true);
                imageBox.getChildren().add(view);
            } else {
                Label fallback = new Label("🏟️");
                fallback.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
                fallback.setStyle("-fx-text-fill: white;");
                imageBox.getChildren().add(fallback);
            }
        } catch (Exception e) {
            Label fallback = new Label("🏟️");
            fallback.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
            fallback.setStyle("-fx-text-fill: white;");
            imageBox.getChildren().add(fallback);
        }

        Label badge = new Label(labelText.toUpperCase());
        badge.setStyle(
                "-fx-background-color: rgba(13,17,23,0.75);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 8;" +
                "-fx-background-radius: 12px;"
        );
        StackPane.setAlignment(badge, Pos.BOTTOM_LEFT);
        StackPane.setMargin(badge, new Insets(8));

        imageBox.getChildren().add(badge);
        return imageBox;
    }

    private VBox activityRow(String title, String desc, String time, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 20px;");

        VBox text = new VBox(4);
        Label t = PremiumUI.title(title, 16);
        Label d = PremiumUI.small(desc);
        Label tm = PremiumUI.small(time);

        text.getChildren().addAll(t, d, tm);
        line.getChildren().addAll(dot, text);
        row.getChildren().add(line);

        return row;
    }

    private HBox profileDetail(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);

        Label v = new Label(value);
        v.setWrapText(true);
        v.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private VBox alertRow(String title, String desc, String color) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        Label badge = PremiumUI.badge(title.toUpperCase(), color);
        Label description = PremiumUI.small(desc);

        row.getChildren().addAll(badge, description);
        return row;
    }

    private Button actionButton(String text, Runnable action) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());
        return button;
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

    private BookingModel getLatestBooking() {
        ArrayList<BookingModel> bookings = getPlayerBookings();

        if (bookings.isEmpty()) {
            return null;
        }

        return bookings.get(0);
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "PL";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }

        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private String getSportIcon(String sport) {
        if (sport == null) {
            return "🏟️";
        }

        String lower = sport.toLowerCase();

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
