package com.sport.view.PlayerView;

import com.sport.controller.SupportController.SupportController;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class SupportView implements Runnable {

    private static final String[] CATEGORIES = {
            "Booking issue", "Payment issue", "Login trouble",
            "Coach / venue problem", "App bug", "Other"};

    private String selectedCategory = CATEGORIES[0];
    private final TextArea messageArea = new TextArea();
    private VBox ticketsBox;

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        System.out.println("SupportView opened for " + AppSession.getEmail());

        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 50, 35, 50));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button backBtn = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        backBtn.setOnAction(e -> PlayerNavigation.goBack());

        VBox hero = PremiumUI.glassCard(
                PremiumUI.badge("HELP & SUPPORT", PremiumUI.BLUE),
                PremiumUI.title("Facing a problem? We are on it.", 30),
                PremiumUI.subtitle("Tap a problem type below, describe the issue and submit. Your request goes straight to the admin console with a ticket ID.")
        );

        ticketsBox = PremiumUI.card(PremiumUI.title("Your recent requests", 18));

        page.getChildren().addAll(backBtn, hero, formCard(), ticketsBox);
        Homepage.mystage.setScene(new Scene(page, 1280, 800));
        Homepage.mystage.setTitle("SportSync - Help & Support");

        refreshTicketsAsync();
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
                            AppSession.getEmail(), AppSession.getDisplayName(), selectedCategory, message);
                    System.out.println("Support submit result: " + (ticket == null ? "FAILED validation" : ticket.getTicketId()));

                    Platform.runLater(() -> {
                        submit.setDisable(false);

                        if (ticket == null) {
                            msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                            msg.setText("Could not submit - please login again from your Player dashboard and retry.");
                            return;
                        }

                        messageArea.clear();
                        msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                        msg.setText("Request submitted! Ticket ID: " + ticket.getTicketId());
                        refreshTicketsAsync();

                        Alert done = new Alert(Alert.AlertType.INFORMATION);
                        done.setTitle("Support Request Submitted");
                        done.setHeaderText("Ticket " + ticket.getTicketId() + " created");
                        done.setContentText("Category: " + ticket.getCategory() + "\nStatus: OPEN\n\nTrack it below - the admin team will resolve it soon.");
                        done.showAndWait();
                    });
                } catch (Exception ex) {
                    System.out.println("Support submit crashed:");
                    ex.printStackTrace();
                    Platform.runLater(() -> {
                        submit.setDisable(false);
                        msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                        msg.setText("Something went wrong: " + ex.getMessage() + " (details printed in terminal)");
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
            group.selectToggle(i == 0 ? chip : null);

            chip.setOnAction(e -> {
                selectedCategory = text;
                for (ToggleButton b : chipsChips(chips)) {
                    styleChip(b, b == chip);
                }
                System.out.println("Support category selected: " + text);
            });

            chips.getChildren().add(chip);
        }

        return chips;
    }

    private ToggleButton[] chipsChips(FlowPane chips) {
        return chips.getChildren().stream()
                .filter(node -> node instanceof ToggleButton)
                .map(node -> (ToggleButton) node)
                .toArray(ToggleButton[]::new);
    }

    private void styleChip(ToggleButton chip, boolean selected) {
        if (selected) {
            chip.setStyle("-fx-background-color: #238636; -fx-text-fill: white;"
                    + " -fx-background-radius: 14; -fx-padding: 8 16 8 16; -fx-font-size: 12px; -fx-font-weight: bold;");
        } else {
            chip.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                    + " -fx-border-color: #30363d; -fx-background-radius: 14; -fx-border-radius: 14;"
                    + " -fx-padding: 8 16 8 16; -fx-font-size: 12px;");
        }
    }

    private void refreshTicketsAsync() {
        new Thread(() -> {
            try {
                ArrayList<SupportModel> tickets = SupportController.getTicketsForUser(AppSession.getEmail());
                Platform.runLater(() -> populateTickets(tickets));
            } catch (Exception e) {
                System.out.println("Support tickets refresh failed: " + e.getMessage());
            }
        }).start();
    }

    private void populateTickets(ArrayList<SupportModel> tickets) {
        if (ticketsBox == null) {
            return;
        }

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
            body.setMaxWidth(760);
            body.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
            details.getChildren().addAll(head, body);

            row.getChildren().addAll(details, PremiumUI.spacer(),
                    PremiumUI.badge(ticket.getTicketId(), PremiumUI.BLUE),
                    PremiumUI.badge(ticket.getStatus() == null ? "OPEN" : ticket.getStatus(),
                            "RESOLVED".equalsIgnoreCase(ticket.getStatus()) ? PremiumUI.GREEN : PremiumUI.GOLD));

            ticketsBox.getChildren().add(row);
            shown++;
        }
    }
}
