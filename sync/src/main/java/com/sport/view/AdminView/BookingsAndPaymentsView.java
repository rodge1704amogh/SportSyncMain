package com.sport.view.AdminView;

import com.sport.view.Shared.DarkTable;
import com.sport.controller.PlayerController.BookingController;
import com.sport.model.PlayerModel.BookingModel;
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

public class BookingsAndPaymentsView extends BorderPane {

    private final TableView<BookingModel> table = DarkTable.styled(new TableView<>());
    private Label bookingsBadge;
    private Label revenueBadge;
    private Label paidBadge;
    private Label statusLine;

    public BookingsAndPaymentsView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Label title = PremiumUI.title("Bookings & payments", 28);
        Label subtitle = PremiumUI.subtitle("Every booking on the platform, live from Firestore - with amounts and payment status.");

        bookingsBadge = PremiumUI.badge("0 BOOKINGS", PremiumUI.BLUE);
        revenueBadge = PremiumUI.badge("Rs 0 REVENUE", PremiumUI.GREEN);
        paidBadge = PremiumUI.badge("0 PAID", PremiumUI.GOLD);

        HBox header = new HBox(12, title, PremiumUI.spacer(), bookingsBadge, revenueBadge, paidBadge);

        buildTable();

        Button refresh = PremiumUI.blueButton("Refresh");
        refresh.setOnAction(e -> loadBookings());

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, refresh, statusLine);
        actions.setPadding(new Insets(4, 0, 10, 0));

        VBox box = new VBox(10, header, subtitle, actions, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(box);

        loadBookings();
    }

    private void buildTable() {
        TableColumn<BookingModel, String> idCol = new TableColumn<>("Booking");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBookingId()));
        idCol.setPrefWidth(120);

        TableColumn<BookingModel, String> playerCol = new TableColumn<>("Player");
        playerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPlayerName()));
        playerCol.setPrefWidth(160);

        TableColumn<BookingModel, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVenueName()));
        venueCol.setPrefWidth(190);

        TableColumn<BookingModel, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBookingDate()));
        dateCol.setPrefWidth(120);

        TableColumn<BookingModel, String> slotCol = new TableColumn<>("Slot");
        slotCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimeSlot()));
        slotCol.setPrefWidth(120);

        TableColumn<BookingModel, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> new SimpleStringProperty("Rs " + data.getValue().getAmount()));
        amountCol.setPrefWidth(100);

        TableColumn<BookingModel, String> payCol = new TableColumn<>("Payment");
        payCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getPaymentStatus() == null ? "PENDING" : data.getValue().getPaymentStatus()));
        payCol.setPrefWidth(110);
        payCol.setCellFactory(col -> new TableCell<BookingModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = "#d29922";

                    if ("PAID".equalsIgnoreCase(item)) {
                        color = "#3fb950";
                    } else if ("FAILED".equalsIgnoreCase(item)) {
                        color = "#f85149";
                    }

                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        table.getColumns().addAll(idCol, playerCol, venueCol, dateCol, slotCol, amountCol, payCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No bookings yet - they appear here the moment players book."));
    }

    private void loadBookings() {
        ArrayList<BookingModel> bookings = BookingController.getAllBookings();

        int total = 0;
        int paid = 0;

        for (BookingModel booking : bookings) {
            String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                continue; // refunded - excluded from revenue and paid count
            }
            total += booking.getAmount();

            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                paid++;
            }
        }

        bookingsBadge.setText(bookings.size() + " BOOKINGS");
        revenueBadge.setText("Rs " + total + " REVENUE");
        paidBadge.setText(paid + " PAID");

        table.setItems(FXCollections.observableArrayList(bookings));
        statusLine.setText("Ledger loaded");
    }
}
