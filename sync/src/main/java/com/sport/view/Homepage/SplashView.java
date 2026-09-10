package com.sport.view.Homepage;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * Launch animation for SportSync. A short (about 4 second) splash:
 * pulsing glow, orbiting sports emoji, a staggered spring-in title,
 * sliding tagline and bouncing loader dots - then it fades and merges
 * straight into the app ({@link IntroView}). Pure JavaFX animation, no CSS.
 */
public class SplashView {

    private static final String BG = "-fx-background-color: #0d1117;";

    public Parent build() {
        StackPane root = new StackPane();
        root.setStyle(BG);

        // ---------- pulsing glow rings behind the logo ----------
        StackPane fx = new StackPane();
        Circle glow1 = glowCircle(260, "rgba(31,111,235,0.22)");
        Circle glow2 = glowCircle(190, "rgba(63,185,80,0.16)");
        Circle glow3 = glowCircle(120, "rgba(88,166,255,0.20)");
        fx.getChildren().addAll(glow1, glow2, glow3);
        pulse(glow1, 1.6, 2.0, 0.0, true);
        pulse(glow2, 1.3, 1.8, 0.4, true);
        pulse(glow3, 1.0, 1.6, 0.8, true);

        // ---------- orbiting sports emoji ----------
        StackPane orbit1 = orbit(150, "\u26BD", 7.0);
        StackPane orbit2 = orbit(205, "\uD83C\uDFC0", 10.0);
        StackPane orbit3 = orbit(110, "\uD83C\uDFD3", 5.0);

        // ---------- title ----------
        Label mark = new Label("\uD83C\uDFC6");
        mark.setStyle("-fx-font-size: 64px;");
        Label title = new Label("SportSync");
        title.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 66px; -fx-font-weight: bold;"
                + " -fx-text-fill: #e6edf3;"
                + " -fx-effect: dropshadow(gaussian, #1f6feb, 28, 0.55, 0, 0);");
        Label tagline = new Label("Find Your Game. Book Your Place. Play Your Best.");
        tagline.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 18px; -fx-text-fill: #8b949e;");

        // loader dots
        HBox dots = new HBox(12);
        dots.setAlignment(javafx.geometry.Pos.CENTER);
        String[] dotColors = {"#58a6ff", "#3fb950", "#d29922", "#bc8cff", "#f85149"};
        for (int i = 0; i < dotColors.length; i++) {
            Circle c = new Circle(7, Color.web(dotColors[i]));
            dots.getChildren().add(c);
            ScaleTransition st = new ScaleTransition(Duration.millis(420), c);
            st.setFromX(0.6); st.setFromY(0.6);
            st.setToX(1.7);  st.setToY(1.7);
            st.setAutoReverse(true);
            st.setCycleCount(Animation.INDEFINITE);
            st.setDelay(Duration.millis(i * 140));
            st.play();
        }

        Label loading = new Label("Loading your game...");
        loading.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-text-fill: #6e7681;");

        VBox content = new VBox(16, mark, title, tagline, spacer(20), dots, loading);
        content.setAlignment(javafx.geometry.Pos.CENTER);

        StackPane layers = new StackPane();
        layers.getChildren().addAll(fx, orbit1, orbit2, orbit3, content);

        root.getChildren().add(layers);

        // ---------- entrance animations ----------
        mark.setOpacity(0);
        title.setOpacity(0);
        tagline.setOpacity(0);
        content.setTranslateY(28);

        FadeTransition markIn = fade(mark, 0.0, 1.0, 500);
        ScaleTransition markPop = new ScaleTransition(Duration.millis(500), mark);
        markPop.setFromX(0.2); markPop.setFromY(0.2);
        markPop.setToX(1.0); markPop.setToY(1.0);
        markPop.setInterpolator(Interpolator.EASE_BOTH);
        new ParallelTransition(markIn, markPop).play();

        // title springs in with a little overshoot
        ScaleTransition titlePop = new ScaleTransition(Duration.millis(650), title);
        titlePop.setFromX(0.4); titlePop.setFromY(0.4);
        titlePop.setToX(1.06); titlePop.setToY(1.06);
        titlePop.setInterpolator(Interpolator.EASE_OUT);
        ScaleTransition titleSettle = new ScaleTransition(Duration.millis(220), title);
        titleSettle.setFromX(1.06); titleSettle.setFromY(1.06);
        titleSettle.setToX(1.0); titleSettle.setToY(1.0);
        PauseTransition waitTitle = new PauseTransition(Duration.millis(250));
        waitTitle.setOnFinished(e -> {
            new SequentialTransition(titlePop, titleSettle).play();
            fade(title, 0.0, 1.0, 450).play();
            TranslateTransition up = new TranslateTransition(Duration.millis(650), content);
            up.setFromY(28); up.setToY(0);
            up.setInterpolator(Interpolator.EASE_OUT);
            up.play();
        });
        waitTitle.play();

        PauseTransition tagWait = new PauseTransition(Duration.millis(950));
        tagWait.setOnFinished(e -> fade(tagline, 0.0, 1.0, 500).play());
        tagWait.play();

        // ---------- finish: fade out, then merge into the app ----------
        PauseTransition total = new PauseTransition(Duration.millis(4200));
        total.setOnFinished(e -> {
            FadeTransition out = fade(root, 1.0, 0.0, 480);
            out.setOnFinished(ev -> Platform.runLater(() -> new IntroView().run()));
            out.play();
        });
        total.play();

        return root;
    }

    private StackPane orbit(double radius, String emoji, double secondsPerLoop) {
        StackPane spinner = new StackPane();
        spinner.setPrefSize(radius * 2, radius * 2);
        spinner.setMaxSize(radius * 2, radius * 2);
        Label e = new Label(emoji);
        e.setStyle("-fx-font-size: 30px;");
        // place the emoji at the top edge of the spinner so rotation makes it orbit
        StackPane.setAlignment(e, javafx.geometry.Pos.TOP_CENTER);
        spinner.getChildren().add(e);
        RotateTransition spin = new RotateTransition(Duration.seconds(secondsPerLoop), spinner);
        spin.setByAngle(360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);
        spin.play();
        return spinner;
    }

    private Circle glowCircle(double r, String fill) {
        Circle c = new Circle(r);
        c.setFill(Color.web(fill));
        return c;
    }

    private void pulse(Circle c, double min, double max, double delaySec, boolean fade) {
        ScaleTransition st = new ScaleTransition(Duration.seconds(1.6), c);
        st.setFromX(min); st.setFromY(min);
        st.setToX(max);  st.setToY(max);
        st.setAutoReverse(true);
        st.setCycleCount(Animation.INDEFINITE);
        st.setDelay(Duration.seconds(delaySec));
        st.setInterpolator(Interpolator.EASE_BOTH);
        st.play();
        if (fade) {
            FadeTransition ft = new FadeTransition(Duration.seconds(1.6), c);
            ft.setFromValue(0.35); ft.setToValue(0.95);
            ft.setAutoReverse(true);
            ft.setCycleCount(Animation.INDEFINITE);
            ft.setDelay(Duration.seconds(delaySec));
            ft.play();
        }
    }

    private FadeTransition fade(javafx.scene.Node n, double from, double to, double ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), n);
        ft.setFromValue(from);
        ft.setToValue(to);
        return ft;
    }

    private javafx.scene.layout.Region spacer(double h) {
        javafx.scene.layout.Region r = new javafx.scene.layout.Region();
        r.setPrefHeight(h);
        return r;
    }
}
