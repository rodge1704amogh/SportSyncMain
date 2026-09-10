package com.sport.view.Shared;

import javafx.collections.ListChangeListener;
import javafx.scene.Scene;
import javafx.stage.Window;

import java.net.URL;

/**
 * Installs the application-wide dark stylesheet ({@code /sportsync.css}) on
 * EVERY window the app ever opens: the main stage (whose scene is replaced
 * by each view), alerts / dialogs, combo-box popups, tooltips and context
 * menus. Views keep their inline styles; the sheet only fills the gaps that
 * inline {@code setStyle(...)} cannot reach (TextArea inner content,
 * ComboBox button/popup cells, DatePicker, dialog panes, table cells), which
 * is what produced dark-on-dark, invisible text in some inputs.
 *
 * <p>Call {@link #install()} once from {@code Homepage.start()}.
 */
public final class AppTheme {

    private static final String SHEET = "/sportsync.css";
    private static String url;
    private static boolean installed;

    private AppTheme() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        URL res = AppTheme.class.getResource(SHEET);
        if (res == null) {
            System.out.println("AppTheme: " + SHEET + " not found on classpath - inline styles only.");
            return;
        }
        url = res.toExternalForm();

        for (Window w : Window.getWindows()) {
            attach(w);
        }
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Window w : change.getAddedSubList()) {
                        attach(w);
                    }
                }
            }
        });
    }

    /** Adds the sheet to one scene (idempotent). Safe to call from any view. */
    public static void apply(Scene scene) {
        if (scene == null || url == null) {
            return;
        }
        if (!scene.getStylesheets().contains(url)) {
            scene.getStylesheets().add(url);
        }
    }

    private static void attach(Window w) {
        if (w == null) {
            return;
        }
        apply(w.getScene());
        w.sceneProperty().addListener((obs, oldScene, newScene) -> apply(newScene));
    }
}
