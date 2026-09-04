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
                waitlistCard(),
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

        Homepage.show(root);
        com.sport.view.Shared.WelcomeOverlay.playOnce(
                AppSession.getRole(), AppSession.getDisplayName());
    }

    private HBox topActions() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button home = PremiumUI.ghostButton("← Back to Home");
        home.setOnAction(e -> new HomeView().run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refresh = new Button("\u21bb  Refresh");
        refresh.setMnemonicParsing(false);
        refresh.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: #2ea043;" +
                "-fx-border-color: #30363d;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;");
        // One-click refresh: rebuild the whole dashboard so every stat re-queries live (REBUILD-WHOLE-DASHBOARD).
        refresh.setOnAction(e -> new PlayerDashboardView().run());

        Label session = PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName(), PremiumUI.GREEN);

        Button logout = PremiumUI.ghostButton("Logout");
        logout.setOnAction(e -> {
            AppSession.logout();
            new PlayerLoginView().run();
        });

        row.getChildren().addAll(home, spacer, refresh, session, logout);
        return row;
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = com.sport.util.ImageUtil.circularAvatarOrInitials(
                currentPlayerAvatar(), getInitials(AppSession.getDisplayName()), 86,
                "-fx-background-color: linear-gradient(to bottom right, #238636, #1f6feb);"
                        + "-fx-text-fill: white; -fx-background-radius: 50px;"
                        + "-fx-font-size: 28px; -fx-font-weight: bold;");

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

        int paidAmount = 0;

        for (BookingModel booking : bookings) {
            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                paidAmount += booking.getAmount();
            }
        }

        int rewardPoints = com.sport.controller.PlayerController.PlayerStats.rewardPoints();
        int played = com.sport.controller.PlayerController.PlayerStats.sessionsPlayed();
        int upcoming = com.sport.controller.PlayerController.PlayerStats.upcomingSessions();

        HBox row = new HBox(16);
        row.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(bookings.size()), "Total bookings", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(played), "Sessions played", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(upcoming), "Upcoming sessions", PremiumUI.PURPLE),
                PremiumUI.statCard("₹" + paidAmount, "Paid booking value", "#2d9cdb"),
                PremiumUI.statCard(String.valueOf(rewardPoints), "Reward points", PremiumUI.GOLD)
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
                String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
                if (st.contains("CANCEL")) {
                    continue;
                }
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

        HBox header = PremiumUI.sectionHeader("Recommended For You", "Explore all →", () -> new ExploreView().run());

        // Real venues (seeded + approved partners), uploaded photo preferred.
        // Show up to 6; the player taps "Explore all" for the full catalog.
        java.util.List<com.sport.model.VenueModel.VenueModel> all =
                com.sport.controller.VenueController.VenueController.getAllVenues();

        FlowPane venues = new FlowPane(16, 16);
        venues.setAlignment(Pos.CENTER_LEFT);

        int shown = 0;
        for (com.sport.model.VenueModel.VenueModel v : all) {
            if (shown >= 6) {
                break;
            }
            java.util.List<String> photos = com.sport.controller.VenueController.VenueController.photosFor(v);
            String photo = photos.isEmpty() ? null : photos.get(0);
            String price = v.getPrice() > 0 ? ("₹" + v.getPrice() + "/hr") : "New";
            String area = (v.getArea() == null || v.getArea().trim().isEmpty()) ? "Pune" : v.getArea();
            venues.getChildren().add(
                    recommendedVenueCard(v.getId(), v.getName(), v.getSport(), price, area,
                            photo, com.sport.view.Shared.VenueImages.pathForSport(v.getSport())));
            shown++;
        }

        if (shown == 0) {
            Label empty = PremiumUI.subtitle("No venues yet — check back soon or open Explore.");
            empty.setWrapText(true);
            venues.getChildren().add(empty);
        }

        Button exploreMore = PremiumUI.ghostButton("Explore more venues →");
        exploreMore.setOnAction(e -> new ExploreView().run());

        card.getChildren().addAll(header, venues, exploreMore);
        return card;
    }

    private VBox activityTimelineSection() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Recent Activity Timeline", 22);

        VBox list = new VBox(12);

        ArrayList<BookingModel> bookings = getPlayerBookings();
        bookings.sort((a, b) -> {
            String da = a.getBookedAt() == null ? (a.getBookingDate() == null ? "" : a.getBookingDate()) : a.getBookedAt();
            String db = b.getBookedAt() == null ? (b.getBookingDate() == null ? "" : b.getBookingDate()) : b.getBookedAt();
            return db.compareTo(da);
        });

        int shown = 0;
        for (BookingModel b : bookings) {
            if (shown >= 5) {
                break;
            }
            String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
            boolean paid = pay.contains("PAID") || pay.contains("SUCCESS") || pay.contains("CONFIRM");
            boolean coach = b.getVenueName() != null && b.getVenueName().toLowerCase().contains("coach session");

            String t = paid ? "Booking confirmed" : "Booking created";
            String what = b.getVenueName() == null ? "SportSync booking" : b.getVenueName();
            String sport = b.getSport() == null || b.getSport().isBlank() ? "" : " • " + b.getSport();
            String when = b.getBookingDate() == null || b.getBookingDate().isBlank()
                    ? (b.getBookedAt() == null ? "" : b.getBookedAt()) : b.getBookingDate();
            String desc = (coach ? "Coaching session at " : "Venue booking at ") + what + sport
                    + (paid ? " • payment completed" : " • awaiting payment");

            list.getChildren().add(activityRow(t, desc, when, paid ? PremiumUI.GREEN : PremiumUI.GOLD));
            shown++;
        }

        if (shown == 0) {
            Label empty = PremiumUI.subtitle("No activity yet. Book a venue or a coaching session and it appears here.");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        }

        card.getChildren().addAll(title, list);
        return card;
    }

    private VBox profileCard() {
        VBox card = PremiumUI.card();

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = com.sport.util.ImageUtil.circularAvatarOrInitials(
                currentPlayerAvatar(), getInitials(AppSession.getDisplayName()), 52,
                "-fx-background-color: #21262d; -fx-text-fill: #58a6ff;"
                        + "-fx-background-radius: 28px; -fx-font-size: 18px; -fx-font-weight: bold;");

        VBox info = new VBox(4);
        Label name = PremiumUI.title(AppSession.getDisplayName(), 19);
        Label email = PremiumUI.small(AppSession.getEmail().isBlank() ? "player@sportsync.app" : AppSession.getEmail());
        info.getChildren().addAll(name, email);

        header.getChildren().addAll(avatar, info);

        ArrayList<BookingModel> myBookings = getPlayerBookings();
        String favourite = mostBookedSport(myBookings);
        int paidCount = 0;
        for (BookingModel b : myBookings) {
            String pay = b.getPaymentStatus() == null ? "" : b.getPaymentStatus().toUpperCase();
            String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
            if (!st.contains("CANCEL") && (pay.contains("PAID") || pay.contains("SUCCESS") || pay.contains("CONFIRM"))) {
                paidCount++;
            }
        }

        card.getChildren().add(header);
        card.getChildren().add(profileDetail("Preferred sport",
                favourite == null ? "Not set yet" : favourite));
        card.getChildren().add(profileDetail("Total bookings", String.valueOf(myBookings.size())));
        card.getChildren().add(profileDetail("Confirmed sessions", String.valueOf(paidCount)));
        card.getChildren().add(profileDetail("Reward points",
                String.valueOf(com.sport.controller.PlayerController.PlayerStats.rewardPoints())));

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

        // Points are earned only from real paid bookings (no seeded balance).
        int points = com.sport.controller.PlayerController.PlayerStats.rewardPoints();

        Label pointsLabel = PremiumUI.title(points + " pts", 32);
        pointsLabel.setStyle("-fx-text-fill: " + PremiumUI.GOLD + ";");

        Label desc = PremiumUI.subtitle("Earn 50 points per completed booking, plus 1 point for every ₹10 paid.");

        VBox progress = new VBox(6);

        Label next;
        Region fill = new Region();
        fill.setStyle("-fx-background-color: " + PremiumUI.GOLD + "; -fx-background-radius: 10px;");

        if (points >= 600) {
            next = PremiumUI.small("✓ Priority booking badge unlocked (600 points).");
            fill.setPrefWidth(300);
        } else {
            next = PremiumUI.small("Next milestone: " + (600 - points)
                    + " points to unlock the priority booking badge.");
            fill.setPrefWidth(Math.max(6, 300.0 * points / 600.0));
        }

        HBox bar = new HBox();
        bar.setPrefHeight(10);
        bar.setStyle("-fx-background-color: #21262d; -fx-background-radius: 10px;");
        bar.getChildren().add(fill);
        progress.getChildren().addAll(bar, next);

        card.getChildren().addAll(title, pointsLabel, desc, progress);
        return card;
    }

    private VBox waitlistCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("My Waitlists", 20));

        java.util.ArrayList<com.sport.model.WaitlistModel.WaitlistModel> entries = new java.util.ArrayList<>();
        try {
            String email = AppSession.getEmail();
            if (email != null && !email.isBlank()) {
                entries.addAll(com.sport.controller.WaitlistController.WaitlistController.getActiveForUser(email.trim()));
            }
        } catch (Exception ignore) {
        }

        if (entries.isEmpty()) {
            Label empty = PremiumUI.subtitle("No active waitlists. Join one from a sold-out venue slot.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        for (com.sport.model.WaitlistModel.WaitlistModel w : entries) {
            VBox row = new VBox(4);
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d;"
                    + " -fx-background-radius: 10px; -fx-border-radius: 10px; -fx-padding: 12;");

            Label head;
            boolean offered = com.sport.model.WaitlistModel.WaitlistModel.OFFERED.equals(w.getStatus());
            if (offered) {
                long remain = Math.max(0, (w.getOfferExpiresAt() - System.currentTimeMillis()) / 60000L);
                head = PremiumUI.title("Slot held for you - ~" + remain + " min left", 14);
                head.setStyle("-fx-text-fill: #3fb950; -fx-font-weight: bold;");
            } else {
                head = PremiumUI.title("#" + w.getPosition() + " in queue" 
                        + (com.sport.model.WaitlistModel.WaitlistModel.AUTO_BOOK.equals(w.getMode()) ? "  •  Auto-Book ON" : ""), 14);
                head.setStyle("-fx-text-fill: #d29922; -fx-font-weight: bold;");
            }
            Label meta = PremiumUI.small(w.getVenueName() + "  •  " + w.getBookingDate() + "  •  " + w.getTimeSlot()
                    + "  •  ₹" + w.getPrice());
            meta.setWrapText(true);
            row.getChildren().addAll(head, meta);

            HBox actions = new HBox(8);
            actions.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            if (offered) {
                Button claim = PremiumUI.blueButton("Book Now  —  ₹" + w.getPrice());
                claim.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(claim, javafx.scene.layout.Priority.ALWAYS);
                claim.setOnAction(e -> {
                    com.sport.model.PlayerModel.BookingModel b =
                            com.sport.controller.WaitlistController.WaitlistController.claimOffer(w.getId());
                    if (b != null) {
                        new com.sport.view.PlayerView.PlayerBookingConfirmationView(b).run();
                    } else {
                        new PlayerDashboardView().run();
                    }
                });
                Button leave = PremiumUI.ghostButton("Decline");
                leave.setOnAction(e -> {
                    com.sport.controller.WaitlistController.WaitlistController.leaveWaitlist(w.getId());
                    new PlayerDashboardView().run();
                });
                actions.getChildren().addAll(claim, leave);
            } else {
                Button leave = PremiumUI.ghostButton("Leave waitlist");
                leave.setOnAction(e -> {
                    com.sport.controller.WaitlistController.WaitlistController.leaveWaitlist(w.getId());
                    new PlayerDashboardView().run();
                });
                actions.getChildren().add(leave);
            }
            row.getChildren().add(actions);
            card.getChildren().add(row);
        }
        return card;
    }

    private VBox notificationsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Alerts & Reminders", 20);
        card.getChildren().add(title);

        // Real notifications for the logged-in player (slot alerts, booking
        // updates, etc.) - newest first. No fabricated reminders.
        java.util.ArrayList<com.sport.model.NotificationModel.NotificationModel> notes =
                new java.util.ArrayList<>();
        try {
            String email = AppSession.getEmail();
            if (email != null && !email.isBlank()) {
                notes.addAll(com.sport.dao.NotificationDao.NotificationDao.getForPlayer(email.trim()));
            }
        } catch (Exception ignore) {
        }

        int shown = 0;
        for (com.sport.model.NotificationModel.NotificationModel n : notes) {
            if (shown >= 3) {
                break;
            }
            String head = n.getType() == null || n.getType().isBlank() ? "Update" : n.getType();
            String body = n.getMessage() == null ? "" : n.getMessage();
            String when = n.getTimeLabel() == null ? "" : n.getTimeLabel();
            String color = n.getColor() == null ? PremiumUI.BLUE : n.getColor();
            card.getChildren().add(alertRow(head + (when.isBlank() ? "" : "  •  " + when), body, color));
            shown++;
        }

        if (shown == 0) {
            Label empty = PremiumUI.subtitle("You're all caught up — no alerts right now.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
        }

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
        right.setMinWidth(150);

        Label amount = PremiumUI.title("₹" + booking.getAmount(), 18);
        amount.setWrapText(false);
        amount.setMinWidth(Region.USE_PREF_SIZE);
        amount.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-weight: bold;");

        Label status = PremiumUI.badge(booking.getStatus() + " • " + booking.getPaymentStatus(), PremiumUI.GREEN);
        status.setWrapText(false);
        status.setMinWidth(Region.USE_PREF_SIZE);

        Button view = PremiumUI.ghostButton("View");
        view.setMaxWidth(Double.MAX_VALUE);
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

    private VBox recommendedVenueCard(int venueId, String name, String sport, String price,
                                      String area, String photoData, String fallbackPath) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(225);
        card.setMinWidth(200);

        StackPane image = venueImage(photoData, fallbackPath, sport);
        Label venueName = PremiumUI.title(name, 16);
        venueName.setWrapText(true);
        Label meta = PremiumUI.small((sport == null ? "Venue" : sport) + " • " + (area == null ? "Pune" : area));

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

    private StackPane venueImage(String photoData, String imagePath, String labelText) {
        StackPane imageBox = new StackPane();
        imageBox.setPrefSize(210, 110);
        imageBox.setMaxWidth(Double.MAX_VALUE);
        imageBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #2d5a4a);" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;" +
                "-fx-border-color: #30363d;"
        );

        javafx.scene.image.ImageView imageView = null;

        // 1. Partner-uploaded photo wins.
        if (photoData != null && photoData.startsWith("data:image")) {
            javafx.scene.image.Image up = com.sport.util.ImageUtil.imageFromData(photoData);
            if (up != null) {
                imageView = new javafx.scene.image.ImageView(up);
            }
        }

        // 2. Bundled asset by sport (never a mismatched id-based picture).
        if (imageView == null && imagePath != null) {
            try {
                java.io.InputStream stream = getClass().getResourceAsStream(imagePath);
                if (stream != null) {
                    imageView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(stream));
                }
            } catch (Exception e) {
                imageView = null;
            }
        }

        if (imageView != null) {
            imageView.setFitWidth(210);
            imageView.setFitHeight(110);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            imageBox.getChildren().add(imageView);
        } else {
            Label fallback = new Label("🏟️");
            fallback.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
            fallback.setStyle("-fx-text-fill: white;");
            imageBox.getChildren().add(fallback);
        }

        Label badge = new Label((labelText == null ? "VENUE" : labelText).toUpperCase());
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
        // Single source of truth: email-strict ownership (see PlayerStats).
        return com.sport.controller.PlayerController.PlayerStats.myBookings();
    }

    private BookingModel getLatestBooking() {
        ArrayList<BookingModel> bookings = getPlayerBookings();

        for (BookingModel b : bookings) {
            String st = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
            if (!st.contains("CANCEL")) {
                return b;
            }
        }
        return null;
    }

    /** The player's most-booked sport (real), or null when they have no bookings. */
    private String mostBookedSport(ArrayList<BookingModel> bookings) {
        java.util.LinkedHashMap<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (BookingModel b : bookings) {
            String s = b.getSport() == null ? "" : b.getSport().trim();
            if (!s.isEmpty()) {
                counts.merge(s, 1, Integer::sum);
            }
        }
        String best = null;
        int max = 0;
        for (java.util.Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                best = e.getKey();
            }
        }
        return best;
    }

    /** The logged-in player's circular profile picture (data-URL), or null. */
    private String currentPlayerAvatar() {
        try {
            String email = AppSession.getEmail();
            if (email == null || email.trim().isEmpty()) {
                return null;
            }
            com.sport.model.PlayerModel.PlayerModel p =
                    com.sport.controller.PlayerController.PlayerController.getPlayerByEmail(email.trim().toLowerCase());
            return p == null ? null : p.getAvatarData();
        } catch (Exception e) {
            return null;
        }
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