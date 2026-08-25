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

public class PartnerVenuesView implements Runnable {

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

        Label title = new Label("Manage Listed Venues");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox list = new VBox(14);
        list.getChildren().addAll(
                createVenueRow("Turf Arena Baner", "5-a-side Football Turf", "Baner, Pune", "Active", "₹900/hr"),
                createVenueRow("Smash Point Hub", "3 Indoor Badminton Courts", "Kothrud, Pune", "Active", "₹400/hr")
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

    private VBox createVenueRow(String name, String type, String loc, String status, String rate) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10px;");

        HBox top = new HBox();
        Label lblName = new Label(name);
        lblName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblName.setStyle("-fx-text-fill: #c9d1d9;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label lblRate = new Label(rate);
        lblRate.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        lblRate.setStyle("-fx-text-fill: #28a745;");

        top.getChildren().addAll(lblName, sp, lblRate);

        Label lblSub = new Label(type + " • " + loc + " • Status: " + status);
        lblSub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        box.getChildren().addAll(top, lblSub);
        return box;
    }
}
