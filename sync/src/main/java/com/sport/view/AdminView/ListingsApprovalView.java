package com.sport.view.AdminView;

import com.sport.controller.VenueController.VenueController;
import com.sport.model.VenueModel.VenueModel;
import com.sport.util.ImageUtil;
import com.sport.view.Homepage.Homepage;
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
import javafx.scene.image.ImageView;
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
        private VenueModel ref;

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
        public VenueModel getRef() { return ref; }
        public void setRef(VenueModel ref) { this.ref = ref; }
    }

    private final TableView<VenueRow> table = DarkTable.styled(new TableView<>());
    private final ArrayList<VenueRow> venues = new ArrayList<>();
    private Label liveBadge;
    private Label pendingBadge;
    private Label statusLine;
    private VBox previewCard;

    public ListingsApprovalView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        loadVenues();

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

        previewCard = PremiumUI.card();
        showVenuePreview(null);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> showVenuePreview(row));

        VBox box = new VBox(10, header, subtitle, actions, table, previewCard);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(PremiumUI.scroll(box));

        refreshBadges();
    }

    /** Shows the selected venue's uploaded photo and a Google Maps link. */
    private void showVenuePreview(VenueRow row) {
        previewCard.getChildren().clear();

        if (row == null || row.getRef() == null) {
            previewCard.getChildren().add(PremiumUI.title("Venue listing details", 18));
            previewCard.getChildren().add(PremiumUI.subtitle("Select a venue in the table to preview its uploaded photo and location."));
            return;
        }

        VenueModel v = row.getRef();
        previewCard.getChildren().add(PremiumUI.title(v.getName() == null ? "Venue" : v.getName(), 18));

        VBox body = new VBox(12);

        java.util.List<String> photos = VenueController.photosFor(v);
        if (!photos.isEmpty()) {
            javafx.scene.layout.FlowPane strip = new javafx.scene.layout.FlowPane(10, 10);
            int shown = 0;
            for (String data : photos) {
                if (shown >= 6) {
                    break;
                }
                ImageView photo = ImageUtil.imageViewFromData(data, 220, 140);
                photo.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 10;");
                strip.getChildren().add(photo);
                shown++;
            }
            Label cap = PremiumUI.small(photos.size() + " photo(s) uploaded by partner");
            cap.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
            body.getChildren().addAll(strip, cap);
        } else {
            Label noImg = PremiumUI.small("No photos uploaded for this venue yet.");
            noImg.setMinHeight(80);
            noImg.setStyle("-fx-background-color: #0d1117; -fx-background-radius: 10; -fx-text-fill: #8b949e; -fx-alignment: center; -fx-padding: 30;");
            body.getChildren().add(noImg);
        }

        VBox info = new VBox(10);
        info.getChildren().add(PremiumUI.small("Sport: " + (v.getSport() == null ? "Multi-Sport" : v.getSport())));
        info.getChildren().add(PremiumUI.small("Area: " + (v.getArea() == null ? "Pune" : v.getArea())));
        info.getChildren().add(PremiumUI.small("Price: " + (v.getPrice() > 0 ? ("Rs " + v.getPrice() + "/hr") : "not set")));

        if (v.getLocationUrl() != null && !v.getLocationUrl().trim().isEmpty()) {
            Button openMap = PremiumUI.blueButton("📍 Open in Google Maps");
            final String link = v.getLocationUrl().trim();
            openMap.setOnAction(e -> Homepage.openUrl(link));
            info.getChildren().add(openMap);
        } else {
            info.getChildren().add(PremiumUI.small("No Google Maps link provided."));
        }

        body.getChildren().add(info);
        previewCard.getChildren().add(body);
    }

    /** Load every venue listing (seeded + approved partners) with live prices. */
    private void loadVenues() {
        venues.clear();
        for (VenueModel v : com.sport.util.Recency.newestFirstById(VenueController.getAllVenues(), VenueModel::getId)) {
            String name = v.getName() == null ? "Venue" : v.getName();
            String sport = (v.getSport() == null || v.getSport().trim().isEmpty()) ? "Multi-Sport" : v.getSport();
            String area = (v.getArea() == null || v.getArea().trim().isEmpty()) ? "Pune" : v.getArea();
            int price = v.getPrice();
            String priceText = price > 0 ? ("Rs " + price + "/hr") : "not set";
            String rating = v.getRating() > 0 ? (v.getRating() + " stars") : "new";
            String status = (v.getStatus() == null || v.getStatus().trim().isEmpty()) ? "LIVE" : v.getStatus();
            VenueRow row = new VenueRow(name, sport, area, priceText, rating, status);
            row.setRef(v);
            venues.add(row);
        }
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
