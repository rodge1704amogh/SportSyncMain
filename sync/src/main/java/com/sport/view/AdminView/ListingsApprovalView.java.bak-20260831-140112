package com.sport.view.AdminView;

import com.sport.view.Shared.DarkTable;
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

public class ListingsApprovalView extends BorderPane {

    public static class VenueRow {
        private final String venue;
        private final String sports;
        private final String area;
        private final String price;
        private final String rating;
        private String status;

        public VenueRow(String venue, String sports, String area, String price, String rating, String status) {
            this.venue = venue;
            this.sports = sports;
            this.area = area;
            this.price = price;
            this.rating = rating;
            this.status = status;
        }

        public String getVenue() { return venue; }
        public String getSports() { return sports; }
        public String getArea() { return area; }
        public String getPrice() { return price; }
        public String getRating() { return rating; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    private final TableView<VenueRow> table = DarkTable.styled(new TableView<>());
    private final ArrayList<VenueRow> venues = new ArrayList<>();
    private Label liveBadge;
    private Label pendingBadge;
    private Label statusLine;

    public ListingsApprovalView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        venues.add(new VenueRow("Turf Arena Baner", "Football - Box Cricket", "Baner", "Rs 900/hr", "4.8 stars", "LIVE"));
        venues.add(new VenueRow("Smash Point Kothrud", "Badminton", "Kothrud", "Rs 400/hr", "4.7 stars", "LIVE"));
        venues.add(new VenueRow("Greenfield Cricket Hub", "Cricket", "Hinjawadi", "Rs 1,200/hr", "4.6 stars", "PENDING"));

        Label title = PremiumUI.title("Listings approval", 28);
        Label subtitle = PremiumUI.subtitle("Venue listings on the platform. Approve pending venues or suspend live ones - players only see LIVE venues.");

        liveBadge = PremiumUI.badge("0 LIVE", PremiumUI.GREEN);
        pendingBadge = PremiumUI.badge("0 PENDING", PremiumUI.GOLD);

        HBox header = new HBox(12, title, PremiumUI.spacer(), liveBadge, pendingBadge);

        buildTable();

        Button approve = PremiumUI.primaryButton("Approve / Set Live");
        approve.setOnAction(e -> updateSelected("LIVE"));

        Button suspend = PremiumUI.ghostButton("Suspend");
        suspend.setOnAction(e -> updateSelected("SUSPENDED"));

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, approve, suspend, statusLine);
        actions.setPadding(new Insets(4, 0, 10, 0));

        VBox box = new VBox(10, header, subtitle, actions, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(box);

        refreshBadges();
    }

    private void buildTable() {
        TableColumn<VenueRow, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVenue()));
        venueCol.setPrefWidth(220);

        TableColumn<VenueRow, String> sportsCol = new TableColumn<>("Sports");
        sportsCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSports()));
        sportsCol.setPrefWidth(180);

        TableColumn<VenueRow, String> areaCol = new TableColumn<>("Area");
        areaCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getArea()));
        areaCol.setPrefWidth(120);

        TableColumn<VenueRow, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrice()));
        priceCol.setPrefWidth(110);

        TableColumn<VenueRow, String> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRating()));
        ratingCol.setPrefWidth(90);

        TableColumn<VenueRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<VenueRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = "#d29922";

                    if ("LIVE".equalsIgnoreCase(item)) {
                        color = "#3fb950";
                    } else if ("SUSPENDED".equalsIgnoreCase(item)) {
                        color = "#f85149";
                    }

                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        table.getColumns().addAll(venueCol, sportsCol, areaCol, priceCol, ratingCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(FXCollections.observableArrayList(venues));
        table.setPlaceholder(new Label("No venue listings yet."));
    }

    private void updateSelected(String newStatus) {
        VenueRow selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLine.setText("Select a venue in the table first.");
            return;
        }

        selected.setStatus(newStatus);
        table.refresh();
        refreshBadges();
        statusLine.setText(selected.getVenue() + " is now " + newStatus + ".");
    }

    private void refreshBadges() {
        int live = 0;
        int pending = 0;

        for (VenueRow venue : venues) {
            if ("LIVE".equalsIgnoreCase(venue.getStatus())) {
                live++;
            } else {
                pending++;
            }
        }

        liveBadge.setText(live + " LIVE");
        pendingBadge.setText(pending + " PENDING");
    }
}
