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

public class TournamentsView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("LIVE NOW");
        title.setFont(Font.font("Arial", 28));
        title.setStyle("-fx-font-weight: bold;");

        Label subtitle = new Label("Tournaments accepting registrations");
        subtitle.setFont(Font.font("Arial", 18));
        subtitle.setStyle("-fx-text-fill: #555;");

        Label desc = new Label("Register your team, pay the entry fee and track fixtures in real time.");
        desc.setStyle("-fx-text-fill: #444;");

        HBox tournamentGrid = new HBox(20);
        tournamentGrid.setAlignment(Pos.CENTER_LEFT);
        tournamentGrid.getChildren().addAll(
            createTournamentCard("Pune Turf Cup", "Cricket", "Entry: ₹5000"),
            createTournamentCard("Monsoon Box League", "Boxing", "Entry: ₹3000"),
            createTournamentCard("Smash Open", "Badminton", "Entry: ₹2000")
        );

        content.getChildren().addAll(title, subtitle, desc, tournamentGrid);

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

    private VBox createTournamentCard(String name, String sport, String entry) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(200);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label sportLabel = new Label(sport);
        sportLabel.setStyle("-fx-text-fill: #555;");
        Label entryLabel = new Label(entry);
        entryLabel.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
        card.getChildren().addAll(nameLabel, sportLabel, entryLabel);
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

public class TournamentsView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("LIVE NOW");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label subtitle = new Label("Tournaments accepting registrations");
        subtitle.setFont(Font.font("System", 18));
        subtitle.setStyle("-fx-text-fill: #555555;");

        HBox tGrid = new HBox(20);
        tGrid.getChildren().addAll(
                createTournamentCard("Pune Turf Cup 2026", "Football", "22-24 Aug 2026", "₹3,500", "₹60,000"),
                createTournamentCard("Monsoon Box League", "Cricket", "30 Aug 2026", "₹2,500", "₹35,000"),
                createTournamentCard("Smash Open", "Badminton", "6 Sep 2026", "₹900", "₹20,000")
        );

        content.getChildren().addAll(title, subtitle, tGrid);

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

    private VBox createTournamentCard(String name, String sport, String dates, String fee, String prize) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15, 15, 15, 15));
        card.setPrefWidth(280);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label n = new Label(name);
        n.setFont(Font.font("System", FontWeight.BOLD, 16));
        Label s = new Label("Sport: " + sport);
        s.setStyle("-fx-text-fill: #555555;");
        Label d = new Label("Dates: " + dates);
        d.setStyle("-fx-text-fill: #888888;");
        Label f = new Label("Entry Fee: " + fee);
        f.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
        Label p = new Label("Prize Pool: " + prize);
        p.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Button btn = new Button("View Details");
        btn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-cursor: hand;");
        btn.setOnAction(e -> new TournamentDetailView(name, sport, dates, fee, prize).run());

        card.getChildren().addAll(n, s, d, f, p, btn);
        HomeView.applyHoverEffect(card);
        return card;
    }
}*/


import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TournamentsView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        Label title = new Label("TOURNAMENTS & LEAGUES");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label sub = new Label("Register your squad for upcoming weekend tournaments across Pune.");
        sub.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        VBox tourneyList = new VBox(16);
        tourneyList.getChildren().addAll(
                createTournamentRow("Pune Turf Cup 2026", "⚽ Football • 5-a-side Knockouts", "22–24 Aug 2026 @ Turf Arena Baner", "12/16 teams", "₹60,000 Prize Pool", "₹3,500/team", 1),
                createTournamentRow("Monsoon Box Cricket League", "🏏 Cricket • 8 Overs Round Robin", "30 Aug 2026 @ Greenfield Cricket Hub", "6/12 teams", "₹35,000 Prize Pool", "₹2,500/team", 2),
                createTournamentRow("SmashPoint Doubles Open", "🏸 Badminton • Open Doubles", "6 Sep 2026 @ SmashPoint Kothrud", "24/32 teams", "₹20,000 Prize Pool", "₹900/team", 3)
        );

        content.getChildren().addAll(title, sub, tourneyList);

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

    private VBox createTournamentRow(String name, String format, String dateLoc, String teams, String prize, String fee, int id) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");

        HBox top = new HBox();
        Label lblName = new Label(name);
        lblName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        lblName.setStyle("-fx-text-fill: #c9d1d9;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label lblFee = new Label(fee);
        lblFee.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblFee.setStyle("-fx-text-fill: #28a745;");

        top.getChildren().addAll(lblName, sp, lblFee);

        Label lblFormat = new Label(format + "  •  " + dateLoc);
        lblFormat.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        HBox bottom = new HBox();
        Label lblMeta = new Label("👥 " + teams + "  •  🏆 " + prize);
        lblMeta.setStyle("-fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 13px;");

        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        Button btnView = new Button("Register Team");
        btnView.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 18; -fx-background-radius: 6px; -fx-cursor: hand;");
        btnView.setOnAction(e -> new TournamentDetailView(id).run());

        bottom.getChildren().addAll(lblMeta, sp2, btnView);
        card.getChildren().addAll(top, lblFormat, bottom);
        return card;
    }
}