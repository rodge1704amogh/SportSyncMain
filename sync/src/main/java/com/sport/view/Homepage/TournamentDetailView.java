package com.sport.view.Homepage;


import com.sport.view.Shared.AuthGuard;


import javafx.geometry.Insets;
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
        com.sport.view.Shared.PageRegistry.showing(() -> new TournamentDetailView(tourneyId).run());
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());
        Homepage.show(root);
    }
}
