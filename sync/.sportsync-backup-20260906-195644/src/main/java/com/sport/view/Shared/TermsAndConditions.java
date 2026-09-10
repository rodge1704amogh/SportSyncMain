package com.sport.view.Shared;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;

/**
 * Role-specific Terms &amp; Conditions for the three console logins.
 *
 * <p>Each role (PLAYER / COACH / PARTNER) gets its own checkbox + a clickable
 * "Terms &amp; Conditions" link that opens the matching terms. Sign-in is gated
 * on the checkbox by the calling login view. Pure inline styling, no CSS.
 */
public final class TermsAndConditions {

    public static final String PLAYER = "PLAYER";
    public static final String COACH = "COACH";
    public static final String PARTNER = "PARTNER";

    private TermsAndConditions() {
    }

    /** The checkbox the user must tick to log in. */
    public static CheckBox checkBox(String role) {
        CheckBox cb = new CheckBox();
        cb.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px; -fx-cursor: hand;");
        cb.setUserData(role);
        return cb;
    }

    /** A row: [ ] I agree to the  <Terms & Conditions link>. */
    public static HBox row(String role, CheckBox cb) {
        Label lead = new Label("I agree to the");
        lead.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Hyperlink link = new Hyperlink("Terms & Conditions");
        link.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 13px; -fx-padding: 0 0 0 0; -fx-underline: true; -fx-cursor: hand;");
        link.setOnAction(e -> showTerms(role));

        HBox box = new HBox(6, cb, lead, link);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(2, 0, 2, 0));
        return box;
    }

    /** Opens the role-specific terms in a scrollable dialog. */
    public static void showTerms(String role) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        AppTheme.own(alert);
        alert.setTitle(titleFor(role));
        alert.setHeaderText(titleFor(role));

        TextArea area = new TextArea(termsFor(role));
        area.setWrapText(true);
        area.setEditable(false);
        area.setStyle("-fx-background-color: #0d1117; -fx-control-inner-background: #0d1117; -fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
        area.setPrefSize(620, 360);
        alert.getDialogPane().setContent(area);
        alert.getDialogPane().setStyle("-fx-background-color: #161b22;");
        alert.showAndWait();
    }

    private static String titleFor(String role) {
        if (COACH.equalsIgnoreCase(role)) {
            return "Coach Terms & Conditions";
        }
        if (PARTNER.equalsIgnoreCase(role)) {
            return "Venue Partner Terms & Conditions";
        }
        return "Player Terms & Conditions";
    }

    /** Distinct terms text per role. */
    public static String termsFor(String role) {
        if (COACH.equalsIgnoreCase(role)) {
            return "COACH TERMS & CONDITIONS\n\n"
                    + "1. Profile & KYC. You confirm that your coaching credentials, sport, "
                    + "pricing and availability are accurate. Your console is active only after "
                    + "KYC verification is approved.\n\n"
                    + "2. Sessions. Only publish slots you can actually deliver, and keep your "
                    + "availability and session times up to date. Published slots are immediately "
                    + "visible and bookable by players.\n\n"
                    + "3. Cancellations. If you must cancel a confirmed session, give reasonable "
                    + "notice. Repeated late cancellations or no-shows may lead to suspension.\n\n"
                    + "4. Payments & earnings. Earnings are calculated from completed, paid sessions. "
                    + "This is a demo build: payouts are simulated and no real money is transferred.\n\n"
                    + "5. Conduct. Maintain professional, respectful conduct with students. "
                    + "SportSync may suspend accounts for misconduct or false information.";
        }
        if (PARTNER.equalsIgnoreCase(role)) {
            return "VENUE PARTNER TERMS & CONDITIONS\n\n"
                    + "1. Verification. Your business and venue details - name, sport, location "
                    + "(Google Maps link), photos and price - must be accurate and submitted through "
                    + "onboarding/KYC before your listing goes live.\n\n"
                    + "2. Slots & pricing. Only publish slots and prices you will honour, and keep "
                    + "published hours current. Players rely on these to book.\n\n"
                    + "3. Bookings & refunds. Honour all confirmed bookings. Refunds for venue issues "
                    + "or cancellations are your responsibility. The integrated gateway processes test "
                    + "payments only in this demo.\n\n"
                    + "4. Facility & safety. The venue must match the listed amenities and meet basic "
                    + "safety standards. Misleading or unsafe listings may be removed.\n\n"
                    + "5. Fees. Earnings and payouts shown are simulated in this demo and no real funds "
                    + "are settled. You are responsible for taxes on any real-world operations.";
        }
        // PLAYER (default)
        return "PLAYER TERMS & CONDITIONS\n\n"
                + "1. Bookings & payments. You confirm bookings through SportSync and pay the listed "
                + "venue or session fee. This demo build uses a test payment gateway - never enter real "
                + "card details.\n\n"
                + "2. Cancellations & refunds. Cancellation and refund rules are set by each venue or "
                + "coach and shown before you pay. No-shows may be charged in full.\n\n"
                + "3. Conduct. Follow venue rules, arrive on time, and treat staff, coaches and other "
                + "players with respect. A venue may refuse entry for unsafe or abusive behaviour.\n\n"
                + "4. Account. Keep your login credentials private; you are responsible for bookings "
                + "made under your account.\n\n"
                + "5. Demo data. SportSync is a student/demo project. Data may be reset and is provided "
                + "for demonstration only.";
    }
}
