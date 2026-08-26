package com.sport.view.PlayerView;

import com.sport.controller.SupportController.SupportController;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PlayerNavigation;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class SupportView implements Runnable {

    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final TextArea messageArea = new TextArea();
    private VBox ticketsBox;

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 50, 35, 50));
        page.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button backBtn = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        backBtn.setOnAction(e -> PlayerNavigation.goBack());

        VBox hero = PremiumUI.glassCard(
                PremiumUI.badge("HELP & SUPPORT", PremiumUI.BLUE),
                PremiumUI.title("Facing a problem? We are on it.", 30),
                PremiumUI.subtitle("Pick a problem type, describe the issue and submit. Your request goes straight to the SportSync admin console and is tracked with a ticket ID.")
        );

        ticketsBox = PremiumUI.card(PremiumUI.title("Your recent requests", 18));
        refreshTickets();

        page.getChildren().addAll(backBtn, hero, formCard(), ticketsBox);
        Homepage.mystage.setScene(new Scene(page, 1280, 800));
        Homepage.mystage.setTitle("SportSync — Help & Support");
    }

    private VBox formCard() {
        VBox card = PremiumUI.card();
        card.getChildren().add(PremiumUI.title("Raise a support request", 20));

        card.getChildren().add(PremiumUI.small("Select problem type"));
        categoryBox.getItems().addAll(
                "Booking issue",
                "Payment issue",
                "Login trouble",
                "Coach / venue problem",
                "App bug",
                "Other");
        categoryBox.setPromptText("Choose the category that fits best");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;");

        card.getChildren().add(PremiumUI.small("Describe your problem"));
        messageArea.setPromptText("Example: I booked Turf Arena Baner for Saturday 6 PM but the confirmation never showed up in My Bookings...");
        messageArea.setWrapText(true);
        messageArea.setPrefRowCount(5);
        messageArea.setStyle("-fx-control-inner-background: #161b22; -fx-text-fill: #c9d1d9; -fx-background-color: #161b22; -fx-background-radius: 8;");

        Label msg = PremiumUI.small("");

        Button submit = PremiumUI.primaryButton("Submit Request");
        submit.setOnAction(e -> {
            String category = categoryBox.getValue();
            String message = messageArea.getText() == null ? "" : messageArea.getText().trim();

            if (category == null || message.isEmpty()) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Please select a problem type and write a short description.");
                return;
            }

            SupportModel ticket = SupportController.createTicket(
                    AppSession.getEmail(), AppSession.getDisplayName(), category, message);

            if (ticket == null) {
                msg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                msg.setText("Could not submit. Please try again.");
                return;
            }

            categoryBox.getSelectionModel().clearSelection();
            messageArea.clear();
            msg.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
            msg.setText("Request submitted! Ticket ID: " + ticket.getTicketId());
            refreshTickets();

            Alert done = new Alert(Alert.AlertType.INFORMATION);
            done.setTitle("Support Request Submitted");
            done.setHeaderText("Ticket " + ticket.getTicketId() + " created");
            done.setContentText("Category: " + ticket.getCategory() + "\nStatus: OPEN\n\nTrack it below. The admin team will resolve it soon.");
            done.showAndWait();
        });

        card.getChildren().addAll(submit, msg);
        return card;
    }

    private void refreshTickets() {
        if (ticketsBox == null) {
            return;
        }

        ticketsBox.getChildren().clear();
        ticketsBox.getChildren().add(PremiumUI.title("Your recent requests", 18));

        ArrayList<SupportModel> tickets = SupportController.getTicketsForUser(AppSession.getEmail());

        if (tickets.isEmpty()) {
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
