package com.sport.view.Shared;

import com.sport.view.Homepage.Homepage;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * A short (about 1.6 second) sport-themed splash shown whenever a player
 * opens a venue or starts checkout. It automatically adapts its emoji,
 * accent colour, badge and copy to the venue's sport (football, cricket,
 * badminton, tennis, swimming, basketball, gaming, ...). Brand-new or
 * unknown sports fall back to a neutral arena theme but still display
 * their own sport name, so every venue gets a relevant splash with no
 * per-venue code. Pure JavaFX animation with inline styles only.
 */
public class SportSplashView {

    public static final String VIEW = "VIEW";
    public static final String BOOK = "BOOK";

    private static final String BG = "-fx-background-color: #0d1117;";

    /** Resolved visual theme for a given sport. */
    private static final class Theme {
        final String emoji;
        final String accent;
        final String glow;
        final String label;
        final String[] orbit;

        Theme(String emoji, String accent, String glow, String label, String[] orbit) {
            this.emoji = emoji;
            this.accent = accent;
            this.glow = glow;
            this.label = label;
            this.orbit = orbit;
        }
    }

    /**
     * Show the splash, then run {@code onDone} (which should swap in the
     * real screen) on the FX thread after the fade-out.
     */
    public static void play(String sport, String venueName, String action, Runnable onDone) {
        Theme t = themeFor(sport);
        String venue = (venueName == null || venueName.trim().isEmpty()) ? "Venue" : venueName.trim();
        boolean booking = BOOK.equalsIgnoreCase(action);

        StackPane root = new StackPane();
        root.setStyle(BG);

        // ---------- drifting ambient glow blobs (sport-tinted) ----------
        StackPane ambient = new StackPane();
        ambient.getChildren().addAll(
                blob(380, t.glow, -60, -40, 6.0),
                blob(300, "rgba(63,185,80,0.10)", 70, 60, 8.0),
                blob(240, t.glow, 50, -80, 7.0));

        // ---------- rotating ring of sport icons ----------
        StackPane ring = orbit(200, 9.0, true, t.orbit);

        // ---------- pulsing glow behind the centre mark ----------
        Circle glow1 = glowCircle(220, t.glow);
        Circle glow2 = glowCircle(150, "rgba(255,255,255,0.05)");
        pulse(glow1, 1.4, 1.9, 0.0);
        pulse(glow2, 1.2, 1.7, 0.4);
        StackPane fx = new StackPane();
        fx.getChildren().addAll(glow1, glow2);

        // ---------- bouncing centre mark (the sport's ball/gear) ----------
        Label mark = new Label(t.emoji);
        mark.setStyle("-fx-font-size: 86px;");
        TranslateTransition bounce = new TranslateTransition(Duration.millis(620), mark);
        bounce.setFromY(0);
        bounce.setToY(-26);
        bounce.setAutoReverse(true);
        bounce.setCycleCount(Animation.INDEFINITE);
        bounce.setInterpolator(Interpolator.EASE_BOTH);
        bounce.play();
        ScaleTransition markScale = new ScaleTransition(Duration.millis(620), mark);
        markScale.setFromX(1.0);
        markScale.setFromY(1.0);
        markScale.setToX(1.1);
        markScale.setToY(1.1);
        markScale.setAutoReverse(true);
        markScale.setCycleCount(Animation.INDEFINITE);
        markScale.setInterpolator(Interpolator.EASE_BOTH);
        markScale.play();

        // ---------- sport badge ----------
        Label badge = new Label(t.emoji + "  " + t.label);
        badge.setStyle("-fx-background-color: " + t.accent + "22;"
                + " -fx-text-fill: " + t.accent + ";"
                + " -fx-font-family: 'Segoe UI'; -fx-font-weight: bold; -fx-font-size: 15px;"
                + " -fx-padding: 7 20; -fx-background-radius: 999px;"
                + " -fx-border-color: " + t.accent + "66; -fx-border-radius: 999px;");
        badge.setOpacity(0);

        // ---------- venue name ----------
        Label title = new Label(venue);
        title.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 40px; -fx-font-weight: bold;"
                + " -fx-text-fill: #e6edf3;"
                + " -fx-effect: dropshadow(gaussian, " + t.accent + ", 22, 0.45, 0, 0);");
        title.setOpacity(0);

