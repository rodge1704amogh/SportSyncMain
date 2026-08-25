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

public class CoachEarningsView implements Runnable {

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

        Label title = new Label("Earnings & Payouts");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Label total = new Label("Total Lifetime Earnings: ₹18,500");
        total.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        total.setStyle("-fx-text-fill: #28a745;");

        Label pending = new Label("Pending Withdrawal: ₹2,400");
        pending.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Button btnWithdraw = new Button("Withdraw to Primary Bank");
        btnWithdraw.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 18; -fx-background-radius: 6px; -fx-cursor: hand;");

        card.getChildren().addAll(total, pending, btnWithdraw);
        content.getChildren().addAll(topBar, title, card);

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
}
