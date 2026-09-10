package com.sport.view.Homepage;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AboutView implements Runnable {

    private static final String BG = "#0d1117";
    private static final String SURFACE = "#161b22";
    private static final String BORDER = "#30363d";
    private static final String TEXT = "#c9d1d9";
    private static final String MUTED = "#8b949e";
    private static final String ACCENT = "#58a6ff";

    /** How often the live stats re-read the data layer (seconds). */
    private static final int STATS_REFRESH_SECONDS = 12;

    private static final String CORE2WEB_LOGO = "/assets/images/core2web.jpeg";
    private static final String CORE2WEB_TEXT =
            "We would like to extend our heartfelt gratitude to Core2Web for providing us with "
            + "an incredible platform through opportunities like the SuperX event. Such experiences "
            + "gave us the chance to step beyond the classroom, explore our potential, collaborate, "
            + "compete, and turn our ideas into real-world solutions. The exposure, learning, and "
            + "opportunities provided by Core2Web have played a meaningful role in our journey, and "
            + "we are truly thankful for their continuous encouragement and support.";

    private static final class Mentor {
        final String path, name, role, initials, color, quote;

        Mentor(String path, String name, String role, String initials, String color, String quote) {
            this.path = path;
            this.name = name;
            this.role = role;
            this.initials = initials;
            this.color = color;
            this.quote = quote;
        }
    }

    private static final Mentor[] MENTORS = {
            new Mentor("/assets/images/shashi.jpeg", "Shashi Bagal Sir", "Master", "SB", "#d29922",
                    "SportSync is more than a project; it is a journey shaped by learning, guidance, "
                    + "and belief. We are truly grateful to Shashi Bagal Sir, whose mentorship and "
                    + "encouragement gave us the confidence to turn our ideas into reality."),
            new Mentor("/assets/images/sachin.jpeg", "Sachin Patil Sir", "Instructor", "SP", "#58a6ff",
                    "A great instructor inspires students to believe in their ideas and turn them into "
                    + "reality. We sincerely thank Sachin Patil Sir for his valuable guidance, constant "
                    + "support, and encouragement throughout our SportSync journey. His mentorship has "
                    + "helped us learn, grow, and move forward with confidence."),
            new Mentor("/assets/images/pramod.jpeg", "Pramod Bansode Sir", "Instructor", "PB", "#58a6ff",
                    "Behind every successful learning journey is a mentor who guides and motivates us at "
                    + "every step. We are truly grateful to Pramod Bansode Sir for his continuous guidance, "
                    + "support, and encouragement throughout the development of SportSync. His mentorship "
                    + "has been a valuable part of our journey."),
            new Mentor("/assets/images/shiv.jpeg", "Shivkumar Tengse", "Mentor", "ST", "#bc8cff",
                    "We sincerely express our gratitude to Shivkumar Tengse Sir for being a constant source "
                    + "of guidance, motivation, and inspiration throughout our SportSync journey. His "
                    + "mentorship encouraged us to think beyond limitations, embrace challenges, and strive "
                    + "for excellence in everything we do."),
            new Mentor("/assets/images/subodh.jpeg", "Subodh Yelgandharwar", "Mentor", "SY", "#bc8cff",
                    "We are deeply thankful to Subodh Yelgandharwar Sir for his valuable mentorship, "
                    + "encouragement, and unwavering support throughout our SportSync journey. His guidance "
                    + "helped us grow not only as developers, but also as a team capable of turning ideas "
                    + "into meaningful solutions."),
    };

    private static final class TeamMember {
        final String name, role, initials, color;

        TeamMember(String name, String role, String initials, String color) {
            this.name = name;
            this.role = role;
            this.initials = initials;
            this.color = color;
        }
    }

    private static final TeamMember[] TEAM = {
            new TeamMember("Amogh Rodge", "Team Leader", "AR", "#58a6ff"),
            new TeamMember("Suraj Jadhav", "Developer", "SJ", "#3fb950"),
            new TeamMember("Suraj Markad", "Developer", "SM", "#d29922"),
            new TeamMember("Kunal Bhosle", "Developer", "KB", "#bc8cff"),
    };

    private static final String[][] FEATURES = {
            { "\uD83D\uDD0E", "Discover venues",
              "Search turf arenas, courts and nets across the city - compare rates and find your closest slot." },
            { "\uD83D\uDCCB", "Book & pay",
              "Pick a slot, pay securely and get a digital pass - your whole booking history in one place." },
            { "\uD83D\uDC68\u200D\uD83C\uDFEB", "Certified coaches",
              "Browse certified coaches, join weekly batches and follow your progress session by session." },
            { "\uD83C\uDFC6", "Tournaments",
              "From friendly turf cups to competitive leagues - register and compete with your squad." },
            { "\uD83C\uDFAF", "Four portals",
              "Players, coaches, venue partners and admins all work together on one SportSync." },
    };

    private static final String[] SUPPORT_STEPS = {
            "You submit a ticket with a category and description",
            "It appears instantly in the admin Support Requests console",
            "Admin resolves it - status updates to RESOLVED for you",
    };

    private static final String[] SUPPORT_CATEGORIES = {
            "Booking issue", "Payment issue", "Login trouble",
            "Coach / venue problem", "App bug", "Other",
    };

    // Live stats: labels filled from the data layer (venues / coaches / bookings).
    private final Label statVenues = makeStatNumber();
    private final Label statCoaches = makeStatNumber();
    private final Label statBookings = makeStatNumber();

    private final ExecutorService statsPool = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sportsync-about-stats");
        t.setDaemon(true);
        return t;
    });
    private Timeline statsPoll;

    @Override
    public void run() {
        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 60, 40, 60));
        content.setStyle("-fx-background-color: " + BG + ";");

        Label badge = new Label("ABOUT SPORTSYNC");
        badge.setStyle("-fx-text-fill: " + ACCENT + "; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label title = label("We're building the sports operating system for India.", 30, TEXT, FontWeight.BOLD);

        Label story = label("SportSync connects sports enthusiasts, court owners, and professional trainers "
                + "into a single synchronized network. We eliminate manual phone bookings and provide instant "
                + "live slots, digital passes, and transparent match analytics.", 15, MUTED, FontWeight.NORMAL);

        HBox stats = new HBox(30);
        stats.getChildren().addAll(
                statCard(statVenues, "Venues onboarded"),
                statCard(statCoaches, "Verified coaches"),
                statCard(statBookings, "Slots booked")
        );

        content.getChildren().addAll(
                badge, title, story, stats,
                divider(),
                sectionHeading("What SportSync does", "One platform, four portals - every sport, one place."),
                featuresRow(),
                divider(),
                core2webCard(),
                divider(),
                sectionHeading("Guided by our mentors", "The teachers and mentors whose belief and guidance shaped SportSync."),
                mentorsGrid(),
                divider(),
                sectionHeading("Built by the team", "The people who designed, built and shipped SportSync."),
                teamGrid(),
                divider(),
                supportSection()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + ";");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new AboutView().run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());
        Homepage.show(root);

        // Fill the stats from the live data layer, then keep them fresh while
        // this page is on screen (stops automatically once the page is swapped).
        refreshStats();
        statsPoll = new Timeline(new KeyFrame(Duration.seconds(STATS_REFRESH_SECONDS), e -> refreshStats()));
        statsPoll.setCycleCount(Animation.INDEFINITE);
        statsPoll.play();
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                stopPolling();
            }
        });
    }

    private void stopPolling() {
        if (statsPoll != null) {
            statsPoll.stop();
            statsPoll = null;
        }
        statsPool.shutdownNow();
    }

    // ------------------------------------------------------------------
    //  Live stats (venues / coaches / bookings from the data layer)
    // ------------------------------------------------------------------
    private void refreshStats() {
        statsPool.execute(() -> {
            try {
                int venues = com.sport.controller.VenueController.VenueController.getAllVenues().size();
                int coaches = com.sport.controller.CoachController.CoachController.getAllCoaches().size();
                int bookings = com.sport.controller.PlayerController.BookingController.getAllBookings().size();
                Platform.runLater(() -> {
                    setStat(statVenues, venues);
                    setStat(statCoaches, coaches);
                    setStat(statBookings, bookings);
                });
            } catch (Exception e) {
                System.out.println("About stats refresh failed: " + e.getMessage());
            }
        });
    }

    private void setStat(Label label, int value) {
        String text = String.valueOf(value);
        if (!text.equals(label.getText())) {
            label.setText(text);
        }
    }

    private Label makeStatNumber() {
        Label n = new Label("\u2026");
        n.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        n.setStyle("-fx-text-fill: " + ACCENT + ";");
        return n;
    }

    private VBox statCard(Label number, String caption) {
        VBox box = new VBox(6);
        box.setPrefWidth(220);
        box.setPadding(new Insets(20));
        box.setStyle(
                "-fx-background-color: " + SURFACE + ";"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 10px;"
        );

        Label lblText = new Label(caption);
        lblText.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px;");

        box.getChildren().addAll(number, lblText);
        return box;
    }

    // ------------------------------------------------------------------
    //  Sections
    // ------------------------------------------------------------------
    private VBox core2webCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(26));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + SURFACE + ", #0f1724);"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 16px;"
                + "-fx-border-radius: 16px;"
        );

        HBox row = new HBox(26);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane logoBox = new StackPane();
        logoBox.setMinSize(180, 180);
        logoBox.setPrefSize(180, 180);
        logoBox.setMaxSize(180, 180);
        logoBox.setStyle(
                "-fx-background-color: #ffffff;"
                + "-fx-background-radius: 18px;"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-border-radius: 18px;"
        );

        Image logoImg = loadImage(CORE2WEB_LOGO);
        if (logoImg != null && !logoImg.isError()) {
            ImageView logo = new ImageView(logoImg);
            logo.setFitWidth(156);
            logo.setPreserveRatio(true);
            logo.setSmooth(true);
            logoBox.getChildren().add(logo);
        } else {
            Label placeholder = new Label("Core2Web");
            placeholder.setStyle("-fx-text-fill: #0d1117; -fx-font-weight: bold; -fx-font-size: 18px;");
            logoBox.getChildren().add(placeholder);
        }

        VBox text = new VBox(10);
        Label head = label("A Special Thanks to Core2Web", 22, TEXT, FontWeight.BOLD);
        Label body = label(CORE2WEB_TEXT, 13, MUTED, FontWeight.NORMAL);
        body.setMaxWidth(760);
        text.getChildren().addAll(head, body);

        row.getChildren().addAll(logoBox, text);
        card.getChildren().add(row);
        return card;
    }

    private VBox sectionHeading(String head, String sub) {
        VBox box = new VBox(8);
        box.getChildren().addAll(
                label(head, 24, TEXT, FontWeight.BOLD),
                label(sub, 14, MUTED, FontWeight.NORMAL)
        );
        return box;
    }

    /**
     * The five feature cards share the full row equally - no leftover gap at
     * the end, whatever the window width (they stretch with the content area).
     */
    private HBox featuresRow() {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER);
        for (String[] f : FEATURES) {
            VBox card = featureCard(f);
            HBox.setHgrow(card, Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().add(card);
        }
        return row;
    }

    private FlowPane mentorsGrid() {
        FlowPane grid = new FlowPane(24, 24);
        grid.setAlignment(Pos.CENTER);
        for (Mentor m : MENTORS) {
            grid.getChildren().add(mentorCard(m));
        }
        return grid;
    }

    private FlowPane teamGrid() {
        FlowPane grid = new FlowPane(24, 24);
        grid.setAlignment(Pos.CENTER);
        for (TeamMember t : TEAM) {
            grid.getChildren().add(teamCard(t));
        }
        return grid;
    }

    private VBox supportSection() {
        VBox card = new VBox(18);
        card.setPadding(new Insets(26));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + SURFACE + ", #0f1724);"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 16px;"
                + "-fx-border-radius: 16px;"
        );

        Label head = label("We're here to help", 22, TEXT, FontWeight.BOLD);

        HBox cols = new HBox(40);
        cols.setAlignment(Pos.TOP_LEFT);

        VBox how = new VBox(10);
        how.getChildren().add(label("How support works", 15, TEXT, FontWeight.BOLD));
        for (int i = 0; i < SUPPORT_STEPS.length; i++) {
            Label step = label((i + 1) + ".  " + SUPPORT_STEPS[i], 13, MUTED, FontWeight.NORMAL);
            step.setMaxWidth(360);
            how.getChildren().add(step);
        }

        VBox cats = new VBox(10);
        cats.getChildren().add(label("Categories", 15, TEXT, FontWeight.BOLD));
        FlowPane chips = new FlowPane(10, 10);
        for (String c : SUPPORT_CATEGORIES) {
            Label chip = new Label(c);
            chip.setStyle(
                    "-fx-background-color: #21262d;"
                    + "-fx-text-fill: " + MUTED + ";"
                    + "-fx-font-size: 12px;"
                    + "-fx-padding: 6 12;"
                    + "-fx-background-radius: 16px;"
            );
            chips.getChildren().add(chip);
        }
        cats.getChildren().add(chips);

        VBox contact = new VBox(10);
        contact.getChildren().add(label("Contact", 15, TEXT, FontWeight.BOLD));
        contact.getChildren().add(label("support@sportsync.app", 13, ACCENT, FontWeight.BOLD));
        contact.getChildren().add(label("Pune, Maharashtra, India", 13, MUTED, FontWeight.NORMAL));
        contact.getChildren().add(label("Version 1.0.0", 13, MUTED, FontWeight.NORMAL));

        cols.getChildren().addAll(how, cats, contact);
        card.getChildren().addAll(head, cols);
        return card;
    }

    // ------------------------------------------------------------------
    //  Cards
    // ------------------------------------------------------------------
    private VBox featureCard(String[] f) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.TOP_LEFT);
        card.setMinWidth(150);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: " + SURFACE + ";"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 14px;"
                + "-fx-border-radius: 14px;"
        );

        Label icon = new Label(f[0]);
        icon.setStyle("-fx-font-size: 26px;");

        Label head = label(f[1], 15, TEXT, FontWeight.BOLD);
        Label body = label(f[2], 12, MUTED, FontWeight.NORMAL);
        body.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(icon, head, body);
        return card;
    }

    private VBox mentorCard(Mentor m) {
        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(330);
        card.setMaxWidth(330);
        card.setPadding(new Insets(22));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + SURFACE + ", #0f1724);"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 16px;"
                + "-fx-border-radius: 16px;"
        );

        card.getChildren().add(makeAvatar(m.path, m.initials, m.color));

        Label name = label(m.name, 17, TEXT, FontWeight.BOLD);
        name.setAlignment(Pos.CENTER);

        Label role = roleBadge(m.role, m.color);

        Label quote = label(m.quote, 12, MUTED, FontWeight.NORMAL);
        quote.setMaxWidth(280);

        card.getChildren().addAll(name, role, quote);
        return card;
    }

    private VBox teamCard(TeamMember t) {
        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(240);
        card.setMaxWidth(240);
        card.setPadding(new Insets(22));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + SURFACE + ", #0f1724);"
                + "-fx-border-color: " + BORDER + ";"
                + "-fx-background-radius: 16px;"
                + "-fx-border-radius: 16px;"
        );

        card.getChildren().add(initialsAvatar(t.initials, t.color, 96));

        Label name = label(t.name, 16, TEXT, FontWeight.BOLD);
        name.setAlignment(Pos.CENTER);

        Label role = roleBadge(t.role, t.color);

        card.getChildren().addAll(name, role);
        return card;
    }

    private Label roleBadge(String role, String color) {
        Label r = new Label(role.toUpperCase());
        r.setStyle(
                "-fx-background-color: #21262d;"
                + "-fx-text-fill: " + color + ";"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 11px;"
                + "-fx-padding: 5 12;"
                + "-fx-background-radius: 16px;"
        );
        return r;
    }

    // ------------------------------------------------------------------
    //  Avatars
    // ------------------------------------------------------------------
    private StackPane makeAvatar(String path, String initials, String color) {
        double size = 118;
        StackPane box = new StackPane();
        box.setPrefSize(size, size);
        box.setMinSize(size, size);
        box.setMaxSize(size, size);

        Image img = loadImage(path);
        if (img != null && !img.isError()) {
            ImageView view = new ImageView(img);
            double w = img.getWidth();
            double h = img.getHeight();
            if (w > 0 && h > 0) {
                double side = Math.min(w, h);
                view.setViewport(new Rectangle2D((w - side) / 2.0, (h - side) / 2.0, side, side));
            }
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            view.setClip(new Circle(size / 2, size / 2, size / 2));
            box.getChildren().add(view);
        } else {
            box.getChildren().add(initialsLabel(initials, color, size, 30));
        }
        return box;
    }

    private StackPane initialsAvatar(String initials, String color, double size) {
        StackPane box = new StackPane();
        box.setPrefSize(size, size);
        box.setMinSize(size, size);
        box.setMaxSize(size, size);
        box.getChildren().add(initialsLabel(initials, color, size, 26));
        return box;
    }

    private Label initialsLabel(String initials, String color, double size, int font) {
        Label init = new Label(initials);
        init.setAlignment(Pos.CENTER);
        init.setPrefSize(size, size);
        init.setFont(Font.font("Segoe UI", FontWeight.BOLD, font));
        init.setStyle(
                "-fx-text-fill: #ffffff;"
                + "-fx-background-color: " + color + ";"
                + "-fx-background-radius: " + ((int) size / 2) + "px;"
        );
        return init;
    }

    // ------------------------------------------------------------------
    //  Small helpers
    // ------------------------------------------------------------------
    private Label label(String text, int size, String color, FontWeight weight) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", weight, size));
        l.setStyle("-fx-text-fill: " + color + ";");
        l.setWrapText(true);
        return l;
    }

    private Region divider() {
        Region r = new Region();
        r.setMaxHeight(1);
        r.setPrefHeight(1);
        r.setMinHeight(1);
        r.setStyle("-fx-background-color: " + BORDER + ";");
        return r;
    }

    private Image loadImage(String path) {
        try (java.io.InputStream in = getClass().getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            byte[] bytes = in.readAllBytes();
            return new Image(new java.io.ByteArrayInputStream(bytes));
        } catch (Exception ignore) {
        }
        return null;
    }
}
