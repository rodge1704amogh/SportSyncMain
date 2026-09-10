package com.sport.view.Homepage;




import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachDashboardView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("Coach Dashboard");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        HBox statsBox = new HBox(20);
        statsBox.getChildren().addAll(
                createStatCard("Total Sessions", "46"),
                createStatCard("Active Students", "12"),
                createStatCard("Monthly Earnings", "₹31,000")
        );

        Label upcomingTitle = new Label("Upcoming Sessions");
        upcomingTitle.setFont(Font.font("System", FontWeight.BOLD, 20));

        VBox sessionsList = new VBox(10);
        sessionsList.getChildren().addAll(
                createSessionItem("Ishita Kulkarni", "Badminton - Singles", "Today, 6:00 PM"),
                createSessionItem("Aditya Rane", "Footwork Drill", "Tomorrow, 7:30 AM"),
                createSessionItem("Tanvi Bhosale", "Net Play & Defense", "15 Aug 2026, 6:00 PM")
        );

        content.getChildren().addAll(title, statsBox, upcomingTitle, sessionsList);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private VBox createStatCard(String header, String val) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(20, 20, 20, 20));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label h = new Label(header);
        h.setStyle("-fx-text-fill: #555555;");
        Label v = new Label(val);
        v.setFont(Font.font("System", FontWeight.BOLD, 22));
        v.setStyle("-fx-text-fill: #1a3a2e;");

        card.getChildren().addAll(h, v);
        HomeView.applyHoverEffect(card);
        return card;
    }

    private HBox createSessionItem(String student, String topic, String time) {
        HBox item = new HBox(15);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setAlignment(Pos.CENTER_LEFT);
        item.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox left = new VBox(2);
        Label s = new Label(student);
        s.setFont(Font.font("System", FontWeight.BOLD, 14));
        Label tp = new Label(topic);
        tp.setStyle("-fx-text-fill: #555555;");
        left.getChildren().addAll(s, tp);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label t = new Label(time);
        t.setStyle("-fx-text-fill: #2d5a4a; -fx-font-weight: bold;");

        item.getChildren().addAll(left, spacer, t);
        return item;
    }
}