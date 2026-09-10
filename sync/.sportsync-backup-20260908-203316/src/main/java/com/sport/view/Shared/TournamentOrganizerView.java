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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.function.Consumer;

public class TournamentOrganizerView extends VBox implements Runnable {

    private static final String[] FORMATS = {"Knockout", "Round Robin", "Groups + Knockout"};
    private static final String[] SLOTS = {"Morning 9 AM", "Afternoon 2 PM", "Evening 7 PM"};
    private static final String[] TEAM_OPTIONS = {"4", "8", "16", "32"};
    private static final String[] FEES = {"Free", "₹200", "₹500", "₹1,000", "Custom"};

    private final String role;
    private final String accent;

    /** Sports / venues are read from the live catalog for THIS organizer (partners: only their own venue). */
    private final String[] sports;
    private final String[] venues;

    private String selectedSport;
    private String selectedFormat = FORMATS[0];
    private String selectedVenue;
    private String selectedSlot = SLOTS[0];
    private String selectedTeams = TEAM_OPTIONS[1];
    private String selectedFee = FEES[0];

    private final TextField nameField = new TextField();
    private final javafx.scene.control.DatePicker datePicker = new javafx.scene.control.DatePicker();
    private final javafx.scene.control.DatePicker deadlinePicker = new javafx.scene.control.DatePicker();
    private final javafx.scene.control.DatePicker endDatePicker = new javafx.scene.control.DatePicker();
    private final TextField customFeeField = new TextField();
    private final TextField prizesField = new TextField();
    private final Label liveStatus = PremiumUI.small("");
    private javafx.animation.Timeline livePoll;
    private String lastFingerprint;

    private final HBox statsBox = new HBox(16);
    private VBox myBox;
    private VBox communityBox;

