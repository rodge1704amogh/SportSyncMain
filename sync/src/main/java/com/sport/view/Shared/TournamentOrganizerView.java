package com.sport.view.Shared;

import com.sport.controller.TournamentController.TournamentController;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.view.BusinessView.PartnerMainLayout;
import com.sport.view.CoachView.CoachMainLayout;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.function.Consumer;

public class TournamentOrganizerView extends VBox implements Runnable {

    private static final String[] SPORTS = {"Football", "Box Cricket", "Cricket", "Badminton"};
    private static final String[] FORMATS = {"Knockout", "Round Robin", "Groups + Knockout"};
    private static final String[] SLOTS = {"Morning 9 AM", "Afternoon 2 PM", "Evening 7 PM"};
    private static final String[] TEAM_OPTIONS = {"8", "16", "32"};
    private static final String[] FEES = {"Free", "₹200", "₹500", "₹1,000"};

    private final String role;
    private final String accent;

    private String selectedSport = SPORTS[0];
    private String selectedFormat = FORMATS[0];
    private String selectedVenue;
    private String selectedSlot = SLOTS[0];
    private String selectedTeams = TEAM_OPTIONS[0];
    private String selectedFee = FEES[0];

    private final TextField nameField = new TextField();
    private final TextField dateField = new TextField();
    private final TextField prizesField = new TextField();

    private final HBox statsBox = new HBox(16);
    private VBox myBox;
    private VBox communityBox;

    public TournamentOrganizerView(String role) {
        this.role = role == null ? "PLAYER" : role.toUpperCase();
        this.accent = "PARTNER".equals(this.role) ? "#d29922" : ("COACH".equals(this.role) ? "#a371f7" : "#58a6ff");
        this.selectedVenue = venueOptions()[0];

        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        statsBox.getChildren().addAll(
                PremiumUI.statCard("—", "Your tournaments", PremiumUI.BLUE),
                PremiumUI.statCard("—", "Open for entry", PremiumUI.GREEN),
                PremiumUI.statCard("—", "Team slots hosted", PremiumUI.PURPLE),
                PremiumUI.statCard("—", "On the network", PremiumUI.GOLD)
        );

        myBox = new VBox(12);
        communityBox = new VBox(12);

        VBox myCard = PremiumUI.card();
        myCard.getChildren().addAll(
                PremiumUI.sectionHeader("Your tournaments", "Refresh →", this::reloadAsync),
                myBox);

        VBox communityCard = PremiumUI.card();
        communityCard.getChildren().addAll(
                PremiumUI.sectionHeader("Community tournaments", "All roles →", this::reloadAsync),
                communityBox);

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770);
        left.getChildren().addAll(formCard(), myCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(checklistCard(), communityCard, quickActionsCard());

        body.getChildren().addAll(left, right);
        getChildren().add(body);

        reloadAsync();
    }

    @Override
    public void run() {
        if ("PARTNER".equals(role)) {
            new PartnerMainLayout("TOURNAMENTS").run();
        } else if ("COACH".equals(role)) {
            new CoachMainLayout("TOURNAMENTS").run();
        } else {
            if (!AuthGuard.requirePlayerAccess()) {
                return;
            }

            BorderPane root = new BorderPane();
            root.setTop(Navbar.getNavbar());
            root.setCenter(PremiumUI.scroll(this));
            root.setBottom(Footer.getFooter());

            Homepage.show(root);
            Homepage.mystage.setTitle("SportSync - Organize Tournament");
        }
    }

