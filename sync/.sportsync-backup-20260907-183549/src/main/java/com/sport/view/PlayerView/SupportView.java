package com.sport.view.PlayerView;

import com.sport.controller.SupportController.SupportController;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.Homepage.BookingsView;
import com.sport.view.Homepage.ExploreView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.Homepage.NotificationCenterView;
import com.sport.view.Homepage.TournamentsView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class SupportView implements Runnable {

    private static final String PLAYER_ACCENT = "#58a6ff";

    private static final String[] CATEGORIES = {
            "Booking issue", "Payment issue", "Login trouble",
            "Coach / venue problem", "App bug", "Other"};

    private static final String[][] PLAYER_FAQ = {
            {"Where is my booking pass?", "Open My Bookings — every confirmed booking shows a digital pass with its booking ID, ready at venue check-in."},
            {"Paid but booking still pending?", "Payments normally confirm in seconds. If not, raise a 'Payment issue' ticket — we reconcile it with the venue."},
            {"Can I cancel a booking?", "Free cancellation up to 12 hours before the slot. Late cancellations follow the venue's policy shown at checkout."},
            {"How do I book a coach?", "Browse Coaches, pick a profile and grab an open slot from their weekly availability — sessions appear in My Bookings."}
    };

    private String selectedCategory = CATEGORIES[0];
    private final TextArea messageArea = new TextArea();
    private final HBox statsBox = new HBox(16);
    private VBox ticketsBox;

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        System.out.println("SupportView opened for " + AppSession.getEmail());

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 40, 40, 40));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        statsBox.getChildren().addAll(
                PremiumUI.statCard("—", "Your requests", PremiumUI.BLUE),
                PremiumUI.statCard("—", "Open", "#d29922"),
                PremiumUI.statCard("—", "Resolved", "#3fb950"),
                PremiumUI.statCard("≈ 4h", "Avg first response", PremiumUI.GOLD)
        );

        ticketsBox = PremiumUI.card();
        ticketsBox.getChildren().add(PremiumUI.title("Your recent requests", 18));

        page.getChildren().add(headerRow());
        page.getChildren().add(hero());
        page.getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(formCard(), ticketsBox);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(faqCard(), howItWorksCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        page.getChildren().add(body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new SupportView().run(), false);
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(page));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
        Homepage.mystage.setTitle("SportSync - Help & Support");

        refreshTicketsAsync();
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        Label session = PremiumUI.badge("PLAYER SESSION • " + AppSession.getDisplayName().toUpperCase(), PLAYER_ACCENT);

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("HELP & SUPPORT", PLAYER_ACCENT),
                PremiumUI.badge("ADMIN-BACKED TICKET QUEUE", PremiumUI.BLUE),
                PremiumUI.badge("TRACKED BY TICKET ID", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Facing a problem? We are on it.", 32);
        Label subtitle = PremiumUI.subtitle(
                "Pick a problem type, describe it in one line and submit. Your ticket goes straight to the SportSync admin console — track it right here."
        );

        hero.getChildren().addAll(badges, title, subtitle);
        return hero;
    }

    private VBox formCard() {
        VBox card = PremiumUI.card();

        card.getChildren().add(PremiumUI.title("Raise a support request", 20));
        card.getChildren().add(PremiumUI.small("1. Select your problem (tap one)"));
        card.getChildren().add(categoryChips());
        card.getChildren().add(PremiumUI.small("2. Describe your problem"));

        messageArea.setPromptText("Example: I booked Turf Arena Baner for Saturday 6 PM but the confirmation never showed up in My Bookings...");
        messageArea.setWrapText(true);
        messageArea.setPrefRowCount(5);
        messageArea.setStyle("-fx-control-inner-background: #161b22; -fx-text-fill: #c9d1d9; -fx-background-color: #161b22; -fx-background-radius: 8;");
        card.getChildren().add(messageArea);

        Label msg = PremiumUI.small("");

        Button submit = PremiumUI.primaryButton("3. Submit Request");
        submit.setOnAction(e -> {
            String message = messageArea.getText() == null ? "" : messageArea.getText().trim();

            if (message.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Please write a short description of the problem first.");
                return;
            }

            submit.setDisable(true);
            msg.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
            msg.setText("Submitting your request...");

            new Thread(() -> {
                try {
                    SupportModel ticket = SupportController.createTicket(
                            AppSession.getEmail(), AppSession.getDisplayName(),
                            selectedCategory + " (PLAYER)", message);
                    System.out.println("Support submit result: " + (ticket == null ? "FAILED validation" : ticket.getTicketId()));

                    Platform.runLater(() -> {
                        submit.setDisable(false);

                        if (ticket == null) {
                            msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                            msg.setText("Could not submit — please log in again and retry.");
                            return;
                        }

                        messageArea.clear();
                        msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                        msg.setText("Request submitted! Ticket ID: " + ticket.getTicketId());
                        refreshTicketsAsync();

                        Alert done = new Alert(Alert.AlertType.INFORMATION);
                        com.sport.view.Shared.AppTheme.own(done);
                        done.setTitle("Support Request Submitted");
                        done.setHeaderText("Ticket " + ticket.getTicketId() + " created");
                        done.setContentText("Category: " + ticket.getCategory() + "\nStatus: OPEN\n\nTrack it below — the admin team will resolve it soon.");
                        done.showAndWait();
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Platform.runLater(() -> {
                        submit.setDisable(false);
                        msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                        msg.setText("Something went wrong: " + ex.getMessage());
                    });
                }
            }).start();
        });

        card.getChildren().addAll(submit, msg);
        return card;
    }

    private FlowPane categoryChips() {
        FlowPane chips = new FlowPane();
        chips.setHgap(8);
        chips.setVgap(8);
        chips.setPadding(new Insets(4, 0, 4, 0));

        ToggleGroup group = new ToggleGroup();

        for (int i = 0; i < CATEGORIES.length; i++) {
            String text = CATEGORIES[i];
            ToggleButton chip = new ToggleButton(text);
            chip.setToggleGroup(group);
            styleChip(chip, i == 0);
            if (i == 0) {
                group.selectToggle(chip);
            }

            chip.setOnAction(e -> {
                selectedCategory = text;
                for (javafx.scene.Node node : chips.getChildren()) {
                    if (node instanceof ToggleButton) {
                        styleChip((ToggleButton) node, node == chip);
                    }
                }
            });

            chips.getChildren().add(chip);
        }

        return chips;
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        if (selected) {
            chip.setStyle("-fx-background-color: #1f6feb; -fx-text-fill: white;"
                    + " -fx-background-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-font-weight: bold;");
        } else {
            chip.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                    + " -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14;"
                    + " -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
        }
    }

    private VBox faqCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Frequent Questions", 20);
        card.getChildren().add(title);

        for (String[] faq : PLAYER_FAQ) {
            VBox row = new VBox(4);
            row.setPadding(new Insets(10));
            row.setStyle(
                    "-fx-background-color: #161b22;" +
                    "-fx-border-color: #30363d;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-radius: 10px;"
            );

            Label q = PremiumUI.title("Q  " + faq[0], 14);
            q.setStyle("-fx-text-fill: " + PLAYER_ACCENT + ";");
            Label a = PremiumUI.small(faq[1]);
            a.setWrapText(true);

            row.getChildren().addAll(q, a);
            card.getChildren().add(row);
        }

        return card;
    }

    private VBox howItWorksCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("How Support Works", 20);

        card.getChildren().addAll(
                title,
                stepRow("1", "You submit a ticket with a category and description"),
                stepRow("2", "It appears instantly in the admin Support Requests console"),
                stepRow("3", "Admin resolves it — status updates to RESOLVED here")
        );

        return card;
    }

    private HBox stepRow(String step, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));

        Label num = new Label(step);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(24, 24);
        num.setStyle(
                "-fx-background-color: " + PLAYER_ACCENT + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12px;"
        );

        Label t = PremiumUI.small(text);
        t.setWrapText(true);

        row.getChildren().addAll(num, t);
        return row;
    }

    private VBox quickActionsCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("Quick Actions", 20);

        Button bookings = actionButton("My Bookings");
        bookings.setOnAction(e -> new BookingsView().run());
        Button explore = actionButton("Explore Venues");
        explore.setOnAction(e -> new ExploreView().run());
        Button tournaments = actionButton("Tournaments");
        tournaments.setOnAction(e -> new TournamentsView().run());
        Button notifications = actionButton("Notifications");
        notifications.setOnAction(e -> new NotificationCenterView().run());

        card.getChildren().addAll(title, bookings, explore, tournaments, notifications);
        return card;
    }

    private Button actionButton(String text) {
        Button button = PremiumUI.ghostButton(text + " →");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void refreshTicketsAsync() {
        new Thread(() -> {
            try {
                ArrayList<SupportModel> tickets = SupportController.getTicketsForUser(AppSession.getEmail());
                Platform.runLater(() -> populate(tickets));
            } catch (Exception e) {
                System.out.println("Support tickets refresh failed: " + e.getMessage());
            }
        }).start();
    }

    private void populate(ArrayList<SupportModel> tickets) {
        int open = 0;
        int resolved = 0;

        if (tickets != null) {
            for (SupportModel ticket : tickets) {
                if ("RESOLVED".equalsIgnoreCase(ticket.getStatus())) {
                    resolved++;
                } else {
                    open++;
                }
            }
        }

        statsBox.getChildren().setAll(
                PremiumUI.statCard(String.valueOf(tickets == null ? 0 : tickets.size()), "Your requests", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(open), "Open", "#d29922"),
                PremiumUI.statCard(String.valueOf(resolved), "Resolved", "#3fb950"),
                PremiumUI.statCard("≈ 4h", "Avg first response", PremiumUI.GOLD)
        );

        ticketsBox.getChildren().clear();
        ticketsBox.getChildren().add(PremiumUI.title("Your recent requests", 18));

        if (tickets == null || tickets.isEmpty()) {
            ticketsBox.getChildren().add(PremiumUI.subtitle("No requests yet. Submit one above and it will appear here."));
            return;
        }

        int shown = 0;
        for (SupportModel ticket : tickets) {
            if (shown >= 6) {
                break;
            }

            HBox row = new HBox(12);
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 10; -fx-padding: 12 14 12 14;");

            VBox details = new VBox(4);
            Label head = new Label(ticket.getCategory() + "  -  " + ticket.getCreatedAt());
            head.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label body = new Label(ticket.getMessage());
            body.setWrapText(true);
            body.setMaxWidth(560);
            body.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
            details.getChildren().addAll(head, body);

            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);

            row.getChildren().addAll(details, gap,
                    PremiumUI.badge(ticket.getTicketId(), PremiumUI.BLUE),
                    PremiumUI.badge(ticket.getStatus() == null ? "OPEN" : ticket.getStatus(),
                            "RESOLVED".equalsIgnoreCase(ticket.getStatus()) ? PremiumUI.GREEN : "#d29922"));

            ticketsBox.getChildren().add(row);
            shown++;
        }
    }
}