        Label status = new Label(booking
                ? "Getting your " + t.label.toLowerCase() + " slot ready..."
                : "Opening " + venue + "...");
        status.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-text-fill: #8b949e;");
        status.setOpacity(0);

        // ---------- progress bar ----------
        Rectangle track = new Rectangle(280, 6);
        track.setFill(Color.web("#21262d"));
        track.setArcWidth(6);
        track.setArcHeight(6);
        Rectangle fill = new Rectangle(0, 6);
        fill.setFill(Color.web(t.accent));
        fill.setArcWidth(6);
        fill.setArcHeight(6);
        StackPane bar = new StackPane();
        bar.setMaxSize(280, 6);
        StackPane.setAlignment(track, Pos.CENTER_LEFT);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        bar.getChildren().addAll(track, fill);

        SimpleDoubleProperty progress = new SimpleDoubleProperty(0);
        fill.widthProperty().bind(progress.multiply(280.0));
        Timeline fillTl = new Timeline(new KeyFrame(Duration.millis(1200),
                new KeyValue(progress, 1.0, Interpolator.EASE_BOTH)));
        fillTl.play();

        VBox content = new VBox(16);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(mark, badge, title, status, spacer(6), bar);

        StackPane layers = new StackPane();
        layers.getChildren().addAll(ambient, fx, ring, content);
        root.getChildren().add(layers);

        // ---------- entrance ----------
        root.setOpacity(0);
        fade(root, 0.0, 1.0, 250).play();
        schedule(160, () -> fade(badge, 0.0, 1.0, 350).play());
        schedule(300, () -> fade(title, 0.0, 1.0, 400).play());
        schedule(440, () -> fade(status, 0.0, 1.0, 400).play());

        Homepage.show(root);

