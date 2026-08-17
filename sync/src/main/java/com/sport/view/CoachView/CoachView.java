package com.sport.view.CoachView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(40, 40, 40, 40));
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-background-color: white;");

        Label title = new Label("Coach View");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label sub = new Label("Publish your training availability, view student progress, and collect fees.");
        sub.setStyle("-fx-text-fill: #555555; -fx-font-size: 15px;");

        content.getChildren().addAll(title, sub);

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
}
