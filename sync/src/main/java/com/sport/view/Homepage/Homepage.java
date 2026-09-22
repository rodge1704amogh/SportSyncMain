package com.sport.view.Homepage;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Homepage extends Application {
    /**
     * Default window size used on first show (every view currently opens at this
     * size).
     */
    public static final double DEFAULT_WIDTH = 1280;
    public static final double DEFAULT_HEIGHT = 800;

    public static Stage mystage;
    private static HostServices hostServices;

    /**
     * Start size, fitted to the screen in {@link #start(Stage)} (never larger than
     * the defaults).
     */
    private static double startWidth = DEFAULT_WIDTH;
    private static double startHeight = DEFAULT_HEIGHT;

    @Override
    public void start(Stage stage) {
        mystage = stage;
        hostServices = getHostServices();
        mystage.setTitle("SportSync — Find Your Game. Book Your Place. Play Your Best.");
        // Fit the start window to the screen it opens on: the 1280x800 default is
        // larger than many laptop displays (especially with Windows display scaling),
        // which pushed the top bar and footer off-screen. Clamp to the visual
        // bounds, centre the window, and on small screens start maximised so the
        // whole UI is visible without any manual resizing.
        javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
        javafx.geometry.Rectangle2D visual = screen.getVisualBounds();
        startWidth = Math.min(DEFAULT_WIDTH, visual.getWidth());
        startHeight = Math.min(DEFAULT_HEIGHT, visual.getHeight());
        mystage.setWidth(startWidth);
        mystage.setHeight(startHeight);
        mystage.setX(visual.getMinX() + (visual.getWidth() - startWidth) / 2);
        mystage.setY(visual.getMinY() + (visual.getHeight() - startHeight) / 2);
        if (visual.getWidth() < DEFAULT_WIDTH || visual.getHeight() < DEFAULT_HEIGHT) {
            mystage.setMaximized(true);
        }

        // Global dark theme: fixes invisible (dark-on-dark) text in combo boxes,
        // text areas, date pickers and dialogs that inline styles cannot reach.
        com.sport.view.Shared.AppTheme.install();
        // One clear line per integration at start-up, so "e-mail never arrives" is
        // diagnosable
        // from the terminal instead of failing silently.
        try {
            System.out.println("SportSync config: " + com.sport.util.AppConfig.describe());
            System.out.println("SportSync e-mail: " + com.sport.dao.EmailDao.EmailApiClient.status());
        } catch (Exception ignore) {
        }
        // Launch animation (about 4 s), which then merges into IntroView.
        // Skip with -Dsportsync.nosplash=true (handy while testing).
        if (Boolean.getBoolean("sportsync.nosplash")) {
            new IntroView().run();
        } else {
            show(new SplashView().build());
        }
        Image img = new Image("/assets/images/logo.png");
        mystage.getIcons().add(img);
        mystage.show();
        rememberWindowState();
    }

    /**
     * Shows a page on the main window <b>without replacing the Scene</b>.
     *
     * <p>
     * Every view used to call {@code mystage.setScene(new Scene(root, 1280, 800))}.
     * Installing a new Scene with an explicit size makes macOS/Windows drop the
     * window out of full-screen / maximised and snap it back to 1280x800 on
     * every navigation. Re-using the one Scene and swapping only its root keeps
     * the window exactly as the user left it (full screen, maximised, resized,
     * or the default size) until they themselves minimise or resize it.
     *
     * <p>
     * Key handlers set on the scene by a previous page are cleared so they
     * don't leak into the next page.
     */
    public static void show(javafx.scene.Parent root) {
        if (mystage == null || root == null) {
            return;
        }
        com.sport.view.Shared.PageRegistry.onShow();
        javafx.scene.Scene current = mystage.getScene();
        if (current == null) {
            mystage.setScene(new javafx.scene.Scene(root, startWidth, startHeight));
            rememberWindowState();
            return;
        }
        if (current.getRoot() == root) {
            return;
        }
        current.setOnKeyPressed(null);
        current.setOnKeyReleased(null);
        current.setOnKeyTyped(null);
        if (com.sport.view.Shared.WelcomeOverlay.swapUnderlay(current, root)) {
            // A welcome animation is playing: the new page goes underneath it and is
            // revealed when the animation ends (instead of cutting the animation off).
            reassertWindowState();
            return;
        }
        current.setRoot(root);
        reassertWindowState();
    }

    /**
     * Same as {@link #show(javafx.scene.Parent)} but also sets the window title.
     */
    public static void show(javafx.scene.Parent root, String title) {
        show(root);
        if (title != null && mystage != null) {
            mystage.setTitle(title);
        }
    }

    // ---- window-state memory (full screen / maximised survive navigation) ----

    private static boolean wantFullScreen;
    private static boolean wantMaximized;
    private static boolean stateTracked;

    /**
     * Tracks what the user did with the window (full screen / maximise /
     * restore) so navigation can put it back if the platform drops it.
     * Minimising (iconifying) is left alone: un-minimising restores whatever
     * state the OS remembers.
     */
    private static void rememberWindowState() {
        if (stateTracked || mystage == null) {
            return;
        }
        stateTracked = true;
        wantFullScreen = mystage.isFullScreen();
        wantMaximized = mystage.isMaximized();
        mystage.fullScreenProperty().addListener((obs, was, is) -> wantFullScreen = is);
        mystage.maximizedProperty().addListener((obs, was, is) -> wantMaximized = is);
        // No "Press ESC to exit" overlay, and ESC alone must not kick the user out of
        // full screen.
        mystage.setFullScreenExitHint("");
        mystage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
    }

    /**
     * If the platform dropped full screen / maximised during a root swap, put it
     * back.
     */
    private static void reassertWindowState() {
        if (mystage == null || !stateTracked || mystage.isIconified()) {
            return;
        }
        if (wantFullScreen && !mystage.isFullScreen()) {
            mystage.setFullScreen(true);
        } else if (!wantFullScreen && wantMaximized && !mystage.isMaximized()) {
            mystage.setMaximized(true);
        }
    }

    /** Opens a URL in the system browser (used for venue Google Maps links). */
    public static void openUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return;
        }
        String link = url.trim();
        if (!link.startsWith("http://") && !link.startsWith("https://")) {
            link = "https://" + link;
        }
        try {
            if (hostServices != null) {
                hostServices.showDocument(link);
            }
        } catch (Exception e) {
            System.out.println("Could not open link: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}