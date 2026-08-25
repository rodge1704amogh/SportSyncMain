package com.sport.view.Homepage;

/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class AboutView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("ABOUT US");
        title.setFont(Font.font("Arial", 28));
        title.setStyle("-fx-font-weight: bold;");

        Label hero = new Label("We're building the sports ecosystem India plays on");
        hero.setFont(Font.font("Arial", 20));
        hero.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a1a2e;");

        Label story = new Label("SportSync started with a simple frustration: finding a court on a Saturday evening in Pune meant six phone calls and three \"sorry, it's full\". We replaced that with live availability, instant booking and a digital pass - then kept going, adding coaches, partners and tournaments to the same ecosystem.");
        story.setWrapText(true);
        story.setStyle("-fx-text-fill: #444;");

        Label howTitle = new Label("HOW IT WORKS");
        howTitle.setFont(Font.font("Arial", 20));
        howTitle.setStyle("-fx-font-weight: bold;");

        Label loop = new Label("One loop for everyone who plays");
        loop.setFont(Font.font("Arial", 16));
        loop.setStyle("-fx-text-fill: #555;");

        VBox steps = new VBox(10);
        steps.getChildren().addAll(
            createStep("1. Discover", "Find venues, coaches, and tournaments near you."),
            createStep("2. Book", "Reserve your spot in seconds."),
            createStep("3. Play", "Show up, play, and have fun.")
        );

        content.getChildren().addAll(title, hero, story, howTitle, loop, steps);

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

    private VBox createStep(String title, String desc) {
        VBox step = new VBox(2);
        step.setPadding(new Insets(10, 15, 10, 15));
        step.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-background-radius: 5;");
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label descLabel = new Label(desc);
        descLabel.setStyle("-fx-text-fill: #555;");
        step.getChildren().addAll(titleLabel, descLabel);
        return step;
    }
}
*/



/*import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AboutView implements Runnable {
    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label title = new Label("ABOUT US");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label heroText = new Label("We're building the sports ecosystem India plays on");
        heroText.setFont(Font.font("System", FontWeight.BOLD, 20));
        heroText.setStyle("-fx-text-fill: #2d5a4a;");

        Label story = new Label("SportSync started with a simple frustration: finding a court on a Saturday evening in Pune meant six phone calls and three 'sorry, it's full'. We replaced that with live availability, instant booking and a digital pass — then kept going, adding coaches, partners and tournaments to the same ecosystem.");
        story.setFont(Font.font("System", 15));
        story.setWrapText(true);
        story.setStyle("-fx-text-fill: #555555;");

        Label worksTitle = new Label("HOW IT WORKS");
        worksTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        worksTitle.setStyle("-fx-text-fill: #1a1a2e;");

        HBox stepsBox = new HBox(20);
        stepsBox.getChildren().addAll(
                createAboutCard("1. For Players", "Discover venues near you, see live slots, book, pay and get a QR pass."),
                createAboutCard("2. For Venues", "Manage slots and pricing, track revenue and get WhatsApp booking alerts."),
                createAboutCard("3. For Coaches", "Publish availability, take 1-on-1 bookings and track earnings seamlessly.")
        );

        content.getChildren().addAll(title, heroText, story, worksTitle, stepsBox);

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

    private VBox createAboutCard(String title, String desc) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20, 20, 20, 20));
        card.setPrefWidth(280);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label t = new Label(title);
        t.setFont(Font.font("System", FontWeight.BOLD, 16));
        t.setStyle("-fx-text-fill: #1a3a2e;");

        Label d = new Label(desc);
        d.setWrapText(true);
        d.setStyle("-fx-text-fill: #555555;");

        card.getChildren().addAll(t, d);
        HomeView.applyHoverEffect(card);
        return card;
    }
}*/


import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AboutView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 60, 30, 60));
        content.setStyle("-fx-background-color: #0d1117;");

        Label badge = new Label("ABOUT SPORTSYNC");
        badge.setStyle("-fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label title = new Label("We're building the sports operating system for India.");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #c9d1d9;");
        title.setWrapText(true);

        Label story = new Label("SportSync connects sports enthusiasts, court owners, and professional trainers into a single synchronized network. We eliminate manual phone bookings and provide instant live slots, digital passes, and transparent match analytics.");
        story.setFont(Font.font("Segoe UI", 15));
        story.setStyle("-fx-text-fill: #8b949e;");
        story.setWrapText(true);

        HBox stats = new HBox(30);
        stats.getChildren().addAll(
                createStatCard("230+", "Venues onboarded"),
                createStatCard("120+", "Verified coaches"),
                createStatCard("48,000+", "Slots booked")
        );

        content.getChildren().addAll(badge, title, story, stats);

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

    private VBox createStatCard(String num, String label) {
        VBox box = new VBox(6);
        box.setPrefWidth(220);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 10px;");

        Label lblNum = new Label(num);
        lblNum.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        lblNum.setStyle("-fx-text-fill: #58a6ff;");

        Label lblText = new Label(label);
        lblText.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        box.getChildren().addAll(lblNum, lblText);
        return box;
    }
}