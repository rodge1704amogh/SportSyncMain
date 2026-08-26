package com.sport.view.Homepage;


import com.sport.view.Shared.AuthGuard;
/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class TournamentDetailView implements Runnable {
    private String tournamentSlug;

    public TournamentDetailView(String slug) {
        this.tournamentSlug = slug;
    }

    public TournamentDetailView() {
        this("default-tournament");
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label name = new Label("Pune Turf Cup");
        name.setFont(Font.font("Arial", 28));
        name.setStyle("-fx-font-weight: bold;");

        Label sport = new Label("Cricket Tournament");
        sport.setFont(Font.font("Arial", 16));
        sport.setStyle("-fx-text-fill: #555;");

        Label dates = new Label("20-25 December 2025 • Baner, Pune");
        dates.setFont(Font.font("Arial", 14));

        Label entry = new Label("Entry Fee: ₹5000 per team");
        entry.setFont(Font.font("Arial", 16));
        entry.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");

        Label prize = new Label("Prize Pool: ₹25,000");
        prize.setFont(Font.font("Arial", 14));
        prize.setStyle("-fx-text-fill: #f39c12;");

        Label desc = new Label("8-team knockout tournament with group stages. All matches played on turf with professional umpires.");
        desc.setWrapText(true);

        Button registerBtn = new Button("Register Team");
        registerBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30;");
        registerBtn.setOnAction(e -> System.out.println("Registering for tournament: " + tournamentSlug));

        content.getChildren().addAll(name, sport, dates, entry, prize, desc, registerBtn);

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

public class TournamentDetailView implements Runnable {
    private String name;
    private String sport;
    private String dates;
    private String fee;
    private String prize;

    public TournamentDetailView(String name, String sport, String dates, String fee, String prize) {
        this.name = name;
        this.sport = sport;
        this.dates = dates;
        this.fee = fee;
        this.prize = prize;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label(name);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Sport: " + sport + " | Dates: " + dates);
        sportLbl.setFont(Font.font("System", 16));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label feeLbl = new Label("Entry Fee: " + fee);
        feeLbl.setFont(Font.font("System", FontWeight.BOLD, 16));
        feeLbl.setStyle("-fx-text-fill: #28a745;");

        Label prizeLbl = new Label("Prize Pool: " + prize);
        prizeLbl.setFont(Font.font("System", FontWeight.BOLD, 16));
        prizeLbl.setStyle("-fx-text-fill: #f39c12;");

        Label descHeader = new Label("Tournament Overview");
        descHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label desc = new Label("Join the premier community championship. Complete with live fixtures, official refereeing, digital scoring, and trophy distribution for winners and runners-up.");
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #555555;");

        Button regBtn = new Button("Register Team");
        regBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        regBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        regBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(title, sportLbl, feeLbl, prizeLbl, descHeader, desc, regBtn);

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



/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TournamentDetailView implements Runnable {
    private String name;
    private String sport;
    private String dates;
    private String fee;
    private String prize;

    // 1. Default constructor (0 arguments)
    public TournamentDetailView() {
        this.name = "Pune Turf Cup 2026";
        this.sport = "Football / Multi-Sport";
        this.dates = "22-24 Aug 2026";
        this.fee = "₹3,500";
        this.prize = "₹60,000";
    }

    // 2. 5-Argument constructor
    public TournamentDetailView(String name, String sport, String dates, String fee, String prize) {
        this.name = name;
        this.sport = sport;
        this.dates = dates;
        this.fee = fee;
        this.prize = prize;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label(name);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Sport: " + sport + " | Dates: " + dates);
        sportLbl.setFont(Font.font("System", 16));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label feeLbl = new Label("Entry Fee: " + fee);
        feeLbl.setFont(Font.font("System", FontWeight.BOLD, 16));
        feeLbl.setStyle("-fx-text-fill: #28a745;");

        Label prizeLbl = new Label("Prize Pool: " + prize);
        prizeLbl.setFont(Font.font("System", FontWeight.BOLD, 16));
        prizeLbl.setStyle("-fx-text-fill: #f39c12;");

        Label descHeader = new Label("Tournament Overview");
        descHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label desc = new Label("Join the premier community championship. Complete with live fixtures, official refereeing, digital scoring, and trophy distribution for winners and runners-up.");
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #555555;");

        Button regBtn = new Button("Register Team");
        regBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        regBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        regBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(title, sportLbl, feeLbl, prizeLbl, descHeader, desc, regBtn);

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
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class TournamentDetailView implements Runnable {
    private int tourneyId = 1;

    public TournamentDetailView() {}
    public TournamentDetailView(int tourneyId) { this.tourneyId = tourneyId; }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        VBox banner = new VBox(10);
        banner.setPadding(new Insets(24));
        banner.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Label badge = new Label("REGISTRATION OPEN");
        badge.setStyle("-fx-background-color: #21262d; -fx-text-fill: #28a745; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12px; -fx-font-size: 11px;");

        Label title = new Label(tourneyId == 1 ? "Pune Turf Cup 2026" : "Monsoon Box Cricket League");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label meta = new Label("📅 22–24 Aug 2026 • 🏟️ Turf Arena Baner • 🏆 ₹60,000 Prize Pool");
        meta.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        Button btnRegister = new Button("Register & Pay Entry (₹3,500)");
        btnRegister.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 24; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnRegister.setOnAction(e -> new TournamentsView().run());

        banner.getChildren().addAll(badge, title, meta, btnRegister);
        content.getChildren().add(banner);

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