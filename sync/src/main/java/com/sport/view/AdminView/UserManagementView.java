package com.sport.view.AdminView;


import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.PlayerModel.PlayerModel;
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
import java.util.ArrayList;

public class UserManagementView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 40, 25, 40));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = new Button("← Back to Admin Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new AdminDashboardView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Platform User Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox userList = new VBox(10);
        ArrayList<PlayerModel> players = PlayerController.getAllPlayers();
        for (PlayerModel p : players) {
            HBox row = new HBox(12);
            row.setPadding(new Insets(12, 16, 12, 16));
            row.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 8px;");

            Label name = new Label(p.getName());
            name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            name.setStyle("-fx-text-fill: #c9d1d9;");

            Label meta = new Label(p.getEmail() + " • " + p.getPhone() + " • Fav: " + p.getPreferredSport());
            meta.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

            row.getChildren().addAll(name, meta);
            userList.getChildren().add(row);
        }

        content.getChildren().addAll(topBar, title, userList);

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
