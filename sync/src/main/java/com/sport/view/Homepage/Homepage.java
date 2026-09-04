package com.sport.view.Homepage;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class Homepage extends Application {
    public static Stage mystage;
    private static Scene appScene;   // one persistent Scene for the whole app
    private static HostServices hostServices;

    @Override
    public void start(Stage stage) {
        mystage = stage;
        hostServices = getHostServices();
        mystage.setTitle("SportSync — Find Your Game. Book Your Place. Play Your Best.");
        // Animated launch splash (~4s) that fades straight into the app.
        show(new SplashView().build());
        mystage.show();
    }

    /**
     * Show a screen by swapping the root of a single, persistent Scene.
     * The Stage's Scene is never replaced, so the window keeps its size,
     * position, maximized and full-screen state across every navigation
     * click. Returns the shared Scene so callers may attach key handlers.
     */
    public static Scene show(Parent root) {
        if (appScene == null) {
            appScene = new Scene(root, 1280, 800);
            mystage.setScene(appScene);
        } else {
            appScene.setRoot(root);
        }
        return appScene;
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
        // PERMANENT FIX - JavaFX rendering corruption (see Main.java).
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.dirtyopts", "false");
        System.setProperty("prism.lcdtext", "false");
        System.out.println("[SportSync] RENDERING FIX ACTIVE: prism.order=sw (software).");
        launch(args);
    }
}
