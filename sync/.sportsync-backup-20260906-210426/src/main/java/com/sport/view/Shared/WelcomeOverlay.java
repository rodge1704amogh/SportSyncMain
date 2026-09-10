package com.sport.view.Shared;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * A short, role-relevant full-screen welcome animation shown right after a
 * user logs into their console. It overlays the current scene, plays for a few
 * seconds (or until clicked), then fades out to reveal the dashboard.
 *
 * <p>Each role gets its own headline, emoji, accent colour and drifting icons:
 * PLAYER = game day, COACH = sessions/tactics, PARTNER = venue/business.
 * Pure JavaFX animation, no CSS.
 */
public final class WelcomeOverlay {

    public static final String PLAYER = "PLAYER";
    public static final String COACH = "COACH";
    public static final String PARTNER = "PARTNER";

    private WelcomeOverlay() {
    }

    /** Roles already welcomed in the current login (reset on each login). */
    private static final java.util.HashSet<String> WELCOMED = new java.util.HashSet<>();

    /** Clears the welcome history so the next login plays the animation again (and drops any overlay still up). */
    public static void resetForNewLogin() {
        WELCOMED.clear();
        Runnable active = activeDismiss;
        if (active != null) {
            activeDismiss = null;
            active.run();
        }
    }

    /** Instant-restore hook for the overlay currently on screen (null when none). */
    private static Runnable activeDismiss;

    /** Play the welcome animation once per login for the given role. */
    public static void playOnce(String role, String displayName) {
        String r = role == null ? "PLAYER" : role.trim().toUpperCase();
        if (WELCOMED.contains(r)) {
            return;
        }
        WELCOMED.add(r);
        play(r, displayName);
    }

    /**
     * Call right after a successful login, once the console/dashboard has been
     * shown. The overlay is attached on the next FX pulse so it always lands on
     * top of the page that was just rendered (not the login form), and it is
     * skipped in headless test runs ({@code -Dsportsync.nowelcome=true}).
     */
    public static void playAfterLogin(String role, String displayName) {
        if (Boolean.getBoolean("sportsync.nowelcome")) {
            return;
        }
        Platform.runLater(() -> playOnce(role, displayName));
    }

    /** True while the overlay is currently covering the scene (used by tests and by page-swap code). */
    public static boolean isShowing() {
        Scene scene = com.sport.view.Homepage.Homepage.mystage != null
                ? com.sport.view.Homepage.Homepage.mystage.getScene() : null;
        return scene != null && scene.getRoot() != null && Boolean.TRUE.equals(scene.getRoot().getProperties().get(WRAP_KEY));
    }

    private static final String WRAP_KEY = "sportsync.welcome.wrap";

