package com.sport.view.Shared;

import com.sport.view.Homepage.Homepage;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public final class Cinema {
    public static final String BG = "#0d1117";
    public static final String PANEL = "#161b22";
    public static final String PANEL2 = "#1c2333";
    public static final String TEXT = "#c9d1d9";
    public static final String MUTED = "#8b949e";
    public static final String GREEN = "#58d68d";
    public static final String BLUE = "#58a6ff";
    public static final String RED = "#ff6577";
    public static final String GOLD = "#f39c12";

    private Cinema() {
    }

    public static VBox page(String eyebrow, String title, String subtitle) {
        VBox box = new VBox(18);
        box.setPadding(new Insets(34, 52, 40, 52));
        box.setStyle("-fx-background-color:" + BG + ";");

        Label e = label(eyebrow.toUpperCase(), 11, BLUE);
        e.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 11px;" +
                "-fx-padding: 5 12;" +
                "-fx-background-radius: 16px;"
        );

        Label t = label(title, 34, TEXT);
        t.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 34));

        Label s = label(subtitle, 14, MUTED);
        s.setWrapText(true);

        box.getChildren().addAll(e, t, s);
        return box;
    }

    public static Label label(String s, double size, String color) {
        Label l = new Label(s);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Segoe UI", FontWeight.NORMAL, size));
        l.setWrapText(true);
        return l;
    }

    public static Button button(String text, String color) {
        Button b = new Button(text);
        b.setTextFill(Color.WHITE);
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        b.setPadding(new Insets(11, 18, 11, 18));
        b.setStyle(
                "-fx-background-color:" + color + ";" +
                "-fx-background-radius:10;" +
                "-fx-cursor:hand;"
        );
        addButtonHover(b, color);
        return b;
    }

    public static Button ghost(String text) {
        Button b = new Button(text);
        b.setTextFill(Color.web(BLUE));
        b.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        b.setPadding(new Insets(10, 16, 10, 16));
        b.setStyle(
                "-fx-background-color:#21262d;" +
                "-fx-border-color:#30363d;" +
                "-fx-border-radius:10;" +
                "-fx-background-radius:10;" +
                "-fx-cursor:hand;"
        );
        return b;
    }

    public static VBox card() {
        VBox c = new VBox(10);
        c.setPadding(new Insets(20));
        c.setStyle(
                "-fx-background-color:" + PANEL + ";" +
                "-fx-border-color:#30363d;" +
                "-fx-border-radius:16;" +
                "-fx-background-radius:16;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(Color.color(0, 0, 0, 0.22));
        c.setEffect(shadow);

        c.setOnMouseEntered(e -> {
            c.setScaleX(1.012);
            c.setScaleY(1.012);
        });

        c.setOnMouseExited(e -> {
            c.setScaleX(1.0);
            c.setScaleY(1.0);
        });

        return c;
    }

    public static TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle(
                "-fx-background-color:" + PANEL2 + ";" +
                "-fx-text-fill:" + TEXT + ";" +
                "-fx-prompt-text-fill:#66768C;" +
                "-fx-border-color:#30363d;" +
                "-fx-border-radius:10;" +
                "-fx-background-radius:10;" +
                "-fx-padding:11;"
        );
        return f;
    }

    public static PasswordField password(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.setStyle(
                "-fx-background-color:" + PANEL2 + ";" +
                "-fx-text-fill:" + TEXT + ";" +
                "-fx-prompt-text-fill:#66768C;" +
                "-fx-border-color:#30363d;" +
                "-fx-border-radius:10;" +
                "-fx-background-radius:10;" +
                "-fx-padding:11;"
        );
        return f;
    }

    public static <T> ComboBox<T> combo(String prompt) {
        ComboBox<T> c = new ComboBox<>();
        c.setPromptText(prompt);
        c.setStyle(
                "-fx-background-color:" + PANEL2 + ";" +
                "-fx-text-fill:" + TEXT + ";" +
                "-fx-border-color:#30363d;" +
                "-fx-border-radius:10;" +
                "-fx-background-radius:10;" +
                "-fx-padding:4;"
        );
        return c;
    }

    public static void scene(Pane root) {
        FadeTransition fade = new FadeTransition(Duration.millis(250), root);
        root.setOpacity(0);
        fade.setFromValue(0);
        fade.setToValue(1);

        Scene s = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(s);
        Homepage.mystage.show();
        fade.play();
    }

    public static HBox topBack(Runnable back, String title) {
        HBox h = new HBox(14);
        h.setAlignment(Pos.CENTER_LEFT);

        Button b = ghost("← Back");
        b.setOnAction(e -> back.run());

        h.getChildren().addAll(b, label(title, 14, TEXT));
        return h;
    }

    public static ScrollPane scroll(Pane p) {
        ScrollPane sp = new ScrollPane(p);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:" + BG + ";-fx-background:" + BG + ";");
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        return sp;
    }

    private static void addButtonHover(Button button, String baseColor) {
        button.setOnMouseEntered(e -> {
            button.setScaleX(1.035);
            button.setScaleY(1.035);
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
    }
}
