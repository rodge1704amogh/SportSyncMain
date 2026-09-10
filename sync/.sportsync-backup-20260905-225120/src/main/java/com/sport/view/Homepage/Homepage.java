package com.sport.view.Homepage;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;

public class Homepage extends Application {
    /** Default window size used on first show (every view currently opens at this size). */
    public static final double DEFAULT_WIDTH = 1280;
    public static final double DEFAULT_HEIGHT = 800;

    public static Stage mystage;
    private static HostServices hostServices;

    @Override
    public void start(Stage stage) {
        mystage = stage;
        hostServices = getHostServices();
        mystage.setTitle("SportSync — Find Your Game. Book Your Place. Play Your Best.");
        // Global dark theme: fixes invisible (dark-on-dark) text in combo boxes,
        // text areas, date pickers and dialogs that inline styles cannot reach.
        com.sport.view.Shared.AppTheme.install();
        // Launch animation (about 4 s), which then merges into IntroView.
        // Skip with -Dsportsync.nosplash=true (handy while testing).
        if (Boolean.getBoolean("sportsync.nosplash")) {
            new IntroView().run();
        } else {
            show(new SplashView().build());
        }
        mystage.show();
    }

    /**
     * Swaps the given root onto the main window, keeping the current window
     * size so full-screen / resized sessions don't snap back to the default.
     * Falls back to the app's default size on first show.
     */
    public static void show(javafx.scene.Parent root) {
        if (mystage == null || root == null) {
            return;
        }
        javafx.scene.Scene current = mystage.getScene();
        double w = current != null && current.getWidth() > 0 ? current.getWidth() : DEFAULT_WIDTH;
        double h = current != null && current.getHeight() > 0 ? current.getHeight() : DEFAULT_HEIGHT;
        mystage.setScene(new javafx.scene.Scene(root, w, h));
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