    /** Play the welcome animation for the given role/name over the active scene. */
    public static void play(String role, String displayName) {
        Scene scene = com.sport.view.Homepage.Homepage.mystage != null
                ? com.sport.view.Homepage.Homepage.mystage.getScene() : null;
        if (scene == null || scene.getRoot() == null) {
            return;
        }

        String r = role == null ? "PLAYER" : role.trim().toUpperCase();
        String name = displayName == null || displayName.trim().isEmpty() ? "there" : displayName.trim();

        final StackPane overlay = build(r, name);
        final javafx.scene.Parent oldRoot = scene.getRoot();

        StackPane wrap = new StackPane();
        wrap.getProperties().put(WRAP_KEY, Boolean.TRUE);
        wrap.getChildren().addAll(oldRoot, overlay);
        scene.setRoot(wrap);

        // entrance
        overlay.setOpacity(0);
        FadeTransition in = new FadeTransition(Duration.millis(350), overlay);
        in.setFromValue(0); in.setToValue(1);
        in.play();

        // restore whatever page is underneath now (the user may have navigated while the
        // overlay was up - Homepage.show() swaps the wrap's first child via swapUnderlay)
        final Runnable[] self = new Runnable[1];
        final javafx.event.EventHandler<javafx.scene.input.KeyEvent>[] keyFilter = new javafx.event.EventHandler[1];
        final javafx.event.EventHandler<javafx.scene.input.MouseEvent>[] mouseFilter = new javafx.event.EventHandler[1];
        Runnable restore = () -> {
            try {
                if (keyFilter[0] != null) {
                    scene.removeEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, keyFilter[0]);
                }
                if (mouseFilter[0] != null) {
                    scene.removeEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, mouseFilter[0]);
                }
                if (scene.getRoot() == wrap) {
                    javafx.scene.Parent underneath = oldRoot;
                    if (!wrap.getChildren().isEmpty() && wrap.getChildren().get(0) instanceof javafx.scene.Parent) {
                        underneath = (javafx.scene.Parent) wrap.getChildren().get(0);
                    }
                    wrap.getChildren().clear();
                    scene.setRoot(underneath);
                }
            } catch (Exception ignored) { }
            if (activeDismiss != null && activeDismiss == self[0]) {
                activeDismiss = null;
            }
        };
        final boolean[] dismissed = {false};
        Runnable dismiss = () -> {
            if (dismissed[0]) {
                return;
            }
            dismissed[0] = true;
            FadeTransition out = new FadeTransition(Duration.millis(550), overlay);
            out.setFromValue(1); out.setToValue(0);
            out.setOnFinished(e -> Platform.runLater(restore));
            out.play();
        };
        // any key or click anywhere skips the animation (scene-level, so focus doesn't matter)
        keyFilter[0] = e -> { dismiss.run(); e.consume(); };
        mouseFilter[0] = e -> { dismiss.run(); e.consume(); };
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, keyFilter[0]);
        scene.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, mouseFilter[0]);
        overlay.requestFocus();

        // logout / re-login while the overlay is up -> restore instantly (no fade)
        self[0] = () -> { dismissed[0] = true; restore.run(); };
        activeDismiss = self[0];

        PauseTransition hold = new PauseTransition(Duration.millis(durationFor(r)));
        hold.setOnFinished(e -> dismiss.run());
        hold.play();
    }


    private static long durationFor(String role) {
        return COACH.equals(role) ? 3600 : PARTNER.equals(role) ? 3800 : 3400;
    }

    /**
     * Lets {@link com.sport.view.Homepage.Homepage#show} swap the page underneath a
     * running overlay instead of replacing the overlay itself. Returns true when
     * the swap was handled here.
     */
    public static boolean swapUnderlay(Scene scene, javafx.scene.Parent newRoot) {
        if (scene == null || newRoot == null) {
            return false;
        }
        javafx.scene.Parent root = scene.getRoot();
        if (!(root instanceof StackPane) || !Boolean.TRUE.equals(root.getProperties().get(WRAP_KEY))) {
            return false;
        }
        StackPane wrap = (StackPane) root;
        if (wrap.getChildren().isEmpty()) {
            return false;
        }
        if (wrap.getChildren().get(0) == newRoot) {
            return true;
        }
        wrap.getChildren().set(0, newRoot);
        return true;
    }

    private static StackPane build(String role, String name) {
        String accent = accentFor(role);
        String hero = heroEmoji(role);
        String greeting = greetingFor(role, name);
        String tagline = taglineFor(role);
        String[] floaters = floatersFor(role);

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(13,17,23,0.92);");

        // drifting role icons
        StackPane drifters = new StackPane();
        for (int i = 0; i < floaters.length; i++) {
            Label d = new Label(floaters[i]);
            d.setStyle("-fx-font-size: 34px;");
            double ang = Math.toRadians(360.0 / floaters.length * i);
            double radius = 300;
            d.setTranslateX(radius * Math.cos(ang));
            d.setTranslateY(radius * Math.sin(ang));
            d.setOpacity(0.55);
            drifters.getChildren().add(d);
            floatUp(d, 1.6 + (i % 3) * 0.5, 18 + i * 6);
        }

        // hero glow + emoji
        StackPane heroWrap = new StackPane();
        Circle glow = new Circle(120, Color.web(glowFor(role)));
        ScaleTransition gp = new ScaleTransition(Duration.seconds(1.3), glow);
        gp.setFromX(1.0); gp.setFromY(1.0); gp.setToX(1.25); gp.setToY(1.25);
        gp.setAutoReverse(true); gp.setCycleCount(Animation.INDEFINITE);
        gp.setInterpolator(Interpolator.EASE_BOTH); gp.play();
        FadeTransition gf = new FadeTransition(Duration.seconds(1.3), glow);
        gf.setFromValue(0.4); gf.setToValue(0.9); gf.setAutoReverse(true); gf.setCycleCount(Animation.INDEFINITE);
        gf.play();

        Label heroLabel = new Label(hero);
        heroLabel.setStyle("-fx-font-size: 92px;");

        // little rotating sparkle ring around hero
        StackPane ring = new StackPane();
        ring.setPrefSize(250, 250); ring.setMaxSize(250, 250);
        for (int i = 0; i < 6; i++) {
            Label s = new Label("\u2728");
            s.setStyle("-fx-font-size: 20px;");
            double ang = Math.toRadians(360.0 / 6 * i - 90);
            s.setTranslateX(125 * Math.cos(ang));
            s.setTranslateY(125 * Math.sin(ang));
            ring.getChildren().add(s);
        }
        RotateTransition ringSpin = new RotateTransition(Duration.seconds(8), ring);
        ringSpin.setByAngle(360); ringSpin.setCycleCount(Animation.INDEFINITE);
        ringSpin.setInterpolator(Interpolator.LINEAR); ringSpin.play();

        heroWrap.getChildren().addAll(glow, ring, heroLabel);

        Label welcome = new Label(greeting);
        welcome.setWrapText(true);
        welcome.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 40px; -fx-font-weight: bold;"
                + " -fx-text-fill: #e6edf3; -fx-text-alignment: center;"
                + " -fx-effect: dropshadow(gaussian, " + accent + ", 22, 0.45, 0, 0);");

        Label tag = new Label(tagline);
        tag.setWrapText(true);
        tag.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 17px; -fx-text-fill: #9aa7b4;"
                + " -fx-text-alignment: center;");

        Label roleBadge = new Label(roleLabel(role));
        roleBadge.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: white;"
                + " -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 20;"
                + " -fx-padding: 7 18;");

        // progress sweep bar
        Rectangle track = new Rectangle(260, 6);
        track.setFill(Color.web("#21262d")); track.setArcWidth(6); track.setArcHeight(6);
        Rectangle fill = new Rectangle(0, 6);
        fill.setFill(Color.web(accent)); fill.setArcWidth(6); fill.setArcHeight(6);
        StackPane bar = new StackPane(); bar.setMaxSize(260, 6);
        StackPane.setAlignment(track, javafx.geometry.Pos.CENTER_LEFT);
        StackPane.setAlignment(fill, javafx.geometry.Pos.CENTER_LEFT);
        bar.getChildren().addAll(track, fill);
        javafx.beans.property.SimpleDoubleProperty prog = new javafx.beans.property.SimpleDoubleProperty(0);
        fill.widthProperty().bind(prog.multiply(260.0));
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.millis(durationFor(role)),
                        new javafx.animation.KeyValue(prog, 1.0, Interpolator.EASE_BOTH)));
        tl.play();

        Label tap = new Label("tap to continue");
        tap.setStyle("-fx-font-size: 12px; -fx-text-fill: #6e7681;");

        VBox box = new VBox(16);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.getChildren().addAll(heroWrap, roleBadge, welcome, tag, spacer(6), bar, tap);

        StackPane layers = new StackPane();
        layers.getChildren().addAll(drifters, box);
        overlay.getChildren().add(layers);

        // entrance choreography: hero pops, then badge/welcome/tag
        heroLabel.setScaleX(0.2); heroLabel.setScaleY(0.2); heroLabel.setOpacity(0);
        ScaleTransition hp = new ScaleTransition(Duration.millis(550), heroLabel);
        hp.setFromX(0.2); hp.setFromY(0.2); hp.setToX(1.0); hp.setToY(1.0);
        hp.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition hf = new FadeTransition(Duration.millis(550), heroLabel);
        hf.setFromValue(0); hf.setToValue(1);
        new ParallelTransition(hp, hf).play();

        fadeInAfter(roleBadge, 350);
        welcome.setOpacity(0); welcome.setTranslateY(18);
        tag.setOpacity(0); tag.setTranslateY(14);
        bar.setOpacity(0); tap.setOpacity(0);
        schedule(450, () -> riseIn(welcome));
        schedule(700, () -> riseIn(tag));
        schedule(850, () -> { FadeTransition b = new FadeTransition(Duration.millis(400), bar);
            b.setFromValue(0); b.setToValue(1); b.play(); });
        schedule(900, () -> { FadeTransition b = new FadeTransition(Duration.millis(400), tap);
            b.setFromValue(0); b.setToValue(0.8); b.play(); });

        return overlay;
    }

    private static void riseIn(javafx.scene.Node n) {
        FadeTransition f = new FadeTransition(Duration.millis(450), n);
        f.setFromValue(0); f.setToValue(1);
        TranslateTransition t = new TranslateTransition(Duration.millis(450), n);
        t.setFromY(16); t.setToY(0); t.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(f, t).play();
    }

    private static void fadeInAfter(javafx.scene.Node n, long delayMs) {
        n.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.millis(400), n);
        f.setFromValue(0); f.setToValue(1);
        f.setDelay(Duration.millis(delayMs));
        f.play();
    }

    private static void floatUp(Label d, double secs, double dist) {
        TranslateTransition tt = new TranslateTransition(Duration.seconds(secs), d);
        tt.setByY(-dist);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.setInterpolator(Interpolator.EASE_BOTH);
        tt.play();
    }

    private static void schedule(long ms, Runnable r) {
        PauseTransition p = new PauseTransition(Duration.millis(ms));
        p.setOnFinished(e -> r.run());
        p.play();
    }

    private static Region spacer(double h) {
        Region r = new Region(); r.setPrefHeight(h); return r;
    }

    // ---- role content ----
    private static String accentFor(String role) {
        if (COACH.equals(role)) return "#1f6feb";
        if (PARTNER.equals(role)) return "#d29922";
        return "#3fb950"; // player green
    }

    private static String glowFor(String role) {
        if (COACH.equals(role)) return "rgba(31,111,235,0.25)";
        if (PARTNER.equals(role)) return "rgba(210,153,34,0.22)";
        return "rgba(63,185,80,0.22)";
    }

    private static String heroEmoji(String role) {
        if (COACH.equals(role)) return "\uD83D\uDCCB";   // clipboard
        if (PARTNER.equals(role)) return "\uD83C\uDFDF\uFE0F"; // stadium
        return "\u26BD";                                  // football
    }

    private static String roleLabel(String role) {
        if (COACH.equals(role)) return "COACH CONSOLE";
        if (PARTNER.equals(role)) return "PARTNER CONSOLE";
        return "PLAYER CONSOLE";
    }

    private static String greetingFor(String role, String firstWord) {
        // firstWord is the display name; use the first token for a friendly greeting
        String firstName = firstWord;
        int sp = firstWord.indexOf(' ');
        if (sp > 0) firstName = firstWord.substring(0, sp);
        if (COACH.equals(role)) return "Welcome, Coach " + firstName + "!";
        if (PARTNER.equals(role)) return "Welcome, " + firstName + "!";
        return "Welcome back, " + firstName + "!";
    }

    private static String taglineFor(String role) {
        if (COACH.equals(role)) return "Your sessions, students and earnings are lined up. Let's coach!";
        if (PARTNER.equals(role)) return "Your venue is live - bookings, slots and revenue are in view.";
        return "Your next game is waiting. Book a slot and get playing!";
    }

    private static String[] floatersFor(String role) {
        if (COACH.equals(role)) {
            return new String[]{"\uD83D\uDCDB", "\uD83C\uDFC0", "\u23F1\uFE0F", "\uD83C\uDFC6", "\uD83D\uDCDA", "\uD83E\uDD45"};
        }
        if (PARTNER.equals(role)) {
            return new String[]{"\uD83C\uDFDF\uFE0F", "\uD83D\uDCC5", "\uD83D\uDCB0", "\uD83D\uDD11", "\uD83D\uDCCA", "\u2B50"};
        }
        return new String[]{"\u26BD", "\uD83C\uDFC0", "\uD83C\uDFD3", "\uD83C\uDFBE", "\uD83C\uDFCA", "\uD83C\uDFC6"};
    }
}
