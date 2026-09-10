package com.sport.view.Shared;

import com.sport.controller.TournamentController.FixtureController;
import com.sport.model.TournamentModel.FixtureModel;
import com.sport.model.TournamentModel.TournamentModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Optional;

/**
 * The draw of one tournament, rendered from stored fixtures: stage by stage (knockout rounds, league rounds or
 * groups + knockout), with standings tables for league/group stages. Shared by the organizer console (with
 * "Record result" buttons), the player's "My entries" card (their matches highlighted) and admin oversight.
 */
public final class FixturePanel {

    private FixturePanel() {
    }

    /** Draw for a tournament. {@code organizerEmail} enables result entry; {@code highlightEmail} highlights a captain's matches. */
    public static VBox build(TournamentModel t, String organizerEmail, String highlightEmail, Runnable onChange) {
        VBox box = new VBox(8);
        box.setId("fixtures-" + t.getTournamentId());
        ArrayList<FixtureModel> fx = FixtureController.fixturesFor(t.getTournamentId());
        if (fx.isEmpty()) {
            Label none = PremiumUI.small(pendingLine(t, com.sport.controller.TournamentController.TournamentController.snapshotStatus(t)));
            none.setWrapText(true);
            box.getChildren().add(none);
            return box;
        }
        ArrayList<String> myRegs = new ArrayList<>();
        if (highlightEmail != null && !highlightEmail.isEmpty()) {
            for (com.sport.model.TournamentModel.TournamentRegistrationModel r
                    : com.sport.dao.TournamentDao.TournamentRegistrationDao.getAll()) {
                if (r != null && t.getTournamentId().equalsIgnoreCase(r.getTournamentId())
                        && r.getPlayerEmail() != null && r.getPlayerEmail().equalsIgnoreCase(highlightEmail)) {
                    myRegs.add(r.getRegistrationId());
                }
            }
        }
        Label head = PremiumUI.small("\uD83D\uDCCB " + FixtureController.summary(t.getTournamentId()));
        head.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 12px; -fx-font-weight: bold;");
        head.setWrapText(true);
        box.getChildren().add(head);

        boolean canRecord = organizerEmail != null && t.getOrganizerEmail() != null
                && t.getOrganizerEmail().equalsIgnoreCase(organizerEmail)
                && !"CANCELLED".equalsIgnoreCase(t.getStatus());

        // group / league tables first (they explain the knockout placeholders)
        ArrayList<String> groups = new ArrayList<>();
        boolean league = false;
        for (FixtureModel f : fx) {
            if (f.getGroup() != null && !f.getGroup().isEmpty() && !groups.contains(f.getGroup())) {
                groups.add(f.getGroup());
            }
            if (f.getStage() != null && f.getStage().startsWith("League")) {
                league = true;
            }
        }
        if (league) {
            box.getChildren().add(table("League table", FixtureController.standings(fx, null), myRegs));
        }
        for (String g : groups) {
            box.getChildren().add(table("Group " + g, FixtureController.standings(fx, g), myRegs));
        }

        // matches by stage
        String currentStage = null;
        FlowPane stageBox = null;
        for (FixtureModel f : fx) {
            if (!f.getStage().equals(currentStage)) {
                currentStage = f.getStage();
                Label st = PremiumUI.small(currentStage.toUpperCase());
                st.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");
                st.setPadding(new Insets(4, 0, 0, 0));
                stageBox = new FlowPane(8, 8);
                stageBox.setAlignment(Pos.CENTER_LEFT);
                box.getChildren().addAll(st, stageBox);
            }
            stageBox.getChildren().add(matchCard(t, f, canRecord, myRegs, onChange));
        }
        if (canRecord && !FixtureController.hasResults(t.getTournamentId())) {
            Button redraw = PremiumUI.ghostButton("Redraw");
            redraw.setId("redraw-" + t.getTournamentId());
            redraw.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                AppTheme.own(confirm);
                confirm.setTitle("Redraw");
                confirm.setHeaderText("Rebuild the draw for " + t.getName() + "?");
                confirm.setContentText("Every captain is notified of the new fixtures. Possible only while no result is recorded.");
                Optional<ButtonType> a = confirm.showAndWait();
                if (a.isPresent() && a.get() == ButtonType.OK) {
                    FixtureController.regenerate(t.getTournamentId(), organizerEmail);
                    if (onChange != null) {
                        onChange.run();
                    }
                }
            });
            box.getChildren().add(redraw);
        }
        return box;
    }

    /** Why there is no draw yet - derived from the live state, never a canned sentence. */
    public static String pendingLine(TournamentModel t, String eff) {
        int confirmed = FixtureController.confirmedTeams(t.getTournamentId()).size();
        if ("CANCELLED".equals(eff)) {
            return "Cancelled - no draw.";
        }
        boolean free = com.sport.controller.TournamentController.TournamentController.feeRupees(t.getEntryFee()) <= 0;
        String kind = free ? "confirmed team" : "paid team";
        if ("OPEN".equals(eff) || "FULL".equals(eff)) {
            String window = com.sport.controller.TournamentController.TournamentController.registrationWindowLabel(t);
            return "Draw is made automatically when entries close - " + Character.toLowerCase(window.charAt(0)) + window.substring(1)
                    + " \u2022 " + confirmed + " " + kind + (confirmed == 1 ? "" : "s") + " so far.";
        }
        if (confirmed < 2) {
            return "Entries are closed but only " + confirmed + " " + kind + (confirmed == 1 ? " is" : "s are") + " in - at least 2 are needed for a draw.";
        }
        return "Draw pending - refresh to build it.";
    }

    private static Node matchCard(TournamentModel t, FixtureModel f, boolean canRecord, ArrayList<String> myRegs, Runnable onChange) {
        VBox card = new VBox(4);
        card.setId("match-" + f.getFixtureId());
        card.setPadding(new Insets(8, 10, 8, 10));
        card.setMinWidth(210);
        boolean mine = myRegs.contains(f.getHomeRegId()) || myRegs.contains(f.getAwayRegId());
        boolean played = FixtureController.PLAYED.equals(f.getStatus());
        boolean bye = FixtureController.BYE.equals(f.getStatus());
        String border = mine ? "#58a6ff" : played ? "#3fb950" : "#30363d";
        card.setStyle("-fx-background-color: #0d1117; -fx-border-color: " + border + "; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        Label no = PremiumUI.small("Match " + f.getMatchNo() + (f.getGroup() == null || f.getGroup().isEmpty() ? "" : " \u2022 Group " + f.getGroup())
                + (bye ? " \u2022 BYE" : played ? " \u2022 FT" : ""));
        no.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");
        card.getChildren().add(no);
        card.getChildren().add(teamLine(f.getHomeTeam(), f.getHomeScore(), played, f.getHomeRegId().equals(f.getWinnerRegId()) && !f.getWinnerRegId().isEmpty(), myRegs.contains(f.getHomeRegId())));
        card.getChildren().add(teamLine(f.getAwayTeam(), f.getAwayScore(), played, f.getAwayRegId().equals(f.getWinnerRegId()) && !f.getWinnerRegId().isEmpty(), myRegs.contains(f.getAwayRegId())));
        boolean ready = !f.getHomeRegId().isEmpty() && !f.getAwayRegId().isEmpty();
        if (canRecord && !bye && ready) {
            Button rec = PremiumUI.ghostButton(played ? "Edit result" : "Record result");
            rec.setId("record-" + f.getFixtureId());
            rec.setStyle(rec.getStyle() + "-fx-font-size: 11px; -fx-padding: 3 10 3 10;");
            rec.setOnAction(e -> openResultDialog(t, f, onChange));
            card.getChildren().add(rec);
        } else if (!ready && !bye) {
            Label tbd = PremiumUI.small("waiting for the previous round");
            tbd.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-style: italic;");
            card.getChildren().add(tbd);
        }
        return card;
    }

    private static HBox teamLine(String team, int score, boolean played, boolean winner, boolean mine) {
        HBox line = new HBox(8);
        line.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label((mine ? "\u2605 " : "") + team);
        name.setWrapText(true);
        name.setMaxWidth(170);
        name.setStyle("-fx-text-fill: " + ("TBD".equals(team) || "BYE".equals(team) || team.startsWith("Winner Group") || team.startsWith("Runner-up Group") ? "#8b949e" : "#c9d1d9")
                + "; -fx-font-size: 12px;" + (winner ? " -fx-font-weight: bold;" : ""));
        HBox.setHgrow(name, Priority.ALWAYS);
        Label sc = new Label(played && score >= 0 ? String.valueOf(score) : "-");
        sc.setMinWidth(Region.USE_PREF_SIZE);
        sc.setStyle("-fx-text-fill: " + (winner ? "#3fb950" : "#c9d1d9") + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        line.getChildren().addAll(name, sc);
        return line;
    }

    private static VBox table(String caption, ArrayList<FixtureController.Standing> rows, ArrayList<String> myRegs) {
        VBox box = new VBox(2);
        box.setPadding(new Insets(6, 8, 6, 8));
        box.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 8px; -fx-border-radius: 8px;");
        Label cap = PremiumUI.small(caption.toUpperCase());
        cap.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-weight: bold;");
        box.getChildren().add(cap);
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(2);
        String[] heads = {"#", "Team", "P", "W", "D", "L", "GD", "Pts"};
        for (int c = 0; c < heads.length; c++) {
            Label h = new Label(heads[c]);
            h.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px;");
            grid.add(h, c, 0);
        }
        int r = 1;
        for (FixtureController.Standing s : rows) {
            boolean mine = myRegs.contains(s.regId);
            String color = mine ? "#58a6ff" : r <= 2 ? "#3fb950" : "#c9d1d9";
            String[] vals = {String.valueOf(r), (mine ? "\u2605 " : "") + s.team, String.valueOf(s.played), String.valueOf(s.won),
                    String.valueOf(s.drawn), String.valueOf(s.lost), (s.diff() > 0 ? "+" : "") + s.diff(), String.valueOf(s.points)};
            for (int c = 0; c < vals.length; c++) {
                Label v = new Label(vals[c]);
                v.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;" + (c == 7 ? " -fx-font-weight: bold;" : ""));
                grid.add(v, c, r);
            }
            r++;
        }
        box.getChildren().add(grid);
        return box;
    }

    private static void openResultDialog(TournamentModel t, FixtureModel f, Runnable onChange) {
        Dialog<ButtonType> dialog = new Dialog<>();
        AppTheme.own(dialog);
        dialog.setTitle("Record result");
        dialog.setHeaderText(f.getStage() + " \u2022 " + f.getHomeTeam() + " v " + f.getAwayTeam());
        GridPane grid = PremiumUI.formGrid();
        TextField home = new TextField(f.getHomeScore() >= 0 ? String.valueOf(f.getHomeScore()) : "");
        home.setId("score-home");
        home.setPromptText("0");
        TextField away = new TextField(f.getAwayScore() >= 0 ? String.valueOf(f.getAwayScore()) : "");
        away.setId("score-away");
        away.setPromptText("0");
        grid.add(PremiumUI.formField(f.getHomeTeam(), home), 0, 0);
        grid.add(PremiumUI.formField(f.getAwayTeam(), away), 1, 0);
        Label hint = PremiumUI.small(f.getGroup() == null || f.getGroup().isEmpty() && !f.getStage().startsWith("League")
                ? "Knockout: a winner is required (enter the score after extra time / shoot-out)."
                : "3 points for a win, 1 for a draw.");
        hint.setWrapText(true);
        Label error = PremiumUI.small("");
        error.setId("score-error");
        error.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        error.setWrapText(true);
        VBox content = new VBox(10, grid, hint, error);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        ButtonType save = new ButtonType("Save & notify captains", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(save);
        saveBtn.setId("score-save");
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            int h, a;
            try {
                h = Integer.parseInt(home.getText().trim());
                a = Integer.parseInt(away.getText().trim());
            } catch (NumberFormatException nfe) {
                error.setText("Enter whole-number scores for both teams.");
                ev.consume();
                return;
            }
            FixtureController.Outcome<FixtureModel> out = FixtureController.recordResult(f.getFixtureId(), AppSession.getEmail(), h, a);
            if (!out.ok()) {
                error.setText(out.error);
                ev.consume();
                return;
            }
            if (onChange != null) {
                onChange.run();
            }
        });
        dialog.showAndWait();
    }
}
