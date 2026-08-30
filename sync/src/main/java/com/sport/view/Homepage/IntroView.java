package com.sport.view.Homepage;

import com.sport.view.Shared.PremiumUI;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class IntroView implements Runnable {

    private static final String ACCENT = "#58a6ff";

    private final String[] icons = {
            "🔎", "📋", "👨‍🏫", "🏆", "🎯"
    };

    private final String[] badges = {
            "STEP 1 • VENUES",
            "STEP 2 • BOOKINGS",
            "STEP 3 • COACHES",
            "STEP 4 • TOURNAMENTS",
            "STEP 5 • ALL PORTALS"
    };

    private final String[] titles = {
            "Discover venues near you",
            "Book & pay in seconds",
            "Train with certified coaches",
            "Compete in tournaments",
            "One platform, four portals"
    };

    private final String[] subtitles = {
            "Search turf arenas, courts and nets across the city — compare rates and find your closest slot.",
            "Pick a slot, pay securely and get a digital pass — your whole booking history in one place.",
            "Browse certified coaches, join weekly batches and follow your progress session by session.",
            "From friendly turf cups to competitive leagues — register and compete with your squad.",
            "Players, coaches, venue partners and admins all work together on one SportSync."
    };

    private final String[][] bullets = {
            { "Turf, badminton and cricket venues across the city",
              "Search by sport, price and distance",
              "Live slot availability before you book" },
            { "Reserve a slot in three taps",
              "Secure payment with instant confirmation",
              "Digital booking pass for venue check-in" },
            { "Verified, KYC-approved coaching profiles",
              "Weekly batches and one-on-one sessions",
              "Track attendance and skill progress" },
            { "Tournaments for every sport and level",
              "Register in-app with your player profile",
              "Fixtures, venues and results in one place" },
            { "Player — book, play and compete",
              "Coach — sessions, students and payouts",
              "Partner & Admin — venues, verification and analytics" }
    };

    private int index = 0;

    private final StackPane center = new StackPane();
    private final HBox dots = new HBox(8);
    private final HBox rightControls = new HBox(12);

    private final Button skipBtn = PremiumUI.ghostButton("Skip");
    private final Button nextBtn = PremiumUI.primaryButton("Next  →");
    private final Button startBtn = PremiumUI.primaryButton("Get Started  →");

    @Override
    public void run() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        root.setTop(buildTopBar());
        center.setPadding(new Insets(30, 60, 20, 60));
        root.setCenter(center);
        root.setBottom(buildBottomBar());

        skipBtn.setOnAction(e -> new HomeView().run());
        nextBtn.setOnAction(e -> {
            if (index < 4) {
                index++;
                render();
            }
        });
        startBtn.setOnAction(e -> new HomeView().run());

        Scene scene = new Scene(root, 1280, 800);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.RIGHT || e.getCode() == KeyCode.ENTER) {
                if (index < 4) {
                    index++;
                    render();
                } else {
                    new HomeView().run();
                }
            } else if (e.getCode() == KeyCode.LEFT && index > 0) {
                index--;
                render();
            }
        });

        Homepage.mystage.setScene(scene);
        render();
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(18, 40, 12, 40));

        Label brand = new Label("◉ SportSync");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        brand.setStyle("-fx-text-fill: " + ACCENT + ";");

        bar.getChildren().addAll(
                brand,
                PremiumUI.spacer(),
                PremiumUI.badge("WELCOME • PUNE SPORTS NETWORK", PremiumUI.BLUE)
        );
        return bar;
    }

    private HBox buildBottomBar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16, 40, 22, 40));
        bar.setStyle(
                "-fx-background-color: #0d1117;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-width: 1 0 0 0;"
        );

        dots.setAlignment(Pos.CENTER_LEFT);

        Label hint = PremiumUI.small("← → arrow keys also work");

        rightControls.setAlignment(Pos.CENTER_RIGHT);

        bar.getChildren().addAll(dots, PremiumUI.spacer(), hint, rightControls);
        return bar;
    }

    private void render() {
        renderSlide();
        renderDots();
        renderControls();
    }

    private void renderSlide() {
        VBox slide = PremiumUI.glassCard();
        slide.setPadding(new Insets(44, 56, 44, 56));
        slide.setMaxWidth(780);
        slide.setAlignment(Pos.CENTER_LEFT);

        HBox graphicRow = new HBox(26);
        graphicRow.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(icons[index]);
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(108, 108);
        icon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 46));
        icon.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1f6feb, #8957e5);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 54px;"
        );

        VBox head = new VBox(8);
        head.getChildren().addAll(
                PremiumUI.badge(badges[index], ACCENT),
                PremiumUI.title(titles[index], 34)
        );

        graphicRow.getChildren().addAll(icon, head);

        Label subtitle = PremiumUI.subtitle(subtitles[index]);
        subtitle.setMaxWidth(640);
        subtitle.setWrapText(true);

        VBox bulletList = new VBox(12);
        for (String bullet : bullets[index]) {
            HBox line = new HBox(10);
            line.setAlignment(Pos.CENTER_LEFT);

            Label check = new Label("✓");
            check.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            check.setStyle("-fx-text-fill: " + PremiumUI.GREEN + ";");

            Label text = PremiumUI.title(bullet, 15);
            text.setWrapText(true);

            line.getChildren().addAll(check, text);
            bulletList.getChildren().add(line);
        }

        slide.getChildren().addAll(graphicRow, subtitle, bulletList);

        FadeTransition fade = new FadeTransition(Duration.millis(350), slide);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        center.getChildren().setAll(slide);
        StackPane.setAlignment(slide, Pos.CENTER);
    }

    private void renderDots() {
        dots.getChildren().clear();

        for (int i = 0; i < 5; i++) {
            Label dot = new Label("●");
            boolean active = (i == index);
            dot.setStyle(
                    "-fx-text-fill: " + (active ? ACCENT : "#30363d") + ";" +
                    "-fx-font-size: " + (active ? "16px" : "13px") + ";"
            );
            dots.getChildren().add(dot);
        }

        Label step = PremiumUI.small("   STEP " + (index + 1) + " OF 5");
        dots.getChildren().add(step);
    }

    private void renderControls() {
        if (index == 4) {
            rightControls.getChildren().setAll(startBtn);
        } else {
            rightControls.getChildren().setAll(skipBtn, nextBtn);
        }
    }
}
