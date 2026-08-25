package com.sport.view.CoachView;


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

public class CoachAvailabilityView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 40, 25, 40));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = new Button("← Back to Coach Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new CoachDashboardView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Weekly Training Availability");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox days = new VBox(10);
        String[] dNames = {"Monday: 6:00 AM – 10:00 AM, 4:00 PM – 8:00 PM", "Tuesday: 6:00 AM – 10:00 AM", "Wednesday: 4:00 PM – 8:00 PM", "Saturday: 6:00 AM – 12:00 PM"};
        for (String d : dNames) {
            Label dl = new Label("📅 " + d);
            dl.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-text-fill: #c9d1d9; -fx-padding: 10 14; -fx-background-radius: 8px;");
            days.getChildren().add(dl);
        }

        content.getChildren().addAll(topBar, title, days);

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
}
