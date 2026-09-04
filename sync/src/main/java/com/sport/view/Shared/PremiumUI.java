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

        // Hover scale + restyle removed: ghost buttons keep a constant look.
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

        // Hover restyle removed: nav buttons keep a constant look.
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
        // Hover scale animation removed: cards no longer change size on mouse-over.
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
        // Entry animation removed (was opacity 0 + translateY 12 + 280ms fade/move).
        // Stuck transitions left dim/dark-looking text and, together with the
        // per-card DropShadow effects, triggered the rendering corruption.
    }

    /** Themes a DatePicker for the app's dark UI. Stock Modena renders the
     *  editor text and calendar popup dark-on-white, which is unreadable here.
     *  This forces light text, a dark popup and a visible calendar button. */
    public static void themeDatePicker(javafx.scene.control.DatePicker picker) {
        // Editor: the closed control's date text (Modena paints it near-black).
        picker.getEditor().setStyle(
                "-fx-text-fill: #e6edf3;"
                        + " -fx-prompt-text-fill: #8b949e;"
                        + " -fx-background-color: transparent;"
                        + " -fx-control-inner-background: #161b22;"
                        + " -fx-font-size: 13px;");

        // Apply as soon as the skin (and its popup content) exists, and again
        // each time the calendar opens (in case cells are recreated).
        javafx.scene.control.skin.DatePickerSkin skin =
                (javafx.scene.control.skin.DatePickerSkin) picker.getSkin();
        if (skin != null) {
            applyDatePickerTheme(picker, skin.getPopupContent());
        }
        picker.skinProperty().addListener((obs, o, n) -> {
            if (n instanceof javafx.scene.control.skin.DatePickerSkin) {
                applyDatePickerTheme(picker,
                        ((javafx.scene.control.skin.DatePickerSkin) n).getPopupContent());
            }
        });
        picker.showingProperty().addListener((obs, was, showing) -> {
            if (Boolean.TRUE.equals(showing)
                    && picker.getSkin() instanceof javafx.scene.control.skin.DatePickerSkin) {
                applyDatePickerTheme(picker,
                        ((javafx.scene.control.skin.DatePickerSkin) picker.getSkin()).getPopupContent());
            }
        });
    }

    private static void applyDatePickerTheme(javafx.scene.control.DatePicker picker, javafx.scene.Node popup) {
        // 1) The calendar icon + button on the closed control.
        for (javafx.scene.Node n : picker.lookupAll(".arrow-button")) {
            n.setStyle("-fx-background-color: transparent;");
        }
        for (javafx.scene.Node n : picker.lookupAll(".arrow")) {
            n.setStyle("-fx-background-color: #8b949e;");
        }
        if (popup == null) {
            return;
        }
        // 2) Popup root: dark background + light text everywhere Modena derives
        //    from -fx-text-background-color (day cells, weekday labels, month/year).
        popup.setStyle("-fx-background-color: #161b22;"
                + " -fx-base: #21262d;"
                + " -fx-background: #161b22;"
                + " -fx-control-inner-background: #161b22;"
                + " -fx-box-border: #30363d;"
                + " -fx-text-background-color: #e6edf3;"
                + " -fx-text-base-color: #e6edf3;"
                + " -fx-text-fill: #e6edf3;"
                + " -fx-border-color: #30363d;"
                + " -fx-border-radius: 8; -fx-background-radius: 8;");
        // 3) Header (month + year navigation) pane.
        for (javafx.scene.Node n : popup.lookupAll(".month-year-pane")) {
            n.setStyle("-fx-background-color: #0d1117;");
        }
        // 4) Month/year labels.
        for (javafx.scene.Node n : popup.lookupAll(".spinner-label")) {
            n.setStyle("-fx-text-fill: #e6edf3; -fx-font-weight: bold;");
        }
        // 5) Weekday header cells (Mon, Tue, ...).
        for (javafx.scene.Node n : popup.lookupAll(".day-name-cell")) {
            n.setStyle("-fx-text-fill: #8b949e; -fx-background-color: #0d1117;");
        }
        // 6) Prev/next month/year buttons + their arrow glyphs.
        for (javafx.scene.Node n : popup.lookupAll(".left-button")) {
            n.setStyle("-fx-background-color: transparent;");
        }
        for (javafx.scene.Node n : popup.lookupAll(".right-button")) {
            n.setStyle("-fx-background-color: transparent;");
        }
        for (javafx.scene.Node n : popup.lookupAll(".left-arrow")) {
            n.setStyle("-fx-background-color: #8b949e;");
        }
        for (javafx.scene.Node n : popup.lookupAll(".right-arrow")) {
            n.setStyle("-fx-background-color: #8b949e;");
        }
        // 7) Week-number cells (only present when showWeekNumbers is on).
        for (javafx.scene.Node n : popup.lookupAll(".week-number-cell")) {
            n.setStyle("-fx-text-fill: #8b949e;");
        }
    }

    private static DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.color(0, 0, 0, 0.22));
        return shadow;
    }

    private static void buttonHover(Button button, String normalColor, String hoverColor) {
        // Hover scale + restyle removed: primary/blue buttons keep a constant look.
    }
}
