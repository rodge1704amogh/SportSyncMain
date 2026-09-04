package com.sport.view.AdminView;

import com.sport.util.ImageUtil;
import com.sport.view.Shared.DarkTable;
import com.sport.controller.AiController.AiSummarizer;
import com.sport.controller.AiController.DocumentAuthenticity;
import com.sport.controller.NotificationController.NotificationController;
import com.sport.dao.EmailDao.EmailApiClient;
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
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class VerificationDeskView extends BorderPane implements Runnable {

    private final TableView<VerificationModel> table = DarkTable.styled(new TableView<>());
    private Label pendingBadge;
    private Label approvedBadge;
    private Label rejectedBadge;
    private Label changesBadge;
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
        changesBadge = PremiumUI.badge("0 CHANGES", "#58a6ff");

        HBox header = new HBox(12, title, PremiumUI.spacer(), changesBadge, pendingBadge, approvedBadge, rejectedBadge);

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
        Homepage.show(this);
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
                    } else if ("PENDING_CHANGES".equalsIgnoreCase(item)) {
                        color = "#58a6ff";
                        setText("CHANGES PENDING");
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

        // --- Venue photos (partner onboarding) ---
        java.util.List<String> photos = new java.util.ArrayList<>();
        if (selected.getPhotos() != null) {
            photos.addAll(selected.getPhotos());
        } else if (selected.getImageData() != null && selected.getImageData().startsWith("data:image")) {
            photos.add(selected.getImageData());
        }
        if (!photos.isEmpty()) {
            javafx.scene.layout.FlowPane strip = new javafx.scene.layout.FlowPane(10, 10);
            for (String data : photos) {
                ImageView photo = ImageUtil.imageViewFromData(data, 210, 140);
                photo.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 10;");
                strip.getChildren().add(photo);
            }
            VBox photoBox = new VBox(6);
            photoBox.setPadding(new Insets(8));
            photoBox.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 10; -fx-border-color: #30363d; -fx-border-radius: 10;");
            Label cap = PremiumUI.small("VENUE PHOTOS (" + photos.size() + ") — uploaded by applicant");
            cap.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
            photoBox.getChildren().addAll(cap, strip);
            detailsCard.getChildren().add(photoBox);
        }

        // --- Coach KYC documents: ID proof + certificates (admin only) ---
        if ("COACH".equalsIgnoreCase(selected.getType())) {
            String idImage = selected.getIdProofImage();
            if (idImage != null && idImage.startsWith("data:image")) {
                VBox idBox = new VBox(6);
                idBox.setPadding(new Insets(8));
                idBox.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-background-radius:10;-fx-border-radius:10;");
                Label cap = PremiumUI.small("ID PROOF (Aadhaar / PAN) — uploaded by coach");
                cap.setStyle("-fx-text-fill:#8b949e;-fx-font-size:11px;-fx-font-weight:bold;");
                idBox.getChildren().addAll(cap, ImageUtil.imageViewFromData(idImage, 320, 200));
                detailsCard.getChildren().add(idBox);
            }

            java.util.List<String> certs = selected.getCertificates();
            if (certs != null && !certs.isEmpty()) {
                javafx.scene.layout.FlowPane strip = new javafx.scene.layout.FlowPane(10, 10);
                for (String data : certs) {
                    strip.getChildren().add(ImageUtil.imageViewFromData(data, 210, 150));
                }
                VBox certBox = new VBox(6);
                certBox.setPadding(new Insets(8));
                certBox.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-background-radius:10;-fx-border-radius:10;");
                Label cap = PremiumUI.small("CERTIFICATIONS (" + certs.size() + ") — uploaded by coach");
                cap.setStyle("-fx-text-fill:#8b949e;-fx-font-size:11px;-fx-font-weight:bold;");
                certBox.getChildren().addAll(cap, strip);
                detailsCard.getChildren().add(certBox);
            }
        }

        // --- Google Maps location link ---
        String mapsUrl = selected.getLocationUrl();
        if (mapsUrl != null && !mapsUrl.trim().isEmpty()) {
            HBox mapRow = new HBox(10);
            mapRow.setPadding(new Insets(8, 12, 8, 12));
            mapRow.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8;");
            Label mapLabel = PremiumUI.small("GOOGLE MAPS");
            mapLabel.setMinWidth(150);
            mapLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-weight: bold;");
            Button openMap = PremiumUI.blueButton("📍 Open location in Google Maps");
            final String link = mapsUrl.trim();
            openMap.setOnAction(ev -> Homepage.openUrl(link));
            mapRow.getChildren().addAll(mapLabel, openMap);
            detailsCard.getChildren().add(mapRow);
        }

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

        // --- AI document authenticity screening ---
        detailsCard.getChildren().add(authenticityCard(selected));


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

        boolean changeRequest = "PENDING_CHANGES".equalsIgnoreCase(status);

        if (changeRequest) {
            VBox proposed = new VBox(8);
            proposed.setPadding(new Insets(12));
            proposed.setStyle("-fx-background-color:#0d1117;-fx-border-color:#58a6ff;-fx-background-radius:12px;-fx-border-radius:12px;");
            Label head = PremiumUI.title("Proposed changes (not live yet)", 15);
            head.setStyle("-fx-text-fill:#58a6ff;");
            proposed.getChildren().add(head);

            if (notBlank(selected.getDraftOrgName())) {
                addDraftRow(proposed, "Venue name", selected.getDraftOrgName());
            }
            if (notBlank(selected.getDraftSport())) {
                addDraftRow(proposed, "Sport", selected.getDraftSport());
            }
            if (notBlank(selected.getDraftCity())) {
                addDraftRow(proposed, "City", selected.getDraftCity());
            }
            if (notBlank(selected.getDraftPhone())) {
                addDraftRow(proposed, "Phone", selected.getDraftPhone());
            }
            if (notBlank(selected.getDraftLocationUrl())) {
                addDraftRow(proposed, "Google Maps", selected.getDraftLocationUrl());
            }
            if (notBlank(selected.getDraftSummary())) {
                addDraftRow(proposed, "Details", selected.getDraftSummary());
            }
            if (selected.getDraftPhotos() != null && !selected.getDraftPhotos().isEmpty()) {
                addDraftRow(proposed, "Photos", selected.getDraftPhotos().size() + " replacement image(s)");
            }
            if (selected.getDraftCertificates() != null && !selected.getDraftCertificates().isEmpty()) {
                addDraftRow(proposed, "Certificates", selected.getDraftCertificates().size() + " replacement image(s)");
            }
            detailsCard.getChildren().add(proposed);
        }

        HBox decideRow = new HBox(12);
        decideRow.setPadding(new Insets(10, 0, 0, 0));

        Button approve = PremiumUI.primaryButton(changeRequest ? "Approve Changes" : "Approve Applicant");
        approve.setOnAction(e -> decideFor(selected, "APPROVED"));

        Button reject = PremiumUI.ghostButton(changeRequest ? "Reject Changes" : "Reject Applicant");
        reject.setOnAction(e -> decideFor(selected, "REJECTED"));

        decideRow.getChildren().addAll(approve, reject);
        detailsCard.getChildren().add(decideRow);
    }

    /**
     * AI authenticity screening card. Runs the forensic scan over the uploaded
     * images, shows a per-document verdict, and - when suspicious - lets the
     * admin flag & reject, which also emails the applicant.
     */
    private VBox authenticityCard(VerificationModel selected) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-background-radius:12px;-fx-border-radius:12px;");

        Label head = PremiumUI.title("AI Document Authenticity Scan", 14);
        Label hint = PremiumUI.small("Checks uploaded ID/certificates/photos for forgery signals: decode "
                + "integrity, resolution, blank/placeholder detection and duplicate reuse"
                + (EmailApiClient.isConfigured() ? ". Reject emails the applicant automatically."
                : ". (Configure SPORTSYNC_EMAIL_KEY to auto-send rejection emails.)"));
        hint.setWrapText(true);

        Button scanBtn = PremiumUI.blueButton("🔍 Run authenticity scan");
        VBox resultBox = new VBox(6);

        scanBtn.setOnAction(ev -> {
            scanBtn.setDisable(true);
            resultBox.getChildren().clear();
            resultBox.getChildren().add(PremiumUI.small("Scanning documents..."));

            new Thread(() -> {
                DocumentAuthenticity.Report report = DocumentAuthenticity.scan(selected);
                Platform.runLater(() -> {
                    scanBtn.setDisable(false);
                    resultBox.getChildren().clear();
                    renderReport(resultBox, selected, report, scanBtn);
                });
            }).start();
        });

        card.getChildren().addAll(head, hint, scanBtn, resultBox);
        return card;
    }

    private void renderReport(VBox resultBox, VerificationModel selected,
                              DocumentAuthenticity.Report report, Button scanBtn) {
        boolean sus = report.isSuspicious();
        String verdictText = sus
                ? ("⚠ SUSPICIOUS  •  risk " + report.riskScore + "/100  •  " + report.suspiciousImages + "/" + report.imagesScanned + " flagged")
                : ("✓ AUTHENTIC  •  risk " + report.riskScore + "/100  •  " + report.imagesScanned + " document(s) cleared");

        Label verdict = PremiumUI.title(verdictText, 15);
        verdict.setStyle("-fx-text-fill: " + (sus ? "#f85149" : "#3fb950") + "; -fx-font-weight:bold;");
        resultBox.getChildren().add(verdict);

        for (DocumentAuthenticity.ImageResult ir : report.imageResults) {
            Label line = new Label((ir.suspicious ? "⚠ " : "✓ ") + ir.label
                    + (ir.suspicious ? " — " + String.join("; ", ir.flags) : " — looks valid"));
            line.setWrapText(true);
            line.setStyle("-fx-text-fill: " + (ir.suspicious ? "#f0a2a0" : "#a5d6a7") + "; -fx-font-size:12px;");
            resultBox.getChildren().add(line);
        }
        for (String finding : report.findings) {
            Label fl = PremiumUI.small("• " + finding);
            fl.setWrapText(true);
            resultBox.getChildren().add(fl);
        }
        if (report.aiReviewed && report.aiNote != null && !report.aiNote.isEmpty()) {
            Label ai = PremiumUI.small("AI cross-check: " + report.aiNote);
            ai.setWrapText(true);
            resultBox.getChildren().add(ai);
        }

        if (sus) {
            Button reject = PremiumUI.primaryButton("🚩 Flag & Reject — email applicant");
            reject.setStyle("-fx-background-color:#f85149;-fx-text-fill:white;-fx-font-weight:bold;"
                    + "-fx-background-radius:9px;-fx-padding:10 16;-fx-cursor:hand;");
            reject.setOnAction(e -> {
                String reason = report.findings.isEmpty()
                        ? "Documents could not be authenticated."
                        : String.join("; ", report.findings);
                boolean emailed = NotificationController.sendVerificationRejection(selected, reason);
                decideFor(selected, "REJECTED");
                statusLine.setText("Rejected " + selected.getName() + ". "
                        + (emailed ? "Rejection email sent to " + selected.getEmail() + "."
                        : "Marked rejected (email not configured - in-app notice posted)."));
            });
            resultBox.getChildren().add(reject);
        }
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

    /** Highlights a single proposed-change value inside the pending-changes card. */
    private void addDraftRow(VBox parent, String caption, String value) {
        HBox row = new HBox(10);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-padding: 6 12 6 12;");

        Label cap = PremiumUI.small((caption + " →").toUpperCase());
        cap.setMinWidth(150);
        cap.setStyle(cap.getStyle() + "; -fx-text-fill: #58a6ff;");

        Label val = new Label(value == null || value.trim().isEmpty() ? "-" : value);
        val.setWrapText(true);
        val.setMaxWidth(680);
        val.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");

        row.getChildren().addAll(cap, val);
        parent.getChildren().add(row);
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void decideFor(VerificationModel selected, String decision) {
        boolean wasChange = "PENDING_CHANGES".equalsIgnoreCase(selected.getStatus());
        VerificationController.decide(selected.getType(), selected.getEmail(), decision);
        if (wasChange) {
            // The controller published or discarded the draft; mirror that on this row.
            selected.setStatus("APPROVED");
            selected.setDraftSummary(null);
            selected.setDraftSport(null);
            selected.setDraftCity(null);
            selected.setDraftPhone(null);
            selected.setDraftOrgName(null);
            selected.setDraftLocationUrl(null);
            selected.setDraftPhotos(null);
            selected.setDraftCertificates(null);
        } else {
            selected.setStatus(decision);
        }
        table.refresh();
        loadRequests();
        showDetails(table.getSelectionModel().getSelectedItem());
        if ("APPROVED".equalsIgnoreCase(decision)) {
            if (wasChange) {
                statusLine.setText(selected.getName() + "'s changes approved and published to their live profile.");
            } else {
                statusLine.setText(selected.getName() + " (" + selected.getType()
                        + ") approved. Login account created - they can sign in with " + selected.getEmail() + ".");
            }
        } else {
            if (wasChange) {
                statusLine.setText(selected.getName() + "'s changes rejected - their live profile is unchanged.");
            } else {
                statusLine.setText(selected.getName() + " (" + selected.getType() + ") marked as " + decision + ".");
            }
        }
    }

    private void loadRequests() {
        ArrayList<VerificationModel> requests = VerificationController.getAllRequests();

        int pending = 0;
        int approved = 0;
        int rejected = 0;
        int changes = 0;

        for (VerificationModel request : requests) {
            String status = request.getStatus() == null ? "PENDING" : request.getStatus().toUpperCase();

            if ("APPROVED".equals(status)) {
                approved++;
            } else if ("REJECTED".equals(status)) {
                rejected++;
            } else if ("PENDING_CHANGES".equals(status)) {
                changes++;
            } else {
                pending++;
            }
        }

        changesBadge.setText(changes + " CHANGES");
        pendingBadge.setText(pending + " PENDING");
        approvedBadge.setText(approved + " APPROVED");
        rejectedBadge.setText(rejected + " REJECTED");

        table.setItems(FXCollections.observableArrayList(requests));
    }
}