package com.sport.view.BusinessView;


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

public class PartnerRevenueView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 40, 25, 40));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = new Button("← Back to Partner Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new PartnerDashboardView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Revenue Analytics & Bank Payouts");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox revCard = new VBox(12);
        revCard.setPadding(new Insets(20));
        revCard.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Label gross = new Label("Total Gross Settled: ₹3,01,000");
        gross.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        gross.setStyle("-fx-text-fill: #28a745;");

        Label acc = new Label("Linked Bank Account: HDFC Bank ****4521");
        acc.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Button btnWithdraw = new Button("Request Settlement Payout");
        btnWithdraw.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 18; -fx-background-radius: 6px; -fx-cursor: hand;");

        revCard.getChildren().addAll(gross, acc, btnWithdraw);
        content.getChildren().addAll(topBar, title, revCard);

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
