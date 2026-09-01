package com.sport.view.Homepage;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;

public class Homepage extends Application {
    public static Stage mystage;
    private static HostServices hostServices;

    @Override
    public void start(Stage stage) {
        mystage = stage;
        hostServices = getHostServices();
        mystage.setTitle("SportSync — Find Your Game. Book Your Place. Play Your Best.");
        new IntroView().run();
        mystage.show();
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
