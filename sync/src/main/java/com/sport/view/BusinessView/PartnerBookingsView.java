package com.sport.view.BusinessView;


import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerBookingsView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 40, 25, 40));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = new Button("← Back to Partner Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new PartnerDashboardView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Incoming Facility Bookings");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox list = new VBox(12);
        list.getChildren().addAll(
                createBookingCard("SS-8241KD", "Aarav Shinde", "Turf Arena Baner", "7:00 PM – 8:00 PM", "₹1,125", "Paid"),
                createBookingCard("SS-8107PB", "Priya Nair", "Smash Point Hub", "6:00 AM – 7:00 AM", "₹400", "Paid")
        );

        content.getChildren().addAll(topBar, title, list);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private VBox createBookingCard(String id, String player, String venue, String time, String amt, String status) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 8px;");

        HBox row = new HBox();
        Label lblId = new Label(id + " — " + player);
        lblId.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lblId.setStyle("-fx-text-fill: #c9d1d9;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label lblAmt = new Label(amt + " (" + status + ")");
        lblAmt.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lblAmt.setStyle("-fx-text-fill: #28a745;");

        row.getChildren().addAll(lblId, sp, lblAmt);

        Label lblMeta = new Label(venue + " • Time Slot: " + time);
        lblMeta.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        box.getChildren().addAll(row, lblMeta);
        return box;
    }
}
