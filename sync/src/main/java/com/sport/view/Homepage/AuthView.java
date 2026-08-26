package com.sport.view.Homepage;

import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class AuthView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(26);
        content.setPadding(new Insets(35, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        Button back = PremiumUI.ghostButton("← Back to Home");
        back.setOnAction(e -> new HomeView().run());

        VBox hero = PremiumUI.glassCard();
        hero.setAlignment(Pos.CENTER_LEFT);

        Label badge = PremiumUI.badge("SECURE ROLE ACCESS", PremiumUI.BLUE);
        Label title = PremiumUI.title("Choose your SportSync workspace", 34);
        Label subtitle = PremiumUI.subtitle("Each role has a dedicated login, dashboard, workflow and permissions. Player features are protected until login.");

        hero.getChildren().addAll(badge, title, subtitle);

        HBox roles = new HBox(18);
        roles.getChildren().addAll(
                roleCard("Player Portal", "Book venues, manage payments, view bookings and discover coaches.", "Open Player Login", PremiumUI.GREEN, () -> new PlayerLoginView().run()),
                roleCard("Coach Portal", "Manage KYC, training sessions, students, availability and earnings.", "Open Coach Login", "#1f6feb", () -> new CoachLoginView().run()),
                roleCard("Partner Console", "Manage sports venues, slots, pricing, bookings and revenue.", "Open Partner Login", PremiumUI.PURPLE, () -> new PartnerLoginView().run()),
                roleCard("Admin Console", "Review users, venues, reports, KYC and complete platform operations.", "Open Admin Login", PremiumUI.RED, () -> new AdminLoginView().run())
        );

        content.getChildren().addAll(back, hero, roles);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private VBox roleCard(String title, String desc, String buttonText, String color, Runnable action) {
        VBox card = PremiumUI.card();
        card.setPrefWidth(280);

        Label badge = PremiumUI.badge(title.toUpperCase(), color);
        Label t = PremiumUI.title(title, 21);
        Label d = PremiumUI.subtitle(desc);

        Button button = new Button(buttonText);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 9px;" +
                "-fx-cursor: hand;"
        );
        button.setOnAction(e -> action.run());

        card.getChildren().addAll(badge, t, d, button);
        HomeView.applyHoverEffect(card);
        return card;
    }
}
