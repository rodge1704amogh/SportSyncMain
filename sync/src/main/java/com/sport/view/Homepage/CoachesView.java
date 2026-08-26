package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;


import com.sport.view.Shared.AuthGuard;
import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import java.util.ArrayList;

public class CoachesView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("COACH MARKETPLACE");
        title.setFont(Font.font("Arial", 28));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label("Find Your Coach");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setStyle("-fx-text-fill: #555;");

        Label desc = new Label("A coach for every sport and skill - cricket technique, badminton footwork, open-water swimming or sports conditioning.");
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #444;");

        HBox coachGrid = new HBox(20);
        coachGrid.setAlignment(Pos.CENTER_LEFT);
        

        ArrayList<CoachModel> coaches = CoachController.getAllCoaches();
        for (CoachModel coach : coaches) {
            coachGrid.getChildren().add(
                createCoachCard(
                    coach.getName(),
                    coach.getSport(),
                    coach.getRating() + " ⭐"
                )
            );
        }

        content.getChildren().addAll(title, subtitle, desc, coachGrid);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }

    private VBox createCoachCard(String name, String sport, String rating) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(200);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label sportLabel = new Label(sport);
        sportLabel.setStyle("-fx-text-fill: #555;");
        Label ratingLabel = new Label(rating);
        ratingLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
        card.getChildren().addAll(nameLabel, sportLabel, ratingLabel);
        return card;
    }
}
*/

/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;

public class CoachesView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("COACH MARKETPLACE");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label subtitle = new Label("Find Your Coach");
        subtitle.setFont(Font.font("System", 18));
        subtitle.setStyle("-fx-text-fill: #555555;");

        Label desc = new Label("Browse verified coaches across Pune to refine your technique and boost game fitness.");
        desc.setFont(Font.font("System", 14));
        desc.setStyle("-fx-text-fill: #888888;");

        HBox coachCardsBox = new HBox(20);
        ArrayList<CoachModel> coaches = CoachController.getAllCoaches();
        for (CoachModel cm : coaches) {
            VBox card = new VBox(10);
            card.setPadding(new Insets(15, 15, 15, 15));
            card.setPrefWidth(260);
            card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

            Label name = new Label(cm.getName());
            name.setFont(Font.font("System", FontWeight.BOLD, 16));
            Label sport = new Label("Sport: " + cm.getSport() + " (" + cm.getLocation() + ")");
            sport.setStyle("-fx-text-fill: #555555;");
            Label rating = new Label("⭐ " + cm.getRating());
            rating.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
            Label price = new Label("₹" + cm.getPricePerSession() + " / session");
            price.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");

            Button profileBtn = new Button("View Profile");
            profileBtn.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-cursor: hand;");
            profileBtn.setOnAction(e -> new CoachProfileView(cm.getName(), cm.getSport(), cm.getRating()).run());

            card.getChildren().addAll(name, sport, rating, price, profileBtn);
            HomeView.applyHoverEffect(card);
            coachCardsBox.getChildren().add(card);
        }

        content.getChildren().addAll(title, subtitle, desc, coachCardsBox);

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
}*/


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;

public class CoachesView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        Label title = new Label("COACH MARKETPLACE");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label sub = new Label("Connect with certified trainers for 1-on-1 private training across Pune.");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        VBox coachList = new VBox(16);
        ArrayList<CoachModel> coaches = CoachController.getAllCoaches();

        for (CoachModel c : coaches) {
            VBox card = new VBox(12);
            card.setPadding(new Insets(18));
            card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

            HBox header = new HBox(14);
            header.setAlignment(Pos.CENTER_LEFT);

            Label avatar = new Label(c.getName().substring(0, Math.min(2, c.getName().length())).toUpperCase());
            avatar.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-padding: 10 14; -fx-background-radius: 25px; -fx-font-size: 15px;");

            VBox meta = new VBox(2);
            Label name = new Label(c.getName());
            name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
            name.setStyle("-fx-text-fill: #c9d1d9;");

            Label details = new Label(c.getSport() + " Coach • " + c.getLocation() + " • ⭐ " + c.getRating());
            details.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");
            meta.getChildren().addAll(name, details);

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label price = new Label("₹" + c.getPricePerSession() + "/session");
            price.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
            price.setStyle("-fx-text-fill: #28a745;");

            header.getChildren().addAll(avatar, meta, sp, price);

            Label bio = new Label(c.getBio());
            bio.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

            HBox actions = new HBox(12);
            Button btnView = new Button("View Full Profile");
            btnView.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 16; -fx-background-radius: 6px; -fx-cursor: hand;");
            final int cid = c.getId();
            btnView.setOnAction(e -> new CoachProfileView(cid).run());

            actions.getChildren().add(btnView);
            card.getChildren().addAll(header, bio, actions);
            coachList.getChildren().add(card);
        }

        content.getChildren().addAll(title, sub, coachList);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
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