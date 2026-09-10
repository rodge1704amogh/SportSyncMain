package com.sport.view.Shared;

import com.sport.controller.SupportController.SupportController;
import com.sport.controller.NotificationController.NotificationController;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.BusinessView.PartnerMainLayout;
import com.sport.view.CoachView.CoachMainLayout;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class HelpSupportView extends VBox implements Runnable {

    private static final String[] COACH_CATEGORIES = {
            "Payout delay", "KYC / verification", "Session booking issue",
            "Student roster problem", "App bug", "Other"};

    private static final String[] PARTNER_CATEGORIES = {
            "Payout / settlement", "Venue listing issue", "Booking dispute",
            "Slot / calendar problem", "App bug", "Other"};

    private static final String[][] COACH_FAQ = {
            {"When do payouts settle?", "Every Friday to your linked bank account. Pending amounts show in Earnings & Payouts."},
            {"How long does KYC take?", "Admins review applications in the Verification desk, usually within 24 hours."},
            {"Can I change my availability?", "Yes — Availability Calendar in the console. Players see open slots instantly."},
            {"A player missed a session", "Raise a 'Session booking issue' ticket with the date — no-show fees are credited after review."}
    };

    private static final String[][] PARTNER_FAQ = {
            {"When do settlements arrive?", "Weekly, every Friday, to your registered bank account — see Revenue & Payouts."},
            {"How do I list a new venue?", "Use Venue Onboarding; admin verifies it in the Verification desk before it goes live."},
            {"Can I change slot pricing?", "Yes — Pricing Rules. Weekend multipliers apply automatically at checkout."},
            {"Late cancellation by a player", "Raise a 'Booking dispute' ticket with the booking ID — the policy protects the slot fee."}
    };

    private final String role;
    private final String accent;

    private String selectedCategory;
    private final TextArea messageArea = new TextArea();
    private final HBox statsBox = new HBox(16);
    private VBox ticketsBox;

    public HelpSupportView(String role) {
        this.role = role == null ? "COACH" : role.toUpperCase();
        this.accent = "PARTNER".equals(this.role) ? "#d29922" : "#a371f7";
        this.selectedCategory = categories()[0];

        setSpacing(24);
        setPadding(new Insets(28, 40, 40, 40));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        statsBox.getChildren().addAll(
                PremiumUI.statCard("—", "Your requests", PremiumUI.BLUE),
                PremiumUI.statCard("—", "Open", "#d29922"),
                PremiumUI.statCard("—", "Resolved", "#3fb950"),
                PremiumUI.statCard("≈ 4h", "Avg first response", PremiumUI.GOLD)
        );

        ticketsBox = PremiumUI.card();
        ticketsBox.getChildren().add(PremiumUI.title("Your recent requests", 18));

        getChildren().add(headerRow());
        getChildren().add(hero());
        getChildren().add(statsBox);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox left = new VBox(20);
        left.setPrefWidth(770); // overridden by PremiumUI.twoColumn below
        left.getChildren().addAll(formCard(), ticketsBox);

        VBox right = new VBox(20);
        right.setPrefWidth(390); // overridden by PremiumUI.twoColumn below
        right.getChildren().addAll(faqCard(), contactCard(), quickActionsCard());

        PremiumUI.twoColumn(body, left, right);

        body.getChildren().addAll(left, right);
        getChildren().add(body);

        refreshTicketsAsync();
    }

    @Override
    public void run() {
        if ("PARTNER".equals(role)) {
            new PartnerMainLayout("HELP").run();
        } else {
            new CoachMainLayout("HELP").run();
        }
    }

    private String[] categories() {
        return "PARTNER".equals(role) ? PARTNER_CATEGORIES : COACH_CATEGORIES;
    }

    private String[][] faqs() {
        return "PARTNER".equals(role) ? PARTNER_FAQ : COACH_FAQ;
    }

    private HBox headerRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton("PARTNER".equals(role) ? "← Partner Console" : "← Coach Console");
        back.setOnAction(e -> {
            if ("PARTNER".equals(role)) {
                new PartnerMainLayout().run();
            } else {
                new CoachMainLayout().run();
            }
        });

        Label session = PremiumUI.badge(role + " SESSION • " + AppSession.getDisplayName().toUpperCase(), accent);

        row.getChildren().addAll(back, PremiumUI.spacer(), session);
        return row;
    }

    private VBox hero() {
        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(26));

        HBox badges = new HBox(9);
        badges.getChildren().addAll(
                PremiumUI.badge("HELP & SUPPORT", accent),
                PremiumUI.badge("ADMIN-BACKED TICKET QUEUE", PremiumUI.BLUE),
                PremiumUI.badge("TRACKED BY TICKET ID", PremiumUI.GREEN)
        );

        Label title = PremiumUI.title("Stuck? We answer fast.", 32);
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

        messageArea.setPromptText("PARTNER".equals(role)
                ? "Example: The payout for last Friday's settlements hasn't reached my bank account yet..."
                : "Example: My Saturday evening batch payment is not showing in Earnings & Payouts...");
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
                            selectedCategory + " (" + role + ")", message);

                    Platform.runLater(() -> {
                        submit.setDisable(false);

                        if (ticket == null) {
                            msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                            msg.setText("Could not submit — please log in again and retry.");
                            return;
                        }

                        messageArea.clear();
                        msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                        NotificationController.sendTicketCreated(ticket);
                        msg.setText("Request submitted! Ticket ID: " + ticket.getTicketId());
                        refreshTicketsAsync();

                        Alert done = new Alert(Alert.AlertType.INFORMATION);
                        AppTheme.own(done);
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
        String[] cats = categories();

        for (int i = 0; i < cats.length; i++) {
            String text = cats[i];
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
            chip.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: white;"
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

        for (String[] faq : faqs()) {
            VBox row = new VBox(4);
            row.setPadding(new Insets(10));
            row.setStyle(
                    "-fx-background-color: #161b22;" +
                    "-fx-border-color: #30363d;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-border-radius: 10px;"
            );

            Label q = PremiumUI.title("Q  " + faq[0], 14);
            q.setStyle("-fx-text-fill: " + accent + ";");
            Label a = PremiumUI.small(faq[1]);
            a.setWrapText(true);

            row.getChildren().addAll(q, a);
            card.getChildren().add(row);
        }

        return card;
    }

    private VBox contactCard() {
        VBox card = PremiumUI.card();

        Label title = PremiumUI.title("How Support Works", 20);

        card.getChildren().addAll(
                title,
                contactRow("1", "You submit a ticket with a category and description"),
                contactRow("2", "It appears instantly in the admin Support Requests console"),
                contactRow("3", "Admin resolves it — status updates to RESOLVED here")
        );

        return card;
    }

    private HBox contactRow(String step, String text) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));

        Label num = new Label(step);
        num.setAlignment(Pos.CENTER);
        num.setPrefSize(24, 24);
        num.setStyle(
                "-fx-background-color: " + accent + ";" +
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

        if ("PARTNER".equals(role)) {
            Button dash = actionButton("Partner Dashboard");
            dash.setOnAction(e -> new com.sport.view.BusinessView.PartnerDashboardView().run());
            Button venues = actionButton("Venue Manager");
            venues.setOnAction(e -> new com.sport.view.BusinessView.PartnerVenuesView().run());
            Button revenue = actionButton("Revenue & Payouts");
            revenue.setOnAction(e -> new com.sport.view.BusinessView.PartnerRevenueView().run());
            card.getChildren().addAll(title, dash, venues, revenue);
        } else {
            Button dash = actionButton("Coach Dashboard");
            dash.setOnAction(e -> new com.sport.view.CoachView.CoachDashboardView().run());
            Button sessions = actionButton("Session Command Center");
            sessions.setOnAction(e -> new com.sport.view.CoachView.CoachSessionsView().run());
            Button earnings = actionButton("Earnings & Payouts");
            earnings.setOnAction(e -> new com.sport.view.CoachView.CoachEarningsView().run());
            card.getChildren().addAll(title, dash, sessions, earnings);
        }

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
                System.out.println("Help ticket refresh failed: " + e.getMessage());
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
            HBox.setHgrow(gap, javafx.scene.layout.Priority.ALWAYS);

            row.getChildren().addAll(details, gap,
                    PremiumUI.badge(ticket.getTicketId(), PremiumUI.BLUE),
                    PremiumUI.badge(ticket.getStatus() == null ? "OPEN" : ticket.getStatus(),
                            "RESOLVED".equalsIgnoreCase(ticket.getStatus()) ? PremiumUI.GREEN : "#d29922"));

            ticketsBox.getChildren().add(row);
            shown++;
        }
    }
}
