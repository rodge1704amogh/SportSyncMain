package com.sport.view.PlayerView;

import com.sport.controller.PlayerController.BookingController;
import com.sport.view.Homepage.CoachProfileView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Homepage.PaymentView;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CoachSessionBookingView implements Runnable {
    private final int coachId;
    private final String coachName;
    private final String sport;
    private final double rating;
    private final int basePrice;
    /** Platform rule for group sessions (same for every coach); shown in the Pricing Rules card. */
    private static final int EXTRA_PLAYER_FEE = 150;

    private DatePicker coachDatePicker;
    private ComboBox<String> coachTimeBox;
    private Label slotStatusLabel;

    private final com.sport.controller.ListingController.ListingProfile.Coach profile;

    /** Preferred: everything is resolved from the coach's live record + verified KYC application. */
    public CoachSessionBookingView(int coachId) {
        this(coachId, null, null, 0, 0);
    }

    /** Legacy constructor: explicit values are used only when the coach record cannot be found. */
    public CoachSessionBookingView(int coachId, String coachName, String sport, double rating, int basePrice) {
        this.coachId = coachId;
        com.sport.controller.ListingController.ListingProfile.Coach p = null;
        try {
            p = com.sport.controller.ListingController.ListingProfile.coach(coachId);
        } catch (Exception ignore) {
            // fall back to the explicit values below
        }
        this.profile = p;
        this.coachName = p != null && p.has(p.name) ? p.name : (coachName == null ? "Coach" : coachName);
        this.sport = p != null && p.has(p.sport) ? p.sport : (sport == null ? "" : sport);
        this.rating = p != null ? p.rating : rating;
        this.basePrice = p != null ? p.pricePerSession : basePrice;
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton("← Back to Coach Profile");
        back.setOnAction(e -> new CoachProfileView(coachId).run());

        content.getChildren().add(back);
        content.getChildren().add(heroSection());

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(760); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(programSection(), bookingFormSection());

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(coachSnapshot(), sessionTips(), pricePolicy());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new CoachSessionBookingView(coachId).run(), false);
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(22);
        row.setAlignment(Pos.CENTER_LEFT);

        String coachPhoto = com.sport.controller.CoachController.CoachController.avatarForCoachId(coachId);
        String initialsStyle =
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #8957e5);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 50px;" +
                "-fx-font-size: 28px; -fx-font-weight: bold;";
        javafx.scene.layout.StackPane avatar = com.sport.util.ImageUtil.circularAvatarOrInitials(
                coachPhoto, getInitials(coachName), 86, initialsStyle);

        VBox text = new VBox(10);

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("COACH SESSION BOOKING", PremiumUI.BLUE),
                PremiumUI.badge("1-ON-1 TRAINING", PremiumUI.GREEN),
                PremiumUI.badge("⭐ " + rating, PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Book a private session with " + coachName, 32);
        Label subtitle = PremiumUI.subtitle(
                "Choose a training program, date, time slot and focus area. Your session is confirmed after secure payment."
        );

        text.getChildren().addAll(badges, title, subtitle);

        row.getChildren().addAll(avatar, text);
        hero.getChildren().add(row);

        return hero;
    }

    private VBox programSection() {
        VBox section = PremiumUI.card();

        Label title = PremiumUI.title("Recommended Training Programs", 22);
        Label subtitle = PremiumUI.subtitle("Pick the style of training you want. The detailed session is selected in the booking form below.");

        HBox cards = new HBox(16);
        cards.getChildren().addAll(
                programCard("Foundation Skills", "Footwork, basics, form correction and confidence building.", "Beginner", PremiumUI.GREEN),
                programCard("Performance Upgrade", "Technique refinement, tactical drills and match preparation.", "Intermediate", PremiumUI.BLUE),
                programCard("Elite Match Prep", "Advanced analysis, pressure drills and competitive planning.", "Advanced", PremiumUI.PURPLE)
        );

        section.getChildren().addAll(title, subtitle, cards);
        return section;
    }

    private VBox bookingFormSection() {
        VBox section = PremiumUI.glassCard();

        Label title = PremiumUI.title("Session Details", 24);
        Label subtitle = PremiumUI.subtitle("Complete the form to calculate your session summary and proceed to payment.");

        GridPane form = new GridPane();
        form.setHgap(18);
        form.setVgap(16);
        form.setPadding(new Insets(10, 0, 10, 0));

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));
        styleInput(datePicker);
        this.coachDatePicker = datePicker;
        // Block past dates and roll over automatically each new day.
        datePicker.setDayCellFactory(p -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                if (d != null && d.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #21262d; -fx-text-fill: #6b7280;");
                }
            }
        });
        datePicker.showingProperty().addListener((obs, was, showing) -> {
            if (Boolean.TRUE.equals(showing)) {
                LocalDate now = LocalDate.now();
                if (datePicker.getValue() == null || datePicker.getValue().isBefore(now)) {
                    datePicker.setValue(now.plusDays(1));
                }
            }
        });

        ComboBox<String> sessionType = new ComboBox<>();
        sessionType.getItems().addAll(
                "1-on-1 Personal Coaching",
                "Skill Correction Session",
                "Match Preparation Session",
                "Fitness & Agility Session",
                "Parent + Child Training"
        );
        sessionType.setValue("1-on-1 Personal Coaching");
        styleInput(sessionType);

        ComboBox<String> timeSlot = new ComboBox<>();
        styleInput(timeSlot);
        this.coachTimeBox = timeSlot;
        refreshCoachSlots(); // populates items, marking booked slots as disabled

        // When the selected slot shows "(Booked)", ignore it.
        timeSlot.setPromptText("Select time slot");

        ComboBox<Integer> duration = new ComboBox<>();
        duration.getItems().addAll(1, 2, 3);
        duration.setValue(1);
        styleInput(duration);

        ComboBox<String> level = new ComboBox<>();
        level.getItems().addAll("Beginner", "Intermediate", "Advanced", "Competitive");
        level.setValue("Intermediate");
        styleInput(level);

        ComboBox<String> focus = new ComboBox<>();
        focus.getItems().addAll(
                "Technique Correction",
                "Footwork & Movement",
                "Match Strategy",
                "Fitness & Agility",
                "Confidence Building",
                "Tournament Preparation"
        );
        focus.setValue("Technique Correction");
        styleInput(focus);

        Spinner<Integer> players = new Spinner<>(1, 6, 1);
        players.setEditable(true);
        players.setPrefWidth(320);
        players.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9;");

        TextArea notes = new TextArea();
        notes.setPromptText("Example: Need help improving backhand, bowling line, finishing, stamina...");
        notes.setWrapText(true);
        notes.setPrefRowCount(3);
        notes.setStyle(
                "-fx-control-inner-background: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 8px;" +
                "-fx-border-radius: 8px;"
        );

        form.add(label("Session Type"), 0, 0);
        form.add(sessionType, 1, 0);

        form.add(label("Training Date"), 0, 1);
        form.add(datePicker, 1, 1);

        form.add(label("Time Slot"), 0, 2);
        form.add(timeSlot, 1, 2);

        this.slotStatusLabel = new Label("Pick a date to see this coach's published hours.");
        slotStatusLabel.setWrapText(true);
        slotStatusLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
        form.add(slotStatusLabel, 1, 8);

        form.add(label("Duration"), 0, 3);
        form.add(duration, 1, 3);

        form.add(label("Skill Level"), 0, 4);
        form.add(level, 1, 4);

        form.add(label("Focus Area"), 0, 5);
        form.add(focus, 1, 5);

        form.add(label("Players"), 0, 6);
        form.add(players, 1, 6);

        form.add(label("Training Notes"), 0, 7);
        form.add(notes, 1, 7);

        VBox summaryBox = PremiumUI.card();
        summaryBox.setPadding(new Insets(18));

        Label summaryTitle = PremiumUI.title("Session Summary", 20);

        Label summary = PremiumUI.subtitle("Select a time slot to calculate your coach session.");
        Label total = PremiumUI.title("Total: ₹0", 26);
        total.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        Label message = new Label();
        message.setWrapText(true);
        message.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 13px; -fx-font-weight: bold;");

        Button continueBtn = PremiumUI.primaryButton("Continue to Secure Payment");

        Runnable refresh = () -> updateSummary(summary, total, datePicker, sessionType, timeSlot, duration, level, focus, players);

        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            refreshCoachSlots();
            refresh.run();
        });
        sessionType.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        timeSlot.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        duration.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        level.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        focus.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
        players.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());

        continueBtn.setOnAction(e -> {
            message.setText("");

            if (datePicker.getValue() == null) {
                message.setText("Please select a training date.");
                return;
            }

            if (datePicker.getValue().isBefore(LocalDate.now())) {
                message.setText("Training date cannot be in the past.");
                return;
            }

            if (timeSlot.getValue() == null || timeSlot.getValue().trim().isEmpty()) {
                message.setText("Please select a time slot.");
                return;
            }

            if (duration.getValue() == null || duration.getValue() <= 0) {
                message.setText("Please select a valid duration.");
                return;
            }

            if (players.getValue() == null || players.getValue() <= 0) {
                message.setText("Please enter a valid player count.");
                return;
            }

            String date = datePicker.getValue().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));

            // Slot lock: the hour must be a slot the COACH PUBLISHED, and free.
            String baseSlot = timeSlot.getValue() == null ? ""
                    : timeSlot.getValue().replaceAll("\\(Booked.*\\)", "").trim();

            boolean isPublished = false;
            for (com.sport.model.SlotModel.SlotModel s
                    : com.sport.controller.SlotController.SlotController.getCoachSlotsForDate(coachName, date)) {
                String range = com.sport.controller.SlotController.SlotController.slotRangeLabel(s);
                if (range.equalsIgnoreCase(baseSlot.trim())) {
                    isPublished = true;
                    break;
                }
            }
            if (!isPublished) {
                message.setText("Please pick a booking hour the coach has published.");
                refreshCoachSlots();
                return;
            }
            if (BookingController.slotHasPassed(date, baseSlot)) {
                message.setText("That session hour has already started and can no longer be booked - pick a later hour.");
                refreshCoachSlots();
                return;
            }

            int amount = calculateAmount(duration.getValue(), players.getValue());

            if (BookingController.isCoachSlotBooked(coachName, date, baseSlot)) {
                // Sold out: same waitlist as venue slots - auto-booked / offered when the student cancels.
                final String sessionLabel = "Coach Session \u2022 " + coachName;
                final String slotForQueue = baseSlot;
                message.setText("That hour is booked. Join its waitlist and we'll hand it to you if it opens.");
                com.sport.view.Shared.WaitlistJoinDialog.open(sessionLabel, sport + " Coaching", date, slotForQueue,
                        duration.getValue(), players.getValue(), amount, () -> {
                            int pos = com.sport.controller.WaitlistController.WaitlistController
                                    .positionFor(sessionLabel, date, slotForQueue, com.sport.view.Shared.AppSession.getEmail());
                            message.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 13px; -fx-font-weight: bold;");
                            message.setText("You're on the waitlist for " + slotForQueue + " on " + date
                                    + (pos > 0 ? " (#" + pos + ")" : "") + ". Track it under My Dashboard \u2192 My Waitlists.");
                            refreshCoachSlots();
                        });
                return;
            }

            new PaymentView(
                    "Coach Session • " + coachName,
                    sport + " Coaching • " + sessionType.getValue(),
                    date,
                    baseSlot,
                    duration.getValue(),
                    players.getValue(),
                    amount,
                    "COACH_SESSION"
            ).run();
        });

        summaryBox.getChildren().addAll(summaryTitle, summary, total, message, continueBtn);

        section.getChildren().addAll(title, subtitle, form, summaryBox);

        refreshCoachSlots(); // populate published hours + status for the default date
        refresh.run();

        return section;
    }

    /**
     * Rebuilds the time-slot dropdown strictly from the hours the COACH has
     * PUBLISHED for the selected date (SlotController). Hours the coach never
     * published are not offered at all, and already-booked published hours are
     * shown as "(Booked)" and disabled. When the coach has published nothing
     * for that date the dropdown is empty and booking is blocked.
     */
    private void refreshCoachSlots() {
        if (coachTimeBox == null) {
            return;
        }

        String date = null;
        if (coachDatePicker != null && coachDatePicker.getValue() != null) {
            date = coachDatePicker.getValue().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
        }

        coachTimeBox.getItems().clear();
        String current = coachTimeBox.getValue();

        java.util.List<com.sport.model.SlotModel.SlotModel> published =
                (date == null) ? java.util.Collections.emptyList()
                        : com.sport.controller.SlotController.SlotController.getCoachSlotsForDate(coachName, date);

        for (com.sport.model.SlotModel.SlotModel s : published) {
            String range = com.sport.controller.SlotController.SlotController.slotRangeLabel(s);
            boolean booked = BookingController.isCoachSlotBooked(coachName, date, range);
            if (booked) {
                int waiting = com.sport.controller.WaitlistController.WaitlistController
                        .queueCount("Coach Session \u2022 " + coachName, date, range);
                coachTimeBox.getItems().add(range + "  (Booked" + (waiting > 0 ? " \u2022 " + waiting + " waiting" : "") + " \u2022 join waitlist)");
            } else {
                coachTimeBox.getItems().add(range);
            }
        }

        coachTimeBox.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setDisable(false);
                    return;
                }
                setText(item);
                if (item.contains("(Booked")) {
                    setDisable(false); // selectable: picking a booked hour arms the waitlist below
                    setStyle("-fx-text-fill: #f0883e;");
                } else {
                    setStyle(null);
                }
            }
        });

        // Keep a valid (published, non-booked) selection.
        if (current != null && !current.contains("(Booked")
                && coachTimeBox.getItems().contains(current)) {
            coachTimeBox.setValue(current);
        } else if (coachTimeBox.getItems().stream().anyMatch(s -> !s.contains("(Booked"))) {
            String first = coachTimeBox.getItems().stream()
                    .filter(s -> !s.contains("(Booked")).findFirst().orElse(null);
            coachTimeBox.setValue(first);
        } else {
            coachTimeBox.setValue(null);
        }

        updateSlotStatus(published, date);
    }

    /** Shows the player an honest availability state for the chosen date. */
    private void updateSlotStatus(java.util.List<com.sport.model.SlotModel.SlotModel> published, String date) {
        if (slotStatusLabel == null) {
            return;
        }
        boolean coachHasAny = com.sport.controller.SlotController.SlotController.coachHasAnySlots(coachName);

        if (published.isEmpty()) {
            coachTimeBox.setPromptText("No slots available");
            coachTimeBox.setDisable(true);
            if (!coachHasAny) {
                slotStatusLabel.setText("This coach hasn't published any booking hours yet. Please check back later.");
            } else if (date == null) {
                slotStatusLabel.setText("Pick a date to see this coach's published hours.");
            } else {
                slotStatusLabel.setText("No slots published on this date. All published hours are booked — try another date.");
            }
            slotStatusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            slotStatusLabel.setWrapText(true);
        } else {
            long open = published.stream()
                    .filter(s -> !BookingController.isCoachSlotBooked(coachName, date,
                            com.sport.controller.SlotController.SlotController.slotRangeLabel(s)))
                    .count();
            coachTimeBox.setDisable(false);
            coachTimeBox.setPromptText("Select time slot");
            if (open <= 0) {
                slotStatusLabel.setText("All published hours on this date are booked. Try another date.");
                slotStatusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            } else {
                slotStatusLabel.setText(open + " published hour(s) available on " + date + ".");
                slotStatusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
            }
            slotStatusLabel.setWrapText(true);
        }
    }

    private VBox coachSnapshot() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Coach Snapshot", 20);

        card.getChildren().addAll(
                title,
                detail("Coach", coachName),
                detail("Sport", sport.isEmpty() ? "Not provided" : sport),
                detail("Rating", rating > 0 ? rating + " ★" : "New coach"),
                detail("Base Price", basePrice > 0 ? "₹" + basePrice + " / hour" : "Not set"));
        if (profile != null) {
            if (profile.has(profile.level)) {
                card.getChildren().add(detail("Coaching level", profile.level));
            }
            if (profile.has(profile.experience)) {
                card.getChildren().add(detail("Experience", profile.experience));
            }
            if (profile.has(profile.certificate)) {
                card.getChildren().add(detail("Certification", profile.certificate));
            }
            card.getChildren().add(detail("Location", profile.has(profile.location) ? profile.location : "Not provided"));
            card.getChildren().add(detail("KYC", profile.verified ? "Verified by admin" : "Pending"));
        }

        return card;
    }

    private VBox sessionTips() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Before You Book", 20);
        Label t1 = PremiumUI.subtitle("• Arrive 10 minutes early for warm-up.");
        Label t2 = PremiumUI.subtitle("• Carry your own shoes, towel and water bottle.");
        Label t3 = PremiumUI.subtitle("• Mention skill gaps in notes for better session planning.");
        Label t4 = PremiumUI.subtitle("• Parent supervision recommended for players under 14.");

        card.getChildren().addAll(title, t1, t2, t3, t4);
        return card;
    }

    private VBox pricePolicy() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Pricing Rules", 20);

        card.getChildren().addAll(
                title,
                detail("Base hourly rate", "₹" + basePrice),
                detail("Extra player fee", "₹" + EXTRA_PLAYER_FEE + " per additional player"),
                detail("Platform fee", "Included"),
                detail("Payment", "Secure checkout")
        );

        return card;
    }

    private VBox programCard(String title, String desc, String level, String color) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(225);

        Label badge = PremiumUI.badge(level.toUpperCase(), color);
        Label t = PremiumUI.title(title, 17);
        Label d = PremiumUI.subtitle(desc);

        card.getChildren().addAll(badge, t, d);
        HomeViewSafeHover.apply(card);
        return card;
    }

    private void updateSummary(Label summary,
                               Label total,
                               DatePicker datePicker,
                               ComboBox<String> sessionType,
                               ComboBox<String> timeSlot,
                               ComboBox<Integer> duration,
                               ComboBox<String> level,
                               ComboBox<String> focus,
                               Spinner<Integer> players) {
        if (datePicker.getValue() == null || timeSlot.getValue() == null || duration.getValue() == null || players.getValue() == null) {
            summary.setText("Select a time slot to calculate your coach session.");
            total.setText("Total: ₹0");
            return;
        }

        int amount = calculateAmount(duration.getValue(), players.getValue());
        String date = datePicker.getValue().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));

        summary.setText(
                "Coach: " + coachName +
                "\nSport: " + sport +
                "\nProgram: " + sessionType.getValue() +
                "\nDate: " + date +
                "\nTime: " + timeSlot.getValue() +
                "\nDuration: " + duration.getValue() + " hour(s)" +
                "\nPlayer Level: " + level.getValue() +
                "\nFocus: " + focus.getValue() +
                "\nPlayers: " + players.getValue()
        );

        total.setText("Total: ₹" + amount);
    }

    private int calculateAmount(int durationHours, int playerCount) {
        int extraPlayers = Math.max(0, playerCount - 1);
        return (basePrice * durationHours) + (extraPlayers * EXTRA_PLAYER_FEE);
    }

    private HBox detail(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = PremiumUI.small(key);
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        v.setWrapText(true);

        row.getChildren().addAll(k, PremiumUI.spacer(), v);
        return row;
    }

    private Label label(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private void styleInput(Control control) {
        control.setPrefWidth(320);
        control.setStyle(
                "-fx-background-color: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;"
        );
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "CH";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }

        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private static class HomeViewSafeHover {
        static void apply(Pane pane) {
            pane.setOnMouseEntered(e -> {
                pane.setScaleX(1.015);
                pane.setScaleY(1.015);
            });
            pane.setOnMouseExited(e -> {
                pane.setScaleX(1.0);
                pane.setScaleY(1.0);
            });
        }
    }
}
