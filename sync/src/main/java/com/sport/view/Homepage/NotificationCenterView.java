package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;

import com.sport.view.Shared.AuthGuard;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class NotificationCenterView implements Runnable {

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 55, 40, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton(PlayerNavigation.backLabel());
        back.setOnAction(e -> PlayerNavigation.goBack());

        Label title = PremiumUI.title("Notification Center", 30);
        Label subtitle = PremiumUI.subtitle("Important booking updates, payment alerts, coach requests and tournament reminders.");

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                PremiumUI.statCard("4", "Unread alerts", PremiumUI.BLUE),
                PremiumUI.statCard("2", "Upcoming games", PremiumUI.GREEN),
                PremiumUI.statCard("1", "Payment pending", PremiumUI.GOLD),
                PremiumUI.statCard("3", "Offers nearby", PremiumUI.PURPLE)
        );

        VBox list = new VBox(14);
        list.getChildren().addAll(
                notification("BOOKING CONFIRMED", "Turf Arena Baner is confirmed for Sat, 29 Aug 2026 at 7:00 PM.", "2 minutes ago", PremiumUI.GREEN),
                notification("PAYMENT REMINDER", "Smash Point Kothrud booking is awaiting payment confirmation.", "Today", PremiumUI.GOLD),
                notification("COACH AVAILABLE", "Abhishek Kulkarni has opened 3 new badminton coaching slots this weekend.", "Today", PremiumUI.BLUE),
                notification("TOURNAMENT ALERT", "Pune Turf Cup registrations close soon. 4 team slots left.", "Yesterday", PremiumUI.PURPLE),
                notification("REWARD UNLOCKED", "You earned 80 SportSync points from your recent booking.", "Yesterday", PremiumUI.GREEN)
        );

        content.getChildren().addAll(back, title, subtitle, stats, list);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private VBox notification(String type, String message, String time, String color) {
        VBox card = PremiumUI.card();

        HBox row = new HBox(14);

        Label dot = new Label("●");
        dot.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        dot.setStyle("-fx-text-fill: " + color + ";");

        VBox text = new VBox(5);

        Label header = new Label(type);
        header.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label msg = PremiumUI.subtitle(message);

        Label timestamp = PremiumUI.small(time);

        text.getChildren().addAll(header, msg, timestamp);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button mark = PremiumUI.ghostButton("Mark Read");
        mark.setOnAction(e -> {
            mark.setText("Read ✓");
            mark.setDisable(true);
        });

        row.getChildren().addAll(dot, text, spacer, mark);
        card.getChildren().add(row);
        return card;
    }
}
