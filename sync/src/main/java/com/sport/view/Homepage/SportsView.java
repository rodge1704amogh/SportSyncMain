package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;


import com.sport.view.Shared.AuthGuard;
/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class SportsView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("SPORTS");
        title.setFont(Font.font("Arial", 28));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label("Pick a sport, we'll do the rest");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setStyle("-fx-text-fill: #555;");

        HBox sportsGrid = new HBox(20);
        sportsGrid.setAlignment(Pos.CENTER_LEFT);
        sportsGrid.getChildren().addAll(
            createSportCard("🏏 Cricket"),
            createSportCard("⚽ Football"),
            createSportCard("🏸 Badminton"),
            createSportCard("🏊 Swimming"),
            createSportCard("🏀 Basketball")
        );

        Label popularTitle = new Label("🔥 Venues players are booking today");
        popularTitle.setFont(Font.font("Arial", 18));
        popularTitle.setStyle("-fx-font-weight: bold;");

        HBox venueCards = new HBox(20);
        venueCards.setAlignment(Pos.CENTER_LEFT);
        venueCards.getChildren().addAll(
            createVenueCard("Turf Arena", "Baner"),
            createVenueCard("Smash Point", "Kothrud"),
            createVenueCard("Greenfield Cricket", "Hinjawadi")
        );

        content.getChildren().addAll(title, subtitle, sportsGrid, popularTitle, venueCards);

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

    private VBox createSportCard(String emojiName) {
        VBox card = new VBox();
        card.setPadding(new Insets(20, 30, 20, 30));
        card.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ddd; -fx-border-radius: 10; -fx-background-radius: 10;");
        card.setAlignment(Pos.CENTER);
        Label label = new Label(emojiName);
        label.setFont(Font.font("Arial", 18));
        card.getChildren().add(label);
        return card;
    }

    private VBox createVenueCard(String name, String location) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(180);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold;");
        Label locLabel = new Label(location);
        locLabel.setStyle("-fx-text-fill: #666;");
        card.getChildren().addAll(nameLabel, locLabel);
        return card;
    }
}
*/



/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SportsView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("SPORTS");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label subtitle = new Label("Pick a sport, we'll do the rest");
        subtitle.setFont(Font.font("System", 18));
        subtitle.setStyle("-fx-text-fill: #555555;");

        HBox sportsGrid = new HBox(15);
        String[] sports = {"🏏 Cricket", "⚽ Football", "🏸 Badminton", "🏊 Swimming", "🏀 Basketball"};
        for (String sport : sports) {
            VBox card = new VBox(10);
            card.setAlignment(Pos.CENTER);
            card.setPrefSize(180, 120);
            card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;");
            Label sLbl = new Label(sport);
            sLbl.setFont(Font.font("System", FontWeight.BOLD, 16));
            card.getChildren().add(sLbl);
            HomeView.applyHoverEffect(card);
            card.setOnMouseClicked(e -> new ExploreView().run());
            sportsGrid.getChildren().add(card);
        }

        Label popularHeader = new Label("Popular Venues");
        popularHeader.setFont(Font.font("System", FontWeight.BOLD, 22));
        popularHeader.setStyle("-fx-text-fill: #1a1a2e;");

        HBox venueGrid = new HBox(20);
        venueGrid.getChildren().addAll(
                createVenueCard("Turf Arena Baner", "Baner, Pune", "Football & Cricket", 1),
                createVenueCard("SmashPoint Badminton", "Kothrud, Pune", "Badminton & Pickleball", 2),
                createVenueCard("Greenfield Cricket Hub", "Hinjawadi, Pune", "Cricket & Box Turf", 3)
        );

        content.getChildren().addAll(title, subtitle, sportsGrid, popularHeader, venueGrid);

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

    private VBox createVenueCard(String name, String location, String sports, int id) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15, 15, 15, 15));
        card.setPrefWidth(260);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label n = new Label(name);
        n.setFont(Font.font("System", FontWeight.BOLD, 16));
        Label l = new Label("📍 " + location);
        l.setStyle("-fx-text-fill: #555555;");
        Label s = new Label("🏷️ " + sports);
        s.setStyle("-fx-text-fill: #888888;");

        Button btn = new Button("View Venue");
        btn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-cursor: hand;");
        btn.setOnAction(e -> new VenueDetailView(id).run());

        card.getChildren().addAll(n, l, s, btn);
        HomeView.applyHoverEffect(card);
        return card;
    }
}*/


import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SportsView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        Label title = new Label("ALL SPORTS");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label sub = new Label("Pick a sport to explore verified courts, available time slots and specialized coaches.");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        HBox grid1 = new HBox(16);
        grid1.getChildren().addAll(
                createSportTile("🏏 Cricket", "42 venues nearby", "Indoor nets & box pitches"),
                createSportTile("⚽ Football", "38 venues nearby", "5-a-side & 7-a-side turfs"),
                createSportTile("🏸 Badminton", "56 venues nearby", "BWF-standard wooden courts"),
                createSportTile("🏓 Pickleball", "17 venues nearby", "Synthetic outdoor courts")
        );

        HBox grid2 = new HBox(16);
        grid2.getChildren().addAll(
                createSportTile("🎾 Tennis", "21 venues nearby", "Clay & hard court options"),
                createSportTile("🏊 Swimming", "14 venues nearby", "Olympic 25m & 50m pools"),
                createSportTile("🎮 Gaming Lounge", "23 venues nearby", "PS5 & tournament hubs"),
                createSportTile("🎱 8-Ball Pool", "19 venues nearby", "Standard English tables")
        );

        content.getChildren().addAll(title, sub, grid1, grid2);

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

    private VBox createSportTile(String name, String count, String desc) {
        VBox box = new VBox(8);
        box.setPrefWidth(270);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        Label lblName = new Label(name);
        lblName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        lblName.setStyle("-fx-text-fill: #c9d1d9;");

        Label lblCount = new Label(count);
        lblCount.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label lblDesc = new Label(desc);
        lblDesc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");

        box.getChildren().addAll(lblName, lblCount, lblDesc);
        box.setCursor(Cursor.HAND);
        box.setOnMouseClicked(e -> AuthGuard.requirePlayer(() -> new ExploreView().run()));
        return box;
    }
}