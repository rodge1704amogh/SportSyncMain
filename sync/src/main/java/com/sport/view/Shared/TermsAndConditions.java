package com.sport.view.Shared;

import com.sport.controller.TermsController.TermsController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Terms &amp; Conditions checkbox for the Player, Coach and Partner login screens.
 *
 * <p>Usage in a login view:
 * <pre>
 *   TermsAndConditions.Gate terms = TermsAndConditions.gate("COACH");
 *   card.getChildren().add(terms.node());          // the checkbox row
 *   ...
 *   if (!terms.check(email, msg)) return;          // before authenticating
 *   ...on success: terms.record(email);            // stores acceptance for this account
 * </pre>
 * The clause text comes from {@link TermsController} and differs per role.
 * Accounts that already accepted the current version are told so and the box
 * is pre-ticked for them; anyone else must tick it, otherwise sign-in is blocked
 * with a clear message. Pure inline styling, owned dialogs (stay over the app
 * window in full-screen).
 */
public final class TermsAndConditions {

    private TermsAndConditions() {
    }

    /** Checkbox + link + status, plus the validation / recording logic for one login form. */
    public static final class Gate {
        private final String role;
        private final CheckBox box;
        private final Label status;
        private final VBox node;

        Gate(String role) {
            this.role = TermsController.normalizeRole(role);
            this.box = new CheckBox();
            this.box.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px; -fx-cursor: hand;");
            this.box.setId("terms-" + this.role.toLowerCase());

            Label lead = new Label("I have read and agree to the");
            lead.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
            lead.setMinWidth(Label.USE_PREF_SIZE);

            Hyperlink link = new Hyperlink(TermsController.titleFor(this.role));
            link.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 13px; -fx-padding: 0; -fx-underline: true; -fx-cursor: hand;");
            link.setMinWidth(Label.USE_PREF_SIZE);
            link.setOnAction(e -> {
                link.setVisited(false);
                open(this.role, () -> {
                    box.setSelected(true);
                    box.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px; -fx-cursor: hand;");
                    setStatus("\u2713 You accepted the terms in the dialog.", PremiumUI.GREEN);
                });
            });

            HBox row = new HBox(6, box, lead, link);
            row.setAlignment(Pos.CENTER_LEFT);

            Label summary = new Label(TermsController.summaryFor(this.role) + " (v" + TermsController.VERSION + ")");
            summary.setWrapText(true);
            summary.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
            summary.setPadding(new Insets(0, 0, 0, 24));

            status = new Label();
            status.setWrapText(true);
            status.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
            status.setPadding(new Insets(0, 0, 0, 24));
            status.setManaged(false);
            status.setVisible(false);

            box.selectedProperty().addListener((obs, was, now) -> {
                if (now) {
                    box.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px; -fx-cursor: hand;");
                }
            });

            node = new VBox(4, row, summary, status);
            node.setPadding(new Insets(4, 0, 2, 0));
            node.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-border-radius: 10px;"
                    + " -fx-background-radius: 10px; -fx-padding: 10 12 10 12;");
        }

        /** The node to add to the login card. */
        public VBox node() {
            return node;
        }

        public CheckBox checkBox() {
            return box;
        }

        public boolean isAccepted() {
            return box.isSelected();
        }

        /**
         * Call while the user types their email (optional): if this account already
         * accepted the current version, pre-tick the box and say so.
         */
        public void syncWithAccount(String email) {
            if (email == null || email.trim().isEmpty()) {
                return;
            }
            if (TermsController.hasAccepted(role, email)) {
                box.setSelected(true);
                setStatus(TermsController.acceptanceLabel(role, email) + " for " + email.trim().toLowerCase(), PremiumUI.GREEN);
            }
        }

        /**
         * Validates the checkbox before sign-in. Returns true when the user may
         * proceed; otherwise shows the reason in {@code msg} (and highlights the box).
         */
        public boolean check(String email, Label msg) {
            if (box.isSelected()) {
                return true;
            }
            if (email != null && TermsController.hasAccepted(role, email)) {
                // Already on record for this account - don't block a returning user.
                box.setSelected(true);
                return true;
            }
            box.setStyle("-fx-text-fill: #f85149; -fx-font-size: 13px; -fx-cursor: hand;"
                    + " -fx-border-color: #f85149; -fx-border-radius: 4px;");
            if (msg != null) {
                msg.setText("Please read and accept the " + TermsController.titleFor(role) + " to sign in.");
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
            setStatus("Required to sign in as " + pretty(role) + ".", "#f85149");
            box.requestFocus();
            return false;
        }

        /** Persist the acceptance for this account (call after a successful login). */
        public void record(String email) {
            if (box.isSelected()) {
                TermsController.accept(role, email);
            }
        }

        private void setStatus(String text, String color) {
            status.setText(text);
            status.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");
            status.setManaged(true);
            status.setVisible(true);
        }
    }

