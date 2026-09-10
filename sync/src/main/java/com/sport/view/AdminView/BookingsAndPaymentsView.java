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
    private final VBox refundBox = new VBox(8);
    private Label refundTitle;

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

        // Refund queue: every cancelled paid booking waits here until an admin settles it.
        VBox refundCard = PremiumUI.card();
        refundTitle = PremiumUI.title("Refund queue", 18);
        Label refundHint = PremiumUI.small("Paid bookings that were cancelled (player, partner, coach, admin or tournament cancellation). "
                + "Issue the refund in Razorpay, then mark it here - the player is told in-app"
                + (com.sport.dao.EmailDao.EmailApiClient.isConfigured() ? " and by e-mail." : " (e-mail off)."));
        refundHint.setWrapText(true);
        refundCard.getChildren().addAll(refundTitle, refundHint, refundBox);
        refundCard.setId("refund-queue");

        VBox box = new VBox(10, header, subtitle, actions, table, refundCard);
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
        renderRefundQueue();
    }

    private void renderRefundQueue() {
        ArrayList<BookingModel> queue = com.sport.util.Recency.newestFirst(BookingController.getRefundQueue(), BookingModel::getBookedAt);
        int amount = BookingController.refundQueueAmount();
        refundTitle.setText("Refund queue \u2022 " + queue.size() + " pending \u2022 Rs " + amount);
        refundBox.getChildren().clear();
        if (queue.isEmpty()) {
            Label none = PremiumUI.small("Nothing to refund - every cancelled paid booking has been settled.");
            none.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
            refundBox.getChildren().add(none);
            return;
        }
        for (BookingModel b : queue) {
            HBox row = new HBox(12);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10px; -fx-border-radius: 10px;");
            Label who = PremiumUI.small(b.getBookingId() + "  \u2022  " + b.getPlayerName() + " <" + b.getPlayerEmail() + ">  \u2022  "
                    + b.getVenueName() + "  \u2022  " + b.getBookingDate() + " " + b.getTimeSlot());
            who.setWrapText(true);
            HBox.setHgrow(who, Priority.ALWAYS);
            Label amt = PremiumUI.badge("Rs " + b.getAmount(), PremiumUI.PURPLE);
            amt.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            Button done = PremiumUI.blueButton("Mark refunded");
            done.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            done.setOnAction(e -> {
                boolean ok = BookingController.markRefunded(b.getBookingId(), com.sport.view.Shared.AppSession.getEmail());
                loadBookings(); // refreshes the ledger + queue (and resets the status line) ...
                if (ok) {       // ... so the confirmation is written afterwards and stays visible
                    statusLine.setText("Refund of Rs " + b.getAmount() + " for " + b.getBookingId() + " marked as issued - player notified.");
                    statusLine.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                } else {
                    statusLine.setText(b.getBookingId() + " is no longer waiting for a refund.");
                    statusLine.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
                }
            });
            row.getChildren().addAll(who, amt, done);
            refundBox.getChildren().add(row);
        }
    }
}
