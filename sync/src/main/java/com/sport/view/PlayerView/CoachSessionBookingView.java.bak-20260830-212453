package com.sport.view.PlayerView;

import com.sport.view.Homepage.CoachProfileView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Homepage.PaymentView;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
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

    public CoachSessionBookingView(int coachId, String coachName, String sport, double rating, int basePrice) {
        this.coachId = coachId;
        this.coachName = coachName;
        this.sport = sport;
        this.rating = rating;
        this.basePrice = basePrice;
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
        left.setPrefWidth(760);
        left.getChildren().addAll(programSection(), bookingFormSection());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(coachSnapshot(), sessionTips(), pricePolicy());

        body.getChildren().addAll(left, right);
        content.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private VBox heroSection() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox row = new HBox(22);
        row.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(getInitials(coachName));
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(86, 86);
        avatar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        avatar.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #8957e5);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 50px;"
        );

        VBox text = new VBox(10);

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("COACH SESSION BOOKING", PremiumUI.BLUE),
                PremiumUI.badge("1-ON-1 TRAINING", PremiumUI.GREEN),
                PremiumUI.badge("⭐ " + rating, PremiumUI.GOLD)
        );

        Label title = PremiumUI.title("Book a private session with " + coachName, 32);
        Label subtitle = PremiumUI.subtitle(
                "Choose a training program, date, time slot and focus area. Your session will be confirmed after demo payment."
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
        timeSlot.getItems().addAll(
                "06:00 AM - 07:00 AM",
                "07:00 AM - 08:00 AM",
                "05:00 PM - 06:00 PM",
                "06:00 PM - 07:00 PM",
                "07:00 PM - 08:00 PM"
        );
        timeSlot.setPromptText("Select time slot");
        styleInput(timeSlot);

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

        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> refresh.run());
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

            int amount = calculateAmount(duration.getValue(), players.getValue());
            String date = datePicker.getValue().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));

            new PaymentView(
                    "Coach Session • " + coachName,
                    sport + " Coaching • " + sessionType.getValue(),
                    date,
                    timeSlot.getValue(),
                    duration.getValue(),
                    players.getValue(),
                    amount,
                    "COACH_SESSION"
            ).run();
        });

        summaryBox.getChildren().addAll(summaryTitle, summary, total, message, continueBtn);

        section.getChildren().addAll(title, subtitle, form, summaryBox);

        refresh.run();

        return section;
    }

    private VBox coachSnapshot() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Coach Snapshot", 20);

        card.getChildren().addAll(
                title,
                detail("Coach", coachName),
                detail("Sport", sport),
                detail("Rating", rating + " ★"),
                detail("Base Price", "₹" + basePrice + " / hour"),
                detail("Mode", "In-person / Venue-based"),
                detail("Location", "Pune")
        );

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
                detail("Extra player fee", "₹150 per additional player"),
                detail("Platform fee", "Included"),
                detail("Payment", "Demo secure checkout"),
                detail("Cancellation", "Free up to 6 hours before")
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
        return (basePrice * durationHours) + (extraPlayers * 150);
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