    public TournamentOrganizerView(String role) {
        this.role = role == null ? "PLAYER" : role.toUpperCase();
        this.accent = "PARTNER".equals(this.role) ? "#d29922" : ("COACH".equals(this.role) ? "#a371f7" : "#58a6ff");
        java.util.List<String> sportList = TournamentController.sportOptions();
        this.sports = sportList.isEmpty() ? new String[]{"Multi-sport"} : sportList.toArray(new String[0]);
        this.selectedSport = this.sports[0];
        java.util.List<String> venueList = TournamentController.venueOptionsFor(this.role, AppSession.getEmail());
        this.venues = venueList.toArray(new String[0]);
        this.selectedVenue = this.venues.length == 0 ? null : this.venues[0];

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
        HBox myHeader = PremiumUI.sectionHeader("Your tournaments", "Refresh →", this::reloadAsync);
        liveStatus.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        myHeader.getChildren().add(1, liveStatus);
        myCard.getChildren().addAll(myHeader, myBox);

        VBox communityCard = PremiumUI.card();
        communityCard.getChildren().addAll(
                PremiumUI.sectionHeader("Community tournaments", null, null),
                communityBox);

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(formCard(), myCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(checklistCard(), communityCard, quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);

        reloadAsync();
        startLivePolling();
    }

    /**
     * Keeps this page current without a manual refresh: every few seconds the
     * tournament/registration fingerprint is compared off the FX thread and the
     * lists are rebuilt only when something changed (a new team, a cancelled cup,
     * a sign-up from another console). Stops when the page leaves the scene.
     */
    private void startLivePolling() {
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", 5));
        livePoll = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(seconds), e -> pollOnce()));
        livePoll.setCycleCount(javafx.animation.Animation.INDEFINITE);
        livePoll.play();
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && livePoll != null) {
                livePoll.stop();
            }
        });
    }

    private void pollOnce() {
        if (getScene() == null) {
            return;
        }
        new Thread(() -> {
            String fp;
            try {
                fp = tournamentFingerprint();
            } catch (Exception e) {
                return;
            }
            Platform.runLater(() -> {
                if (lastFingerprint != null && !lastFingerprint.equals(fp)) {
                    reloadAsync();
                    liveStatus.setText("live \u2022 updated " + java.time.LocalTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm:ss a")));
                    liveStatus.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 11px;");
                }
                lastFingerprint = fp;
            });
        }, "tournament-live").start();
    }

    /** Cheap digest of tournaments + registrations (ids, statuses). */
    static String tournamentFingerprint() {
        TournamentController.Board b = TournamentController.board();
        StringBuilder sb = new StringBuilder();
        for (TournamentModel t : b.tournaments) {
            sb.append(t.getTournamentId()).append(':').append(t.getStatus()).append(':').append(t.getMaxTeams()).append(';');
        }
        sb.append('|');
        for (com.sport.model.TournamentModel.TournamentRegistrationModel r : b.registrations) {
            sb.append(r.getRegistrationId()).append(':').append(r.getStatus()).append(';');
        }
        return sb.toString();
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
            PageRegistry.showing(() -> new TournamentOrganizerView(role).run(), false);
            root.setTop(Navbar.getNavbar());
            root.setCenter(PremiumUI.scroll(this));
            root.setBottom(Footer.getFooter());

            Homepage.show(root);
            Homepage.mystage.setTitle("SportSync - Organize Tournament");
        }
    }

    private String[] venueOptions() {
        return venues;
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

        card.getChildren().add(PremiumUI.small("2. Sport (sports listed on the network)"));
        card.getChildren().add(chipRow(sports, text -> selectedSport = text));

        card.getChildren().add(PremiumUI.small("3. Format"));
        card.getChildren().add(chipRow(FORMATS, text -> selectedFormat = text));

        card.getChildren().add(PremiumUI.small("PARTNER".equals(role) ? "4. Venue (your listed venue)" : "4. Venue (verified venues on SportSync)"));
        if (venues.length == 0) {
            Label none = PremiumUI.small("PARTNER".equals(role)
                    ? "Your venue isn't listed yet - it appears here once the admin approves your application."
                    : "No venues are listed yet.");
            none.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
            none.setWrapText(true);
            card.getChildren().add(none);
        } else {
            card.getChildren().add(chipRow(venueOptions(), text -> selectedVenue = text));
        }

        card.getChildren().add(PremiumUI.small("5. Date"));
        datePicker.setPromptText("Pick the tournament date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setDayCellFactory(dp -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(java.time.LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(java.time.LocalDate.now()));
            }
        });
        card.getChildren().add(datePicker);
        card.getChildren().add(chipRow(SLOTS, text -> selectedSlot = text));

        card.getChildren().add(PremiumUI.small("5b. Registration closes on (optional - default: the day before the tournament)"));
        deadlinePicker.setPromptText("Last day teams can register");
        deadlinePicker.setMaxWidth(Double.MAX_VALUE);
        deadlinePicker.setDayCellFactory(dp -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(java.time.LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                java.time.LocalDate day = datePicker.getValue();
                setDisable(empty || item.isBefore(java.time.LocalDate.now()) || (day != null && item.isAfter(day)));
            }
        });
        card.getChildren().add(deadlinePicker);

        card.getChildren().add(PremiumUI.small("5c. Ends on (optional - only for multi-day tournaments)"));
        endDatePicker.setPromptText("Last match day (leave empty for a one-day event)");
        endDatePicker.setMaxWidth(Double.MAX_VALUE);
        endDatePicker.setDayCellFactory(dp -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(java.time.LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                java.time.LocalDate day = datePicker.getValue();
                setDisable(empty || item.isBefore(day == null ? java.time.LocalDate.now() : day));
            }
        });
        card.getChildren().add(endDatePicker);
        Label windowHint = PremiumUI.small("Entries close automatically at the end of the deadline day; the tournament moves to history after its last day. Organizer and captains are notified in-app"
                + (TournamentController.emailEnabled() ? " and by e-mail." : " (e-mail off - add SPORTSYNC_EMAIL_KEY to sportsync.env to mail them too)."));
        windowHint.setWrapText(true);
        windowHint.setStyle("-fx-text-fill: " + (TournamentController.emailEnabled() ? "#3fb950" : "#d29922") + "; -fx-font-size: 11px;");
        card.getChildren().add(windowHint);

        card.getChildren().add(PremiumUI.small("6. Team slots"));
        card.getChildren().add(chipRow(TEAM_OPTIONS, text -> selectedTeams = text));

        card.getChildren().add(PremiumUI.small("7. Entry fee per team"));
        styleField(customFeeField, "Custom fee in \u20B9, e.g. 750");
        customFeeField.setVisible(false);
        customFeeField.setManaged(false);
        card.getChildren().add(chipRow(FEES, text -> {
            selectedFee = text;
            boolean custom = "Custom".equals(text);
            customFeeField.setVisible(custom);
            customFeeField.setManaged(custom);
        }));
        card.getChildren().add(customFeeField);

        card.getChildren().add(PremiumUI.small("8. Prizes (optional)"));
        styleField(prizesField, "e.g. Winner ₹5,000 + trophy • Runner-up ₹2,000");
        card.getChildren().add(prizesField);

        Label msg = PremiumUI.small("");

        Button publish = PremiumUI.primaryButton("🎯 Publish Tournament");
        publish.setOnAction(e -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            java.time.LocalDate day = datePicker.getValue();
            String date = day == null ? (datePicker.getEditor().getText() == null ? "" : datePicker.getEditor().getText().trim())
                    : TournamentController.formatDate(day);
            String fee = "Custom".equals(selectedFee)
                    ? (customFeeField.getText() == null ? "" : customFeeField.getText().trim()) : selectedFee;

            if (name.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Give your tournament a name first.");
                return;
            }
            if (date.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Pick the tournament date.");
                return;
            }
            if ("Custom".equals(selectedFee) && TournamentController.feeRupees(fee) <= 0) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Enter the custom entry fee in rupees (or choose Free).");
                return;
            }

            publish.setDisable(true);
            msg.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
            msg.setText("Publishing to the SportSync network...");

            final String finalFee = fee;
            final String finalDeadline = deadlinePicker.getValue() == null ? null : TournamentController.formatDate(deadlinePicker.getValue());
            final String finalEnd = endDatePicker.getValue() == null ? null : TournamentController.formatDate(endDatePicker.getValue());
            new Thread(() -> {
                try {
                    TournamentController.Outcome<TournamentModel> result = TournamentController.publish(
                            AppSession.getEmail(), AppSession.getDisplayName(), role,
                            name, selectedSport, selectedFormat, selectedVenue,
                            date, selectedSlot, Integer.parseInt(selectedTeams),
                            finalFee, prizesField.getText(), finalDeadline, finalEnd);

                    Platform.runLater(() -> {
                        publish.setDisable(false);

                        if (!result.ok()) {
                            msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                            msg.setText(result.error);
                            return;
                        }
                        TournamentModel tournament = result.value;

                        nameField.clear();
                        datePicker.setValue(null);
                        deadlinePicker.setValue(null);
                        endDatePicker.setValue(null);
                        customFeeField.clear();
                        prizesField.clear();
                        msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                        msg.setText("Published! Tournament ID: " + tournament.getTournamentId());
                        reloadAsync();

                        Alert done = new Alert(Alert.AlertType.INFORMATION);
                        AppTheme.own(done);
                        done.setTitle("Tournament Published");
                        done.setHeaderText(tournament.getName() + " is live");
                        done.setContentText("ID: " + tournament.getTournamentId()
                                + "\nVenue: " + tournament.getVenue()
                                + "\nDate: " + tournament.getDate() + (tournament.getEndDate() == null ? "" : " - " + tournament.getEndDate()) + " • " + tournament.getSlot()
                                + "\n" + TournamentController.registrationWindowLabel(tournament)
                                + "\nEntry: " + tournament.getEntryFee() + " • " + tournament.getMaxTeams() + " team slots"
                                + "\n\nEvery player, coach and partner console has been notified"
                                + (TournamentController.emailEnabled() ? " and e-mailed" : "") + "; teams can register now.");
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
                fixturesChecklistRow()
        );

        return card;
    }

    private HBox fixturesRow;

    /** Live row: how many of the organizer's cups already have a draw / are waiting for entries to close. */
    private HBox fixturesChecklistRow() {
        fixturesRow = checklistRow("Fixtures are drawn automatically once entry closes", "#58a6ff");
        fixturesRow.setId("checklist-fixtures");
        return fixturesRow;
    }

    private void refreshFixturesRow(TournamentController.Board board) {
        if (fixturesRow == null || fixturesRow.getChildren().size() < 2) {
            return;
        }
        int drawn = 0, waiting = 0;
        for (TournamentModel t : board.byOrganizer(AppSession.getEmail())) {
            String eff = board.effectiveStatus(t);
            if ("CANCELLED".equals(eff) || "PAST".equals(eff)) {
                continue;
            }
            if (com.sport.controller.TournamentController.FixtureController.hasDraw(t.getTournamentId())) {
                drawn++;
            } else if ("OPEN".equals(eff) || "FULL".equals(eff)) {
                waiting++;
            }
        }
        String text = drawn == 0 && waiting == 0 ? "Fixtures are drawn automatically once entry closes"
                : "Fixtures: " + drawn + " draw" + (drawn == 1 ? "" : "s") + " published"
                + (waiting > 0 ? ", " + waiting + " waiting for entries to close" : "");
        ((Label) fixturesRow.getChildren().get(1)).setText(text);
        fixturesRow.getChildren().get(0).setStyle("-fx-text-fill: " + (drawn > 0 ? "#3fb950" : "#58a6ff") + "; -fx-font-size: 13px;");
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
                TournamentController.Board board = TournamentController.board();
                Platform.runLater(() -> populate(board));
            } catch (Exception e) {
                System.out.println("Tournament refresh failed: " + e.getMessage());
            }
        }, "tournament-reload").start();
    }

    private void populate(TournamentController.Board board) {
        refreshFixturesRow(board);
        ArrayList<TournamentModel> mine = board.byOrganizer(AppSession.getEmail());
        ArrayList<TournamentModel> all = board.tournaments;
        int open = 0;
        int capacity = 0;
        for (TournamentModel tournament : mine) {
            if ("OPEN".equals(board.effectiveStatus(tournament))) {
                open++;
            }
            capacity += tournament.getMaxTeams();
        }
        int teams = board.teamsAcross(mine);

        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(mine.size()), "Your tournaments", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(open), "Open for entry", PremiumUI.GREEN),
                PremiumUI.statCard(teams + " / " + capacity, "Teams registered / slots", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(all.size()), "On the network", PremiumUI.GOLD)
        );

        // Active first; finished / cancelled-and-over cups go to a compact history block underneath.
        ArrayList<TournamentModel> mineActive = new ArrayList<>();
        ArrayList<TournamentModel> minePast = new ArrayList<>();
        for (TournamentModel tournament : mine) {
            String eff = board.effectiveStatus(tournament);
            if ("PAST".equals(eff) || ("CANCELLED".equals(eff) && TournamentController.hasEnded(tournament))) {
                minePast.add(tournament);
            } else {
                mineActive.add(tournament);
            }
        }

        myBox.getChildren().clear();
        if (mine.isEmpty()) {
            myBox.getChildren().add(PremiumUI.subtitle("No tournaments yet — publish your first one from the form above."));
        } else {
            if (mineActive.isEmpty()) {
                myBox.getChildren().add(PremiumUI.subtitle("No active tournaments — your finished ones are listed under History."));
            }
            for (TournamentModel tournament : mineActive) {
                myBox.getChildren().add(myTournamentRow(tournament, board));
            }
            if (!minePast.isEmpty()) {
                Label hist = PremiumUI.small("History (" + minePast.size() + ") — ended or cancelled tournaments are discarded from the live lists automatically");
                hist.setWrapText(true);
                hist.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
                myBox.getChildren().add(hist);
                for (TournamentModel tournament : minePast) {
                    myBox.getChildren().add(historyRow(tournament, board));
                }
            }
        }

        communityBox.getChildren().clear();
        ArrayList<TournamentModel> active = TournamentController.activeTournaments(board);
        if (active.isEmpty()) {
            communityBox.getChildren().add(PremiumUI.subtitle(all.isEmpty()
                    ? "No tournaments on the network yet — be the first to organize one."
                    : "No upcoming tournaments on the network right now."));
        } else {
            int shown = 0;
            for (TournamentModel tournament : active) {
                if (shown >= 6) {
                    break;
                }
                communityBox.getChildren().add(communityRow(tournament, board));
                shown++;
            }
        }
    }

    /** One-line, muted row for a finished tournament (kept for the record; no actions). */
    private HBox historyRow(TournamentModel tournament, TournamentController.Board board) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle("-fx-background-color: #0d1117; -fx-border-color: #21262d; -fx-background-radius: 10px; -fx-border-radius: 10px;");
        String effective = board.effectiveStatus(tournament);
        int in = 0;
        for (com.sport.model.TournamentModel.TournamentRegistrationModel r : board.registrationsFor(tournament.getTournamentId())) {
            if ("CONFIRMED".equalsIgnoreCase(r.getStatus())) {
                in++;
            }
        }
        Label name = PremiumUI.small(tournament.getName() + " • " + tournament.getDate()
                + (tournament.getEndDate() == null ? "" : " - " + tournament.getEndDate()) + " • " + in + " team" + (in == 1 ? "" : "s") + " played");
        name.setWrapText(true);
        HBox.setHgrow(name, javafx.scene.layout.Priority.ALWAYS);
        Label badge = PremiumUI.badge("CANCELLED".equals(effective) ? "CANCELLED" : "COMPLETED", statusColor(effective));
        badge.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        row.getChildren().addAll(name, badge);
        return row;
    }

    /** Organizer edit: date, time, deadline, end date, team slots, prizes - everything else stays fixed. */
    private void openEditDialog(TournamentModel t, int teamsIn) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        AppTheme.own(dialog);
        dialog.setTitle("Edit tournament");
        dialog.setHeaderText(t.getName() + " (" + t.getTournamentId() + ")\n" + teamsIn + " team" + (teamsIn == 1 ? "" : "s")
                + " registered - captains are notified of every change.");
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 4, 4, 4));

        javafx.scene.control.DatePicker date = new javafx.scene.control.DatePicker(TournamentController.parseDate(t.getDate()));
        javafx.scene.control.DatePicker deadline = new javafx.scene.control.DatePicker(
                t.getRegistrationDeadline() == null ? null : TournamentController.parseDate(t.getRegistrationDeadline()));
        javafx.scene.control.DatePicker end = new javafx.scene.control.DatePicker(
                t.getEndDate() == null ? null : TournamentController.parseDate(t.getEndDate()));
        for (javafx.scene.control.DatePicker dp : new javafx.scene.control.DatePicker[]{date, deadline, end}) {
            dp.setMaxWidth(Double.MAX_VALUE);
            dp.setDayCellFactory(x -> new javafx.scene.control.DateCell() {
                @Override
                public void updateItem(java.time.LocalDate item, boolean empty) {
                    super.updateItem(item, empty);
                    setDisable(empty || item.isBefore(java.time.LocalDate.now()));
                }
            });
        }
        javafx.scene.control.ComboBox<String> slot = new javafx.scene.control.ComboBox<>();
        slot.getItems().addAll(SLOTS);
        if (t.getSlot() != null && !slot.getItems().contains(t.getSlot())) {
            slot.getItems().add(0, t.getSlot());
        }
        slot.setValue(t.getSlot());
        slot.setMaxWidth(Double.MAX_VALUE);
        javafx.scene.control.Spinner<Integer> teams = new javafx.scene.control.Spinner<>(Math.max(2, teamsIn), 256, t.getMaxTeams());
        teams.setEditable(true);
        teams.setMaxWidth(Double.MAX_VALUE);
        TextField prizes = new TextField(t.getPrizes() == null ? "" : t.getPrizes());
        styleField(prizes, "Prizes (optional)");

        int row = 0;
        grid.addRow(row++, PremiumUI.small("Tournament date"), date);
        grid.addRow(row++, PremiumUI.small("Start time"), slot);
        grid.addRow(row++, PremiumUI.small("Entries close on (blank = day before)"), deadline);
        grid.addRow(row++, PremiumUI.small("Ends on (blank = one day)"), end);
        grid.addRow(row++, PremiumUI.small("Team slots (min " + Math.max(2, teamsIn) + ")"), teams);
        grid.addRow(row++, PremiumUI.small("Prizes"), prizes);
        Label err = PremiumUI.small("");
        err.setWrapText(true);
        err.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        grid.add(err, 0, row, 2, 1);
        javafx.scene.layout.ColumnConstraints c1 = new javafx.scene.layout.ColumnConstraints();
        c1.setMinWidth(200);
        javafx.scene.layout.ColumnConstraints c2 = new javafx.scene.layout.ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        c2.setMinWidth(260);
        grid.getColumnConstraints().addAll(c1, c2);
        dialog.getDialogPane().setContent(grid);
        javafx.scene.control.ButtonType save = new javafx.scene.control.ButtonType("Save & notify captains", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, javafx.scene.control.ButtonType.CANCEL);
        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(save);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            Integer n = teams.getValue();
            TournamentController.Outcome<TournamentModel> r = TournamentController.editTournament(
                    t.getTournamentId(), AppSession.getEmail(),
                    date.getValue() == null ? "" : TournamentController.formatDate(date.getValue()),
                    slot.getValue(),
                    deadline.getValue() == null ? null : TournamentController.formatDate(deadline.getValue()),
                    end.getValue() == null ? null : TournamentController.formatDate(end.getValue()),
                    n == null ? t.getMaxTeams() : n, prizes.getText());
            if (!r.ok()) {
                err.setText(r.error);
                ev.consume(); // keep the dialog open
            }
        });
        dialog.showAndWait();
        reloadAsync();
    }

    public static String statusColor(String effective) {
        switch (effective) {
            case "OPEN": return "#3fb950";
            case "FULL": return "#d29922";
            case "LIVE": return "#58a6ff";
            case "CANCELLED": return "#f85149";
            default: return "#8b949e"; // CLOSED, PAST
        }
    }

    private VBox myTournamentRow(TournamentModel tournament, TournamentController.Board board) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(12));

        HBox line = new HBox(12);
        line.setAlignment(Pos.CENTER_LEFT);

        int in = board.teamsIn(tournament.getTournamentId());
        int left = board.seatsLeft(tournament);
        String effective = board.effectiveStatus(tournament);

        VBox info = new VBox(4);
        info.getChildren().addAll(
                PremiumUI.title(tournament.getName(), 15),
                PremiumUI.small(tournament.getSport() + " • " + tournament.getFormat() + " • " + tournament.getVenue()),
                PremiumUI.small(tournament.getDate() + (tournament.getEndDate() == null ? "" : " - " + tournament.getEndDate()) + " • " + tournament.getSlot()
                        + " • Entry " + tournament.getEntryFee()
                        + " • " + in + " of " + tournament.getMaxTeams() + " teams in"
                        + (left > 0 ? " (" + left + " open)" : " (full)")),
                PremiumUI.small("\u23F3 " + TournamentController.registrationWindowLabel(tournament))
        );
        if (tournament.getPrizes() != null && !tournament.getPrizes().isEmpty()) {
            info.getChildren().add(PremiumUI.small("🏆 " + tournament.getPrizes()));
        }

        // Live roster - the actual teams that registered (with payment state).
        ArrayList<com.sport.model.TournamentModel.TournamentRegistrationModel> regs =
                board.registrationsFor(tournament.getTournamentId());
        if (!regs.isEmpty()) {
            FlowPane roster = new FlowPane(6, 6);
            for (com.sport.model.TournamentModel.TournamentRegistrationModel r : regs) {
                String st = r.getStatus() == null ? "" : r.getStatus().toUpperCase();
                if (st.equals("EXPIRED")) {
                    continue; // released holds are not part of the line-up
                }
                String color = st.equals("CONFIRMED") ? "#3fb950" : st.equals("PENDING_PAYMENT") ? "#d29922" : "#8b949e";
                String hold = st.equals("PENDING_PAYMENT") ? TournamentController.holdLabel(r) : "";
                String text = r.getTeamName() + (st.equals("CONFIRMED") ? "" : " • " + st.replace('_', ' ') + (hold.isEmpty() ? "" : " • " + hold));
                roster.getChildren().add(PremiumUI.badge(text, color));
            }
            info.getChildren().add(roster);
        }
        // The draw (built automatically when entries close) with result entry for the organizer.
        if (!"OPEN".equals(effective) && !"FULL".equals(effective)) {
            info.getChildren().add(FixturePanel.build(tournament, AppSession.getEmail(), null, this::reloadAsync));
        } else {
            Label pending = PremiumUI.small("\uD83D\uDCCB " + FixturePanel.pendingLine(tournament, effective));
            pending.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
            pending.setWrapText(true);
            info.getChildren().add(pending);
        }

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.getChildren().add(PremiumUI.badge(effective + " • " + tournament.getTournamentId(), statusColor(effective)));

        String stored = tournament.getStatus() == null ? "OPEN" : tournament.getStatus().toUpperCase();
        if (!"CANCELLED".equals(stored) && !"PAST".equals(effective) && !"LIVE".equals(effective)) {
            if ("CLOSED".equals(stored) && !TournamentController.registrationWindowPassed(tournament)) {
                Button reopen = PremiumUI.ghostButton("Reopen Entry");
                reopen.setOnAction(e -> {
                    TournamentController.reopenRegistration(tournament.getTournamentId(), AppSession.getEmail());
                    reloadAsync();
                });
                right.getChildren().add(reopen);
            } else if ("CLOSED".equals(stored) || TournamentController.registrationWindowPassed(tournament)) {
                Label auto = PremiumUI.small("Entries closed by deadline");
                auto.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
                right.getChildren().add(auto);
            } else {
                Button close = PremiumUI.ghostButton("Close Entry");
                close.setOnAction(e -> {
                    TournamentController.closeRegistration(tournament.getTournamentId());
                    reloadAsync();
                });
                right.getChildren().add(close);
            }
            if (TournamentController.isEditable(tournament)) {
                Button edit = PremiumUI.ghostButton("Edit Schedule");
                edit.setOnAction(e -> openEditDialog(tournament, in));
                right.getChildren().add(edit);
            }
            Button cancel = PremiumUI.ghostButton("Cancel Tournament");
            cancel.setStyle(cancel.getStyle() + "-fx-text-fill: #f85149;");
            cancel.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                AppTheme.own(confirm);
                confirm.setTitle("Cancel tournament");
                confirm.setHeaderText("Cancel " + tournament.getName() + "?");
                confirm.setContentText(in + " registered team" + (in == 1 ? "" : "s") + " will be withdrawn and notified"
                        + (TournamentController.feeRupees(tournament.getEntryFee()) > 0 ? "; paid entry fees are marked for refund." : ".")
                        + "\nThis cannot be undone.");
                java.util.Optional<javafx.scene.control.ButtonType> answer = confirm.showAndWait();
                if (answer.isPresent() && answer.get() == javafx.scene.control.ButtonType.OK) {
                    TournamentController.cancelTournament(tournament.getTournamentId(), AppSession.getEmail());
                    reloadAsync();
                }
            });
            right.getChildren().add(cancel);
        }

        line.getChildren().addAll(info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    private VBox communityRow(TournamentModel tournament, TournamentController.Board board) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(10));

        HBox line = new HBox(10);
        line.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(3);
        boolean own = tournament.getOrganizerEmail() != null
                && tournament.getOrganizerEmail().equalsIgnoreCase(AppSession.getEmail());
        String suffix = own ? "  (you)" : "";
        String effective = board.effectiveStatus(tournament);
        int left = board.seatsLeft(tournament);

        Label name = PremiumUI.title(tournament.getName() + suffix, 14);
        name.setWrapText(true);
        Label who = PremiumUI.small("By " + tournament.getOrganizerName() + " • " + tournament.getVenue());
        who.setWrapText(true);
        Label when = PremiumUI.small(tournament.getDate() + " • " + (effective.equals("OPEN")
                ? left + " of " + tournament.getMaxTeams() + " team slots open • Entry " + tournament.getEntryFee()
                : effective.charAt(0) + effective.substring(1).toLowerCase() + " • "
                + board.teamsIn(tournament.getTournamentId()) + " team(s) registered"));
        when.setWrapText(true);
        info.getChildren().addAll(name, who, when);
        HBox.setHgrow(info, Priority.ALWAYS);

        String organizerRole = tournament.getOrganizerRole() == null ? "PLAYER" : tournament.getOrganizerRole();
        String roleColor = "PARTNER".equalsIgnoreCase(organizerRole) ? "#d29922"
                : ("COACH".equalsIgnoreCase(organizerRole) ? "#a371f7" : "#58a6ff");

        // badges on their own row so narrow console columns never squeeze the text into a tall sliver
        HBox badges = new HBox(6, PremiumUI.badge(organizerRole, roleColor), PremiumUI.badge(effective, statusColor(effective)));
        badges.setAlignment(Pos.CENTER_LEFT);
        line.getChildren().add(info);
        row.getChildren().addAll(line, badges);
        return row;
    }
}
