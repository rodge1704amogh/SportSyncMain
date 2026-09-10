package com.sport.view.Shared;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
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

    // ------------------------------------------------------------------
    //  Anti "vertical text" guard
    //  JavaFX lets ANY label shrink down to the width of "..." inside an
    //  HBox; a wrapping label then breaks one character per line. Short
    //  values (times, names, amounts, statuses) must never shrink - long
    //  text keeps wrapping normally. Re-evaluated whenever text/font change.
    // ------------------------------------------------------------------
    private static final double SHORT_TEXT_PX = 170;

    public static Label guardWidth(Label label) {
        Runnable apply = () -> {
            String t = label.getText();
            boolean shortText = t != null && !t.isEmpty() && !t.contains("\n")
                    && textWidth(t, label.getFont()) <= SHORT_TEXT_PX;
            label.setMinWidth(shortText ? Region.USE_PREF_SIZE : Region.USE_COMPUTED_SIZE);
        };
        apply.run();
        label.textProperty().addListener((obs, oldValue, newValue) -> apply.run());
        label.fontProperty().addListener((obs, oldValue, newValue) -> apply.run());
        return label;
    }

    /** Pixel width of {@code text} in {@code font} (no scene needed). */
    public static double textWidth(String text, Font font) {
        try {
            javafx.scene.text.Text probe = new javafx.scene.text.Text(text);
            if (font != null) {
                probe.setFont(font);
            }
            return probe.getLayoutBounds().getWidth();
        } catch (Exception e) {
            return text == null ? 0 : text.length() * 8.0;
        }
    }

    public static Label title(String text, int size) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, size));
        label.setStyle("-fx-text-fill: " + TEXT + ";");
        return guardWidth(label);
    }

    public static Label subtitle(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setFont(Font.font("Segoe UI", 14));
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-line-spacing: 3px;");
        return guardWidth(label);
    }

    public static Label small(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
        return guardWidth(label);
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
        label.setMinWidth(Region.USE_PREF_SIZE); // badges never squeeze into vertical text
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

    // ------------------------------------------------------------------
    //  Responsive two-column layout + tabular rows (no more vertical text)
    // ------------------------------------------------------------------

    /**
     * Makes a {@code left | right} body split share the available width
     * instead of demanding a fixed 770 + 390 px (which is wider than the
     * console's content area, so labels were squeezed into one-word-per-line
     * columns). Left grows, right keeps a sensible fixed width but shrinks
     * on small windows.
     */
    public static void twoColumn(HBox body, Region left, Region right) {
        body.setFillHeight(false);
        left.setPrefWidth(Region.USE_COMPUTED_SIZE);
        left.setMinWidth(0);
        left.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(left, Priority.ALWAYS);
        right.setMinWidth(260);
        right.setPrefWidth(360);
        right.setMaxWidth(420);
        HBox.setHgrow(right, Priority.SOMETIMES);
    }

    /** Lays out {@code cols} side by side with equal, window-relative widths. */
    public static void equalColumns(HBox row, Region... cols) {
        row.setFillHeight(false);
        for (Region col : cols) {
            col.setMinWidth(0);
            col.setPrefWidth(100);
            col.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(col, Priority.ALWAYS);
            if (!row.getChildren().contains(col)) {
                row.getChildren().add(col);
            }
        }
    }

    /** Single-line cell text: never wraps, shows an ellipsis when squeezed. */
    public static Label cell(String text, int size, String color, boolean bold) {
        Label label = new Label(text == null ? "" : text);
        label.setWrapText(false);
        label.setTextOverrun(javafx.scene.control.OverrunStyle.ELLIPSIS);
        label.setMinWidth(0);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setFont(Font.font("Segoe UI", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        label.setStyle("-fx-text-fill: " + (color == null ? TEXT : color) + ";");
        if (text != null && !text.isEmpty()) {
            label.setTooltip(new javafx.scene.control.Tooltip(text));
        }
        return label;
    }

    /** Small uppercase column caption used for table-like headers. */
    public static Label columnCaption(String text) {
        Label label = cell(text == null ? "" : text.toUpperCase(), 11, MUTED, true);
        label.setTooltip(null);
        return label;
    }

    /**
     * Builds a table-like row: fixed-width columns for {@code widths[i] > 0},
     * a growing column for {@code widths[i] == 0} (exactly one is expected).
     */
    public static HBox tableRow(Node[] cells, double[] widths) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinWidth(0);
        for (int i = 0; i < cells.length; i++) {
            Node node = cells[i];
            double w = i < widths.length ? widths[i] : 0;
            if (node instanceof Region) {
                Region r = (Region) node;
                if (w > 0) {
                    r.setMinWidth(w);
                    r.setPrefWidth(w);
                    r.setMaxWidth(w);
                } else {
                    r.setMinWidth(0);
                    r.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(r, Priority.ALWAYS);
                }
            }
            row.getChildren().add(node);
        }
        return row;
    }

    /** Header row matching {@link #tableRow(Node[], double[])} column widths. */
    public static HBox tableHeader(String[] captions, double[] widths) {
        Node[] cells = new Node[captions.length];
        for (int i = 0; i < captions.length; i++) {
            cells[i] = columnCaption(captions[i]);
        }
        HBox header = tableRow(cells, widths);
        header.setPadding(new Insets(2, 14, 6, 14));
        header.setStyle("-fx-border-color: transparent transparent " + BORDER + " transparent; -fx-border-width: 0 0 1 0;");
        return header;
    }

    // ------------------------------------------------------------------
    //  Two-column form layout (KYC / onboarding): label ABOVE each control,
    //  two equal halves of the available width, full-width rows on demand.
    // ------------------------------------------------------------------

    /** A grid whose two columns always split the card width 50/50. */
    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(16);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        left.setFillWidth(true);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        right.setFillWidth(true);
        grid.getColumnConstraints().addAll(left, right);
        grid.setMaxWidth(Double.MAX_VALUE);
        return grid;
    }

    /** Caption + control stacked vertically; the control stretches to the column width. */
    public static VBox formField(String caption, Node control) {
        Label label = new Label(caption);
        label.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-weight: bold; -fx-font-size: 12px;");
        if (control instanceof Region) {
            Region r = (Region) control;
            r.setMaxWidth(Double.MAX_VALUE);
            r.setPrefWidth(Region.USE_COMPUTED_SIZE);
            r.setMinWidth(0);
        }
        VBox box = new VBox(6, label, control);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMinWidth(0);
        GridPane.setHgrow(box, Priority.ALWAYS);
        GridPane.setFillWidth(box, true);
        return box;
    }

    /** Next free row index of a grid (GridPane.getRowCount() is unreliable before layout). */
    public static int nextRow(GridPane grid) {
        int max = -1;
        for (Node child : grid.getChildren()) {
            Integer r = GridPane.getRowIndex(child);
            Integer span = GridPane.getRowSpan(child);
            int last = (r == null ? 0 : r) + (span == null ? 1 : span) - 1;
            if (last > max) {
                max = last;
            }
        }
        return max + 1;
    }

    /**
     * Places {@code fields} left-to-right, top-to-bottom in two columns,
     * starting on the first free row. A {@code null} entry ends the current
     * row early so the next field starts on a fresh row.
     */
    public static void fillTwoColumns(GridPane grid, Node... fields) {
        int col = 0;
        int row = nextRow(grid);
        for (Node f : fields) {
            if (f == null) {
                if (col == 1) {
                    col = 0;
                    row++;
                }
                continue;
            }
            grid.add(f, col, row);
            if (++col == 2) {
                col = 0;
                row++;
            }
        }
    }

    /** Adds a node that spans both columns on its own row (bio, uploads, buttons). */
    public static void addFullRow(GridPane grid, Node node) {
        grid.add(node, 0, nextRow(grid), 2, 1);
        if (node instanceof Region) {
            ((Region) node).setMaxWidth(Double.MAX_VALUE);
        }
        GridPane.setHgrow(node, Priority.ALWAYS);
        GridPane.setFillWidth(node, true);
    }

    /** Resets every input control found under {@code root} (text, combo, date, check, text area). */
    public static void clearInputs(Node root) {
        if (root == null) {
            return;
        }
        java.util.ArrayDeque<Node> queue = new java.util.ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node n = queue.poll();
            if (n instanceof javafx.scene.control.TextInputControl) {
                ((javafx.scene.control.TextInputControl) n).clear();
            } else if (n instanceof javafx.scene.control.ComboBoxBase) {
                ((javafx.scene.control.ComboBoxBase<?>) n).setValue(null);
            } else if (n instanceof javafx.scene.control.CheckBox) {
                ((javafx.scene.control.CheckBox) n).setSelected(false);
            } else if (n instanceof PasswordFieldBox) {
                ((PasswordFieldBox) n).clear();
                continue; // its inner fields are handled by clear()
            }
            if (n instanceof Parent) {
                queue.addAll(((Parent) n).getChildrenUnmodifiable());
            }
        }
    }
}
