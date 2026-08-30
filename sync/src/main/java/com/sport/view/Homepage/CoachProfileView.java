package com.sport.view.Homepage;

import com.sport.view.PlayerView.CoachSessionBookingView;


import com.sport.view.Shared.AuthGuard;
/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class CoachProfileView implements Runnable {
    private String coachSlug;

    public CoachProfileView(String slug) {
        this.coachSlug = slug;
    }

    public CoachProfileView() {
        this("default-coach");
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label name = new Label("Rohit Deshmukh");
        name.setFont(Font.font("Arial", 28));
        name.setStyle("-fx-font-weight: bold;");

        Label sport = new Label("Cricket Coach • Ex-Maharashtra U-23");
        sport.setFont(Font.font("Arial", 16));
        sport.setStyle("-fx-text-fill: #555;");

        Label rating = new Label("4.9 ⭐ (45 sessions)");
        rating.setStyle("-fx-text-fill: #f39c12;");

        Label aboutTitle = new Label("About");
        aboutTitle.setFont(Font.font("Arial", 18));
        aboutTitle.setStyle("-fx-font-weight: bold;");

        Label aboutText = new Label("Ex- Maharashtra U-23 batter. Specialises in top- order technique, spin play and match temperament for 12-22 year olds.");
        aboutText.setWrapText(true);

        Label skillsTitle = new Label("Skills covered");
        skillsTitle.setFont(Font.font("Arial", 18));
        skillsTitle.setStyle("-fx-font-weight: bold;");
        Label skills = new Label("Top-order batting • Spin play • Match temperament");

        Label availTitle = new Label("Availability");
        availTitle.setFont(Font.font("Arial", 18));
        availTitle.setStyle("-fx-font-weight: bold;");

        HBox timeSlots = new HBox(10);
        timeSlots.setAlignment(Pos.CENTER_LEFT);
        String[] slots = {"10:00 AM", "11:00 AM", "2:00 PM"};
        for (String slot : slots) {
            Button slotBtn = new Button(slot);
            slotBtn.setStyle("-fx-background-color: #e9ecef; -fx-padding: 8 16; -fx-border-radius: 5; -fx-background-radius: 5;");
            slotBtn.setOnAction(e -> System.out.println("Selected time: " + slot));
            timeSlots.getChildren().add(slotBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30;");
        bookBtn.setOnAction(e -> System.out.println("Booking coach: " + coachSlug));

        content.getChildren().addAll(name, sport, rating, aboutTitle, aboutText, skillsTitle, skills, availTitle, timeSlots, bookBtn);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }
}
    */



/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachProfileView implements Runnable {
    private String name;
    private String sport;
    private double rating;

    public CoachProfileView(String name, String sport, double rating) {
        this.name = name;
        this.sport = sport;
        this.rating = rating;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 28));
        nameLbl.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Head Coach — " + sport);
        sportLbl.setFont(Font.font("System", 18));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label ratingLbl = new Label("⭐ " + rating + " / 5.0 (Verified Coach)");
        ratingLbl.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label aboutHeader = new Label("About");
        aboutHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label aboutText = new Label("Specialized in technique development, video analysis, and high-performance match strategy for competitive and amateur athletes.");
        aboutText.setWrapText(true);
        aboutText.setStyle("-fx-text-fill: #555555;");

        Label skillsHeader = new Label("Skills Covered");
        skillsHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label skillsText = new Label("• Footwork drills  • Shot selection  • Endurance conditioning  • Game temperament");
        skillsText.setStyle("-fx-text-fill: #555555;");

        Label availHeader = new Label("Available Slots");
        availHeader.setFont(Font.font("System", FontWeight.BOLD, 18));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 AM", "7:00 AM", "5:00 PM", "6:30 PM"};
        for (String slot : slots) {
            Button sBtn = new Button(slot);
            sBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-cursor: hand; -fx-padding: 6 14 6 14; -fx-background-radius: 4;");
            slotsBox.getChildren().add(sBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        bookBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(nameLbl, sportLbl, ratingLbl, aboutHeader, aboutText, skillsHeader, skillsText, availHeader, slotsBox, bookBtn);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }
}
*/



/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachProfileView implements Runnable {
    private String name;
    private String sport;
    private double rating;

    // Default constructor
    public CoachProfileView() {
        this.name = "Rohit Deshmukh";
        this.sport = "Cricket";
        this.rating = 4.9;
    }

    // 3-Argument constructor
    public CoachProfileView(String name, String sport, double rating) {
        this.name = name;
        this.sport = sport;
        this.rating = rating;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 28));
        nameLbl.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Head Coach — " + sport);
        sportLbl.setFont(Font.font("System", 18));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label ratingLbl = new Label("⭐ " + rating + " / 5.0 (Verified Coach)");
        ratingLbl.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label aboutHeader = new Label("About");
        aboutHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label aboutText = new Label("Specialized in technique development, video analysis, and high-performance match strategy for competitive and amateur athletes.");
        aboutText.setWrapText(true);
        aboutText.setStyle("-fx-text-fill: #555555;");

        Label skillsHeader = new Label("Skills Covered");
        skillsHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label skillsText = new Label("• Footwork drills  • Shot selection  • Endurance conditioning  • Game temperament");
        skillsText.setStyle("-fx-text-fill: #555555;");

        Label availHeader = new Label("Available Slots");
        availHeader.setFont(Font.font("System", FontWeight.BOLD, 18));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 AM", "7:00 AM", "5:00 PM", "6:30 PM"};
        for (String slot : slots) {
            Button sBtn = new Button(slot);
            sBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-cursor: hand; -fx-padding: 6 14 6 14; -fx-background-radius: 4;");
            slotsBox.getChildren().add(sBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        bookBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(nameLbl, sportLbl, ratingLbl, aboutHeader, aboutText, skillsHeader, skillsText, availHeader, slotsBox, bookBtn);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }
}*/


import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
import com.sport.view.PlayerView.CoachSessionBookingView;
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
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachProfileView implements Runnable {

    private static final String ACCENT = "#a371f7";

    private int coachId = 1;

    public CoachProfileView() {
    }

    public CoachProfileView(int coachId) {
        this.coachId = coachId;
    }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        final CoachModel coach = CoachController.getCoachById(coachId) != null
                ? CoachController.getCoachById(coachId)
                : new CoachModel(1, "Abhishek Kulkarni", "Badminton", "Pune", 4.8,
                "Passionate badminton coach.", 700, "abhishek@coach.com", "password123");

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        page.getChildren().add(headerRow());
        page.getChildren().add(hero(coach));

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(aboutCard(coach), skillsCard(coach), availabilityCard());

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(priceCard(coach), policiesCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
        Homepage.mystage.setTitle("SportSync - " + coach.getName());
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

    private VBox hero(CoachModel coach) {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox top = new HBox(20);
        top.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(initials(coach.getName()));
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(88, 88);
        avatar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        avatar.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #8957e5, #1f6feb);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 60px;"
        );

        VBox meta = new VBox(8);
        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge(coach.getSport().toUpperCase() + " COACH", ACCENT),
                PremiumUI.badge("KYC VERIFIED", PremiumUI.GREEN),
                PremiumUI.badge("⭐ " + coach.getRating() + " RATED", PremiumUI.GOLD)
        );

        meta.getChildren().addAll(
                badges,
                PremiumUI.title(coach.getName(), 34),
                PremiumUI.subtitle("Head coach • " + coach.getLocation() + ", Pune • 1-on-1 & batch sessions")
        );

        top.getChildren().addAll(avatar, meta);
        hero.getChildren().add(top);
        return hero;
    }

    private VBox aboutCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        card.getChildren().addAll(
                PremiumUI.title("About the coaching curriculum", 20),
                PremiumUI.subtitle(coach.getBio() == null || coach.getBio().isBlank()
                        ? "Specialized in technique development, video analysis and match strategy for competitive and amateur athletes."
                        : coach.getBio())
        );

        return card;
    }

    private VBox skillsCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        card.getChildren().add(PremiumUI.title("Skills covered", 20));

        FlowPane chips = new FlowPane(8, 8);
        for (String skill : skillsFor(coach.getSport())) {
            chips.getChildren().add(skillChip(skill));
        }

        card.getChildren().add(chips);
        return card;
    }

    private Label skillChip(String text) {
        Label chip = new Label(text);
        chip.setPadding(new Insets(7, 14, 7, 14));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-text-fill: " + ACCENT + ";" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );
        return chip;
    }

    private String[] skillsFor(String sport) {
        String lower = sport == null ? "" : sport.toLowerCase();
        if (lower.contains("cricket")) {
            return new String[]{"Top-order batting", "Spin play", "Fast bowling", "Match temperament", "Video analysis"};
        }
        if (lower.contains("badminton")) {
            return new String[]{"Footwork drills", "Smash technique", "Shot selection", "Match strategy", "Agility"};
        }
        if (lower.contains("football")) {
            return new String[]{"Ball control", "Finishing", "Positioning", "Set pieces", "Fitness"};
        }
        return new String[]{"Technique", "Conditioning", "Game strategy", "Video review"};
    }

    private VBox availabilityCard() {
        VBox card = PremiumUI.card();

        HBox header = PremiumUI.sectionHeader("Weekly availability", "Book a slot →", this::openBookingFromCard);

        HBox chips = new HBox(10);
        chips.getChildren().addAll(
                availChip("Mon–Sat", "06:00 AM – 10:00 AM", PremiumUI.GREEN),
                availChip("Mon–Fri", "05:00 PM – 08:00 PM", "#58a6ff"),
                availChip("Sat", "Weekend batch • 08 AM", PremiumUI.GOLD)
        );

        card.getChildren().addAll(header, chips);
        return card;
    }

    private void openBookingFromCard() {
        CoachModel coach = CoachController.getCoachById(coachId);
        if (coach != null) {
            new CoachSessionBookingView(coach.getId(), coach.getName(), coach.getSport(),
                    coach.getRating(), coach.getPricePerSession()).run();
        }
    }

    private VBox availChip(String days, String hours, String color) {
        VBox chip = new VBox(2);
        chip.setPadding(new Insets(10, 14, 10, 14));
        chip.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: " + color + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label d = PremiumUI.title(days, 14);
        Label h = PremiumUI.small(hours);
        chip.getChildren().addAll(d, h);
        return chip;
    }

    private VBox priceCard(CoachModel coach) {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Pricing", 20);

        Label perSession = PremiumUI.title("₹" + coach.getPricePerSession(), 32);
        perSession.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

        int pack = (int) (Math.round(coach.getPricePerSession() * 4.5 / 10.0) * 10);
        int save = coach.getPricePerSession() * 5 - pack;

        Label packLabel = PremiumUI.title("₹" + pack, 20);
        Label packNote = PremiumUI.small("5-session pack • save ₹" + save);

        Button book = PremiumUI.primaryButton("Book 1-on-1 Session • ₹" + coach.getPricePerSession());
        book.setMaxWidth(Double.MAX_VALUE);
        book.setOnAction(e -> new CoachSessionBookingView(
                coach.getId(),
                coach.getName(),
                coach.getSport(),
                coach.getRating(),
                coach.getPricePerSession()
        ).run());

        card.getChildren().addAll(title, perSession, PremiumUI.small("per session • instant confirmation"),
                packLabel, packNote, book);
        return card;
    }

    private VBox policiesCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Good to know", 20);

        card.getChildren().addAll(
                title,
                policyRow("Free cancellation up to 12h before", PremiumUI.GREEN),
                policyRow("One free reschedule per booking", "#58a6ff"),
                policyRow("Progress report every 5 sessions", ACCENT)
        );

        return card;
    }

    private HBox policyRow(String text, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(dot, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button coaches = actionButton("All Coaches");
        coaches.setOnAction(e -> new CoachesView().run());
        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, coaches, bookings, tournaments, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private String initials(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isBlank()) {
            return "CO";
        }
        String[] parts = clean.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }
}
