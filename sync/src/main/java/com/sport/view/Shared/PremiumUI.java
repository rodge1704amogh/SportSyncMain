package com.sport.view.Shared;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public final class PremiumUI {
    public static final String BG = "#0d1117";
    public static final String SURFACE = "#161b22";
    public static final String SURFACE_2 = "#1c2333";
    public static final String BORDER = "#30363d";
    public static final String TEXT = "#c9d1d9";
    public static final String MUTED = "#8b949e";
    public static final String BLUE = "#58a6ff";
    public static final String GREEN = "#238636";
    public static final String GREEN_SOFT = "#2d5a4a";
    public static final String PURPLE = "#8957e5";
    public static final String RED = "#da3633";
    public static final String GOLD = "#f39c12";

    private PremiumUI() {
    }

    public static Label title(String text, int size) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, size));
        label.setStyle("-fx-text-fill: " + TEXT + ";");
        return label;
    }

    public static Label subtitle(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setFont(Font.font("Segoe UI", 14));
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-line-spacing: 3px;");
        return label;
    }

    public static Label small(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
        return label;
    }

    public static Label badge(String text, String color) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 11px;" +
                "-fx-padding: 5 12;" +
                "-fx-background-radius: 16px;"
        );
        return label;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        box.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-background-radius: 16px;" +
                "-fx-border-radius: 16px;"
        );
        box.setEffect(softShadow());
        box.getChildren().addAll(children);
        hover(box);
        return box;
    }

    public static VBox glassCard(Node... children) {
        VBox box = new VBox(14);
        box.setPadding(new Insets(24));
        box.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #161b22, #0f1724);" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-background-radius: 18px;" +
                "-fx-border-radius: 18px;"
        );
        box.setEffect(softShadow());
        box.getChildren().addAll(children);
        hover(box);
        return box;
    }

    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + GREEN_SOFT + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        buttonHover(button, GREEN_SOFT, "#34745f");
        return button;
    }

    public static Button blueButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #1f6feb;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;"
        );
        buttonHover(button, "#1f6feb", "#388bfd");
        return button;
    }

    public static Button ghostButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 9 16;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            button.setScaleX(1.03);
            button.setScaleY(1.03);
            button.setStyle(
                    "-fx-background-color: #30363d;" +
                    "-fx-text-fill: white;" +
                    "-fx-border-color: " + BLUE + ";" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 9 16;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            button.setStyle(
                    "-fx-background-color: #21262d;" +
                    "-fx-text-fill: " + BLUE + ";" +
                    "-fx-border-color: " + BORDER + ";" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 9 16;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        });

        return button;
    }

    public static Button navButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 7 10;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #21262d;" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 7 10;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 7 10;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        ));

        return button;
    }

    public static TextField searchField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-color: " + SURFACE_2 + ";" +
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 10 14;"
        );

        field.focusedProperty().addListener((obs, oldVal, focused) -> {
            if (focused) {
                field.setStyle(
                        "-fx-background-color: " + SURFACE_2 + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: #6e7681;" +
                        "-fx-border-color: " + BLUE + ";" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-padding: 10 14;"
                );
            } else {
                field.setStyle(
                        "-fx-background-color: " + SURFACE_2 + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: #6e7681;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 10px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-padding: 10 14;"
                );
            }
        });

        return field;
    }

    public static VBox statCard(String value, String label, String color) {
        VBox box = new VBox(4);
        box.setPrefWidth(170);
        box.setPadding(new Insets(18));
        box.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-background-radius: 14px;" +
                "-fx-border-radius: 14px;"
        );
        box.setEffect(softShadow());

        Label v = title(value, 25);
        v.setStyle("-fx-text-fill: " + color + ";");

        Label l = small(label);
        box.getChildren().addAll(v, l);

        hover(box);
        return box;
    }

    public static ScrollPane scroll(Node node) {
        animateIn(node);

        ScrollPane scrollPane = new ScrollPane(node);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + ";");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        return scrollPane;
    }

    public static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    public static void hover(Pane pane) {
        pane.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(120), pane);
            scale.setToX(1.012);
            scale.setToY(1.012);
            scale.play();
        });

        pane.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(120), pane);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    public static HBox sectionHeader(String title, String actionText, Runnable action) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label label = title(title, 22);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().add(label);

        if (actionText != null && action != null) {
            Button button = ghostButton(actionText);
            button.setOnAction(e -> action.run());
            row.getChildren().addAll(spacer, button);
        }

        return row;
    }

    public static void animateIn(Node node) {
        node.setOpacity(0);
        node.setTranslateY(12);

        FadeTransition fade = new FadeTransition(Duration.millis(280), node);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition move = new TranslateTransition(Duration.millis(280), node);
        move.setFromY(12);
        move.setToY(0);

        fade.play();
        move.play();
    }

    private static DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.color(0, 0, 0, 0.22));
        return shadow;
    }

    private static void buttonHover(Button button, String normalColor, String hoverColor) {
        button.setOnMouseEntered(e -> {
            button.setScaleX(1.035);
            button.setScaleY(1.035);
            button.setStyle(
                    "-fx-background-color: " + hoverColor + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 10 20;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            button.setStyle(
                    "-fx-background-color: " + normalColor + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 10 20;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        });
    }
}
