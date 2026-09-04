package com.sport.view.Homepage;



import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AboutView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 60, 30, 60));
        content.setStyle("-fx-background-color: #0d1117;");

        Label badge = new Label("ABOUT SPORTSYNC");
        badge.setStyle("-fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label title = new Label("We're building the sports operating system for India.");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #c9d1d9;");
        title.setWrapText(true);

        Label story = new Label("SportSync connects sports enthusiasts, court owners, and professional trainers into a single synchronized network. We eliminate manual phone bookings and provide instant live slots, digital passes, and transparent match analytics.");
        story.setFont(Font.font("Segoe UI", 15));
        story.setStyle("-fx-text-fill: #8b949e;");
        story.setWrapText(true);

        // Live platform figures (recomputed every time the page is opened).
        HBox stats = new HBox(30);
        stats.getChildren().addAll(
                createStatCard(com.sport.controller.StatsController.PlatformStats.venueLabel(), "Venues onboarded"),
                createStatCard(com.sport.controller.StatsController.PlatformStats.coachesLabel(), "Verified coaches"),
                createStatCard(com.sport.controller.StatsController.PlatformStats.bookingsLabel(), "Bookings confirmed")
        );

        content.getChildren().addAll(badge, title, story, stats);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private VBox createStatCard(String num, String label) {
        VBox box = new VBox(6);
        box.setPrefWidth(220);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10px;");

        Label lblNum = new Label(num);
        lblNum.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        lblNum.setStyle("-fx-text-fill: #58a6ff;");

        Label lblText = new Label(label);
        lblText.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        box.getChildren().addAll(lblNum, lblText);
        return box;
    }
}