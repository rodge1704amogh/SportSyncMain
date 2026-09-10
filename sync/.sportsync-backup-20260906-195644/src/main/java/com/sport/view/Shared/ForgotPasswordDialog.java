package com.sport.view.Shared;

import com.sport.controller.AuthController.PasswordResetController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * "Forgot password?" flow used by the Player, Coach and Partner login screens.
 *
 * <p>Step 1: enter the account email and press <b>Send code</b>. A 6-digit code
 * is emailed when the email API is configured; otherwise the code is shown
 * right in the dialog so the feature also works offline / in demos.
 * Step 2: enter the code plus the new password (with Show/Hide) and press
 * <b>Reset password</b>. On success {@code onReset} receives the email so the
 * login form can pre-fill it.
 */
public final class ForgotPasswordDialog {

    private ForgotPasswordDialog() {
    }

    public static void open(String role, String prefillEmail, Consumer<String> onReset) {
        Dialog<Void> dlg = new Dialog<>();
        AppTheme.own(dlg);
        dlg.setTitle("Reset " + pretty(role) + " password");
        dlg.setHeaderText("Forgot your " + pretty(role).toLowerCase() + " password?");
        dlg.getDialogPane().getButtonTypes().add(new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE));
        dlg.getDialogPane().setPrefWidth(480);
        dlg.getDialogPane().getStyleClass().add("sportsync-dialog");
        AppTheme.apply(dlg.getDialogPane().getScene());

        VBox box = new VBox(12);
        box.setPadding(new Insets(10, 6, 6, 6));

        Label help = PremiumUI.small("Enter the email you registered with. We will send a one-time 6-digit code.");
        help.setWrapText(true);
        help.setMaxWidth(420);

        TextField email = new TextField(prefillEmail == null ? "" : prefillEmail.trim());
        email.setPromptText("Account email");
        style(email);

        Button send = PremiumUI.primaryButton("Send code");
        send.setMaxWidth(Double.MAX_VALUE);

        Label status = new Label();
        status.setWrapText(true);
        status.setMaxWidth(420);
        status.setMinHeight(Label.USE_PREF_SIZE);
        status.setStyle("-fx-text-fill: " + PremiumUI.MUTED + "; -fx-font-size: 12px;");

        // ---- step 2 (hidden until a code was issued) ----
        VBox step2 = new VBox(10);
        step2.setVisible(false);
        step2.setManaged(false);

        Label codeShown = new Label();
        codeShown.setStyle("-fx-text-fill: #e6edf3; -fx-font-size: 26px; -fx-font-weight: bold;"
                + " -fx-background-color: #21262d; -fx-background-radius: 10px; -fx-padding: 8 18;");
        codeShown.setVisible(false);
        codeShown.setManaged(false);

        TextField code = new TextField();
        code.setPromptText("6-digit code");
        style(code);
        code.textProperty().addListener((obs, o, n) -> {
            if (n != null && (n.length() > 6 || !n.matches("\\d*"))) {
                code.setText(n.replaceAll("[^0-9]", "").substring(0, Math.min(6, n.replaceAll("[^0-9]", "").length())));
            }
        });

        PasswordFieldBox newPass = new PasswordFieldBox();
        newPass.setPromptText("New password (min " + PasswordResetController.MIN_PASSWORD_LENGTH + " characters)");
        PasswordFieldBox confirm = new PasswordFieldBox();
        confirm.setPromptText("Confirm new password");

        Button reset = PremiumUI.primaryButton("Reset password");
        reset.setMaxWidth(Double.MAX_VALUE);
        Button resend = PremiumUI.ghostButton("Resend code");

        HBox actions = new HBox(10, reset, resend);
        actions.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(reset, Priority.ALWAYS);

        step2.getChildren().addAll(codeShown, code, newPass, confirm, actions);

        Runnable requestCode = () -> {
            status.setStyle("-fx-text-fill: " + PremiumUI.MUTED + "; -fx-font-size: 12px;");
            PasswordResetController.CodeRequest r = PasswordResetController.requestCode(role, email.getText());
            status.setText(r.message);
            if (!r.ok) {
                status.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            step2.setVisible(true);
            step2.setManaged(true);
            email.setDisable(true);
            send.setVisible(false);
            send.setManaged(false);
            boolean show = r.codeForDisplay != null;
            codeShown.setText(show ? r.codeForDisplay : "");
            codeShown.setVisible(show);
            codeShown.setManaged(show);
            code.clear();
            code.requestFocus();
            dlg.getDialogPane().getScene().getWindow().sizeToScene();
        };
        send.setOnAction(e -> requestCode.run());
        email.setOnAction(e -> requestCode.run());
        resend.setOnAction(e -> requestCode.run());

        reset.setOnAction(e -> {
            if (!newPass.getText().equals(confirm.getText())) {
                status.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                status.setText("The two passwords do not match.");
                return;
            }
            PasswordResetController.ResetResult r = PasswordResetController.verifyAndReset(
                    role, email.getText(), code.getText(), newPass.getText());
            status.setText(r.message);
            if (!r.ok) {
                status.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            status.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px; -fx-font-weight: bold;");
            step2.setDisable(true);
            if (onReset != null) {
                onReset.accept(email.getText().trim().toLowerCase());
            }
        });

        box.getChildren().addAll(help, email, send, status, step2);
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().setStyle("-fx-background-color: " + PremiumUI.SURFACE + ";");
        dlg.showAndWait();
    }

    private static void style(TextField field) {
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681;"
                + " -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 12;");
    }

    private static String pretty(String role) {
        String r = role == null ? "" : role.trim().toUpperCase();
        switch (r) {
            case "COACH":
                return "Coach";
            case "PARTNER":
            case "BUSINESS":
                return "Partner";
            default:
                return "Player";
        }
    }
}
