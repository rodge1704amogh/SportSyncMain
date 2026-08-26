package com.sport.view.AdminView;

import com.sport.controller.SupportController.SupportController;
import com.sport.dao.SupportDao.SupportFirestoreDao;
import com.sport.model.SupportModel.SupportModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class SupportRequestsView extends BorderPane {

    private final TableView<SupportModel> table = new TableView<>();
    private Label statusLine;

    public SupportRequestsView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Support requests");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #0f172a;");

        Label subtitle = new Label("Tickets raised by SportSync users. Select one and mark it resolved when handled.");
        subtitle.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");

        buildTable();

        Button refresh = new Button("Refresh");
        refresh.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 8 16 8 16;");
        refresh.setOnAction(e -> loadTickets());

        Button resolve = new Button("Mark resolved");
        resolve.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 8 16 8 16;");
        resolve.setOnAction(e -> resolveSelected());

        statusLine = new Label("");
        statusLine.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        HBox actions = new HBox(10, refresh, resolve, statusLine);
        actions.setPadding(new Insets(12, 0, 12, 0));

        VBox box = new VBox(12, title, subtitle, actions, table);
        setCenter(box);

        loadTickets();
    }

    private void buildTable() {
        TableColumn<SupportModel, String> idCol = new TableColumn<>("Ticket");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTicketId()));
        idCol.setPrefWidth(100);

        TableColumn<SupportModel, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getUserName() + " (" + data.getValue().getUserEmail() + ")"));
        userCol.setPrefWidth(220);

        TableColumn<SupportModel, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        categoryCol.setPrefWidth(150);

        TableColumn<SupportModel, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus() == null ? "OPEN" : data.getValue().getStatus()));
        statusCol.setPrefWidth(90);

        TableColumn<SupportModel, String> dateCol = new TableColumn<>("Raised on");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCreatedAt()));
        dateCol.setPrefWidth(170);

        TableColumn<SupportModel, String> messageCol = new TableColumn<>("Message");
        messageCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMessage()));
        messageCol.setPrefWidth(360);

        table.getColumns().addAll(idCol, userCol, categoryCol, statusCol, dateCol, messageCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No support requests yet."));
        table.setPrefHeight(520);
    }

    private void loadTickets() {
        ArrayList<SupportModel> tickets = SupportController.getAllTickets();
        table.setItems(FXCollections.observableArrayList(tickets));
        statusLine.setText(tickets.size() + " ticket(s) loaded "
                + (SupportFirestoreDao.isAvailable() ? "(live from Firestore)" : "(local demo data)"));
    }

    private void resolveSelected() {
        SupportModel selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLine.setText("Select a ticket first.");
            return;
        }

        SupportController.resolveTicket(selected.getTicketId());
        selected.setStatus("RESOLVED");
        table.refresh();
        statusLine.setText("Ticket " + selected.getTicketId() + " marked as RESOLVED.");
    }
}
