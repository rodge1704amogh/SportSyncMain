package com.sport.view.Shared;

import com.sport.controller.WaitlistController.WaitlistController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.WaitlistModel.WaitlistModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * "My Waitlists" card for the player dashboard.
 *
 * <p>Lists every active waitlist entry of the signed-in player with its live
 * state: WAITING (position + chance), OFFERED (slot held - claim it within the
 * window) or BOOKED (auto-booked). Offers can be claimed, WAITING entries can be
 * left. The card rebuilds itself after every action, so it always reflects the
 * store (Firestore when configured, local otherwise).
 */
public final class MyWaitlistsCard {

    private MyWaitlistsCard() {
    }

    public static VBox build(String email, Runnable onBookingCreated) {
        VBox card = PremiumUI.card();
        rebuild(card, email, onBookingCreated);
        return card;
    }

    private static void rebuild(VBox card, String email, Runnable onBookingCreated) {
        card.getChildren().clear();
        WaitlistController.process(); // reflect expiries / new offers right now

        ArrayList<WaitlistModel> mine = email == null ? new ArrayList<>() : WaitlistController.getActiveForUser(email);
        int offers = 0;
        for (WaitlistModel w : mine) {
            if (WaitlistModel.OFFERED.equals(w.getStatus())) {
                offers++;
            }
        }

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = PremiumUI.title("My Waitlists", 20);
        Label badge = PremiumUI.badge(mine.isEmpty() ? "NONE ACTIVE"
                : offers > 0 ? offers + " SLOT" + (offers == 1 ? "" : "S") + " HELD FOR YOU"
                : mine.size() + " WAITING", offers > 0 ? "#3fb950" : PremiumUI.GOLD);
        Button refresh = PremiumUI.ghostButton("\u21bb");
        refresh.setTooltip(new javafx.scene.control.Tooltip("Refresh waitlist status"));
        refresh.setOnAction(e -> rebuild(card, email, onBookingCreated));
        header.getChildren().addAll(title, badge, PremiumUI.spacer(), refresh);
        card.getChildren().add(header);

        if (mine.isEmpty()) {
            Label empty = PremiumUI.small("No active waitlists. When a slot you want is full, tap it on the venue page "
                    + "and join the waitlist - we hold it for you the moment it opens.");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return;
        }

        VBox list = new VBox(10);
        for (WaitlistModel w : mine) {
            list.getChildren().add(row(w, card, email, onBookingCreated));
        }
        card.getChildren().add(list);
    }

    private static Node row(WaitlistModel w, VBox card, String email, Runnable onBookingCreated) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(12, 14, 12, 14));
        boolean offered = WaitlistModel.OFFERED.equals(w.getStatus());
        boolean booked = WaitlistModel.BOOKED.equals(w.getStatus());
        String accent = offered ? "#3fb950" : booked ? PremiumUI.BLUE : "#d29922";
        box.setStyle("-fx-background-color: " + PremiumUI.SURFACE_2 + "; -fx-background-radius: 10px;"
                + " -fx-border-color: " + accent + "; -fx-border-radius: 10px; -fx-border-width: 1 1 1 4;");

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label venue = PremiumUI.cell(safe(w.getVenueName()) + " \u2022 " + safe(w.getSport()), 14, PremiumUI.TEXT, true);
        String state;
        if (offered) {
            long mins = Math.max(0, (w.getOfferExpiresAt() - System.currentTimeMillis()) / 60000L);
            state = "SLOT HELD \u2022 " + mins + " MIN LEFT";
        } else if (booked) {
            state = "BOOKED" + (w.getBookingId() == null ? "" : " \u2022 " + w.getBookingId());
        } else {
            state = "#" + w.getPosition() + " IN QUEUE \u2022 "
                    + WaitlistController.estimatedChancePercent(w.getPosition()) + "% CHANCE";
        }
        Label status = PremiumUI.badge(state, accent);
        top.getChildren().addAll(venue, PremiumUI.spacer(), status);

        Label when = PremiumUI.small(safe(w.getBookingDate()) + " \u2022 " + safe(w.getTimeSlot())
                + " \u2022 " + w.getDurationHours() + " h \u2022 " + w.getPlayerCount() + " player(s) \u2022 \u20b9"
                + w.getPrice() + (WaitlistModel.AUTO_BOOK.equals(w.getMode())
                ? " \u2022 Auto-book ON (up to \u20b9" + w.getMaxBudget() + ")" : " \u2022 Notify me"));
        when.setWrapText(true);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        Label feedback = PremiumUI.small("");
        feedback.setWrapText(true);

        if (offered) {
            Button claim = PremiumUI.primaryButton("Claim & Book Now");
            claim.setOnAction(e -> {
                BookingModel b = WaitlistController.claimOffer(w.getId());
                if (b == null) {
                    feedback.setText("Sorry, that offer is no longer available.");
                    feedback.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                    rebuild(card, email, onBookingCreated);
                    return;
                }
                if (onBookingCreated != null) {
                    onBookingCreated.run();
                } else {
                    rebuild(card, email, onBookingCreated);
                }
            });
            actions.getChildren().add(claim);
        }
        if (!booked) {
            Button leave = PremiumUI.ghostButton(offered ? "Pass" : "Leave waitlist");
            leave.setOnAction(e -> {
                WaitlistController.leaveWaitlist(w.getId());
                rebuild(card, email, onBookingCreated);
            });
            actions.getChildren().add(leave);
        }

        box.getChildren().addAll(top, when);
        if (!actions.getChildren().isEmpty()) {
            box.getChildren().add(actions);
        }
        box.getChildren().add(feedback);
        return box;
    }

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "\u2014" : v.trim();
    }
}
