package com.sport.view.Homepage;

import com.sport.controller.TournamentController.TournamentController;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.view.PlayerView.SupportView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import com.sport.view.Shared.TournamentOrganizerView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class TournamentsView implements Runnable {

    private final HBox statsBox = new HBox(16);
    private final FlowPane filterChips = new FlowPane(8, 8);
    private VBox listBox;

    private ArrayList<TournamentModel> allCache = new ArrayList<>();
    private TournamentController.Board board = TournamentController.board();
    private String filterSport = "All";
    private final VBox myEntriesBox = new VBox(10);
    private final Label liveStatus = PremiumUI.small("");
    private javafx.animation.Timeline livePoll;
    private String lastFingerprint;

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        listBox = new VBox(12);

        page.getChildren().add(headerRow());
        page.getChildren().add(hero());
        page.getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        VBox listCard = PremiumUI.card();
        HBox listHeader = PremiumUI.sectionHeader("Tournaments on the network", "Refresh →", this::loadAsync);
        liveStatus.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        listHeader.getChildren().add(1, liveStatus);
        listCard.getChildren().addAll(
                listHeader,
                filterChips,
                listBox);
        left.getChildren().add(listCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(myEntriesCard(), organizeCard(), howItWorksCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new TournamentsView().run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - Tournaments");

        loadAsync();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        row.getChildren().addAll(back, PremiumUI.spacer(),
                PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName().toUpperCase(), "#58a6ff"));
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("TOURNAMENTS", "#58a6ff"),
                PremiumUI.badge("LIVE FROM ALL CONSOLES", PremiumUI.GREEN),
                PremiumUI.badge("PLAYERS • COACHES • PARTNERS", "#d29922")
        );

        hero.getChildren().addAll(
                badges,
                PremiumUI.title("The competition never stops", 32),
                PremiumUI.subtitle(
                        "Every cup published on SportSync — by players, coaches or venue partners — lands here the moment it goes live. Register your team and track entry status."
                )
        );
        return hero;
    }

    private VBox organizeCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Host Your Own Cup", 20);
        Label desc = PremiumUI.subtitle(
                "Squad up and organize a tournament for the whole network — pick a venue, set the rules, publish in minutes."
        );

        Button open = PremiumUI.primaryButton("🏆 Organize Tournament");
        open.setMaxWidth(Double.MAX_VALUE);
        open.setOnAction(e -> new TournamentOrganizerView("PLAYER").run());

        card.getChildren().addAll(title, desc, open);
        return card;
    }

    private VBox howItWorksCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("How It Works", 20);

        HBox r1 = stepRow("1", "Organizers publish cups from their consoles");
        HBox r2 = stepRow("2", "You register your team and pay the entry fee");
        HBox r3 = stepRow("3", "Fixtures publish once entry closes");

        card.getChildren().addAll(title, r1, r2, r3);
        return card;
    }

    private HBox stepRow(String step, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));

        Label num = new Label(step);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(24, 24);
        num.setStyle("-fx-background-color: #58a6ff; -fx-text-fill: white;"
                + " -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 12px;");

        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(num, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button explore = actionButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        Button coaches = actionButton("Find Coaches");
        coaches.setOnAction(e -> new CoachesView().run());
        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button help = actionButton("Help & Support");
        help.setOnAction(e -> new SupportView().run());

        card.getChildren().addAll(title, explore, coaches, bookings, help);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void loadAsync() {
        new Thread(() -> {
            try {
                TournamentController.Board fresh = TournamentController.board();
                Platform.runLater(() -> {
                    board = fresh;
                    populate(fresh.tournaments);
                    renderMyEntries();
                });
            } catch (Exception e) {
                System.out.println("Tournaments load failed: " + e.getMessage());
            }
        }, "tournaments-load").start();
        if (livePoll == null) {
            startLivePolling();
        }
    }

    /** Auto-refresh: rebuild only when tournaments/registrations actually changed (any console, any login). */
    private void startLivePolling() {
        int seconds = Math.max(1, Integer.getInteger("sportsync.live.seconds", 5));
        livePoll = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(seconds), e -> {
            if (listBox.getScene() == null) {
                livePoll.stop();
                return;
            }
            new Thread(() -> {
                String fp;
                try {
                    fp = fingerprint(TournamentController.board());
                } catch (Exception ex) {
                    return;
                }
                Platform.runLater(() -> {
                    if (lastFingerprint != null && !lastFingerprint.equals(fp)) {
                        loadAsync();
                        liveStatus.setText("live \u2022 updated " + java.time.LocalTime.now()
                                .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm:ss a")));
                        liveStatus.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 11px;");
                    }
                    lastFingerprint = fp;
                });
            }, "tournaments-live").start();
        }));
        livePoll.setCycleCount(javafx.animation.Animation.INDEFINITE);
        livePoll.play();
    }

    private static String fingerprint(TournamentController.Board b) {
        StringBuilder sb = new StringBuilder();
        sb.append(java.time.LocalDate.now()).append('|'); // a new day can close entries / finish events on its own
        sb.append(System.currentTimeMillis() / 60000L).append('|'); // seat-hold countdowns tick once a minute
        for (TournamentModel t : b.tournaments) {
            sb.append(t.getTournamentId()).append(':').append(t.getStatus()).append(':').append(t.getMaxTeams()).append(';');
        }
        sb.append('|');
        for (com.sport.model.TournamentModel.TournamentRegistrationModel r : b.registrations) {
            sb.append(r.getRegistrationId()).append(':').append(r.getStatus()).append(';');
        }
        return sb.toString();
    }

    private VBox myEntriesCard() {
        VBox card = PremiumUI.card();
        card.getChildren().addAll(PremiumUI.title("My team entries", 20), myEntriesBox);
        renderMyEntries();
        return card;
    }

    private void renderMyEntries() {
        myEntriesBox.getChildren().clear();
        ArrayList<com.sport.model.TournamentModel.TournamentRegistrationModel> mine = board.by(AppSession.getEmail());
        if (mine.isEmpty()) {
            myEntriesBox.getChildren().add(PremiumUI.small("You haven't registered a team yet. Pick a tournament and hit Register Team."));
            return;
        }
        for (com.sport.model.TournamentModel.TournamentRegistrationModel r : mine) {
            VBox row = new VBox(4);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10px; -fx-border-radius: 10px;");
            String st = r.getStatus() == null ? "" : r.getStatus().toUpperCase();
            String color = st.equals("CONFIRMED") ? "#3fb950" : st.equals("PENDING_PAYMENT") ? "#d29922" : "#8b949e";
            TournamentModel t = board.get(r.getTournamentId());
            Label name = PremiumUI.title(r.getTeamName() + " • " + r.getTournamentName(), 13);
            name.setWrapText(true);
            Label meta = PremiumUI.small((t == null ? "" : t.getDate() + " • " + t.getVenue() + " • ")
                    + "Entry " + r.getEntryFee() + " • " + r.getRegistrationId());
            meta.setWrapText(true);
            FlowPane bottom = new FlowPane(8, 8); // wraps instead of squeezing buttons into "..."
            bottom.setAlignment(Pos.CENTER_LEFT);
            bottom.getChildren().add(PremiumUI.badge(st.equals("EXPIRED") ? "RELEASED (UNPAID)" : st.replace('_', ' '), color));
            if (st.equals("PENDING_PAYMENT")) {
                Label hold = PremiumUI.small("\u23F3 " + TournamentController.holdLabel(r) + " - pay to keep the seat");
                hold.setStyle("-fx-text-fill: #d29922; -fx-font-size: 11px;");
                bottom.getChildren().add(hold);
            }
            if (st.equals("PENDING_PAYMENT") && r.getBookingId() != null) {
                Button pay = PremiumUI.primaryButton("Pay entry fee");
                pay.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                pay.setOnAction(e -> {
                    com.sport.model.PlayerModel.BookingModel b =
                            com.sport.controller.PlayerController.BookingController.getBookingById(r.getBookingId());
                    if (b != null) {
                        new PaymentView(b).run();
                    }
                });
                bottom.getChildren().add(pay);
            }
            if (st.equals("CONFIRMED") || st.equals("PENDING_PAYMENT")) {
                Button withdraw = PremiumUI.ghostButton("Withdraw");
                withdraw.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                withdraw.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    com.sport.view.Shared.AppTheme.own(confirm);
                    confirm.setTitle("Withdraw team");
                    confirm.setHeaderText("Withdraw " + r.getTeamName() + " from " + r.getTournamentName() + "?");
                    confirm.setContentText(st.equals("CONFIRMED") && TournamentController.feeRupees(r.getEntryFee()) > 0
                            ? "Your seat is released and the entry fee is marked for refund." : "Your seat is released for another team.");
                    java.util.Optional<javafx.scene.control.ButtonType> a = confirm.showAndWait();
                    if (a.isPresent() && a.get() == javafx.scene.control.ButtonType.OK) {
                        TournamentController.withdraw(r.getRegistrationId(), AppSession.getEmail());
                        loadAsync();
                    }
                });
                bottom.getChildren().add(withdraw);
            }
            row.getChildren().addAll(name, meta, bottom);
            // The draw: every match of this team, highlighted, once entries close.
            if (t != null && st.equals("CONFIRMED")) {
                String eff = board.effectiveStatus(t);
                if (!"OPEN".equals(eff) && !"FULL".equals(eff)) {
                    row.getChildren().add(com.sport.view.Shared.FixturePanel.build(t, null, AppSession.getEmail(), null));
                } else {
                    Label pending = PremiumUI.small("\uD83D\uDCCB " + com.sport.view.Shared.FixturePanel.pendingLine(t, eff));
                    pending.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
                    pending.setWrapText(true);
                    row.getChildren().add(pending);
                }
            }
            myEntriesBox.getChildren().add(row);
        }
    }

    private void populate(ArrayList<TournamentModel> tournaments) {
        allCache = tournaments == null ? new ArrayList<>() : tournaments;

        int open = 0;
        int sports = 0;
        ArrayList<String> seenSports = new ArrayList<>();
        ArrayList<String> seenOrganizers = new ArrayList<>();
        int organizers = 0;

        for (TournamentModel tournament : allCache) {
            if ("OPEN".equals(board.effectiveStatus(tournament))) {
                open++;
            }
            if (tournament.getSport() != null && !seenSports.contains(tournament.getSport())) {
                seenSports.add(tournament.getSport());
                sports++;
            }
            if (tournament.getOrganizerEmail() != null && !seenOrganizers.contains(tournament.getOrganizerEmail())) {
                seenOrganizers.add(tournament.getOrganizerEmail());
                organizers++;
            }
        }

        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(allCache.size()), "Tournaments", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(open), "Open for entry", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(sports), "Sports represented", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(organizers), "Organizers", PremiumUI.GOLD)
        );

        buildFilterChips(seenSports);
        renderList();
    }

    private void buildFilterChips(ArrayList<String> sports) {
        ToggleGroup group = new ToggleGroup();
        filterChips.getChildren().clear();

        ArrayList<String> options = new ArrayList<>();
        options.add("All");
        options.addAll(sports);

        for (int i = 0; i < options.size(); i++) {
            String text = options.get(i);
            ToggleButton chip = new ToggleButton(text);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
            }

            chip.setOnAction(e -> {
                filterSport = text;
                for (javafx.scene.Node node : filterChips.getChildren()) {
                    if (node instanceof ToggleButton) {
                        styleChip((ToggleButton) node, node == chip);
                    }
                }
                renderList();
            });

            filterChips.getChildren().add(chip);
        }
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        if (selected) {
            chip.setStyle("-fx-background-color: #1f6feb; -fx-text-fill: white;"
                    + " -fx-background-radius: 14; -fx-padding: 7 14 7 14; -fx-font-size: 12px; -fx-font-weight: bold;");
        } else {
            chip.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                    + " -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14;"
                    + " -fx-padding: 7 14 7 14; -fx-font-size: 12px;");
        }
    }

    private void renderList() {
        listBox.getChildren().clear();

        ArrayList<TournamentModel> visible = new ArrayList<>();
        ArrayList<TournamentModel> history = new ArrayList<>();
        for (TournamentModel tournament : allCache) {
            if (!("All".equals(filterSport)
                    || (tournament.getSport() != null && tournament.getSport().equalsIgnoreCase(filterSport)))) {
                continue;
            }
            String eff = board.effectiveStatus(tournament);
            boolean over = "PAST".equals(eff) || ("CANCELLED".equals(eff) && TournamentController.hasEnded(tournament));
            if (over) {
                // finished tournaments are discarded from the live list; a player still sees the ones they played
                if (board.mine(tournament.getTournamentId(), AppSession.getEmail()) != null) {
                    history.add(tournament);
                }
            } else {
                visible.add(tournament);
            }
        }

        if (visible.isEmpty()) {
            listBox.getChildren().add(PremiumUI.subtitle(
                    allCache.isEmpty()
                            ? "No tournaments on the network yet — organize the first one from the panel on the right."
                            : "No upcoming " + ("All".equals(filterSport) ? "" : filterSport + " ") + "tournaments right now — check back soon or organize one."));
        }

        for (TournamentModel tournament : visible) {
            listBox.getChildren().add(tournamentRow(tournament));
        }
        if (!history.isEmpty()) {
            Label hist = PremiumUI.small("Your past tournaments (" + history.size() + ")");
            hist.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
            listBox.getChildren().add(hist);
            for (TournamentModel tournament : history) {
                listBox.getChildren().add(tournamentRow(tournament));
            }
        }
    }

    private VBox tournamentRow(TournamentModel tournament) {
        VBox row = PremiumUI.card();
        row.setPadding(new Insets(14));

        HBox line = new HBox(14);
        line.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(sportIcon(tournament.getSport()));
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(48, 48);
        icon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        icon.setStyle("-fx-background-color: #21262d; -fx-background-radius: 14px;");

        VBox info = new VBox(5);
        Label name = PremiumUI.title(tournament.getName(), 17);
        Label meta = PremiumUI.small(tournament.getSport() + " • " + tournament.getFormat()
                + " • " + tournament.getVenue());
        int in = board.teamsIn(tournament.getTournamentId());
        int left = board.seatsLeft(tournament);
        Label when = PremiumUI.small("📅 " + tournament.getDate() + (tournament.getEndDate() == null ? "" : " - " + tournament.getEndDate()) + " • " + tournament.getSlot()
                + " • " + in + " of " + tournament.getMaxTeams() + " teams in"
                + (left > 0 ? " • " + left + " slot" + (left == 1 ? "" : "s") + " left" : " • FULL")
                + " • Entry " + tournament.getEntryFee());
        info.getChildren().addAll(name, meta, when);
        String window = TournamentController.registrationWindowLabel(tournament);
        String eff = board.effectiveStatus(tournament);
        if (!window.isEmpty() && !"PAST".equals(eff) && !"CANCELLED".equals(eff)) {
            Label win = PremiumUI.small("\u23F3 " + ("LIVE".equals(eff) ? "Under way now" : window));
            long days = TournamentController.daysUntilClose(tournament);
            win.setStyle("-fx-text-fill: " + ("OPEN".equals(eff) && days >= 0 && days <= 1 ? "#d29922" : "#8b949e") + "; -fx-font-size: 12px;");
            info.getChildren().add(win);
        }

        if (tournament.getPrizes() != null && !tournament.getPrizes().isEmpty()) {
            info.getChildren().add(PremiumUI.small("🏆 " + tournament.getPrizes()));
        }

        String organizerRole = tournament.getOrganizerRole() == null ? "PLAYER" : tournament.getOrganizerRole();
        String roleColor = "PARTNER".equalsIgnoreCase(organizerRole) ? "#d29922"
                : ("COACH".equalsIgnoreCase(organizerRole) ? "#a371f7" : "#58a6ff");
        Label byName = PremiumUI.small("By " + tournament.getOrganizerName());
        info.getChildren().add(byName);

        VBox right = new VBox(8);
        right.setAlignment(Pos.CENTER_RIGHT);

        String status = board.effectiveStatus(tournament);
        right.getChildren().add(PremiumUI.badge(status + " • " + tournament.getTournamentId(),
                TournamentOrganizerView.statusColor(status)));
        right.getChildren().add(PremiumUI.badge(organizerRole, roleColor));

        String blocker = board.blocker(tournament, AppSession.getEmail());
        com.sport.model.TournamentModel.TournamentRegistrationModel mine =
                board.mine(tournament.getTournamentId(), AppSession.getEmail());
        if (blocker == null) {
            Button register = PremiumUI.primaryButton("Register Team");
            register.setOnAction(e -> openRegisterDialog(tournament));
            right.getChildren().add(register);
        } else if (mine != null) {
            Label you = PremiumUI.small("✓ " + mine.getTeamName() + " • " + mine.getStatus().replace('_', ' '));
            you.setWrapText(true);
            you.setMaxWidth(190);
            you.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
            you.setStyle("-fx-text-fill: " + ("CONFIRMED".equalsIgnoreCase(mine.getStatus()) ? "#3fb950" : "#d29922") + "; -fx-font-size: 12px; -fx-font-weight: bold;");
            right.getChildren().add(you);
        } else {
            Label why = PremiumUI.small(blocker);
            why.setWrapText(true);
            why.setMaxWidth(190);
            why.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
            right.getChildren().add(why);
        }

        line.getChildren().addAll(icon, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
    }

    /** Team-name + squad-size dialog; free cups confirm instantly, paid ones go to the secure checkout. */
    private void openRegisterDialog(TournamentModel tournament) {
        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog = new javafx.scene.control.Dialog<>();
        com.sport.view.Shared.AppTheme.own(dialog);
        dialog.setTitle("Register a team");
        int fee = TournamentController.feeRupees(tournament.getEntryFee());
        dialog.setHeaderText(tournament.getName() + "\n" + tournament.getDate() + " • " + tournament.getSlot() + " • " + tournament.getVenue()
                + "\nEntry " + (fee > 0 ? "\u20B9" + fee + " per team (paid at secure checkout - the seat is held for "
                + (TournamentController.ENTRY_HOLD_MS / 60000L) + " minutes)" : "free"));
        javafx.scene.control.ButtonType go = new javafx.scene.control.ButtonType(
                fee > 0 ? "Register & pay \u20B9" + fee : "Register team", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(go, javafx.scene.control.ButtonType.CANCEL);

        javafx.scene.control.TextField team = new javafx.scene.control.TextField();
        team.setPromptText("Team name");
        javafx.scene.control.Spinner<Integer> size = new javafx.scene.control.Spinner<>(1, 30, 6);
        size.setEditable(true);
        Label err = PremiumUI.small("");
        err.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        err.setWrapText(true);
        VBox box = new VBox(10, PremiumUI.small("Team name"), team, PremiumUI.small("Players in the squad"), size, err);
        box.setPadding(new Insets(10, 0, 0, 0));
        dialog.getDialogPane().setContent(box);

        javafx.scene.Node goButton = dialog.getDialogPane().lookupButton(go);
        goButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            TournamentController.Outcome<com.sport.model.TournamentModel.TournamentRegistrationModel> r =
                    TournamentController.registerTeam(tournament.getTournamentId(), team.getText(),
                            size.getValue() == null ? 0 : size.getValue(), AppSession.getDisplayName(), AppSession.getEmail());
            if (!r.ok()) {
                err.setText(r.error);
                ev.consume(); // keep the dialog open with the reason
                return;
            }
            dialog.getDialogPane().getProperties().put("registration", r.value);
        });
        dialog.showAndWait();

        Object done = dialog.getDialogPane().getProperties().get("registration");
        if (!(done instanceof com.sport.model.TournamentModel.TournamentRegistrationModel)) {
            return;
        }
        com.sport.model.TournamentModel.TournamentRegistrationModel reg =
                (com.sport.model.TournamentModel.TournamentRegistrationModel) done;
        if (reg.getBookingId() != null) {
            com.sport.model.PlayerModel.BookingModel b =
                    com.sport.controller.PlayerController.BookingController.getBookingById(reg.getBookingId());
            if (b != null) {
                new PaymentView(b).run(); // secure checkout -> confirmPayment -> team pass
                return;
            }
        }
        loadAsync();
        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        com.sport.view.Shared.AppTheme.own(ok);
        ok.setTitle("Team registered");
        ok.setHeaderText(reg.getTeamName() + " is in!");
        ok.setContentText("Entry id " + reg.getRegistrationId() + " for " + tournament.getName()
                + ".\nThe organizer has been notified; you'll find the entry under My team entries.");
        ok.showAndWait();
    }

    private String sportIcon(String sport) {
        String lower = sport == null ? "" : sport.toLowerCase();
        if (lower.contains("cricket")) {
            return "🏏";
        }
        if (lower.contains("football")) {
            return "⚽";
        }
        if (lower.contains("badminton")) {
            return "🏸";
        }
        return "🏆";
    }
}
