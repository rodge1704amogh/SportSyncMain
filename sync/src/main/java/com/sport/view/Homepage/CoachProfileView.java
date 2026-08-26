package com.sport.view.Homepage;

import com.sport.view.Shared.PlayerNavigation;

import com.sport.view.PlayerView.CoachSessionBookingView;


import com.sport.view.Shared.AuthGuard;
/*import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class CoachProfileView implements Runnable {
    private String coachSlug;

    public CoachProfileView(String slug) {
        this.coachSlug = slug;
    }

    public CoachProfileView() {
        this("default-coach");
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setAlignment(Pos.TOP_LEFT);

        Label name = new Label("Rohit Deshmukh");
        name.setFont(Font.font("Arial", 28));
        name.setStyle("-fx-font-weight: bold;");

        Label sport = new Label("Cricket Coach • Ex-Maharashtra U-23");
        sport.setFont(Font.font("Arial", 16));
        sport.setStyle("-fx-text-fill: #555;");

        Label rating = new Label("4.9 ⭐ (45 sessions)");
        rating.setStyle("-fx-text-fill: #f39c12;");

        Label aboutTitle = new Label("About");
        aboutTitle.setFont(Font.font("Arial", 18));
        aboutTitle.setStyle("-fx-font-weight: bold;");

        Label aboutText = new Label("Ex- Maharashtra U-23 batter. Specialises in top- order technique, spin play and match temperament for 12-22 year olds.");
        aboutText.setWrapText(true);

        Label skillsTitle = new Label("Skills covered");
        skillsTitle.setFont(Font.font("Arial", 18));
        skillsTitle.setStyle("-fx-font-weight: bold;");
        Label skills = new Label("Top-order batting • Spin play • Match temperament");

        Label availTitle = new Label("Availability");
        availTitle.setFont(Font.font("Arial", 18));
        availTitle.setStyle("-fx-font-weight: bold;");

        HBox timeSlots = new HBox(10);
        timeSlots.setAlignment(Pos.CENTER_LEFT);
        String[] slots = {"10:00 AM", "11:00 AM", "2:00 PM"};
        for (String slot : slots) {
            Button slotBtn = new Button(slot);
            slotBtn.setStyle("-fx-background-color: #e9ecef; -fx-padding: 8 16; -fx-border-radius: 5; -fx-background-radius: 5;");
            slotBtn.setOnAction(e -> System.out.println("Selected time: " + slot));
            timeSlots.getChildren().add(slotBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30;");
        bookBtn.setOnAction(e -> System.out.println("Booking coach: " + coachSlug));

        content.getChildren().addAll(name, sport, rating, aboutTitle, aboutText, skillsTitle, skills, availTitle, timeSlots, bookBtn);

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

public class CoachProfileView implements Runnable {
    private String name;
    private String sport;
    private double rating;

    public CoachProfileView(String name, String sport, double rating) {
        this.name = name;
        this.sport = sport;
        this.rating = rating;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 28));
        nameLbl.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Head Coach — " + sport);
        sportLbl.setFont(Font.font("System", 18));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label ratingLbl = new Label("⭐ " + rating + " / 5.0 (Verified Coach)");
        ratingLbl.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label aboutHeader = new Label("About");
        aboutHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label aboutText = new Label("Specialized in technique development, video analysis, and high-performance match strategy for competitive and amateur athletes.");
        aboutText.setWrapText(true);
        aboutText.setStyle("-fx-text-fill: #555555;");

        Label skillsHeader = new Label("Skills Covered");
        skillsHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label skillsText = new Label("• Footwork drills  • Shot selection  • Endurance conditioning  • Game temperament");
        skillsText.setStyle("-fx-text-fill: #555555;");

        Label availHeader = new Label("Available Slots");
        availHeader.setFont(Font.font("System", FontWeight.BOLD, 18));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 AM", "7:00 AM", "5:00 PM", "6:30 PM"};
        for (String slot : slots) {
            Button sBtn = new Button(slot);
            sBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-cursor: hand; -fx-padding: 6 14 6 14; -fx-background-radius: 4;");
            slotsBox.getChildren().add(sBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        bookBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(nameLbl, sportLbl, ratingLbl, aboutHeader, aboutText, skillsHeader, skillsText, availHeader, slotsBox, bookBtn);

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

public class CoachProfileView implements Runnable {
    private String name;
    private String sport;
    private double rating;

    // Default constructor
    public CoachProfileView() {
        this.name = "Rohit Deshmukh";
        this.sport = "Cricket";
        this.rating = 4.9;
    }

    // 3-Argument constructor
    public CoachProfileView(String name, String sport, double rating) {
        this.name = name;
        this.sport = sport;
        this.rating = rating;
    }

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 30, 40));

        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("System", FontWeight.BOLD, 28));
        nameLbl.setStyle("-fx-text-fill: #1a1a2e;");

        Label sportLbl = new Label("Head Coach — " + sport);
        sportLbl.setFont(Font.font("System", 18));
        sportLbl.setStyle("-fx-text-fill: #2d5a4a;");

        Label ratingLbl = new Label("⭐ " + rating + " / 5.0 (Verified Coach)");
        ratingLbl.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        Label aboutHeader = new Label("About");
        aboutHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label aboutText = new Label("Specialized in technique development, video analysis, and high-performance match strategy for competitive and amateur athletes.");
        aboutText.setWrapText(true);
        aboutText.setStyle("-fx-text-fill: #555555;");

        Label skillsHeader = new Label("Skills Covered");
        skillsHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label skillsText = new Label("• Footwork drills  • Shot selection  • Endurance conditioning  • Game temperament");
        skillsText.setStyle("-fx-text-fill: #555555;");

        Label availHeader = new Label("Available Slots");
        availHeader.setFont(Font.font("System", FontWeight.BOLD, 18));

        HBox slotsBox = new HBox(10);
        String[] slots = {"6:00 AM", "7:00 AM", "5:00 PM", "6:30 PM"};
        for (String slot : slots) {
            Button sBtn = new Button(slot);
            sBtn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #2d5a4a; -fx-cursor: hand; -fx-padding: 6 14 6 14; -fx-background-radius: 4;");
            slotsBox.getChildren().add(sBtn);
        }

        Button bookBtn = new Button("Book Session");
        bookBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        bookBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-background-radius: 4;");
        bookBtn.setOnAction(e -> new BookingsView().run());

        content.getChildren().addAll(nameLbl, sportLbl, ratingLbl, aboutHeader, aboutText, skillsHeader, skillsText, availHeader, slotsBox, bookBtn);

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


import com.sport.controller.CoachController.CoachController;
import com.sport.model.CoachModel.CoachModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachProfileView implements Runnable {
    private int coachId = 1;

    public CoachProfileView() {}
    public CoachProfileView(int coachId) { this.coachId = coachId; }

    @Override
    public void run() {
        if (!AuthGuard.requirePlayerAccess()) {
            return;
        }

        final CoachModel coach = CoachController.getCoachById(coachId) != null
                ? CoachController.getCoachById(coachId)
                : new CoachModel(1, "Abhishek Kulkarni", "Badminton", "Pune", 4.8, "Passionate badminton coach.", 700, "abhishek@coach.com", "password123");

        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Label avatar = new Label(coach.getName().substring(0, Math.min(2, coach.getName().length())).toUpperCase());
        avatar.setStyle("-fx-background-color: #21262d; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 22px; -fx-padding: 14 18; -fx-background-radius: 40px;");

        VBox meta = new VBox(4);
        Label name = new Label(coach.getName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        name.setStyle("-fx-text-fill: #c9d1d9;");

        Label sportLoc = new Label(coach.getSport() + " Coach • " + coach.getLocation() + " • ⭐ " + coach.getRating());
        sportLoc.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 14px; -fx-font-weight: bold;");

        meta.getChildren().addAll(name, sportLoc);
        header.getChildren().addAll(avatar, meta);

        VBox bioBox = new VBox(10);
        bioBox.setPadding(new Insets(20));
        bioBox.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 12px;");

        Label lblBio = new Label("About Coaching Curriculum");
        lblBio.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        lblBio.setStyle("-fx-text-fill: #c9d1d9;");

        Label bio = new Label(coach.getBio());
        bio.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Button btnBook = new Button("Book 1-on-1 Session (₹" + coach.getPricePerSession() + ")");
        btnBook.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 22; -fx-background-radius: 6px; -fx-cursor: hand;");
        btnBook.setOnAction(e -> new CoachSessionBookingView(
                coach.getId(),
                coach.getName(),
                coach.getSport(),
                coach.getRating(),
                coach.getPricePerSession()
        ).run());

        bioBox.getChildren().addAll(lblBio, bio, btnBook);
        content.getChildren().addAll(header, bioBox);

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