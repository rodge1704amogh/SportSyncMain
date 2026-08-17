package com.sport.view.Homepage;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CoachOnboardingView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 50, 30, 50));
        content.setStyle("-fx-background-color: white;");

        // Top Header
        VBox header = new VBox(6);
        Label badge = new Label("COACH ONBOARDING & COMPLIANCE PROGRAM");
        badge.setStyle("-fx-text-fill: #2d5a4a; -fx-font-weight: bold; -fx-font-size: 13px;");

        Label title = new Label("Coach Verification & Compliance Vault");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #1a1a2e;");

        Label sub = new Label("Complete your 6-tier onboarding to receive the SportSync Verified Coach Badge and take 1-on-1 bookings.");
        sub.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px;");
        header.getChildren().addAll(badge, title, sub);

        // 1. SECTION 1: Personal & Residential Info (Form Fillup)
        VBox sec1 = new VBox(14);
        sec1.setPadding(new Insets(20));
        sec1.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 12px;");

        Label lblSec1 = new Label("1. Personal & Contact Details (Form Fillup)");
        lblSec1.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblSec1.setStyle("-fx-text-fill: #1a3a2e;");

        GridPane grid1 = new GridPane();
        grid1.setHgap(15);
        grid1.setVgap(12);

        TextField txtFirst = new TextField("Aisha");
        TextField txtLast = new TextField("Khan");
        TextField txtEmail = new TextField("coach.aisha@sportsync.com");
        TextField txtPhone = new TextField("+91 98230 45678");
        TextField txtAddr = new TextField("Flat 402, Greenfield Meadows, Baner Road");
        TextField txtCity = new TextField("Pune");
        TextField txtState = new TextField("Maharashtra");
        TextField txtCountry = new TextField("India");
        ComboBox<String> cbSport = new ComboBox<>();
        cbSport.getItems().addAll("Badminton", "Cricket", "Football", "Tennis", "Swimming", "Athletics", "Basketball", "Pickleball");
        cbSport.setValue("Badminton");

        grid1.add(new Label("First Name *"), 0, 0);
        grid1.add(txtFirst, 0, 1);
        grid1.add(new Label("Last Name *"), 1, 0);
        grid1.add(txtLast, 1, 1);

        grid1.add(new Label("Email Address *"), 0, 2);
        grid1.add(txtEmail, 0, 3);
        grid1.add(new Label("Phone Number *"), 1, 2);
        grid1.add(txtPhone, 1, 3);

        grid1.add(new Label("Street Address *"), 0, 4, 2, 1);
        grid1.add(txtAddr, 0, 5, 2, 1);

        grid1.add(new Label("City *"), 0, 6);
        grid1.add(txtCity, 0, 7);
        grid1.add(new Label("State *"), 1, 6);
        grid1.add(txtState, 1, 7);

        grid1.add(new Label("Country *"), 0, 8);
        grid1.add(txtCountry, 0, 9);
        grid1.add(new Label("Select Sport for Coach *"), 1, 8);
        grid1.add(cbSport, 1, 9);

        sec1.getChildren().addAll(lblSec1, grid1);

        // 2. SECTION 2: Identity & Government KYC (Aadhaar & PAN)
        VBox sec2 = new VBox(14);
        sec2.setPadding(new Insets(20));
        sec2.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 12px;");

        Label lblSec2 = new Label("2. Personal & Identity Details (Aadhaar & PAN KYC)");
        lblSec2.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblSec2.setStyle("-fx-text-fill: #1a3a2e;");

        GridPane grid2 = new GridPane();
        grid2.setHgap(15);
        grid2.setVgap(12);

        TextField txtAadhaar = new TextField("5849 2018 7364");
        TextField txtPAN = new TextField("ABCDE7849K");
        Label lblAadhaarDoc = new Label("✔ Aadhaar_AishaKhan_Verified.pdf (1.4 MB) • UIDAI Matched");
        lblAadhaarDoc.setStyle("-fx-text-fill: #047857; -fx-font-weight: bold;");
        Label lblPANDoc = new Label("✔ PAN_ABCDE7849K_Signed.jpg (840 KB) • ITD Verified");
        lblPANDoc.setStyle("-fx-text-fill: #047857; -fx-font-weight: bold;");

        grid2.add(new Label("Aadhaar Number (12 Digits) *"), 0, 0);
        grid2.add(txtAadhaar, 0, 1);
        grid2.add(lblAadhaarDoc, 0, 2);

        grid2.add(new Label("PAN Number (10 Alphanumeric) *"), 1, 0);
        grid2.add(txtPAN, 1, 1);
        grid2.add(lblPANDoc, 1, 2);

        sec2.getChildren().addAll(lblSec2, grid2);

        // 3. SECTION 3: Sports & Certification Details
        VBox sec3 = new VBox(14);
        sec3.setPadding(new Insets(20));
        sec3.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 12px;");

        Label lblSec3 = new Label("3. Sports & Certification Details");
        lblSec3.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblSec3.setStyle("-fx-text-fill: #1a3a2e;");

        GridPane grid3 = new GridPane();
        grid3.setHgap(15);
        grid3.setVgap(12);

        TextField txtAccred = new TextField("BWF (Badminton World Federation) & SAI NSNIS");
        TextField txtLicNo = new TextField("BWF-IND-2021-9842");
        TextField txtExpYrs = new TextField("9 Years");
        TextField txtRate = new TextField("₹900 / Hour");

        grid3.add(new Label("Accreditation Body *"), 0, 0);
        grid3.add(txtAccred, 0, 1);
        grid3.add(new Label("License / Cert ID *"), 1, 0);
        grid3.add(txtLicNo, 1, 1);

        grid3.add(new Label("Coaching Experience *"), 0, 2);
        grid3.add(txtExpYrs, 0, 3);
        grid3.add(new Label("1-on-1 Hourly Fee *"), 1, 2);
        grid3.add(txtRate, 1, 3);

        sec3.getChildren().addAll(lblSec3, grid3);

        // 4. SECTION 4: Background & Safety Checks (Police Verification & Declaration)
        VBox sec4 = new VBox(14);
        sec4.setPadding(new Insets(20));
        sec4.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 12px;");

        Label lblSec4 = new Label("4. Background & Safety Checks (Police Verification & Declaration)");
        lblSec4.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblSec4.setStyle("-fx-text-fill: #1a3a2e;");

        TextField txtPVC = new TextField("PVC/PUNE/2026/049182");
        TextField txtPoliceStation = new TextField("Chaturshringi Police Division, Pune");
        TextField txtFirstAid = new TextField("IRC-FA-99381 (Indian Red Cross)");

        CheckBox cbDecl1 = new CheckBox("Clean Record Declaration: No pending criminal proceedings or FIRs.");
        cbDecl1.setSelected(true);
        CheckBox cbDecl2 = new CheckBox("Child Protection & POCSO Compliance: Strict adherence to Safe Sport standard.");
        cbDecl2.setSelected(true);

        sec4.getChildren().addAll(
                lblSec4,
                new Label("Police Verification Certificate (PVC) Number:"), txtPVC,
                new Label("Issuing Police Authority:"), txtPoliceStation,
                new Label("First Aid & CPR Card Number:"), txtFirstAid,
                cbDecl1, cbDecl2
        );

        // 5. SECTION 5: Upload All Documents
        VBox sec5 = new VBox(14);
        sec5.setPadding(new Insets(20));
        sec5.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-background-radius: 12px;");

        Label lblSec5 = new Label("5. Upload All Documents (Centralized Vault)");
        lblSec5.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblSec5.setStyle("-fx-text-fill: #1a3a2e;");

        Label docList = new Label("• 📄 Aadhaar Card (Front & Back) — Uploaded & Verified\n" +
                "• 📄 PAN Card — Uploaded & Verified\n" +
                "• 📄 BWF Level 2 Coaching License — Uploaded & Verified\n" +
                "• 📄 Police Verification Certificate (PVC) — Uploaded & Verified\n" +
                "• 📄 First Aid & CPR Certificate — Uploaded & Verified\n" +
                "• 📷 Official Coach Profile Photo — Uploaded");
        docList.setStyle("-fx-font-family: monospace; -fx-font-size: 13px; -fx-text-fill: #065f46; -fx-line-spacing: 4px;");

        sec5.getChildren().addAll(lblSec5, docList);

        // Final Action
        Button btnSave = new Button("Submit Compliance Dossier & Activate Verified Badge");
        btnSave.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-padding: 12 28; -fx-background-radius: 8px; -fx-cursor: hand;");
        btnSave.setOnAction(e -> {
            System.out.println("Coach dossier saved & verified!");
            new CoachDashboardView().run();
        });

        content.getChildren().addAll(header, sec1, sec2, sec3, sec4, sec5, btnSave);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Scene scene = new Scene(root, 1280, 800);
        Homepage.mystage.setScene(scene);
    }
}

