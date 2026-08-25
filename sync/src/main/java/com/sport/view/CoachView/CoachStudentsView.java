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

public class CoachStudentsView implements Runnable {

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

        Label title = new Label("Enrolled Athletes");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox list = new VBox(12);
        list.getChildren().addAll(
                createStudentRow("Ishita Kulkarni", "Badminton (Intermediate)", "92% Attendance"),
                createStudentRow("Arjun Mehta", "Cricket (Fast Bowling)", "88% Attendance"),
                createStudentRow("Sneha Rane", "Football (Striker)", "95% Attendance")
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

    private VBox createStudentRow(String name, String sport, String att) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 8px;");

        Label n = new Label(name);
        n.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        n.setStyle("-fx-text-fill: #c9d1d9;");

        Label sub = new Label(sport + " • " + att);
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        box.getChildren().addAll(n, sub);
        return box;
    }
}
