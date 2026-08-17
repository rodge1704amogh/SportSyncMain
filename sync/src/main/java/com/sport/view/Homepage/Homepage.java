package com.sport.view.Homepage;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Homepage extends Application {

    @Override
    public void start(Stage stage) {

        
        // NAVBAR
    

        Label logo = new Label("SportSync");
        logo.setFont(Font.font(24));
        logo.setTextFill(Color.web("#087A3D"));

        Button home = new Button("Home");
        Button explore = new Button("Explore");
        Button sports = new Button("Sports");
        Button coaches = new Button("Coaches");
        Button tournaments = new Button("Tournaments");
        Button bookings = new Button("My Bookings");
        Button about = new Button("About");

        Button login = new Button("Login");
        login.setStyle(
                "-fx-background-color:rgb(11, 90, 46);" +
                "-fx-text-fill: white;"
        );

        HBox navbar = new HBox(15);

        navbar.setAlignment(Pos.TOP_LEFT);
        navbar.setPadding(new Insets(15));

        navbar.getChildren().addAll(
                logo,
                home,
                explore,
                sports,
                coaches,
                tournaments,
                bookings,
                about,
                login
        );

      
        // HERO
      

        Label heading = new Label(
                "Find Your Game.\n" +
                "Book Your Place." 
                
        );

        heading.setFont(Font.font(45));
        heading.setTextFill(Color.WHITE);

        Label Heading1 = new Label(
                "Play Your best\n "
        );

        Heading1.setFont(Font.font(45));
        Heading1.setTextFill(Color.GREEN);


        Label description = new Label(
                "Discover nearby sports facilities, book available slots,\n" +
                "find expert coaches and organize your next game."
        );

        description.setFont(Font.font(16));
        description.setTextFill(Color.WHITE);

        Button exploreButton = new Button("Explore Sports");
        Button coachButton = new Button("Find a Coach");

        exploreButton.setStyle(
                "-fx-background-color: #20B957;" +
                "-fx-text-fill: white;"
        );

        coachButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-border-color: white;"
        );

        HBox heroButtons = new HBox(15);
        heroButtons.getChildren().addAll(
                exploreButton,
                coachButton
        );

        VBox hero = new VBox(20);

        hero.setPadding(new Insets(50));
        hero.setStyle(
                "-fx-background-color: #004D2A;"
        );

        hero.getChildren().addAll(
                heading,
                Heading1,
                description,
                heroButtons
        );

      
        // SPORTS
      

        Label sportsTitle = new Label("What do you want to play?");

        sportsTitle.setFont(Font.font(25));
        sportsTitle.setTextFill(Color.web("#064D2B"));

        Button cricket = new Button("🏏 Cricket");
        Button football = new Button("⚽ Football");
        Button badminton = new Button("🏸 Badminton");
        Button pickleball = new Button("🎾 Pickleball");
        Button tennis = new Button("🎾 Tennis");
        Button swimming = new Button("🏊 Swimming");
        Button ps5 = new Button("🎮 PS5");
        Button pool = new Button("🎱 8 Ball Pool");

        HBox sportsButtons = new HBox(10);

        sportsButtons.getChildren().addAll(
                cricket,
                football,
                badminton,
                pickleball,
                tennis,
                swimming,
                ps5,
                pool
        );

        VBox sportsSection = new VBox(15);

        sportsSection.setPadding(new Insets(30));

        sportsSection.getChildren().addAll(
                sportsTitle,
                sportsButtons
        );

        //games

        Label subTitle = new Label(
                "PICK YOUR SPOT\n"
        );

        subTitle.setFont(Font.font(20));
        subTitle.setTextFill(Color.GREEN);
        
        Label gamesTitle = new Label(
                "Everything you play in one place"
        );

        gamesTitle.setFont(Font.font(25));
        gamesTitle.setTextFill(Color.web("#064D2b"));

        Button game1 = new Button("Cricket");
        Button game2 = new Button("Football");
        Button game3 = new Button("Badminton");
        Button game4 = new Button("PickleBall");
        Button game5 = new Button("Tennis");
        Button game6 = new Button("PS5");
        Button game7 = new Button("Swimming");

        HBox games = new HBox(15);

        games.getChildren().addAll(
            game1,
            game2,
            game3,
            game4,
            game5,
            game6,
            game7
        );

        VBox gamesSelection = new VBox(15);

        gamesSelection.setPadding(new Insets(30));
        gamesSelection.setStyle(
            "-fx-background-color: #F2F7F4;"
        );

        gamesSelection.getChildren().addAll(
                subTitle,
                gamesTitle,
                games
        );




        // =========================
        // VENUES
        // =========================

        Label venueTitle = new Label(
                "Booked the most this week in Pune"
        );

        venueTitle.setFont(Font.font(25));
        venueTitle.setTextFill(Color.web("#064D2B"));

        Button venue1 = new Button("Turf Arena Baner\nFootball • Cricket");
        Button venue2 = new Button("SmashPoint Badminton\nBadminton • Pickleball");
        Button venue3 = new Button("Greenfield Cricket Hub\nCricket");
        Button venue4 = new Button("Rooftop Rally Courts\nTennis • Pickleball");

        HBox venues = new HBox(15);

        venues.getChildren().addAll(
                venue1,
                venue2,
                venue3,
                venue4
        );

        VBox venueSection = new VBox(15);

        venueSection.setPadding(new Insets(30));
        venueSection.setStyle(
                "-fx-background-color: #F2F7F4;"
        );

        venueSection.getChildren().addAll(
                venueTitle,
                venues
        );


         // LOOP
        

         Label subTitile2 = new Label(
                "SportSync\n\n" +
                "Discover → Book → Train → Play → Organize"
        );

        subTitile2.setFont(Font.font(16));
        subTitile2.setTextFill(Color.WHITE);

        VBox loopSection = new VBox();

        loopSection.setPadding(new Insets(30));
        loopSection.setStyle(
                "-fx-background-color: #00351D;"
        );

        loopSection.getChildren().add(subTitile2);


        // =========================
        // COACHES
        // =========================

        Label coachTitle = new Label("Find Your Coach");

        coachTitle.setFont(Font.font(25));
        coachTitle.setTextFill(Color.web("#064D2B"));

        Button coach1 = new Button(
                "Rohit Deshmukh\nCricket Coach"
        );

        Button coach2 = new Button(
                "Aisha Khan\nBadminton Coach"
        );

        Button coach3 = new Button(
                "Vikram Patil\nFootball Coach"
        );

        HBox coache = new HBox(20);

        coache.getChildren().addAll(
                coach1,
                coach2,
                coach3
        );

        VBox coachSection = new VBox(15);

        coachSection.setPadding(new Insets(30));

        coachSection.getChildren().addAll(
                coachTitle,
                coaches
        );

        // =========================
        // TOURNAMENT
        // =========================

        Label tournamentTitle = new Label(
                "Organize a tournament your players will remember"
        );

        tournamentTitle.setFont(Font.font(25));
        tournamentTitle.setTextFill(Color.WHITE);

        Button tournamentButton = new Button(
                "Explore Tournaments"
        );

        tournamentButton.setStyle(
                "-fx-background-color: #20B957;" +
                "-fx-text-fill: white;"
        );

        VBox tournamentSection = new VBox(20);

        tournamentSection.setPadding(new Insets(35));
        tournamentSection.setStyle(
                "-fx-background-color: #004D2A;"
        );

        tournamentSection.getChildren().addAll(
                tournamentTitle,
                tournamentButton
        );

        
        // footer 

        VBox footerBox = new VBox(10);
        footerBox.setPadding(new Insets(20,30,20,30));
        footerBox.setStyle("-fx-background-color:rgb(15, 104, 48)");

        HBox coloumnsRow = new HBox(50);
        coloumnsRow.setAlignment(Pos.TOP_LEFT);

        VBox playCol = new VBox(8);
        Label playTitle = new Label("Play");
        playTitle.setFont(Font.font("Arial",18));
        playTitle.setStyle("-fx-text-weight: bold");
        Label playDesc = new Label("Discover → Book → Train → Play → Organize. One ecosystem for everyone who plays.");
        playDesc.setWrapText(true);
        Label playLocation = new Label("Live in Pune • Expanding across India");
        playLocation.setStyle("-fx-text-fill: #666;");
        playCol.getChildren().addAll(playTitle, playDesc, playLocation);

        VBox trainCol = new VBox(8);
        Label trainTitle = new Label("Train");
        trainTitle.setFont(Font.font("Arial", 18));
        trainTitle.setStyle("-fx-font-weight: bold;");
        Hyperlink findCoach = new Hyperlink("Find a coach");
        Hyperlink coachDash = new Hyperlink("Coach dashboard");
        Hyperlink partnerDash = new Hyperlink("Partner dashboard");
        Hyperlink abouts = new Hyperlink("About SportSync");
        trainCol.getChildren().addAll(trainTitle, findCoach, coachDash, partnerDash, abouts);

        VBox getStartedCol = new VBox(8);
        Label gsTitle = new Label("Get Started");
        gsTitle.setFont(Font.font("Arial", 18));
        gsTitle.setStyle("-fx-font-weight: bold;");
        Label gsDesc = new Label("List your venue or start coaching on SportSync — onboarding takes under 10 minutes.");
        gsDesc.setWrapText(true);
        Button joinBtn = new Button("Join SportSync");
        joinBtn.setStyle("-fx-background-color:rgb(22, 170, 30); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");
        getStartedCol.getChildren().addAll(gsTitle, gsDesc, joinBtn);

        // Add columns to the HBox
        coloumnsRow.getChildren().addAll(playCol, trainCol, getStartedCol);

        


        // =========================
        // COMPLETE PAGE
        // =========================

        VBox page = new VBox();

        page.getChildren().addAll(
                navbar,
                hero,
                sportsSection,
                gamesSelection,
                venueSection,
                coachSection,
                tournamentSection,
                footerBox
        );

        // =========================
        // SCROLLING
        // =========================

        ScrollPane scrollPane = new ScrollPane();

        scrollPane.setContent(page);
        scrollPane.setFitToWidth(true);

        // =========================
        // SCENE + STAGE
        // =========================

        Scene scene = new Scene(
                scrollPane,
                1200,
                800
        );

        stage.setTitle("SportSync");
        stage.setScene(scene);
        stage.show();
    }
}
