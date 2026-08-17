package com.sport.view.Homepage;

import com.sport.controller.CoachController.CoachController;
import com.sport.model.coachmodel.CoachModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;

public class CoachesView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setStyle("-fx-background-color: white;");

        Label title = new Label("COACH MARKETPLACE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label sub = new Label("Find Your Coach — Verified sports instructors across Pune with structured curriculum.");
        sub.setStyle("-fx-text-fill: #555555; -fx-font-size: 15px;");

        VBox coachList = new VBox(18);
        ArrayList<CoachModel> coaches = CoachController.getAllCoaches();

        for (CoachModel c : coaches) {
            VBox card = new VBox(12);
            card.setPadding(new Insets(20));
            card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-background-radius: 12px; -fx-border-radius: 12px;");

            HBox header = new HBox(15);
            header.setAlignment(Pos.CENTER_LEFT);

            Label avatar = new Label(c.getName().substring(0, Math.min(2, c.getName().length())).toUpperCase());
            avatar.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 16; -fx-background-radius: 30px; -fx-font-size: 16px;");

            VBox meta = new VBox(3);
            Label name = new Label(c.getName());
            name.setFont(Font.font("System", FontWeight.BOLD, 18));
            Label details = new Label(c.getSport() + " Coach • " + c.getLocation() + " • ⭐ " + c.getRating() + " rating");
            details.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");
            meta.getChildren().addAll(name, details);

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label price = new Label("₹" + c.getPricePerSession() + " / session");
            price.setFont(Font.font("System", FontWeight.BOLD, 16));
            price.setStyle("-fx-text-fill: #28a745;");

            header.getChildren().addAll(avatar, meta, sp, price);

            Label bio = new Label(c.getBio());
            bio.setStyle("-fx-text-fill: #444444; -fx-font-size: 14px;");

            HBox actions = new HBox(12);
            Button btnView = new Button("View Full Profile");
            btnView.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 6px; -fx-cursor: hand;");
            btnView.setOnAction(e -> new CoachProfileView(c.getId()).run());

            Button btnBook = new Button("Book 1-on-1 Session");
            btnBook.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 6px; -fx-cursor: hand;");
            btnBook.setOnAction(e -> new CoachProfileView(c.getId()).run());

            actions.getChildren().addAll(btnView, btnBook);
            card.getChildren().addAll(header, bio, actions);

            card.setCursor(Cursor.HAND);
            String baseStyle = card.getStyle();
            card.setOnMouseEntered(e -> {
                card.setScaleX(1.01);
                card.setScaleY(1.01);
                card.setStyle(baseStyle + "; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 10, 0, 0, 4);");
            });
            card.setOnMouseExited(e -> {
                card.setScaleX(1.0);
                card.setScaleY(1.0);
                card.setStyle(baseStyle);
            });

            coachList.getChildren().add(card);
        }

        content.getChildren().addAll(title, sub, coachList);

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

