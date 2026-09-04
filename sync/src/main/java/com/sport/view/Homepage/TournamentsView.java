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
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TextInputDialog;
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
    private String filterSport = "All";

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
        left.setPrefWidth(770);
        VBox listCard = PremiumUI.card();
        listCard.getChildren().addAll(
                PremiumUI.title("Tournaments on the network", 20),
                filterChips,
                listBox);
        left.getChildren().add(listCard);

        VBox right = new VBox(20);
        right.setPrefWidth(390);
        right.getChildren().addAll(organizeCard(), howItWorksCard(), quickActionsCard());

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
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
                ArrayList<TournamentModel> tournaments = TournamentController.getAllTournaments();
                Platform.runLater(() -> populate(tournaments));
            } catch (Exception e) {
                System.out.println("Tournaments load failed: " + e.getMessage());
            }
        }).start();
    }

    private void populate(ArrayList<TournamentModel> tournaments) {
        allCache = tournaments == null ? new ArrayList<>() : tournaments;

        int open = 0;
        int sports = 0;
        ArrayList<String> seenSports = new ArrayList<>();
        ArrayList<String> seenOrganizers = new ArrayList<>();
        int organizers = 0;

        for (TournamentModel tournament : allCache) {
            if ("OPEN".equalsIgnoreCase(tournament.getStatus())) {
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
        for (TournamentModel tournament : allCache) {
            if ("All".equals(filterSport)
                    || (tournament.getSport() != null && tournament.getSport().equalsIgnoreCase(filterSport))) {
                visible.add(tournament);
            }
        }

        if (visible.isEmpty()) {
            listBox.getChildren().add(PremiumUI.subtitle(
                    allCache.isEmpty()
                            ? "No tournaments on the network yet — organize the first one from the panel on the right."
                            : "No " + filterSport + " tournaments right now — check another sport."));
            return;
        }

        for (TournamentModel tournament : visible) {
            listBox.getChildren().add(tournamentRow(tournament));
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
        Label when = PremiumUI.small("📅 " + tournament.getDate() + " • " + tournament.getSlot()
                + " • " + tournament.getMaxTeams() + " teams • Entry " + tournament.getEntryFee());
        info.getChildren().addAll(name, meta, when);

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

        String status = tournament.getStatus() == null ? "OPEN" : tournament.getStatus();
        boolean isOpen = "OPEN".equalsIgnoreCase(status);
        right.getChildren().add(PremiumUI.badge(status + " • " + tournament.getTournamentId(),
                isOpen ? "#3fb950" : "#8b949e"));
        right.getChildren().add(PremiumUI.badge(organizerRole, roleColor));

        // ---- Live registration state (real, persisted) ----
        int registered = TournamentController.registeredCount(tournament.getTournamentId());
        int maxTeams = tournament.getMaxTeams();
        boolean full = maxTeams > 0 && registered >= maxTeams;
        boolean already = TournamentController.hasPlayerRegistered(
                tournament.getTournamentId(), AppSession.getEmail(), AppSession.getDisplayName());

        String countLabel = (maxTeams > 0) ? (registered + " / " + maxTeams + " teams") : (registered + " teams");
        right.getChildren().add(PremiumUI.badge(countLabel, full ? "#8b949e" : "#2ea043"));

        if (isOpen) {
            if (already) {
                Button done = PremiumUI.ghostButton("✓ You're registered");
                done.setDisable(true);
                right.getChildren().add(done);
            } else if (full) {
                Button fullBtn = PremiumUI.ghostButton("Registration full");
                fullBtn.setDisable(true);
                right.getChildren().add(fullBtn);
            } else {
                int entryFee = TournamentController.entryFeeAmount(tournament.getEntryFee());
                String regLabel = entryFee > 0
                        ? "Register & Pay " + "₹" + entryFee
                        : "Register Team";
                Button register = PremiumUI.primaryButton(regLabel);
register.setOnAction(e -> {
                    String defaultTeam = AppSession.getDisplayName() == null || AppSession.getDisplayName().isEmpty()
                            ? "My Team" : AppSession.getDisplayName().trim() + "'s Team";
                    TextInputDialog dialog = new TextInputDialog(defaultTeam);
                    dialog.setTitle("Register your team");
                    dialog.setHeaderText(tournament.getName());
                    dialog.setContentText("Team / captain name:");
                    String teamName = dialog.showAndWait().orElse(null);
                    if (teamName == null) {
                        return; // cancelled
                    }

                    // Validate eligibility BEFORE taking money.
                    String eligibility = TournamentController.registrationEligibility(
                            tournament.getTournamentId(), AppSession.getEmail(), AppSession.getDisplayName());
                    if (!"OK".equals(eligibility)) {
                        Alert blocked = new Alert(Alert.AlertType.WARNING);
                        blocked.setTitle("Registration not completed");
                        blocked.setHeaderText(tournament.getName());
                        String m = "ALREADY".equals(eligibility) ? "You have already registered a team for this tournament."
                                : "FULL".equals(eligibility) ? "Sorry, all " + maxTeams + " team slots are taken."
                                : "CLOSED".equals(eligibility) ? "Registration for this tournament is closed."
                                : "This tournament could not be found. It may have been removed.";
                        blocked.setContentText(m);
                        blocked.showAndWait();
                        new TournamentsView().run();
                        return;
                    }

                    int fee = TournamentController.entryFeeAmount(tournament.getEntryFee());
                    if (fee <= 0) {
                        // Free tournament: register immediately (persisted).
                        String result = TournamentController.registerTeam(
                                tournament.getTournamentId(), teamName,
                                AppSession.getDisplayName(), AppSession.getEmail());
                        Alert alert;
                        if ("OK".equals(result)) {
                            alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("Team registered");
                            alert.setHeaderText(tournament.getName());
                            alert.setContentText("Your team is officially in for " + tournament.getTournamentId() + "!\n\n"
                                    + "Entry: " + tournament.getEntryFee() + "\n"
                                    + "Organizer: " + tournament.getOrganizerName() + "\n\n"
                                    + "Fixtures will be published once registration closes.");
                        } else {
                            alert = new Alert(Alert.AlertType.WARNING);
                            alert.setTitle("Registration not completed");
                            alert.setHeaderText(tournament.getName());
                            alert.setContentText("Could not complete registration. Please try again.");
                        }
                        alert.showAndWait();
                        new TournamentsView().run(); // refresh counts live
                    } else {
                        // Paid tournament: collect the entry fee securely. The team is
                        // finalized only after successful payment (PaymentView hook).
                        new PaymentView(
                                "Tournament Entry • " + tournament.getName(),
                                tournament.getSport() + " Tournament • Team Registration",
                                tournament.getDate(),
                                tournament.getSlot(),
                                1,
                                1,
                                fee,
                                "TOURNAMENT_ENTRY|" + tournament.getTournamentId() + "|" + teamName
                        ).run();
                    }
                });
                right.getChildren().add(register);
            }
        }

        line.getChildren().addAll(icon, info, PremiumUI.spacer(), right);
        row.getChildren().add(line);
        return row;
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
