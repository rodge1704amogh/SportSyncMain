package com.sport.view.AdminView;

import com.sport.view.Shared.DarkTable;
import com.sport.controller.AdminController.AdminController;
import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.AdminModel.AdminModel;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.view.Shared.PremiumUI;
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

import java.util.ArrayList;

public class UsersAndRolesView extends BorderPane {

    public static class UserRow {
        private final String name;
        private final String email;
        private final String role;
        private final String details;

        public UserRow(String name, String email, String role, String details) {
            this.name = name;
            this.email = email;
            this.role = role;
            this.details = details;
        }

        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getDetails() { return details; }
    }

    private final TableView<UserRow> table = DarkTable.styled(new TableView<>());
    private Label playerBadge;
    private Label coachBadge;
    private Label partnerBadge;
    private Label adminBadge;
    private Label statusLine;

    public UsersAndRolesView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Label title = PremiumUI.title("Users & roles", 28);
        Label subtitle = PremiumUI.subtitle("Every account on the platform, pulled live from the Firestore-backed DAOs of all four roles.");

        playerBadge = PremiumUI.badge("0 PLAYERS", PremiumUI.BLUE);
        coachBadge = PremiumUI.badge("0 COACHES", PremiumUI.PURPLE);
        partnerBadge = PremiumUI.badge("0 PARTNERS", PremiumUI.GOLD);
        adminBadge = PremiumUI.badge("0 ADMINS", PremiumUI.GREEN);

        HBox header = new HBox(12, title, PremiumUI.spacer(), playerBadge, coachBadge, partnerBadge, adminBadge);

        buildTable();

        Button refresh = PremiumUI.blueButton("Refresh");
        refresh.setOnAction(e -> loadUsers());

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, refresh, statusLine);
        actions.setPadding(new Insets(4, 0, 10, 0));

        VBox box = new VBox(10, header, subtitle, actions, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(box);

        loadUsers();
    }

    private void buildTable() {
        TableColumn<UserRow, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);

        TableColumn<UserRow, String> emailCol = new TableColumn<>("Email (doc ID)");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        emailCol.setPrefWidth(240);

        TableColumn<UserRow, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));
        roleCol.setPrefWidth(110);
        roleCol.setCellFactory(col -> new TableCell<UserRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = "#58a6ff";

                    if ("COACH".equalsIgnoreCase(item)) {
                        color = "#a371f7";
                    } else if ("PARTNER".equalsIgnoreCase(item)) {
                        color = "#d29922";
                    } else if ("ADMIN".equalsIgnoreCase(item)) {
                        color = "#3fb950";
                    }

                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        TableColumn<UserRow, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetails()));
        detailsCol.setPrefWidth(320);

        table.getColumns().addAll(nameCol, emailCol, roleCol, detailsCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No accounts found yet - they appear here as users register and login."));
    }

    private void loadUsers() {
        ArrayList<UserRow> rows = new ArrayList<>();

        int players = 0;
        int coaches = 0;
        int partners = 0;
        int admins = 0;

        try {
            for (PlayerModel player : com.sport.util.Recency.newestFirstById(PlayerController.getAllPlayers(), PlayerModel::getId)) {
                rows.add(new UserRow(player.getName(), player.getEmail(), "PLAYER",
                        "Prefers " + (player.getPreferredSport() == null ? "-" : player.getPreferredSport())));
                players++;
            }
        } catch (Exception ignored) {
        }

        try {
            for (CoachModel coach : com.sport.util.Recency.newestFirstById(CoachController.getAllCoaches(), CoachModel::getId)) {
                rows.add(new UserRow(coach.getName(), coach.getEmail(), "COACH",
                        coach.getSport() + " - " + coach.getLocation() + " - " + coach.getRating() + " stars"));
                coaches++;
            }
        } catch (Exception ignored) {
        }

        try {
            for (BusinessModel business : com.sport.util.Recency.newestFirstById(BusinessController.getAllBusinesses(), BusinessModel::getId)) {
                rows.add(new UserRow(business.getOwnerName(), business.getEmail(), "PARTNER",
                        business.getBusinessName() + " - " + business.getVenueCount() + " venue(s)"));
                partners++;
            }
        } catch (Exception ignored) {
        }

        try {
            for (AdminModel admin : com.sport.util.Recency.latestInsertedFirst(AdminController.getAllAdmins())) {
                String name = admin.getName() != null && !admin.getName().trim().isEmpty() ? admin.getName() : admin.getUsername();
                String email = admin.getEmail() != null && !admin.getEmail().trim().isEmpty() ? admin.getEmail() : admin.getUsername();
                rows.add(new UserRow(name, email, "ADMIN", "Platform operations"));
                admins++;
            }
        } catch (Exception ignored) {
        }

        playerBadge.setText(players + " PLAYERS");
        coachBadge.setText(coaches + " COACHES");
        partnerBadge.setText(partners + " PARTNERS");
        adminBadge.setText(admins + " ADMINS");

        table.setItems(FXCollections.observableArrayList(rows));
        statusLine.setText(rows.size() + " account(s) loaded");
    }
}
