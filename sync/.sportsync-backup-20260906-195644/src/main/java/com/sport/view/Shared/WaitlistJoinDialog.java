package com.sport.view.Shared;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.WaitlistController.WaitlistController;
import com.sport.model.WaitlistModel.WaitlistModel;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Shared "Join Waitlist" modal used by the venue detail page and the coach
 * session booking page. Queues a sold-out slot (FIFO) with an optional
 * zero-touch auto-book toggle and budget. All values are read live from
 * {@link BookingController} / {@link WaitlistController}.
 */
public final class WaitlistJoinDialog {

    private WaitlistJoinDialog() {
    }

    /** Opens the join-waitlist flow for a slot. {@code onJoined} runs after a successful join. */
    public static void open(String venueName, String sport, String bookingDate, String timeSlot,
                            int durationHours, int playerCount, int amount, Runnable onJoined) {
        if (bookingDate == null || bookingDate.trim().isEmpty()
                || timeSlot == null || timeSlot.trim().isEmpty()) {
            alert("Waitlist", "Pick a date and slot first",
                    "Choose your preferred date and hour above, then join the waitlist. "
                            + "If that slot is sold out and later opens, we will hold it for you.");
            return;
        }

        boolean free = BookingController.isSlotAvailable(venueName, bookingDate, timeSlot);
        int waiting = WaitlistController.queueCount(venueName, bookingDate, timeSlot);

        if (free) {
            alert("Slot available", "Good news - this slot is open!",
                    "You can book it directly instead of joining the waitlist. "
                            + "Confirm the booking to reserve it.");
            return;
        }

        String email = AppSession.getEmail();
        String name = AppSession.getDisplayName();
        if (email == null || email.trim().isEmpty()) {
            alert("Sign in required", "Please sign in as a player",
                    "You need a player account to join a waitlist.");
            return;
        }

        Dialog<Boolean> dlg = new Dialog<>();
        AppTheme.own(dlg);
        dlg.setTitle("Join Waitlist");
        dlg.setHeaderText(venueName + "  •  " + bookingDate + "  •  " + timeSlot);

        ButtonType join = new ButtonType("Join Queue", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(join, ButtonType.CANCEL);

        VBox body = new VBox(14);
        body.setPadding(new Insets(18));
        Label info = new Label("This slot is fully booked. Join the FIFO queue - you would be #"
                + (waiting + 1) + " in line. Estimated chance "
                + WaitlistController.estimatedChancePercent(waiting + 1)
                + "% based on the typical cancellation rate.\nIf a spot opens we hold it for 10 minutes and notify you.");
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");

        CheckBox auto = new CheckBox(
                "Enable Smart Auto-Book (zero-touch): instantly book it for me when a slot opens.");
        auto.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
        Label budgetLabel = new Label("Auto-book max budget (₹):");
        budgetLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
        TextField budget = new TextField(String.valueOf(amount));
        budget.setDisable(true);
        auto.selectedProperty().addListener((o, ov, nv) -> budget.setDisable(!nv));

        body.getChildren().addAll(info, auto, budgetLabel, budget);
        dlg.getDialogPane().setContent(body);
        dlg.setResultConverter(bt -> bt == join);

        dlg.showAndWait().ifPresent(ok -> {
            if (!ok) {
                return;
            }
            int maxBudget = amount;
            try {
                maxBudget = Integer.parseInt(budget.getText().replaceAll("[^0-9]", ""));
            } catch (Exception ignored) {
                maxBudget = amount;
            }
            WaitlistModel entry = WaitlistController.joinWaitlist(
                    venueName, sport, bookingDate, timeSlot, durationHours, playerCount, amount,
                    email, name, auto.isSelected(), maxBudget);
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            AppTheme.own(a);
            a.setTitle(entry != null ? "Joined waitlist" : "Waitlist");
            a.setHeaderText(entry != null ? "You are #" + entry.getPosition() + " in line" : "Already queued");
            a.setContentText(entry != null
                    ? "We will notify you the moment a slot opens at " + venueName + "."
                        + (auto.isSelected() ? " Auto-Book is ON - it will be booked instantly within your budget."
                                             : " You will have 10 minutes to claim it.")
                    : "You are already in the queue for this slot, or the slot is no longer sold out.");
            a.showAndWait();
            if (entry != null && onJoined != null) {
                onJoined.run();
            }
        });
    }

    private static void alert(String title, String header, String content) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        AppTheme.own(a);
        a.setTitle(title);
        a.setHeaderText(header);
        a.setContentText(content);
        a.showAndWait();
    }
}
