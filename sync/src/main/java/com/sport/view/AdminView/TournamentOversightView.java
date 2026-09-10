package com.sport.view.AdminView;

import com.sport.controller.TournamentController.TournamentController;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.TournamentModel.TournamentRegistrationModel;
import com.sport.view.Shared.AppTheme;
import com.sport.view.Shared.LiveRefresh;
import com.sport.view.Shared.PremiumUI;
import com.sport.view.Shared.TournamentOrganizerView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Admin oversight of every tournament on the network - whoever organized it (player, coach or partner),
 * with the live team roster and payment state per entry. Data comes straight from the tournament board,
 * refreshes live, and the only admin action is the emergency "Cancel" (withdraws + notifies all teams).
 */
public class TournamentOversightView extends VBox {

    private final HBox statsBox = new HBox(16);
    private final VBox listBox = new VBox(12);
    private final LiveRefresh live;

    public TournamentOversightView() {
        setSpacing(20);
        setPadding(new Insets(4));
        live = new LiveRefresh(this::reloadAsync);

        HBox header = PremiumUI.sectionHeader("Tournaments on the network", null, null);
        header.getChildren().addAll(PremiumUI.spacer(), live.getNode());

        getChildren().addAll(header,
                PremiumUI.subtitle("Every tournament published from any login, with the teams that registered. Updates live."),
                statsBox, listBox);
        reloadAsync();
    }

    private void reloadAsync() {
        new Thread(() -> {
            try {
                TournamentController.Board board = TournamentController.board();
                Platform.runLater(() -> render(board));
            } catch (Exception e) {
                System.out.println("Tournament oversight refresh failed: " + e.getMessage());
            }
        }, "admin-tournaments").start();
    }

    private void render(TournamentController.Board board) {
        int open = 0, cancelled = 0, pendingPayments = 0, finished = 0, live = 0;
        for (TournamentModel t : board.tournaments) {
            String st = board.effectiveStatus(t);
            if ("OPEN".equals(st)) open++;
            if ("CANCELLED".equals(st)) cancelled++;
            if ("PAST".equals(st)) finished++;
            if ("LIVE".equals(st)) live++;
        }
        for (TournamentRegistrationModel r : board.registrations) {
            if ("PENDING_PAYMENT".equalsIgnoreCase(r.getStatus())) pendingPayments++;
        }
        int teams = board.teamsAcross(board.tournaments);
        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(board.tournaments.size()), "Tournaments", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(open), "Open for entry", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(teams), "Teams registered", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(pendingPayments), "Awaiting payment", PremiumUI.GOLD),
                PremiumUI.statCard(String.valueOf(live), "Under way", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(finished), "Completed", PremiumUI.MUTED),
                PremiumUI.statCard(String.valueOf(cancelled), "Cancelled", PremiumUI.RED));

        listBox.getChildren().clear();
        if (board.tournaments.isEmpty()) {
            listBox.getChildren().add(PremiumUI.subtitle("No tournaments have been organized yet."));
            return;
        }
        ArrayList<TournamentModel> active = TournamentController.activeTournaments(board);
        ArrayList<TournamentModel> past = TournamentController.pastTournaments(board);
        if (active.isEmpty()) {
            listBox.getChildren().add(PremiumUI.subtitle("No upcoming or running tournaments."));
        }
        for (TournamentModel t : active) {
            listBox.getChildren().add(row(t, board));
        }
        if (!past.isEmpty()) {
            Label hist = PremiumUI.small("History (" + past.size() + ") — completed or cancelled");
            hist.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
            listBox.getChildren().add(hist);
            for (TournamentModel t : past) {
                listBox.getChildren().add(row(t, board));
            }
        }
    }

    private VBox row(TournamentModel t, TournamentController.Board board) {
        VBox card = PremiumUI.card();
        card.setPadding(new Insets(12));
        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        String effective = board.effectiveStatus(t);
        int in = board.teamsIn(t.getTournamentId());
        String role = t.getOrganizerRole() == null ? "PLAYER" : t.getOrganizerRole().toUpperCase();

        VBox info = new VBox(4);
        info.getChildren().addAll(
                PremiumUI.title(t.getName(), 15),
                PremiumUI.small("Organized by " + t.getOrganizerName() + " (" + role.toLowerCase() + ", "
                        + t.getOrganizerEmail() + ")"),
                PremiumUI.small(t.getSport() + " • " + t.getFormat() + " • " + t.getVenue() + " • " + t.getDate()
                        + " • " + t.getSlot()),
                PremiumUI.small("Entry " + t.getEntryFee() + " • " + in + " of " + t.getMaxTeams() + " teams • "
                        + t.getTournamentId()));

        ArrayList<TournamentRegistrationModel> regs = board.registrationsFor(t.getTournamentId());
        if (regs.isEmpty()) {
            info.getChildren().add(PremiumUI.small("No teams registered yet."));
        } else {
            FlowPane roster = new FlowPane(6, 6);
            for (TournamentRegistrationModel r : regs) {
                String st = r.getStatus() == null ? "" : r.getStatus().toUpperCase();
                String color = st.equals("CONFIRMED") ? "#3fb950" : st.equals("PENDING_PAYMENT") ? "#d29922" : "#8b949e";
                roster.getChildren().add(PremiumUI.badge(r.getTeamName() + " • " + r.getPlayerName()
                        + " • " + st.replace('_', ' '), color));
            }
            info.getChildren().add(roster);
        }
        if (com.sport.controller.TournamentController.FixtureController.hasDraw(t.getTournamentId())) {
            info.getChildren().add(com.sport.view.Shared.FixturePanel.build(t, null, null, null));
        } else {
            Label pending = PremiumUI.small("\uD83D\uDCCB " + com.sport.view.Shared.FixturePanel.pendingLine(t, effective));
            pending.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
            pending.setWrapText(true);
            info.getChildren().add(pending);
        }

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.getChildren().add(PremiumUI.badge(effective, TournamentOrganizerView.statusColor(effective)));
        String stored = t.getStatus() == null ? "OPEN" : t.getStatus().toUpperCase();
        if (!"CANCELLED".equals(stored) && !"PAST".equals(effective) && !"LIVE".equals(effective)) {
            Button cancel = PremiumUI.ghostButton("Cancel (admin)");
            cancel.setStyle(cancel.getStyle() + "-fx-text-fill: #f85149;");
            cancel.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                AppTheme.own(confirm);
                confirm.setTitle("Cancel tournament");
                confirm.setHeaderText("Cancel " + t.getName() + " on behalf of the platform?");
                confirm.setContentText(in + " registered team(s) will be withdrawn and notified; paid fees are marked for refund.");
                Optional<ButtonType> a = confirm.showAndWait();
                if (a.isPresent() && a.get() == ButtonType.OK) {
                    TournamentController.cancelTournament(t.getTournamentId(), null); // null = platform override
                    reloadAsync();
                }
            });
            right.getChildren().add(cancel);
        }
        line.getChildren().addAll(info, PremiumUI.spacer(), right);
        card.getChildren().add(line);
        return card;
    }
}
