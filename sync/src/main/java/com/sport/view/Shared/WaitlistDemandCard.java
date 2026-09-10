package com.sport.view.Shared;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.WaitlistController.WaitlistController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.WaitlistModel.WaitlistModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Owner-side view of the waitlist (partner venue or coach sessions): every sold-out
 * hour with the players queued on it, live offers with their countdown, and what the
 * engine already did (auto-booked / lapsed). Also hosts the shared "cancel a booking"
 * action used by the partner and coach booking pipelines - cancelling from here hands
 * the hour to the queue instantly.
 */
public final class WaitlistDemandCard {

    private WaitlistDemandCard() {
    }

    /**
     * @param label  venue name (partner) or "Coach Session • Name" (coach) - matched by containment
     * @param accent console accent colour
     */
    public static VBox build(String label, String accent) {
        VBox card = PremiumUI.card();
        render(card, label, accent);
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", 5));
        final String[] last = {fingerprint(label)};
        javafx.animation.Timeline t = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(seconds), e -> {
            if (card.getScene() == null) {
                ((javafx.animation.Timeline) card.getProperties().get("demand-live")).stop();
                return;
            }
            String now = fingerprint(label);
            if (!now.equals(last[0])) {
                last[0] = now;
                render(card, label, accent);
            }
        }));
        t.setCycleCount(javafx.animation.Animation.INDEFINITE);
        card.getProperties().put("demand-live", t);
        t.play();
        return card;
    }

    private static String fingerprint(String label) {
        StringBuilder sb = new StringBuilder();
        for (WaitlistModel w : WaitlistController.demandFor(label)) {
            sb.append(w.getId()).append(':').append(w.getStatus()).append(':').append(w.getPosition()).append(':')
              .append(w.getOfferExpiresAt() > 0 ? Math.max(0, (w.getOfferExpiresAt() - System.currentTimeMillis()) / 60000L) : -1)
              .append(';');
        }
        return sb.toString();
    }

    private static void render(VBox card, String label, String accent) {
        card.getChildren().clear();
        WaitlistController.process();
        ArrayList<WaitlistModel> all = WaitlistController.demandFor(label);

        int waiting = 0, offered = 0, autoBooked = 0;
        Map<String, ArrayList<WaitlistModel>> bySlot = new LinkedHashMap<>();
        for (WaitlistModel w : all) {
            if (WaitlistModel.WAITING.equals(w.getStatus())) waiting++;
            if (WaitlistModel.OFFERED.equals(w.getStatus())) offered++;
            if (WaitlistModel.BOOKED.equals(w.getStatus())) autoBooked++;
            if (w.isActive()) {
                bySlot.computeIfAbsent(w.getBookingDate() + " \u2022 " + w.getTimeSlot(), k -> new ArrayList<>()).add(w);
            }
        }

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = PremiumUI.title("Waitlist demand", 20);
        Label badge = PremiumUI.badge(all.isEmpty() ? "NO QUEUE" : (waiting + offered) + " WAITING \u2022 " + autoBooked + " FILLED BY WAITLIST",
                all.isEmpty() ? PremiumUI.MUTED : accent);
        header.getChildren().addAll(title, badge);
        card.getChildren().add(header);

        Label sub = PremiumUI.small("Players queue on your sold-out hours. When a booking is cancelled the first in line is "
                + "auto-booked (or offered a " + WaitlistController.offerMinutes() + "-minute hold) - nothing to do on your side.");
        sub.setWrapText(true);
        card.getChildren().add(sub);

        if (bySlot.isEmpty()) {
            Label empty = PremiumUI.small(all.isEmpty()
                    ? "No one is waiting right now. Demand appears here the moment a player queues on a full hour."
                    : "No active queue right now - " + autoBooked + " past booking(s) were filled straight from the waitlist.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return;
        }

        for (Map.Entry<String, ArrayList<WaitlistModel>> e : bySlot.entrySet()) {
            VBox row = new VBox(6);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setStyle("-fx-background-color: " + PremiumUI.SURFACE_2 + "; -fx-background-radius: 10px;"
                    + " -fx-border-color: " + PremiumUI.BORDER + "; -fx-border-radius: 10px;");
            WaitlistModel first = e.getValue().get(0);
            HBox top = new HBox(8);
            top.setAlignment(Pos.CENTER_LEFT);
            Label when = PremiumUI.cell(first.getVenueName() + " \u2022 " + e.getKey(), 13, PremiumUI.TEXT, true);
            long[] q = WaitlistController.slotSummary(first.getVenueName(), first.getBookingDate(), first.getTimeSlot());
            Label state = PremiumUI.badge(q[1] > 0
                    ? "HELD \u2022 " + Math.max(1, q[2] / 60000L) + " MIN LEFT"
                    : e.getValue().size() + " IN QUEUE", q[1] > 0 ? PremiumUI.GREEN : PremiumUI.GOLD);
            top.getChildren().addAll(when, PremiumUI.spacer(), state);
            row.getChildren().add(top);
            for (WaitlistModel w : e.getValue()) {
                String mode = WaitlistModel.AUTO_BOOK.equals(w.getMode()) ? "auto-book up to \u20b9" + w.getMaxBudget() : "notify only";
                Label who = PremiumUI.small("#" + w.getPosition() + "  " + w.getUserName() + " (" + w.getUserEmail() + ") \u2022 "
                        + w.getPlayerCount() + " player(s) \u2022 " + mode
                        + (WaitlistModel.OFFERED.equals(w.getStatus()) ? " \u2022 offer sent" : ""));
                who.setWrapText(true);
                row.getChildren().add(who);
            }
            card.getChildren().add(row);
        }
    }

    // ------------------------------------------------------------------
    // Live state badge for a published hour (partner / coach slot lists)
    // ------------------------------------------------------------------

    /**
     * OPEN / BOOKED / BOOKED • N WAITING / HELD FOR WAITLIST / PAST - computed from live
     * bookings + queue for the slot. {@code label} is the venue name or "Coach Session • Name".
     */
    public static Label slotStateBadge(String label, String date, String timeSlot, String accent) {
        boolean past = WaitlistController.slotHasStarted(date, timeSlot);
        boolean booked = !BookingController.isBookableSlotFree(label, date, timeSlot);
        boolean held = WaitlistController.isSlotHeld(label, date, timeSlot);
        long[] q = WaitlistController.slotSummary(label, date, timeSlot);
        int waiting = (int) (q[0] + q[1]);
        if (past) {
            return PremiumUI.badge(booked ? "PLAYED" : "PAST", PremiumUI.MUTED);
        }
        if (held) {
            return PremiumUI.badge("HELD FOR WAITLIST \u2022 " + Math.max(1, q[2] / 60000L) + " MIN", PremiumUI.GREEN);
        }
        if (booked) {
            return PremiumUI.badge(waiting > 0 ? "BOOKED \u2022 " + waiting + " WAITING" : "BOOKED", waiting > 0 ? PremiumUI.GOLD : PremiumUI.BLUE);
        }
        return PremiumUI.badge("OPEN", accent);
    }

    // ------------------------------------------------------------------
    // Shared cancel action for owner consoles (partner / coach)
    // ------------------------------------------------------------------

    /** "Cancel" button for a booking row; hidden when the booking is past or already cancelled. */
    public static Button cancelButton(BookingModel b, String role, Runnable afterCancel) {
        String status = b.getStatus() == null ? "" : b.getStatus().toUpperCase();
        if (status.contains("CANCEL") || com.sport.controller.PlayerController.PlayerStats.hasOccurred(b)) {
            return null;
        }
        Button cancel = PremiumUI.ghostButton("Cancel");
        cancel.setStyle(cancel.getStyle() + "-fx-text-fill: #f85149; -fx-font-size: 11px; -fx-padding: 4 10 4 10;");
        cancel.setOnAction(e -> {
            int waiting = WaitlistController.queueCount(b.getVenueName(), b.getBookingDate(), b.getTimeSlot());
            javafx.scene.control.TextInputDialog why = new javafx.scene.control.TextInputDialog();
            AppTheme.own(why);
            why.setTitle("Cancel booking");
            why.setHeaderText("Cancel " + b.getBookingId() + " (" + (b.getPlayerName() == null ? "player" : b.getPlayerName())
                    + ", " + b.getBookingDate() + " " + b.getTimeSlot() + ")?");
            why.setContentText("Reason shown to the player:");
            why.getEditor().setPromptText("e.g. Maintenance, weather, double booking");
            Optional<String> reason = why.showAndWait();
            if (!reason.isPresent()) {
                return;
            }
            BookingController.CancelResult r = BookingController.cancelBooking(b.getBookingId(), role, AppSession.getEmail(), reason.get());
            Alert done = new Alert(r.ok() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
            AppTheme.own(done);
            done.setTitle(r.ok() ? "Booking cancelled" : "Couldn't cancel");
            done.setHeaderText(r.ok() ? b.getBookingId() + " cancelled - player notified" : "Not cancelled");
            done.setContentText(r.ok()
                    ? (r.refundFlagged ? "\u20b9" + b.getAmount() + " is flagged for refund. " : "")
                        + (r.seatOfferedToWaitlist ? "The hour was handed to the first player on the waitlist."
                            : waiting > 0 ? "The waitlist was checked; the hour is back on sale." : "The hour is back on sale.")
                    : r.error);
            done.showAndWait();
            if (r.ok() && afterCancel != null) {
                afterCancel.run();
            }
        });
        return cancel;
    }
}
