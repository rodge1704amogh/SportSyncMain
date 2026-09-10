package com.sport.view.Shared;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * A password input with an eye toggle that reveals/hides the typed password.
 *
 * <p>It wraps a masked {@link PasswordField} and a plain {@link TextField},
 * swapping which one is shown, and exposes the same accessors the login views
 * already use ({@link #getText()}, {@link #setText(String)}, {@link #clear()},
 * {@link #setPromptText(String)}) so it is a drop-in replacement for a
 * standalone {@code PasswordField}. Pure inline JavaFX styling, no CSS.
 */
public class PasswordFieldBox extends HBox {

    private static final String SHOW = "\uD83D\uDC41  Show";
    private static final String HIDE = "\uD83D\uDC41  Hide";

    private final PasswordField masked = new PasswordField();
    private final TextField plain = new TextField();
    private final Button toggle = new Button(SHOW);

    public PasswordFieldBox() {
        this("");
    }

    public PasswordFieldBox(String initial) {
        super(0);
        setAlignment(Pos.CENTER_LEFT);
        setMaxWidth(Double.MAX_VALUE);

        String boxStyle =
                "-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681;"
                        + " -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px;"
                        + " -fx-padding: 10 12;";
        masked.setStyle(boxStyle);
        plain.setStyle(boxStyle);
        masked.setPromptText("Password");
        plain.setPromptText("Password");
        masked.setMaxWidth(Double.MAX_VALUE);
        plain.setMaxWidth(Double.MAX_VALUE);
        masked.setText(initial == null ? "" : initial);
        plain.setText(initial == null ? "" : initial);

        // Keep both buffers in sync (they hold the same value; only one is visible).
        masked.textProperty().addListener((obs, old, now) -> {
            if (!now.equals(plain.getText())) {
                plain.setText(now);
            }
        });
        plain.textProperty().addListener((obs, old, now) -> {
            if (!now.equals(masked.getText())) {
                masked.setText(now);
            }
        });

        plain.setVisible(false);
        plain.setManaged(false);
        HBox.setHgrow(masked, Priority.ALWAYS);
        HBox.setHgrow(plain, Priority.ALWAYS);

        toggle.setTooltip(new Tooltip("Show or hide the password"));
        toggle.setStyle(
                "-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-border-color: #30363d;"
                        + " -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-padding: 10 14;"
                        + " -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;");
        HBox.setMargin(toggle, new Insets(0, 0, 0, 8));
        toggle.setOnAction(e -> flip());

        getChildren().addAll(masked, plain, toggle);
    }

    private void flip() {
        boolean show = !plain.isVisible();
        String value = getText();
        plain.setVisible(show);
        plain.setManaged(show);
        masked.setVisible(!show);
        masked.setManaged(!show);
        if (show) {
            plain.setText(value);
            plain.requestFocus();
        } else {
            masked.setText(value);
            masked.requestFocus();
        }
        toggle.setText(show ? HIDE : SHOW);
    }

    public String getText() {
        return plain.isVisible() ? plain.getText() : masked.getText();
    }

    public void setText(String text) {
        String value = text == null ? "" : text;
        masked.setText(value);
        plain.setText(value);
    }

    public void clear() {
        setText("");
    }

    public void setPromptText(String prompt) {
        masked.setPromptText(prompt);
        plain.setPromptText(prompt);
    }
}
