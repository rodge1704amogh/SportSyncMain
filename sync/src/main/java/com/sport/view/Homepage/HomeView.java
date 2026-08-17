package com.sport.view.Homepage;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;

public class HomeView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(35);
        content.setPadding(new Insets(0, 0, 40, 0));
        content.setStyle("-fx-background-color: white;");

        // 1. HERO SECTION
        VBox hero = new VBox(20);
        hero.setPadding(new Insets(50, 60, 50, 60));
        hero.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a3a2e, #0f4c3a);");

        Label badge = new Label("🔥 Live in Pune");
        badge.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-text-fill: white; -fx-padding: 6 16; -fx-background-radius: 20px; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label heroTitle = new Label("SportSync — Find Your Game.\nBook Your Place. Play Your Best.");
        heroTitle.setFont(Font.font("System", FontWeight.BOLD, 38));
        heroTitle.setStyle("-fx-text-fill: white;");
        heroTitle.setWrapText(true);

        Label heroSub = new Label("Discover nearby sports facilities, book available slots, find expert coaches and organize your next game — all in one place.");
        heroSub.setFont(Font.font("System", 16));
        heroSub.setStyle("-fx-text-fill: #e0e0e0;");
        heroSub.setWrapText(true);

        HBox heroButtons = new HBox(15);
        Button btnExploreSports = new Button("Explore Sports");
        btnExploreSports.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 12 28; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnExploreSports.setOnAction(e -> new SportsView().run());

        Button btnFindCoach = new Button("Find a Coach");
        btnFindCoach.setStyle("-fx-background-color: transparent; -fx-border-color: #ffffff; -fx-border-width: 1.5; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 12 28; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnFindCoach.setOnAction(e -> new CoachesView().run());

        heroButtons.getChildren().addAll(btnExploreSports, btnFindCoach);

        // Stats Row
        HBox statsRow = new HBox(40);
        statsRow.setPadding(new Insets(20, 0, 0, 0));
        statsRow.getChildren().addAll(
                createStatBox("230+", "Venues listed"),
                createStatBox("48k", "Slots booked"),
                createStatBox("120+", "Verified coaches"),
                createStatBox("4.8★", "Average rating")
        );

        hero.getChildren().addAll(badge, heroTitle, heroSub, heroButtons, statsRow);

        // 2. WHAT DO YOU WANT TO PLAY? SECTION
        VBox whatPlay = new VBox(18);
        whatPlay.setPadding(new Insets(30, 60, 30, 60));
        whatPlay.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 12px;");

        Label whatTitle = new Label("What do you want to play?");
        whatTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        whatTitle.setStyle("-fx-text-fill: #1a1a2e;");

        HBox sportPills = new HBox(10);
        String[] sports = {"Cricket", "Football", "Badminton", "Pickleball", "Tennis", "Swimming", "8 Ball Pool"};
        for (String sp : sports) {
            Button pill = new Button(sp);
            pill.setStyle("-fx-background-color: white; -fx-border-color: #d0d7de; -fx-text-fill: #1a1a2e; -fx-background-radius: 20px; -fx-border-radius: 20px; -fx-padding: 6 16; -fx-font-size: 13px; -fx-cursor: hand;");
            pill.setOnAction(e -> new ExploreView().run());
            sportPills.getChildren().add(pill);
        }

        HBox filtersRow = new HBox(20);
        filtersRow.setAlignment(Pos.CENTER_LEFT);
        Label locLabel = new Label("📍 Near me — Baner, Pune");
        locLabel.setStyle("-fx-background-color: white; -fx-padding: 8 16; -fx-border-color: #e0e0e0; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-text-fill: #333333; -fx-font-size: 13px;");

        Label dateLabel = new Label("📅 08/08/2026");
        dateLabel.setStyle("-fx-background-color: white; -fx-padding: 8 16; -fx-border-color: #e0e0e0; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-text-fill: #333333; -fx-font-size: 13px;");

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search venues, sports or coaches...");
        searchField.setPrefWidth(280);
        searchField.setStyle("-fx-padding: 8 14; -fx-background-radius: 8px; -fx-border-color: #e0e0e0; -fx-border-radius: 8px;");

        Button btnSearch = new Button("Search");
        btnSearch.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 22; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnSearch.setOnAction(e -> new ExploreView().run());

        filtersRow.getChildren().addAll(locLabel, dateLabel, searchField, btnSearch);
        whatPlay.getChildren().addAll(whatTitle, sportPills, filtersRow);

        // 3. EVERYTHING YOU PLAY SECTION
        VBox everythingSection = new VBox(15);
        everythingSection.setPadding(new Insets(10, 60, 10, 60));

        Label everyTitle = new Label("Everything you play, in one place");
        everyTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        everyTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label everySub = new Label("From booking turf at dawn to PS5 at midnight — tap a sport to see venues nearby.");
        everySub.setStyle("-fx-text-fill: #555555; -fx-font-size: 14px;");

        HBox sportCards = new HBox(15);
        String[][] sportIcons = {
                {"⚽ Football", "38 venues"},
                {"🏏 Cricket", "42 venues"},
                {"🏸 Badminton", "56 venues"},
                {"🏓 Pickleball", "17 venues"},
                {"🏊 Swimming", "14 venues"},
                {"🎱 8 Ball Pool", "19 venues"},
                {"🎮 PS5 Gaming", "23 venues"}
        };

        for (String[] si : sportIcons) {
            VBox sc = new VBox(6);
            sc.setAlignment(Pos.CENTER);
            sc.setPadding(new Insets(16, 18, 16, 18));
            sc.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-cursor: hand;");
            Label lblName = new Label(si[0]);
            lblName.setFont(Font.font("System", FontWeight.BOLD, 14));
            Label lblCount = new Label(si[1]);
            lblCount.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");
            sc.getChildren().addAll(lblName, lblCount);
            applyCardHover(sc);
            sc.setOnMouseClicked(e -> new SportsView().run());
            sportCards.getChildren().add(sc);
        }

        everythingSection.getChildren().addAll(everyTitle, everySub, sportCards);

        // 4. TRENDING NEAR YOU SECTION
        VBox trendingSection = new VBox(15);
        trendingSection.setPadding(new Insets(10, 60, 10, 60));

        Label trendTitle = new Label("🔥 TRENDING NEAR YOU");
        trendTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        trendTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label trendSub = new Label("Booked the most this week in Pune • Live availability, verified amenities and honest reviews.");
        trendSub.setStyle("-fx-text-fill: #555555; -fx-font-size: 14px;");

        HBox venueCardsRow = new HBox(20);
        ArrayList<BusinessModel> businesses = BusinessController.getAllBusinesses();
        int bIndex = 1;
        for (BusinessModel b : businesses) {
            final int id = bIndex;
            VBox vCard = new VBox(10);
            vCard.setPrefWidth(280);
            vCard.setPadding(new Insets(14));
            vCard.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 6, 0, 0, 2);");

            // Mock Image Box
            VBox imgBox = new VBox();
            imgBox.setAlignment(Pos.CENTER);
            imgBox.setPrefHeight(130);
            imgBox.setStyle("-fx-background-color: #e2e8f0; -fx-background-radius: 8px;");
            Label imgEmoji = new Label(id == 1 ? "🏟️ Turf Arena" : (id == 2 ? "🏸 Smash Point" : "🏏 Greenfield Hub"));
            imgEmoji.setFont(Font.font("System", FontWeight.BOLD, 15));
            imgEmoji.setStyle("-fx-text-fill: #2d5a4a;");
            imgBox.getChildren().add(imgEmoji);

            Label vName = new Label(b.getBusinessName());
            vName.setFont(Font.font("System", FontWeight.BOLD, 16));

            Label vLoc = new Label("📍 Baner, Pune • 2.4 km");
            vLoc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

            Label vRating = new Label("⭐ 4.8 (412 reviews)");
            vRating.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 13px;");

            HBox priceRow = new HBox();
            Label vPrice = new Label("₹900/hr");
            vPrice.setFont(Font.font("System", FontWeight.BOLD, 15));
            vPrice.setStyle("-fx-text-fill: #28a745;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button btnBook = new Button("View & Book");
            btnBook.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 6px; -fx-cursor: hand;");
            btnBook.setOnAction(e -> new VenueDetailView(id).run());

            priceRow.getChildren().addAll(vPrice, sp, btnBook);
            vCard.getChildren().addAll(imgBox, vName, vLoc, vRating, priceRow);

            applyCardHover(vCard);
            vCard.setOnMouseClicked(e -> new VenueDetailView(id).run());
            venueCardsRow.getChildren().add(vCard);
            bIndex++;
        }

        trendingSection.getChildren().addAll(trendTitle, trendSub, venueCardsRow);

        // 5. THE SPORTSYNC LOOP SECTION
        VBox loopSection = new VBox(20);
        loopSection.setPadding(new Insets(30, 60, 30, 60));
        loopSection.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 12px;");

        Label loopTitle = new Label("🔄 THE SPORTSYNC LOOP");
        loopTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        loopTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label loopSub = new Label("Discover → Book → Train → Play → Organize");
        loopSub.setFont(Font.font("System", FontWeight.BOLD, 18));
        loopSub.setStyle("-fx-text-fill: #1a3a2e;");

        HBox loopSteps = new HBox(20);
        loopSteps.getChildren().addAll(
                createLoopStep("01", "Discover", "Find verified courts & coaches with instant availability."),
                createLoopStep("02", "Book", "Reserve slots with live locking and secure digital payments."),
                createLoopStep("03", "Train", "Level up with 1-on-1 coaching and customized session notes."),
                createLoopStep("04", "Organize", "Run local tournaments, brackets, and team registrations.")
        );

        loopSection.getChildren().addAll(loopTitle, loopSub, loopSteps);

        // 6. COACH MARKETPLACE SECTION
        VBox coachSection = new VBox(15);
        coachSection.setPadding(new Insets(10, 60, 10, 60));

        Label coachTitle = new Label("👨‍🏫 COACH MARKETPLACE");
        coachTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        coachTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label coachSub = new Label("Find Your Coach — 1-on-1 personalized training across Pune");
        coachSub.setStyle("-fx-text-fill: #555555; -fx-font-size: 15px;");

        HBox coachCardsRow = new HBox(20);
        ArrayList<CoachModel> coaches = CoachController.getAllCoaches();
        for (CoachModel c : coaches) {
            VBox cCard = new VBox(10);
            cCard.setPrefWidth(260);
            cCard.setPadding(new Insets(16));
            cCard.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 6, 0, 0, 2);");

            HBox cHeader = new HBox(12);
            Label avatar = new Label(c.getName().substring(0, Math.min(2, c.getName().length())).toUpperCase());
            avatar.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 12; -fx-background-radius: 30px;");

            VBox cMeta = new VBox(2);
            Label cName = new Label(c.getName());
            cName.setFont(Font.font("System", FontWeight.BOLD, 15));
            Label cSport = new Label(c.getSport() + " • " + c.getLocation());
            cSport.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
            cMeta.getChildren().addAll(cName, cSport);
            cHeader.getChildren().addAll(avatar, cMeta);

            Label cBio = new Label(c.getBio());
            cBio.setWrapText(true);
            cBio.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

            Label cRating = new Label("⭐ " + c.getRating() + " / 5.0");
            cRating.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 13px;");

            HBox cPriceRow = new HBox();
            Label cPrice = new Label("₹" + c.getPricePerSession() + "/session");
            cPrice.setFont(Font.font("System", FontWeight.BOLD, 14));
            cPrice.setStyle("-fx-text-fill: #28a745;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button btnProfile = new Button("Profile");
            btnProfile.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 6px; -fx-cursor: hand;");
            btnProfile.setOnAction(e -> new CoachProfileView(c.getId()).run());

            cPriceRow.getChildren().addAll(cPrice, sp, btnProfile);
            cCard.getChildren().addAll(cHeader, cBio, cRating, cPriceRow);

            applyCardHover(cCard);
            cCard.setOnMouseClicked(e -> new CoachProfileView(c.getId()).run());
            coachCardsRow.getChildren().add(cCard);
        }

        coachSection.getChildren().addAll(coachTitle, coachSub, coachCardsRow);

        // 7. TOURNAMENTS SECTION
        VBox tourneySection = new VBox(15);
        tourneySection.setPadding(new Insets(10, 60, 10, 60));

        Label tourneyTitle = new Label("🏆 TOURNAMENTS");
        tourneyTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        tourneyTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label tourneySub = new Label("Organize a tournament in minutes, not weeks");
        tourneySub.setFont(Font.font("System", FontWeight.BOLD, 18));
        tourneySub.setStyle("-fx-text-fill: #1a3a2e;");

        HBox tourneyCards = new HBox(20);

        VBox t1 = createTournamentCard("Pune Turf Cup 2026", "⚽ Football • 22–24 Aug 2026", "₹1,500 per player", "₹60,000 prize pool", 1);
        VBox t2 = createTournamentCard("Monsoon Box Cricket League", "🏏 Cricket • 30 Aug 2026", "₹3,000 per team", "₹35,000 prize pool", 2);

        tourneyCards.getChildren().addAll(t1, t2);
        tourneySection.getChildren().addAll(tourneyTitle, tourneySub, tourneyCards);

        // 8. GET STARTED SECTION
        VBox getStarted = new VBox(15);
        getStarted.setPadding(new Insets(35, 60, 35, 60));
        getStarted.setAlignment(Pos.CENTER);
        getStarted.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 12px;");

        Label gsTitle = new Label("🚀 GET STARTED");
        gsTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        gsTitle.setStyle("-fx-text-fill: #1a1a2e;");

        Label gsDesc = new Label("List your venue or start coaching on SportSync — onboarding takes under 10 minutes.");
        gsDesc.setStyle("-fx-text-fill: #555555; -fx-font-size: 15px;");

        Button btnJoin = new Button("Join SportSync");
        btnJoin.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-padding: 12 40; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnJoin.setOnAction(e -> new AuthView().run());

        getStarted.getChildren().addAll(gsTitle, gsDesc, btnJoin);

        // Assemble into content
        content.getChildren().addAll(hero, whatPlay, everythingSection, trendingSection, loopSection, coachSection, tourneySection, getStarted);

        // Standard ScrollPane & BorderPane setup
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

    private VBox createStatBox(String num, String label) {
        VBox box = new VBox(4);
        Label lblNum = new Label(num);
        lblNum.setFont(Font.font("System", FontWeight.BOLD, 22));
        lblNum.setStyle("-fx-text-fill: white;");

        Label lblText = new Label(label);
        lblText.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");

        box.getChildren().addAll(lblNum, lblText);
        return box;
    }

    private VBox createLoopStep(String step, String title, String desc) {
        VBox box = new VBox(6);
        box.setPrefWidth(260);
        box.setPadding(new Insets(16));
        box.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        Label lblStep = new Label(step);
        lblStep.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblStep.setStyle("-fx-text-fill: #2d5a4a;");

        Label lblTitle = new Label(title);
        lblTitle.setFont(Font.font("System", FontWeight.BOLD, 15));

        Label lblDesc = new Label(desc);
        lblDesc.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");
        lblDesc.setWrapText(true);

        box.getChildren().addAll(lblStep, lblTitle, lblDesc);
        return box;
    }

    private VBox createTournamentCard(String name, String dateSport, String fee, String prize, int tourneyId) {
        VBox card = new VBox(10);
        card.setPrefWidth(380);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 6, 0, 0, 2);");

        Label title = new Label(name);
        title.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label meta = new Label(dateSport);
        meta.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        HBox bottom = new HBox();
        VBox priceBox = new VBox(2);
        Label lblFee = new Label(fee);
        lblFee.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblFee.setStyle("-fx-text-fill: #28a745;");

        Label lblPrize = new Label(prize);
        lblPrize.setStyle("-fx-text-fill: #888888; -fx-font-size: 12px;");
        priceBox.getChildren().addAll(lblFee, lblPrize);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button btnView = new Button("Details & Register");
        btnView.setStyle("-fx-background-color: #1a3a2e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6px; -fx-cursor: hand;");
        btnView.setOnAction(e -> new TournamentDetailView(tourneyId).run());

        bottom.getChildren().addAll(priceBox, sp, btnView);
        card.getChildren().addAll(title, meta, bottom);

        applyCardHover(card);
        card.setOnMouseClicked(e -> new TournamentDetailView(tourneyId).run());
        return card;
    }

    private void applyCardHover(VBox card) {
        card.setCursor(Cursor.HAND);
        String baseStyle = card.getStyle();
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.02);
            card.setScaleY(1.02);
            card.setStyle(baseStyle + "; -fx-effect: dropshadow(three-pass-box, rgba(26,58,46,0.2), 12, 0, 0, 6);");
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setStyle(baseStyle);
        });
    }
}
