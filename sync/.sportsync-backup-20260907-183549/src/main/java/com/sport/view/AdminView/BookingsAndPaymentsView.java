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
    private Label waitlistBadge;

    /** Cancels the highlighted row via the shared pipeline (refund flag, notifications, waitlist hand-off). */
    private void cancelSelected() {
        BookingModel b = table.getSelectionModel().getSelectedItem();
        javafx.scene.control.Alert a;
        if (b == null) {
            a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            com.sport.view.Shared.AppTheme.own(a);
            a.setTitle("Cancel booking");
            a.setHeaderText("Select a booking first");
            a.setContentText("Click a row in the ledger, then Cancel selected booking.");
            a.showAndWait();
            return;
        }
        javafx.scene.control.TextInputDialog why = new javafx.scene.control.TextInputDialog();
        com.sport.view.Shared.AppTheme.own(why);
        why.setTitle("Cancel booking");
        why.setHeaderText("Cancel " + b.getBookingId() + " (" + b.getPlayerName() + " \u2022 " + b.getVenueName()
                + ", " + b.getBookingDate() + " " + b.getTimeSlot() + ")?");
        why.setContentText("Reason shown to the player:");
        java.util.Optional<String> reason = why.showAndWait();
        if (!reason.isPresent()) {
            return;
        }
        BookingController.CancelResult r = BookingController.cancelBooking(
                b.getBookingId(), "ADMIN", com.sport.view.Shared.AppSession.getEmail(), reason.get());
        a = new javafx.scene.control.Alert(r.ok() ? javafx.scene.control.Alert.AlertType.INFORMATION
                                                   : javafx.scene.control.Alert.AlertType.WARNING);
        com.sport.view.Shared.AppTheme.own(a);
        a.setTitle(r.ok() ? "Booking cancelled" : "Couldn't cancel");
        a.setHeaderText(r.ok() ? b.getBookingId() + " cancelled" : "Not cancelled");
        a.setContentText(r.ok()
                ? (r.refundFlagged ? "Payment flagged REFUND_PENDING. " : "")
                    + (r.seatOfferedToWaitlist ? "The slot was handed to the first player on its waitlist."
                                               : "No one was waiting - the slot is back on sale.")
                : r.error);
        a.showAndWait();
        loadBookings();
    }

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

        // Admin override: cancel any future booking - the freed hour goes straight to the waitlist.
        Button cancelBtn = PremiumUI.ghostButton("Cancel selected booking");
        cancelBtn.setStyle(cancelBtn.getStyle() + "-fx-text-fill: #f85149;");
        cancelBtn.setOnAction(e -> cancelSelected());

        waitlistBadge = PremiumUI.badge("WAITLIST: 0 WAITING", PremiumUI.GOLD);

        statusLine = PremiumUI.small("");

        HBox actions = new HBox(12, refresh, cancelBtn, waitlistBadge, statusLine);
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

        TableColumn<BookingModel, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatus() == null || data.getValue().getStatus().trim().isEmpty()
                        ? "CONFIRMED" : data.getValue().getStatus().toUpperCase()));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<BookingModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    String color = item.contains("CANCEL") ? "#f85149" : item.contains("COMPLETED") ? "#58a6ff" : "#3fb950";
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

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
                    } else if (item.toUpperCase().contains("REFUND")) {
                        color = "#a371f7";
                    }

                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 12px;");
                }
            }
        });

        table.getColumns().addAll(idCol, playerCol, venueCol, dateCol, slotCol, amountCol, statusCol, payCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No bookings yet - they appear here the moment players book."));
    }

    private void loadBookings() {
        // Newest first: latest bookedAt on top (falls back to latest inserted).
        ArrayList<BookingModel> bookings = com.sport.util.Recency.newestFirst(BookingController.getAllBookings(), BookingModel::getBookedAt);

        int total = 0;
        int paid = 0;

        for (BookingModel booking : bookings) {
            String st = booking.getStatus() == null ? "" : booking.getStatus().toUpperCase();
            if (st.contains("CANCEL")) {
                continue; // cancelled bookings are not revenue
            }
            total += booking.getAmount();

            if ("PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                paid++;
            }
        }

        // Waitlist ledger across the whole platform (engine state, live).
        try {
            int waiting = 0, offered = 0, filled = 0;
            for (com.sport.model.WaitlistModel.WaitlistModel w : com.sport.dao.WaitlistDao.WaitlistDao.getAll()) {
                if (w == null) {
                    continue;
                }
                if (com.sport.model.WaitlistModel.WaitlistModel.WAITING.equals(w.getStatus())) waiting++;
                if (com.sport.model.WaitlistModel.WaitlistModel.OFFERED.equals(w.getStatus())) offered++;
                if (com.sport.model.WaitlistModel.WaitlistModel.BOOKED.equals(w.getStatus())) filled++;
            }
            if (waitlistBadge != null) {
                waitlistBadge.setText("WAITLIST: " + waiting + " WAITING \u2022 " + offered + " OFFERED \u2022 " + filled + " AUTO-FILLED");
            }
        } catch (Exception ignored) {
        }

        bookingsBadge.setText(bookings.size() + " BOOKINGS");
        revenueBadge.setText("Rs " + total + " REVENUE");
        paidBadge.setText(paid + " PAID");

        table.setItems(FXCollections.observableArrayList(bookings));
        statusLine.setText("Ledger loaded");
    }
}
