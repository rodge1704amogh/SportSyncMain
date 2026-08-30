package com.sport.view.AdminView;

import com.sport.view.Shared.DarkTable;
import com.sport.controller.AiController.AiSummarizer;
import com.sport.controller.VerificationController.VerificationController;
import com.sport.model.VerificationModel.VerificationModel;
import com.sport.view.Homepage.Homepage;
import com.sport.dao.AiDao.AiApiClient;
import com.sport.view.Shared.PremiumUI;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class VerificationDeskView extends BorderPane implements Runnable {

    private final TableView<VerificationModel> table = DarkTable.styled(new TableView<>());
    private Label pendingBadge;
    private Label approvedBadge;
    private Label rejectedBadge;
    private Label statusLine;
    private VBox detailsCard;

    public VerificationDeskView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Label title = PremiumUI.title("Verification desk", 28);
        Label subtitle = PremiumUI.subtitle("Coach KYC and partner onboarding submissions. Select a request - the full application form opens below for review.");

        pendingBadge = PremiumUI.badge("0 PENDING", PremiumUI.GOLD);
        approvedBadge = PremiumUI.badge("0 APPROVED", PremiumUI.GREEN);
        rejectedBadge = PremiumUI.badge("0 REJECTED", PremiumUI.RED);

        HBox header = new HBox(12, title, PremiumUI.spacer(), pendingBadge, approvedBadge, rejectedBadge);

        buildTable();

        Button refresh = PremiumUI.blueButton("Refresh");
        refresh.setOnAction(e -> loadRequests());

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, refresh, statusLine);
        actions.setPadding(new Insets(4, 0, 10, 0));

        detailsCard = PremiumUI.card();
        showDetails(null);

        VBox box = new VBox(10, header, subtitle, actions, table, detailsCard);
        setCenter(PremiumUI.scroll(box));

        loadRequests();
    }

    @Override
    public void run() {
        Homepage.mystage.setScene(new Scene(this, 1280, 800));
        Homepage.mystage.setTitle("SportSync - Verification Desk");
    }

    private void buildTable() {
        TableColumn<VerificationModel, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        typeCol.setPrefWidth(110);
        typeCol.setCellFactory(col -> new TableCell<VerificationModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: " + ("COACH".equalsIgnoreCase(item) ? "#a371f7" : "#d29922")
                            + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        TableColumn<VerificationModel, String> nameCol = new TableColumn<>("Applicant");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<VerificationModel, String> emailCol = new TableColumn<>("Email (doc ID)");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        emailCol.setPrefWidth(240);

        TableColumn<VerificationModel, String> dateCol = new TableColumn<>("Submitted");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSubmittedAt()));
        dateCol.setPrefWidth(180);

        TableColumn<VerificationModel, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus() == null ? "PENDING" : data.getValue().getStatus()));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<VerificationModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = "#d29922";

                    if ("APPROVED".equalsIgnoreCase(item)) {
                        color = "#3fb950";
                    } else if ("REJECTED".equalsIgnoreCase(item)) {
                        color = "#f85149";
                    }

                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        table.getColumns().addAll(typeCol, nameCol, emailCol, dateCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(320);
        table.setPlaceholder(new Label("No verification requests yet - submit a coach KYC or partner onboarding to see them here."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> showDetails(selected));
    }

    private String statusColor(String status) {
        if ("APPROVED".equalsIgnoreCase(status)) {
            return PremiumUI.GREEN;
        }

        if ("REJECTED".equalsIgnoreCase(status)) {
            return PremiumUI.RED;
        }

        return PremiumUI.GOLD;
    }

    private void showDetails(VerificationModel selected) {
        detailsCard.getChildren().clear();

        if (selected == null) {
            detailsCard.getChildren().add(PremiumUI.title("Application form", 20));
            detailsCard.getChildren().add(PremiumUI.subtitle("Select a submission in the table above - the applicants full form opens here for review before you approve or reject."));
            return;
        }

        String status = selected.getStatus() == null ? "PENDING" : selected.getStatus().toUpperCase();

        HBox cardHeader = new HBox(12,
                PremiumUI.badge(selected.getType() + " VERIFICATION",
                        "COACH".equalsIgnoreCase(selected.getType()) ? PremiumUI.PURPLE : PremiumUI.GOLD),
                PremiumUI.title(selected.getName(), 20),
                PremiumUI.spacer(),
                PremiumUI.badge(status, statusColor(status)));
        cardHeader.setPadding(new Insets(0, 0, 8, 0));
        detailsCard.getChildren().add(cardHeader);

        addField("Email (doc ID)", selected.getEmail());
        addField("Submitted", selected.getSubmittedAt());

        String summary = selected.getSummary() == null ? "" : selected.getSummary().trim();

        VBox aiCard = new VBox(8);
        aiCard.setPadding(new Insets(12));
        aiCard.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-background-radius:12px;-fx-border-radius:12px;");
        Label aiHead = PremiumUI.title("AI Review Digest", 14);
        Label aiStatus = PremiumUI.small(AiApiClient.isConfigured()
                ? "Advisory pre-check - generates 3 bullets"
                : "AI key not set - offline digest will be used");
        Button aiBtn = PremiumUI.ghostButton("Generate AI Summary");
        VBox aiOut = new VBox(4);
        aiBtn.setOnAction(ev -> {
            aiBtn.setDisable(true);
            aiStatus.setText("Thinking...");
            aiOut.getChildren().clear();
            new Thread(() -> {
                ArrayList<String> bullets = AiSummarizer.summarizeVerification(selected);
                Platform.runLater(() -> {
                    for (String bullet : bullets) {
                        Label line = new Label("\u2022 " + bullet);
                        line.setWrapText(true);
                        line.setStyle("-fx-text-fill:#c9d1d9;-fx-font-size:13px;");
                        aiOut.getChildren().add(line);
                    }
                    aiStatus.setText("AI digest - advisory only, admin decides");
                    aiBtn.setDisable(false);
                });
            }).start();
        });
        aiCard.getChildren().addAll(aiHead, aiStatus, aiBtn, aiOut);
        detailsCard.getChildren().add(aiCard);


        if (summary.isEmpty()) {
            addField("Details", "No extra details provided.");
        } else {
            String[] parts = summary.split("\\|");

            for (String part : parts) {
                String entry = part.trim();

                if (entry.isEmpty()) {
                    continue;
                }

                int idx = entry.indexOf(':');

                if (idx > 0) {
                    addField(entry.substring(0, idx).trim(), entry.substring(idx + 1).trim());
                } else {
                    addField("Detail", entry);
                }
            }
        }

        HBox decideRow = new HBox(12);
        decideRow.setPadding(new Insets(10, 0, 0, 0));

        Button approve = PremiumUI.primaryButton("Approve Applicant");
        approve.setOnAction(e -> decideFor(selected, "APPROVED"));

        Button reject = PremiumUI.ghostButton("Reject Applicant");
        reject.setOnAction(e -> decideFor(selected, "REJECTED"));

        decideRow.getChildren().addAll(approve, reject);
        detailsCard.getChildren().add(decideRow);
    }

    private void addField(String caption, String value) {
        HBox row = new HBox(10);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");

        Label cap = PremiumUI.small(caption.toUpperCase());
        cap.setMinWidth(150);
        cap.setStyle(cap.getStyle() + "; -fx-text-fill: #8b949e;");

        Label val = new Label(value == null || value.trim().isEmpty() ? "-" : value);
        val.setWrapText(true);
        val.setMaxWidth(680);
        val.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");

        row.getChildren().addAll(cap, val);
        detailsCard.getChildren().add(row);
    }

    private void decideFor(VerificationModel selected, String decision) {
        VerificationController.decide(selected.getType(), selected.getEmail(), decision);
        selected.setStatus(decision);
        table.refresh();
        loadRequests();
        showDetails(table.getSelectionModel().getSelectedItem());
        statusLine.setText(selected.getName() + " (" + selected.getType() + ") marked as " + decision + ".");
    }

    private void loadRequests() {
        ArrayList<VerificationModel> requests = VerificationController.getAllRequests();

        int pending = 0;
        int approved = 0;
        int rejected = 0;

        for (VerificationModel request : requests) {
            String status = request.getStatus() == null ? "PENDING" : request.getStatus().toUpperCase();

            if ("APPROVED".equals(status)) {
                approved++;
            } else if ("REJECTED".equals(status)) {
                rejected++;
            } else {
                pending++;
            }
        }

        pendingBadge.setText(pending + " PENDING");
        approvedBadge.setText(approved + " APPROVED");
        rejectedBadge.setText(rejected + " REJECTED");

        table.setItems(FXCollections.observableArrayList(requests));
    }
}