    private String[] venueOptions() {
        if ("PARTNER".equals(role)) {
            return new String[]{"My venue • Turf Arena Baner", "My venue • Smash Point Kothrud", "My venue • Greenfield Cricket Hub"};
        }
        return new String[]{"Turf Arena Baner", "Smash Point Kothrud", "Greenfield Cricket Hub"};
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back;
        if ("PARTNER".equals(role)) {
            back = PremiumUI.ghostButton("← Partner Console");
            back.setOnAction(e -> new PartnerMainLayout().run());
        } else if ("COACH".equals(role)) {
            back = PremiumUI.ghostButton("← Coach Console");
            back.setOnAction(e -> new CoachMainLayout().run());
        } else {
            back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
            back.setOnAction(e -> PlayerNavigation.goBack());
        }

        Label session = PremiumUI.badge(role + " SESSION • " + AppSession.getDisplayName().toUpperCase(), accent);

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        String roleBadge = "PARTNER".equals(role) ? "VENUE-HOSTED"
                : ("COACH".equals(role) ? "COACH-ORGANIZED" : "PLAYER-ORGANIZED");

        String subtitleText;
        if ("PARTNER".equals(role)) {
            subtitleText = "Fill your venue on slow days — host a cup, publish it to thousands of SportSync players and watch the slots fill up.";
        } else if ("COACH".equals(role)) {
            subtitleText = "Give your athletes real match pressure — organize a squad cup, publish it to the network and track every team from your console.";
        } else {
            subtitleText = "Squad up and host your own cup — pick a venue, set the rules and publish it to the whole SportSync network in minutes.";
        }

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("ORGANIZE TOURNAMENT", accent),
                PremiumUI.badge(roleBadge, PremiumUI.BLUE),
                PremiumUI.badge("PUBLISHES LIVE TO SPORTSYNC", PremiumUI.GREEN)
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title("Host a tournament your way", 32),
                PremiumUI.subtitle(subtitleText)
        );
        return hero;
    }

    private VBox formCard() {
        VBox card = PremiumUI.card();

        card.getChildren().add(PremiumUI.title("Create a tournament", 20));

        card.getChildren().add(PremiumUI.small("1. Tournament name"));
        styleField(nameField, "e.g. Monsoon Box Cricket Cup");
        card.getChildren().add(nameField);

        card.getChildren().add(PremiumUI.small("2. Sport"));
        card.getChildren().add(chipRow(SPORTS, text -> selectedSport = text));

        card.getChildren().add(PremiumUI.small("3. Format"));
        card.getChildren().add(chipRow(FORMATS, text -> selectedFormat = text));

        card.getChildren().add(PremiumUI.small("4. Venue"));
        card.getChildren().add(chipRow(venueOptions(), text -> selectedVenue = text));

        card.getChildren().add(PremiumUI.small("5. Date"));
        styleField(dateField, "e.g. 14 Sep 2026");
        card.getChildren().add(dateField);
        card.getChildren().add(chipRow(SLOTS, text -> selectedSlot = text));

        card.getChildren().add(PremiumUI.small("6. Team slots"));
        card.getChildren().add(chipRow(TEAM_OPTIONS, text -> selectedTeams = text));

        card.getChildren().add(PremiumUI.small("7. Entry fee"));
        card.getChildren().add(chipRow(FEES, text -> selectedFee = text));

        card.getChildren().add(PremiumUI.small("8. Prizes (optional)"));
        styleField(prizesField, "e.g. Winner ₹5,000 + trophy • Runner-up ₹2,000");
        card.getChildren().add(prizesField);

        Label msg = PremiumUI.small("");

        Button publish = PremiumUI.primaryButton("🎯 Publish Tournament");
        publish.setOnAction(e -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            String date = dateField.getText() == null ? "" : dateField.getText().trim();

            if (name.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Give your tournament a name first.");
                return;
            }

            if (date.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Add the tournament date, e.g. 14 Sep 2026.");
                return;
            }

            publish.setDisable(true);
            msg.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
            msg.setText("Publishing to the SportSync network...");

            new Thread(() -> {
                try {
                    TournamentModel tournament = TournamentController.createTournament(
                            AppSession.getEmail(), AppSession.getDisplayName(), role,
                            name, selectedSport, selectedFormat, selectedVenue,
                            date, selectedSlot, Integer.parseInt(selectedTeams),
                            selectedFee, prizesField.getText());

                    Platform.runLater(() -> {
                        publish.setDisable(false);

                        if (tournament == null) {
                            msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                            msg.setText("Could not publish — please log in again and retry.");
                            return;
                        }

                        nameField.clear();
                        dateField.clear();
                        prizesField.clear();
                        msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                        msg.setText("Published! Tournament ID: " + tournament.getTournamentId());
                        reloadAsync();

                        Alert done = new Alert(Alert.AlertType.INFORMATION);
                        done.setTitle("Tournament Published");
                        done.setHeaderText(tournament.getName() + " is live");
                        done.setContentText("ID: " + tournament.getTournamentId()
                                + "\nVenue: " + tournament.getVenue()
                                + "\nDate: " + tournament.getDate() + " • " + tournament.getSlot()
                                + "\nEntry: " + tournament.getEntryFee()
                                + "\n\nIt is now visible in Community tournaments across all SportSync consoles.");
                        done.showAndWait();
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Platform.runLater(() -> {
                        publish.setDisable(false);
                        msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                        msg.setText("Something went wrong: " + ex.getMessage());
                    });
                }
            }).start();
        });

        card.getChildren().addAll(publish, msg);
        return card;
    }

    private void styleField(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                + " -fx-border-color: #30363d; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-padding: 9 12 9 12; -fx-prompt-text-fill: #8b949e; -fx-font-size: 13px;");
    }

    private FlowPane chipRow(String[] options, Consumer<String> onSelect) {
        FlowPane chips = new FlowPane(8, 8);
        ToggleGroup group = new ToggleGroup();

        for (int i = 0; i < options.length; i++) {
            String text = options[i];
            ToggleButton chip = new ToggleButton(text);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
            }

            chip.setOnAction(e -> {
                for (javafx.scene.Node node : chips.getChildren()) {
                    if (node instanceof ToggleButton) {
                        styleChip((ToggleButton) node, node == chip);
                    }
                }
                onSelect.accept(text);
            });

            chips.getChildren().add(chip);
        }

        return chips;
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        if (selected) {
            chip.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: white;"
                    + " -fx-background-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-font-weight: bold;");
        } else {
            chip.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                    + " -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14;"
                    + " -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
        }
    }

    private VBox checklistCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Organizer Checklist", 20);

        card.getChildren().addAll(
                title,
                checklistRow("Venue & slots confirmed with the host", "#3fb950"),
                checklistRow("Referees / umpires arranged", "#d29922"),
                checklistRow("Prizes & trophies ordered", "#d29922"),
                checklistRow("Fixtures publish once entry closes", "#58a6ff")
        );

        return card;
    }

    private HBox checklistRow(String text, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #161b22;" +
                "-fx-border-color: #30363d;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;"
        );

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");
        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(dot, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();
        Label title = PremiumUI.title("Quick Actions", 20);
        card.getChildren().add(title);

        if ("PARTNER".equals(role)) {
            Button dash = actionButton("Partner Dashboard");
            dash.setOnAction(e -> new com.sport.view.BusinessView.PartnerDashboardView().run());
            Button venues = actionButton("Venue Manager");
            venues.setOnAction(e -> new com.sport.view.BusinessView.PartnerVenuesView().run());
            Button help = actionButton("Help & Support");
            help.setOnAction(e -> new HelpSupportView("PARTNER").run());
            card.getChildren().addAll(dash, venues, help);
        } else if ("COACH".equals(role)) {
            Button dash = actionButton("Coach Dashboard");
            dash.setOnAction(e -> new com.sport.view.CoachView.CoachDashboardView().run());
            Button sessions = actionButton("Session Center");
            sessions.setOnAction(e -> new com.sport.view.CoachView.CoachSessionsView().run());
            Button help = actionButton("Help & Support");
            help.setOnAction(e -> new HelpSupportView("COACH").run());
            card.getChildren().addAll(dash, sessions, help);
        } else {
            Button browse = actionButton("Browse Tournaments");
            browse.setOnAction(e -> new com.sport.view.Homepage.TournamentsView().run());
            Button explore = actionButton("Explore Venues");
            explore.setOnAction(e -> new com.sport.view.Homepage.ExploreView().run());
            Button help = actionButton("Help & Support");
            help.setOnAction(e -> new com.sport.view.PlayerView.SupportView().run());
            card.getChildren().addAll(browse, explore, help);
        }

        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void reloadAsync() {
        new Thread(() -> {
            try {
                ArrayList<TournamentModel> mine = TournamentController.getTournamentsByOrganizer(AppSession.getEmail());
                ArrayList<TournamentModel> all = TournamentController.getAllTournaments();
                Platform.runLater(() -> populate(mine, all));
            } catch (Exception e) {
                System.out.println("Tournament refresh failed: " + e.getMessage());
            }
        }).start();
    }

    private void populate(ArrayList<TournamentModel> mine, ArrayList<TournamentModel> all) {
        int open = 0;
        int registered = 0;

        for (TournamentModel tournament : mine) {
            if ("OPEN".equalsIgnoreCase(tournament.getStatus())) {
                open++;
            }
            registered += TournamentController.registeredCount(tournament.getTournamentId());
        }

        long entryEarnings = TournamentController.entryRevenueForOrganizer(AppSession.getEmail());
        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(mine.size()), "Your tournaments", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(open), "Open for entry", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(registered), "Teams registered", PremiumUI.PURPLE),
                PremiumUI.statCard(entryEarnings > 0 ? ("₹" + entryEarnings) : "₹0", "Entry earnings", PremiumUI.GOLD),
                PremiumUI.statCard(String.valueOf(all.size()), "On the network", "#8b949e")
        );

        myBox.getChildren().clear();

        if (mine.isEmpty()) {
            myBox.getChildren().add(PremiumUI.subtitle("No tournaments yet — publish your first one from the form above."));
        } else {
            for (TournamentModel tournament : mine) {
                myBox.getChildren().add(myTournamentRow(tournament));
            }
        }

        communityBox.getChildren().clear();

        if (all.isEmpty()) {
            communityBox.getChildren().add(PremiumUI.subtitle("No tournaments on the network yet — be the first to organize one."));
        } else {
            int shown = 0;
            for (TournamentModel tournament : all) {
                if (shown >= 6) {
                    break;
                }
                communityBox.getChildren().add(communityRow(tournament));
                shown++;
            }
        }
    }

    /** Real list of teams registered for one of the organizer's tournaments. */
    private void showRegistrations(TournamentModel tournament) {
        java.util.List<com.sport.model.TournamentModel.TournamentRegistrationModel> regs =
                TournamentController.registrationsFor(tournament.getTournamentId());

        StringBuilder sb = new StringBuilder();
        sb.append(tournament.getName()).append("\n");
        sb.append(regs.size()).append(" of ").append(tournament.getMaxTeams() > 0 ? tournament.getMaxTeams() : "?")
                .append(" team slots taken.\n\n");

        if (regs.isEmpty()) {
            sb.append("No teams have registered yet. Players see this tournament on the Tournaments page.");
        } else {
            int i = 1;
            for (com.sport.model.TournamentModel.TournamentRegistrationModel r : regs) {
                sb.append(i++).append(". ").append(r.getTeamName())
                        .append("  \u2014  ").append(r.getPlayerName());
                if (r.getRegisteredAt() != null && !r.getRegisteredAt().isEmpty()) {
                    sb.append("  (").append(r.getRegisteredAt()).append(")");
                }
                sb.append("\n");
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registered teams");
        alert.setHeaderText(tournament.getTournamentId() + " \u2022 Entry " + tournament.getEntryFee());
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    private VBox myTournamentRow(TournamentModel tournament) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(4);
        info.getChildren().addAll(
                PremiumUI.title(tournament.getName(), 15),
                PremiumUI.small(tournament.getSport() + " • " + tournament.getFormat() + " • " + tournament.getVenue()),
                PremiumUI.small(tournament.getDate() + " • " + tournament.getSlot()
                        + " • Entry " + tournament.getEntryFee() + " • " + tournament.getMaxTeams() + " teams")
        );

        if (tournament.getPrizes() != null && !tournament.getPrizes().isEmpty()) {
            info.getChildren().add(PremiumUI.small("🏆 " + tournament.getPrizes()));
        }

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        String status = tournament.getStatus() == null ? "OPEN" : tournament.getStatus();
        String statusColor = "OPEN".equalsIgnoreCase(status) ? "#3fb950" : "#8b949e";
        right.getChildren().add(PremiumUI.badge(status + " • " + tournament.getTournamentId(), statusColor));

        // Real, live registration count for this tournament (not just capacity).
        int teamsIn = TournamentController.registeredCount(tournament.getTournamentId());
        int maxTeams = tournament.getMaxTeams();
        String fill = (maxTeams > 0) ? (teamsIn + " / " + maxTeams + " teams") : (teamsIn + " teams");
        right.getChildren().add(PremiumUI.badge(fill, teamsIn > 0 ? "#2ea043" : "#8b949e"));

        Button viewTeams = PremiumUI.blueButton("View teams");
        viewTeams.setOnAction(e -> showRegistrations(tournament));
        right.getChildren().add(viewTeams);

        if ("OPEN".equalsIgnoreCase(status)) {
            Button close = PremiumUI.ghostButton("Close Entry");
            close.setOnAction(e -> {
                TournamentController.closeRegistration(tournament.getTournamentId());
                reloadAsync();
            });
            right.getChildren().add(close);
        }

        line.getChildren().addAll(info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox communityRow(TournamentModel tournament) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(10));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(3);
        boolean own = tournament.getOrganizerEmail() != null
                && tournament.getOrganizerEmail().equalsIgnoreCase(AppSession.getEmail());
        String suffix = own ? "  (you)" : "";

        info.getChildren().addAll(
                PremiumUI.title(tournament.getName() + suffix, 14),
                PremiumUI.small("By " + tournament.getOrganizerName() + " • " + tournament.getVenue()
                        + " • " + tournament.getDate())
        );

        String organizerRole = tournament.getOrganizerRole() == null ? "PLAYER" : tournament.getOrganizerRole();
        String roleColor = "PARTNER".equalsIgnoreCase(organizerRole) ? "#d29922"
                : ("COACH".equalsIgnoreCase(organizerRole) ? "#a371f7" : "#58a6ff");

        line.getChildren().addAll(info, PremiumUI.spacer(), PremiumUI.badge(organizerRole, roleColor));
        row.getChildren().add(line);
        return row;
    }
}
