package com.sport.view.AdminView;

import com.sport.controller.AdminController.AdminController;
import com.sport.model.AdminModel.AdminModel;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.HomeView;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.AppSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminLoginView implements Runnable {

    @Override
    public void run() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 50, 35, 50));
        page.setStyle("-fx-background-color: #0d1117;");

        Button backBtn = ghostLink("← Back to Home");
        backBtn.setOnAction(e -> new HomeView().run());

        HBox main = new HBox(26);
        main.setAlignment(Pos.TOP_CENTER);

        VBox left = heroPanel(
                "ADMIN CONTROL ROOM",
                "Secure platform operations.",
                "Admin access is reserved for platform operators who manage users, coaches, partners, venues, verification requests, bookings and reports.",
                "#da3633"
        );

        left.getChildren().addAll(
                feature("✓ User, coach and partner management"),
                feature("✓ Verification desk for KYC and venue approval"),
                feature("✓ Booking and platform activity monitoring"),
                feature("✓ Trust, safety and complaint review"),
                feature("✓ Statistics dashboard for college presentation")
        );

        HBox stats = new HBox(14);
        stats.getChildren().addAll(
                stat(String.valueOf(com.sport.controller.StatsController.PlatformStats.playerCount()), "Players"),
                stat(com.sport.controller.StatsController.PlatformStats.coachesLabel(), "Coaches"),
                stat(com.sport.controller.StatsController.PlatformStats.revenueLabel(), "GMV")
        );
        left.getChildren().add(stats);

        VBox card = loginCard();

        Label title = new Label("Admin Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        Label subtitle = new Label("Authenticate to access platform operations.");
        subtitle.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        TextField txtUser = input("Username", "admin@sportsync.com");
        PasswordField txtPass = password("Password", "password123");
        Label msg = new Label();
        msg.setWrapText(true);

        Label warning = new Label("Restricted access: Admin actions affect verification and demo platform state.");
        warning.setWrapText(true);
        warning.setStyle("-fx-background-color: #2d1f1f; -fx-text-fill: #ffb4b4; -fx-padding: 10 12; -fx-background-radius: 8px; -fx-font-size: 12px;");

        Button loginBtn = primaryButton("Authenticate Admin");
        loginBtn.setOnAction(e -> {
            String username = txtUser.getText().trim();
            String pass = txtPass.getText().trim();

            if (username.isEmpty() || pass.isEmpty()) {
                showError(msg, "Please enter username and password.");
                return;
            }

            AdminModel admin = AdminController.authenticate(username, pass);

            if (admin != null) {
                String display = admin.getName() != null && !admin.getName().trim().isEmpty() ? admin.getName() : admin.getUsername();
                String email = admin.getEmail() != null && !admin.getEmail().trim().isEmpty() ? admin.getEmail() : admin.getUsername();
                AppSession.login("ADMIN", display, email);

                AdminMainLayout console = new AdminMainLayout();

                Button exit = new Button("Logout / Back to SportSync");
                exit.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #e2e8f0; -fx-background-radius: 8; -fx-padding: 8 16 8 16;");
                exit.setOnAction(ev -> {
                    AppSession.logout();
                    new HomeView().run();
                });

                VBox strip = new VBox(exit);
                strip.setPadding(new Insets(10, 12, 10, 12));
                strip.setStyle("-fx-background-color: #0f172a;");

                VBox wrap = new VBox(strip, console);
                VBox.setVgrow(console, Priority.ALWAYS);
                Scene adminScene = new Scene(wrap, 1280, 800);
                // Pure-Java dark theming (DarkTable / inline styles) - no stylesheets.
                Homepage.mystage.setScene(adminScene);
                Homepage.mystage.setTitle("SportSync - Admin Console");
            } else {
                showError(msg, "Invalid credentials. Try admin@sportsync.com / password123");
            }
        });

        HBox quick = new HBox(10);
        Button demoBtn = secondaryButton("Use Demo Admin");
        demoBtn.setOnAction(e -> {
            txtUser.setText("admin@sportsync.com");
            txtPass.setText("password123");
            msg.setText("");
        });

        Button helpBtn = secondaryButton("Security Help");
        helpBtn.setOnAction(e -> info("Admin Login Help", "Use admin@sportsync.com / password123 for the demo admin account."));

        quick.getChildren().addAll(demoBtn, helpBtn);

        VBox switchBox = switchRoleBox();

        card.getChildren().addAll(
                title,
                subtitle,
                warning,
                fieldLabel("Username"), txtUser,
                fieldLabel("Password"), txtPass,
                msg,
                loginBtn,
                quick,
                divider(),
                switchBox
        );

        main.getChildren().addAll(left, card);
        page.getChildren().addAll(backBtn, main);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane root = new BorderPane();
        root.setTop(Navbar.getNavbar());
        root.setCenter(scrollPane);
        root.setBottom(Footer.getFooter());

        Homepage.mystage.setScene(new Scene(root, 1280, 800));
    }

    private VBox switchRoleBox() {
        VBox box = new VBox(10);
        Label label = new Label("Switch Portal");
        label.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox row = new HBox(8);
        Button player = smallPill("Player", "#238636");
        player.setOnAction(e -> new PlayerLoginView().run());

        Button coach = smallPill("Coach", "#1f6feb");
        coach.setOnAction(e -> new CoachLoginView().run());

        Button partner = smallPill("Partner", "#8957e5");
        partner.setOnAction(e -> new PartnerLoginView().run());

        row.getChildren().addAll(player, coach, partner);
        box.getChildren().addAll(label, row);
        return box;
    }

    private VBox heroPanel(String badge, String title, String desc, String accent) {
        VBox box = new VBox(16);
        box.setPrefWidth(560);
        box.setPadding(new Insets(32));
        box.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 18px; -fx-border-radius: 18px;");

        Label b = new Label(badge);
        b.setStyle("-fx-background-color: #21262d; -fx-text-fill: " + accent + "; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 5 12; -fx-background-radius: 14px;");

        Label t = new Label(title);
        t.setWrapText(true);
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        t.setStyle("-fx-text-fill: #c9d1d9;");

        Label d = new Label(desc);
        d.setWrapText(true);
        d.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

        box.getChildren().addAll(b, t, d);
        return box;
    }

    private VBox loginCard() {
        VBox card = new VBox(14);
        card.setPrefWidth(440);
        card.setPadding(new Insets(28));
        card.setStyle("-fx-background-color: #161b22; -fx-border-color: #30363d; -fx-background-radius: 18px; -fx-border-radius: 18px;");
        return card;
    }

    private Label feature(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
        return label;
    }

    private VBox stat(String value, String label) {
        VBox box = new VBox(3);
        box.setPrefWidth(150);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #0d1117; -fx-border-color: #30363d; -fx-background-radius: 12px; -fx-border-radius: 12px;");
        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        v.setStyle("-fx-text-fill: #da3633;");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px;");
        box.getChildren().addAll(v, l);
        return box;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #c9d1d9; -fx-font-weight: bold; -fx-font-size: 13px;");
        return label;
    }

    private TextField input(String prompt, String value) {
        TextField field = new TextField(value);
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681; -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 12;");
        return field;
    }

    private PasswordField password(String prompt, String value) {
        PasswordField field = new PasswordField();
        field.setText(value);
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-prompt-text-fill: #6e7681; -fx-border-color: #30363d; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 12;");
        return field;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #da3633; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 18; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: #21262d; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-padding: 8 12; -fx-background-radius: 8px; -fx-cursor: hand;");
        return button;
    }

    private Button ghostLink(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-cursor: hand;");
        return button;
    }

    private Button smallPill(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 14px; -fx-padding: 6 12; -fx-cursor: hand;");
        return button;
    }

    private Region divider() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setStyle("-fx-background-color: #30363d;");
        return r;
    }

    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #dc3545; -fx-font-size: 12px; -fx-font-weight: bold;");
    }

    private void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}