        // ---------- finish: fade out, then open the real screen ----------
        final long total = 1550L;
        schedule(total, () -> {
            FadeTransition out = fade(root, 1.0, 0.0, 380);
            out.setOnFinished(ev -> {
                if (onDone != null) {
                    Platform.runLater(onDone);
                }
            });
            out.play();
        });
    }

    // ------------------------------------------------------------------
    // Sport theme resolution (keyword based, auto-adapts to new sports)
    // ------------------------------------------------------------------
    private static Theme themeFor(String sport) {
        String s = sport == null ? "" : sport.toLowerCase();
        String fallbackLabel = (sport == null || sport.trim().isEmpty())
                ? "Sports" : capitalize(sport.trim());

        if (s.contains("foot") || s.contains("soccer")) {
            return new Theme("\u26bd", "#3fb950", "rgba(63,185,80,0.22)", "Football",
                    new String[]{"\u26bd", "\u2728", "\u26bd", "\u2b50", "\u26bd", "\u2728"});
        }
        if (s.contains("cricket")) {
            return new Theme("\ud83c\udfcf", "#2ea043", "rgba(46,160,67,0.22)", "Cricket",
                    new String[]{"\ud83c\udfcf", "\u2b50", "\ud83c\udfcf", "\u2728", "\ud83c\udfcf", "\u2b50"});
        }
        if (s.contains("badminton")) {
            return new Theme("\ud83c\udff8", "#58a6ff", "rgba(88,166,255,0.22)", "Badminton",
                    new String[]{"\ud83c\udff8", "\u2728", "\ud83c\udff8", "\u2b50", "\ud83c\udff8", "\u2728"});
        }
        if (s.contains("tennis") && !s.contains("table")) {
            return new Theme("\ud83c\udfbe", "#8ac926", "rgba(138,201,38,0.22)", "Tennis",
                    new String[]{"\ud83c\udfbe", "\u2728", "\ud83c\udfbe", "\u2b50", "\ud83c\udfbe", "\u2728"});
        }
        if (s.contains("table") || s.contains("ping") || s.contains("pong")) {
            return new Theme("\ud83c\udfd3", "#f0883e", "rgba(240,136,62,0.22)", "Table Tennis",
                    new String[]{"\ud83c\udfd3", "\u2728", "\ud83c\udfd3", "\u2b50", "\ud83c\udfd3", "\u2728"});
        }
        if (s.contains("basket") || s.contains("hoop")) {
            return new Theme("\ud83c\udfc0", "#f0883e", "rgba(240,136,62,0.22)", "Basketball",
                    new String[]{"\ud83c\udfc0", "\u2728", "\ud83c\udfc0", "\u2b50", "\ud83c\udfc0", "\u2728"});
        }
        if (s.contains("swim") || s.contains("pool") || s.contains("aqua") || s.contains("water")) {
            return new Theme("\ud83c\udfca", "#39c5cf", "rgba(57,197,207,0.22)", "Swimming",
                    new String[]{"\ud83c\udf0a", "\ud83c\udfca", "\ud83d\udca7", "\ud83c\udfca", "\ud83c\udf0a", "\ud83d\udca7"});
        }
        if (s.contains("gaming") || s.contains("esport") || s.contains("e-sport")
                || s.contains("game") || s.contains("console") || s.contains("lan ")) {
            return new Theme("\ud83c\udfae", "#bc8cff", "rgba(188,140,255,0.22)", "Gaming",
                    new String[]{"\ud83c\udfae", "\ud83d\udc7e", "\ud83c\udfae", "\u2728", "\ud83c\udfae", "\ud83d\udc7e"});
        }
        if (s.contains("volley")) {
            return new Theme("\ud83c\udfd0", "#e3b341", "rgba(227,179,65,0.22)", "Volleyball",
                    new String[]{"\ud83c\udfd0", "\u2728", "\ud83c\udfd0", "\u2b50", "\ud83c\udfd0", "\u2728"});
        }
        if (s.contains("rugby")) {
            return new Theme("\ud83c\udfc9", "#a37142", "rgba(163,113,66,0.24)", "Rugby",
                    new String[]{"\ud83c\udfc9", "\u2728", "\ud83c\udfc9", "\u2b50", "\ud83c\udfc9", "\u2728"});
        }
        if (s.contains("baseball")) {
            return new Theme("\u26be", "#d29922", "rgba(210,153,34,0.22)", "Baseball",
                    new String[]{"\u26be", "\u2728", "\u26be", "\u2b50", "\u26be", "\u2728"});
        }
        if (s.contains("hockey")) {
            return new Theme("\ud83c\udfd1", "#58a6ff", "rgba(88,166,255,0.22)", "Hockey",
                    new String[]{"\ud83c\udfd1", "\u2728", "\ud83c\udfd1", "\u2b50", "\ud83c\udfd1", "\u2728"});
        }
        if (s.contains("golf")) {
            return new Theme("\u26f3", "#3fb950", "rgba(63,185,80,0.22)", "Golf",
                    new String[]{"\u26f3", "\u2728", "\u26f3", "\u2b50", "\u26f3", "\u2728"});
        }
        if (s.contains("box")) {
            return new Theme("\ud83e\udd4a", "#f85149", "rgba(248,81,73,0.22)", "Boxing",
                    new String[]{"\ud83e\udd4a", "\u2728", "\ud83e\udd4a", "\u2b50", "\ud83e\udd4a", "\u2728"});
        }
        if (s.contains("gym") || s.contains("fitness") || s.contains("workout")
                || s.contains("strength") || s.contains("train")) {
            return new Theme("\ud83c\udfcb", "#f85149", "rgba(248,81,73,0.20)", "Fitness",
                    new String[]{"\ud83c\udfcb", "\u2728", "\ud83d\udcaa", "\u2b50", "\ud83c\udfcb", "\ud83d\udcaa"});
        }
        if (s.contains("run") || s.contains("athletic") || s.contains("track") || s.contains("marathon")) {
            return new Theme("\ud83c\udfc3", "#3fb950", "rgba(63,185,80,0.20)", "Athletics",
                    new String[]{"\ud83c\udfc3", "\u2728", "\ud83c\udfc3", "\u2b50", "\ud83c\udfc3", "\u2728"});
        }
        if (s.contains("yoga") || s.contains("pilates") || s.contains("meditat")) {
            return new Theme("\ud83e\uddd8", "#bc8cff", "rgba(188,140,255,0.20)", "Yoga",
                    new String[]{"\ud83e\uddd8", "\u2728", "\ud83e\uddd8", "\u2b50", "\ud83e\uddd8", "\u2728"});
        }
        if (s.contains("chess")) {
            return new Theme("\u265f", "#8b949e", "rgba(139,148,158,0.25)", "Chess",
                    new String[]{"\u265f", "\u2728", "\u265e", "\u2b50", "\u265f", "\u265e"});
        }
        if (s.contains("kabaddi") || s.contains("wrestl")) {
            return new Theme("\ud83e\udd3c", "#d29922", "rgba(210,153,34,0.22)", "Kabaddi",
                    new String[]{"\ud83e\udd3c", "\u2728", "\ud83e\udd3c", "\u2b50", "\ud83e\udd3c", "\u2728"});
        }
        // Generic arena fallback - still shows the venue's own sport name.
        return new Theme("\ud83c\udfdf", "#58a6ff", "rgba(88,166,255,0.20)", fallbackLabel,
                new String[]{"\ud83c\udfdf", "\u2728", "\u2b50", "\u2728", "\ud83c\udfdf", "\u2b50"});
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    // ------------------------------------------------------------------
    // Animation helpers (pure JavaFX)
    // ------------------------------------------------------------------
    private static Circle blob(double r, String fillColor, double toX, double toY, double secs) {
        Circle c = new Circle(r, Color.web(fillColor));
        TranslateTransition tt = new TranslateTransition(Duration.seconds(secs), c);
        tt.setFromX(-toX);
        tt.setFromY(-toY);
        tt.setToX(toX);
        tt.setToY(toY);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.setInterpolator(Interpolator.EASE_BOTH);
        tt.play();
        return c;
    }

    private static StackPane orbit(double radius, double secondsPerLoop, boolean clockwise, String[] emoji) {
        StackPane spinner = new StackPane();
        double size = radius * 2;
        spinner.setPrefSize(size, size);
        spinner.setMaxSize(size, size);
        int n = emoji.length;
        for (int i = 0; i < n; i++) {
            Label e = new Label(emoji[i]);
            e.setStyle("-fx-font-size: 26px;");
            double ang = Math.toRadians(360.0 / n * i - 90);
            e.setTranslateX(radius * Math.cos(ang));
            e.setTranslateY(radius * Math.sin(ang));
            spinner.getChildren().add(e);
        }
        RotateTransition spin = new RotateTransition(Duration.seconds(secondsPerLoop), spinner);
        spin.setByAngle(clockwise ? 360 : -360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);
        spin.play();
        return spinner;
    }

    private static Circle glowCircle(double r, String fillColor) {
        Circle c = new Circle(r);
        c.setFill(Color.web(fillColor));
        return c;
    }

    private static void pulse(Circle c, double min, double max, double delaySec) {
        ScaleTransition st = new ScaleTransition(Duration.seconds(1.5), c);
        st.setFromX(min);
        st.setFromY(min);
        st.setToX(max);
        st.setToY(max);
        st.setAutoReverse(true);
        st.setCycleCount(Animation.INDEFINITE);
        st.setDelay(Duration.seconds(delaySec));
        st.setInterpolator(Interpolator.EASE_BOTH);
        st.play();
        FadeTransition ft = new FadeTransition(Duration.seconds(1.5), c);
        ft.setFromValue(0.35);
        ft.setToValue(0.95);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.setDelay(Duration.seconds(delaySec));
        ft.play();
    }

    private static FadeTransition fade(javafx.scene.Node nd, double from, double to, double ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), nd);
        ft.setFromValue(from);
        ft.setToValue(to);
        return ft;
    }

    private static void schedule(long ms, Runnable r) {
        PauseTransition p = new PauseTransition(Duration.millis(ms));
        p.setOnFinished(e -> r.run());
        p.play();
    }

    private static Region spacer(double h) {
        Region r = new Region();
        r.setPrefHeight(h);
        return r;
    }
}