    /** Build the gate for a login screen. */
    public static Gate gate(String role) {
        return new Gate(role);
    }

    /* ------------------------------------------------------------------ */
    /* Dialog                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * Opens the full role-specific terms in a scrollable, app-owned dialog.
     * {@code onAccept} runs when the user presses "I agree" (null = read-only).
     */
    /** Backward-compatible alias of {@link #open(String, Runnable)} (read-only, no acceptance callback). */
    public static void showTerms(String role) { open(role, null); }

    public static void open(String role, Runnable onAccept) {
        String r = TermsController.normalizeRole(role);
        Dialog<ButtonType> dlg = new Dialog<>();
        AppTheme.own(dlg);
        dlg.setTitle(TermsController.titleFor(r));
        dlg.setHeaderText(null);
        ButtonType agree = new ButtonType("I agree", ButtonBar.ButtonData.OK_DONE);
        ButtonType close = new ButtonType(onAccept == null ? "Close" : "Not now", ButtonBar.ButtonData.CANCEL_CLOSE);
        if (onAccept != null) {
            dlg.getDialogPane().getButtonTypes().addAll(agree, close);
        } else {
            dlg.getDialogPane().getButtonTypes().add(close);
        }
        dlg.getDialogPane().getStyleClass().add("sportsync-dialog");
        AppTheme.apply(dlg.getDialogPane().getScene());
        dlg.getDialogPane().setContent(content(r));
        dlg.getDialogPane().setStyle("-fx-background-color: " + PremiumUI.SURFACE + ";");
        dlg.getDialogPane().setPrefWidth(680);
        java.util.Optional<ButtonType> result = dlg.showAndWait();
        if (onAccept != null && result.isPresent() && result.get() == agree) {
            onAccept.run();
        }
    }

    /** The scrollable terms body (also reusable inside pages). */
    public static VBox content(String role) {
        String r = TermsController.normalizeRole(role);
        VBox body = new VBox(12);
        body.setPadding(new Insets(4, 10, 4, 4));

        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        head.getChildren().addAll(
                PremiumUI.badge(pretty(r).toUpperCase() + " TERMS", accent(r)),
                PremiumUI.badge("VERSION " + TermsController.VERSION, PremiumUI.MUTED),
                PremiumUI.badge(TermsController.paymentsAreTestMode() ? "TEST PAYMENTS" : "LIVE PAYMENTS",
                        TermsController.paymentsAreTestMode() ? PremiumUI.GOLD : PremiumUI.GREEN));

        Label title = PremiumUI.title(TermsController.titleFor(r), 22);
        Label intro = PremiumUI.subtitle("These terms apply to your " + pretty(r).toLowerCase()
                + " account on SportSync. Clauses that describe app behaviour (cancellation cut-off, waitlist window, payment mode) "
                + "are generated from the live platform rules.");
        intro.setWrapText(true);

        VBox clauses = new VBox(10);
        for (String[] c : TermsController.clausesFor(r)) {
            VBox card = new VBox(4);
            card.setPadding(new Insets(10, 12, 10, 12));
            card.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-border-radius: 10px; -fx-background-radius: 10px;");
            Label h = new Label(c[0]);
            h.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-weight: bold; -fx-font-size: 13px;");
            Label t = new Label(c[1]);
            t.setWrapText(true);
            t.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 12.5px; -fx-line-spacing: 2px;");
            card.getChildren().addAll(h, t);
            clauses.getChildren().add(card);
        }

        ScrollPane scroll = new ScrollPane(clauses);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(340);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: " + PremiumUI.SURFACE + "; -fx-background-color: " + PremiumUI.SURFACE + "; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        body.getChildren().addAll(head, title, intro, scroll);
        return body;
    }

    private static String pretty(String role) {
        switch (TermsController.normalizeRole(role)) {
            case TermsController.COACH:
                return "Coach";
            case TermsController.PARTNER:
                return "Partner";
            default:
                return "Player";
        }
    }

    private static String accent(String role) {
        switch (TermsController.normalizeRole(role)) {
            case TermsController.COACH:
                return "#1f6feb";
            case TermsController.PARTNER:
                return "#8957e5";
            default:
                return "#238636";
        }
    }
}
