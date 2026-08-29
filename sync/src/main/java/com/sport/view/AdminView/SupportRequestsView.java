package com.sport.view.AdminView;

import com.sport.controller.SupportController.SupportController;
import com.sport.controller.NotificationController.NotificationController;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.Shared.PremiumUI;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class SupportRequestsView extends BorderPane {

    private final TableView<SupportModel> table = new TableView<>();
    private Label statusLine;
    private Label openBadge;
    private Label resolvedBadge;
    private Label updatedLabel;
    private Button refreshButton;

    public SupportRequestsView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Label title = PremiumUI.title("Support requests", 28);
        Label subtitle = PremiumUI.subtitle("Tickets raised by players, coaches and partners. Select a ticket, then mark it resolved when handled.");

        openBadge = PremiumUI.badge("0 OPEN", PremiumUI.GOLD);
        resolvedBadge = PremiumUI.badge("0 RESOLVED", PremiumUI.GREEN);

        updatedLabel = PremiumUI.small("Loading...");
        refreshButton = PremiumUI.blueButton("↻ Refresh");
        refreshButton.setOnAction(e -> loadTicketsAsync());

        HBox refreshBox = new HBox(10, refreshButton, updatedLabel);
        refreshBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        HBox header = new HBox(12, title, PremiumUI.spacer(), openBadge, resolvedBadge, refreshBox);

        buildTable();

        Button resolve = PremiumUI.primaryButton("Mark Resolved");
        resolve.setOnAction(e -> resolveSelected());

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, resolve, statusLine);
        actions.setPadding(new Insets(4, 0, 10, 0));

        VBox box = new VBox(10, header, subtitle, actions, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(box);

        loadTicketsAsync();
    }

    private void buildTable() {
        TableColumn<SupportModel, String> idCol = new TableColumn<>("Ticket");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTicketId()));
        idCol.setPrefWidth(100);

        TableColumn<SupportModel, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUserName() + " (" + data.getValue().getUserEmail() + ")"));
        userCol.setPrefWidth(230);

        TableColumn<SupportModel, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        categoryCol.setPrefWidth(150);

        TableColumn<SupportModel, String> dateCol = new TableColumn<>("Raised on");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCreatedAt()));
        dateCol.setPrefWidth(170);

        TableColumn<SupportModel, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus() == null ? "OPEN" : data.getValue().getStatus()));
        statusCol.setPrefWidth(100);
        statusCol.setCellFactory(col -> new TableCell<SupportModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    boolean resolved = "RESOLVED".equalsIgnoreCase(item);
                    setStyle("-fx-text-fill: " + (resolved ? "#3fb950" : "#d29922")
                            + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        TableColumn<SupportModel, String> messageCol = new TableColumn<>("Message");
        messageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));
        messageCol.setPrefWidth(380);

        table.getColumns().addAll(idCol, userCol, categoryCol, dateCol, statusCol, messageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No support requests yet - tickets submitted by players, coaches and partners appear here."));
    }

    private void loadTicketsAsync() {
        refreshButton.setDisable(true);
        refreshButton.setText("↻ Refreshing...");
        statusLine.setText("Fetching latest tickets from the network...");

        new Thread(() -> {
            try {
                ArrayList<SupportModel> tickets = SupportController.getAllTickets();

                Platform.runLater(() -> {
                    populate(tickets);
                    refreshButton.setDisable(false);
                    refreshButton.setText("↻ Refresh");
                    statusLine.setText("");
                });
            } catch (Exception e) {
                System.out.println("Support refresh failed: " + e.getMessage());
                Platform.runLater(() -> {
                    refreshButton.setDisable(false);
                    refreshButton.setText("↻ Refresh");
                    statusLine.setText("Refresh failed - check your connection and try again.");
                });
            }
        }).start();
    }

    private void populate(ArrayList<SupportModel> tickets) {
        int open = 0;
        int resolved = 0;

        for (SupportModel ticket : tickets) {
            if (ticket.getStatus() != null && ticket.getStatus().equalsIgnoreCase("RESOLVED")) {
                resolved++;
            } else {
                open++;
            }
        }

        openBadge.setText(open + " OPEN");
        resolvedBadge.setText(resolved + " RESOLVED");
        table.setItems(FXCollections.observableArrayList(tickets));

        updatedLabel.setText("Updated "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM, hh:mm:ss a")));
    }

    private void resolveSelected() {
        SupportModel selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLine.setText("Select a ticket in the table first.");
            return;
        }

        SupportController.resolveTicket(selected.getTicketId());
        selected.setStatus("RESOLVED");
        table.refresh();

        int open = 0;
        int resolved = 0;

        for (SupportModel ticket : table.getItems()) {
            if (ticket.getStatus() != null && ticket.getStatus().equalsIgnoreCase("RESOLVED")) {
                resolved++;
            } else {
                open++;
            }
        }

        openBadge.setText(open + " OPEN");
        resolvedBadge.setText(resolved + " RESOLVED");
        NotificationController.sendTicketResolved(selected);
        statusLine.setText("Ticket " + selected.getTicketId() + " marked as RESOLVED.");
    }
}
