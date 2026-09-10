package com.sport.view.Homepage;

import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.PlayerModel.PlayerModel;
import com.sport.view.PlayerView.PlayerDashboardView;
import com.sport.view.PlayerView.PlayerLoginView;
import com.sport.view.Shared.AppSession;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ProfileView implements Runnable {

    private PlayerModel activePlayer;
    private com.sport.model.CoachModel.CoachModel activeCoach;
    private final String[] currentAvatar = {null};

    @Override
    public void run() {
        String role = safe(AppSession.getRole());
        String sessionName = safe(AppSession.getDisplayName());
        String sessionEmail = safe(AppSession.getEmail());

        if ("PLAYER".equalsIgnoreCase(role) && !sessionEmail.isBlank()) {
            activePlayer = PlayerController.getPlayerByEmail(sessionEmail);
            if (activePlayer != null) {
                currentAvatar[0] = activePlayer.getAvatarData();
            }
        } else if ("COACH".equalsIgnoreCase(role) && !sessionEmail.isBlank()) {
            activeCoach = com.sport.controller.CoachController.CoachController.getCoachByEmail(sessionEmail);
            if (activeCoach != null) {
                currentAvatar[0] = activeCoach.getAvatarData();
            }
        }

        String displayName = resolveName(role, sessionName);
        String displayEmail = resolveEmail(role, sessionEmail);
        String phone = resolvePhone();
        String preferredSport = resolvePreferredSport(role);

        VBox content = new VBox(26);
        content.setPadding(new Insets(30, 55, 45, 55));
        content.setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);

        Button back = PremiumUI.ghostButton(backLabel(role));
        back.setOnAction(e -> goBack(role));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sessionBadge = PremiumUI.badge(role.isBlank() ? "GUEST PROFILE" : role.toUpperCase() + " PROFILE", PremiumUI.BLUE);

        top.getChildren().addAll(back, spacer, sessionBadge);

        VBox hero = PremiumUI.glassCard();
        hero.setPadding(new Insets(28));

        HBox heroRow = new HBox(22);
        heroRow.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = buildAvatar(role, displayName);
        final String avatarRole = role;
        final String avatarEmail = sessionEmail;

        Button changePhoto = PremiumUI.ghostButton("📷 " + (currentAvatar[0] == null ? "Add photo" : "Change photo"));
        Button removePhoto = PremiumUI.ghostButton("Remove");
        removePhoto.setVisible(currentAvatar[0] != null);
        removePhoto.setManaged(currentAvatar[0] != null);
        Label photoMsg = PremiumUI.small("");
        photoMsg.setWrapText(true);

        changePhoto.setOnAction(e -> chooseAvatar(avatar, avatarRole, avatarEmail, displayName, changePhoto, removePhoto, photoMsg));
        removePhoto.setOnAction(e -> clearAvatar(avatar, avatarRole, avatarEmail, displayName, changePhoto, removePhoto, photoMsg));

        HBox photoButtons = new HBox(10, changePhoto, removePhoto);
        photoButtons.setAlignment(Pos.CENTER_LEFT);
        VBox avatarBox = new VBox(10, avatar, photoButtons, photoMsg);
        avatarBox.setAlignment(Pos.CENTER_LEFT);

        VBox heroText = new VBox(8);
        Label title = PremiumUI.title(displayName, 34);
        Label subtitle = PremiumUI.subtitle(buildSubtitle(role, preferredSport));
        HBox badges = new HBox(8);
        badges.getChildren().addAll(
                PremiumUI.badge(role.isBlank() ? "NOT LOGGED IN" : role.toUpperCase(), PremiumUI.GREEN),
                PremiumUI.badge("SESSION BASED", PremiumUI.BLUE),
                PremiumUI.badge("VERIFIED SESSION", PremiumUI.GOLD)
        );

        heroText.getChildren().addAll(badges, title, subtitle);
        heroRow.getChildren().addAll(avatarBox, heroText);
        hero.getChildren().add(heroRow);

        HBox body = new HBox(22);
        body.setAlignment(Pos.TOP_LEFT);

        VBox detailsCard = PremiumUI.card();
        detailsCard.setPrefWidth(620);
        detailsCard.setPadding(new Insets(26));

        Label detailsTitle = PremiumUI.title("Account Details", 24);
        Label detailsSub = PremiumUI.subtitle(
                "Manage your SportSync account information and view the details linked with your current login."
        );

        TextField nameField = readonlyField(displayName);
        TextField emailField = readonlyField(displayEmail);
        TextField roleField = readonlyField(role.isBlank() ? "Guest" : role);
        TextField phoneField = readonlyField(phone);
        TextField sportField = readonlyField(preferredSport);

        detailsCard.getChildren().addAll(
                detailsTitle,
                detailsSub,
                fieldLabel("Full Name"),
                nameField,
                fieldLabel("Email Address"),
                emailField,
                fieldLabel("Role"),
                roleField,
                fieldLabel("Phone Number"),
                phoneField,
                fieldLabel("Preferred / Primary Sport"),
                sportField
        );

        Label infoMsg = new Label();
        infoMsg.setWrapText(true);
        infoMsg.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");

        if ("PLAYER".equalsIgnoreCase(role)) {
            if (activePlayer != null) {
                infoMsg.setText("✓ Player profile loaded from account email: " + displayEmail);
                infoMsg.setStyle("-fx-text-fill: " + PremiumUI.GREEN + "; -fx-font-size: 12px; -fx-font-weight: bold;");
            } else {
                infoMsg.setText("Player session exists, but no matching player document was found for this email. Please check players/{email} in Firestore.");
                infoMsg.setStyle("-fx-text-fill: #f0ad4e; -fx-font-size: 12px; -fx-font-weight: bold;");
            }
        } else if (!role.isBlank()) {
            infoMsg.setText("✓ " + role + " profile is using the current AppSession, not hardcoded player details.");
        } else {
            infoMsg.setText("You are viewing profile as guest. Login to see role-specific profile data.");
        }

        detailsCard.getChildren().add(infoMsg);

        VBox sideCard = PremiumUI.card();
        sideCard.setPrefWidth(430);
        sideCard.setPadding(new Insets(26));

        Label sideTitle = PremiumUI.title("Profile Summary", 24);

        sideCard.getChildren().addAll(
                sideTitle,
                summaryRow("Current role", role.isBlank() ? "Guest" : role),
                summaryRow("Session email", displayEmail),
                summaryRow("Account source", accountSource(role)),
                summaryRow("Profile status", profileStatus(role)),
                summaryRow("Location", "Pune, Maharashtra")
        );
        if (!role.isBlank() && !"ADMIN".equalsIgnoreCase(role)) {
            // Terms & Conditions accepted at login (per account + version) with a link to re-read the role's terms.
            sideCard.getChildren().add(summaryRow("Terms & Conditions",
                    com.sport.controller.TermsController.TermsController.acceptanceLabel(role, displayEmail)));
            Button readTerms = PremiumUI.ghostButton("Read " + com.sport.controller.TermsController.TermsController.titleFor(role));
            readTerms.setMaxWidth(Double.MAX_VALUE);
            readTerms.setOnAction(e -> com.sport.view.Shared.TermsAndConditions.open(role, null));
            sideCard.getChildren().add(readTerms);
        }

        Button dashboard = PremiumUI.primaryButton(primaryActionLabel(role));
        dashboard.setMaxWidth(Double.MAX_VALUE);
        dashboard.setOnAction(e -> primaryAction(role));

        Button logout = PremiumUI.ghostButton(role.isBlank() ? "Go to Player Login" : "Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> {
            if (role.isBlank()) {
                new PlayerLoginView().run();
            } else {
                AppSession.logout();
                new HomeView().run();
            }
        });

        sideCard.getChildren().addAll(dashboard, logout);

        VBox cleanUpCard = PremiumUI.glassCard();
        cleanUpCard.setPadding(new Insets(22));

        cleanUpCard.getChildren().addAll(
                
                PremiumUI.subtitle("The old Aarav Sharma values were removed from ProfileView. New player registrations and all role logins now display the active session/account instead."),
                bullet("Player profile uses players/{email} lookup."),
                bullet("Coach, Partner and Admin profile screens use AppSession role data."),
                bullet("Guest profile no longer pretends to be Aarav Sharma.")
        );

        VBox leftColumn = new VBox(20);
        leftColumn.setPrefWidth(650);
        leftColumn.getChildren().add(detailsCard);

        body.getChildren().addAll(leftColumn, sideCard);

        content.getChildren().addAll(top, hero, body);

        BorderPane root = new BorderPane();
        com.sport.view.Shared.PageRegistry.showing(() -> new ProfileView().run(), false);
        root.setTop(Navbar.getNavbar());
        root.setCenter(PremiumUI.scroll(content));
        root.setBottom(Footer.getFooter());

        Homepage.show(root);
    }

    private String resolveName(String role, String sessionName) {
        if ("PLAYER".equalsIgnoreCase(role) && activePlayer != null) {
            return firstNonBlank(activePlayer.getName(), sessionName, "Player");
        }

        if (!sessionName.isBlank()) {
            return sessionName;
        }

        if ("COACH".equalsIgnoreCase(role)) {
            return "Coach User";
        }

        if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            return "Partner User";
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "Admin User";
        }

        return "Guest User";
    }

    private String resolveEmail(String role, String sessionEmail) {
        if ("PLAYER".equalsIgnoreCase(role) && activePlayer != null) {
            return firstNonBlank(activePlayer.getEmail(), sessionEmail, "Not available");
        }

        return firstNonBlank(sessionEmail, "Not available");
    }

    private String resolvePhone() {
        if (activePlayer != null) {
            return firstNonBlank(activePlayer.getPhone(), "Not provided");
        }

        return "Role profile phone not provided";
    }

    private String resolvePreferredSport(String role) {
        if ("PLAYER".equalsIgnoreCase(role) && activePlayer != null) {
            return firstNonBlank(activePlayer.getPreferredSport(), "Not selected");
        }

        if ("COACH".equalsIgnoreCase(role)) {
            return "Coach specialization";
        }

        if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            return "Venue sport category";
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "Platform management";
        }

        return "Not selected";
    }

    private String buildSubtitle(String role, String preferredSport) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            return "Player account • Preferred sport: " + preferredSport;
        }

        if ("COACH".equalsIgnoreCase(role)) {
            return "Coach account • Manage sessions, students and KYC.";
        }

        if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            return "Partner account • Manage venues, bookings and revenue.";
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "Admin account • Manage verification and platform operations.";
        }

        return "Guest profile • Please login to view account-specific details.";
    }

    private String accountSource(String role) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            return activePlayer != null ? "PlayerController / Firestore DAO" : "Session only";
        }

        if (!role.isBlank()) {
            return "AppSession";
        }

        return "Guest";
    }

    private String profileStatus(String role) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            return activePlayer != null ? "Loaded" : "Player record missing";
        }

        if (!role.isBlank()) {
            return "Session active";
        }

        return "Not logged in";
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private TextField readonlyField(String value) {
        TextField field = new TextField(value == null ? "" : value);
        field.setEditable(false);
        field.setStyle(
                "-fx-background-color: #1c2333;" +
                "-fx-text-fill: #c9d1d9;" +
                "-fx-prompt-text-fill: #6e7681;" +
                "-fx-border-color: #30363d;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 10 12;"
        );
        return field;
    }

    private HBox summaryRow(String key, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = new Label(key);
        k.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label v = new Label(value == null ? "" : value);
        v.setWrapText(true);
        v.setStyle("-fx-text-fill: " + PremiumUI.TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        row.getChildren().addAll(k, spacer, v);
        return row;
    }

    private Label bullet(String text) {
        Label label = new Label("• " + text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 13px;");
        return label;
    }

    private String primaryActionLabel(String role) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            return "Open Player Dashboard";
        }

        if ("COACH".equalsIgnoreCase(role)) {
            return "Return to Coach Area";
        }

        if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            return "Return to Partner Area";
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            return "Return to Admin Area";
        }

        return "Login as Player";
    }

    /** Routes each role back into their OWN console (never the public homepage). */
    private void primaryAction(String role) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            new PlayerDashboardView().run();
        } else if ("COACH".equalsIgnoreCase(role)) {
            new com.sport.view.CoachView.CoachDashboardView().run();
        } else if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            new com.sport.view.BusinessView.PartnerDashboardView().run();
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            new com.sport.view.AdminView.AdminDashboardView().run();
        } else {
            new PlayerLoginView().run();
        }
    }

    private String backLabel(String role) {
        if ("PLAYER".equalsIgnoreCase(role)) {
            return "← Back to Player Dashboard";
        }
        if ("COACH".equalsIgnoreCase(role)) {
            return "← Back to Coach Console";
        }
        if ("PARTNER".equalsIgnoreCase(role) || "BUSINESS".equalsIgnoreCase(role)) {
            return "← Back to Partner Console";
        }
        if ("ADMIN".equalsIgnoreCase(role)) {
            return "← Back to Admin Console";
        }
        return "← Back";
    }

    /** Same routing as the primary button - return into the active role's console. */
    private void goBack(String role) {
        primaryAction(role);
    }

    /** Builds the 88px circular avatar: uploaded photo if present, else initials. */
    private StackPane buildAvatar(String role, String displayName) {
        StackPane box = new StackPane();
        box.setPrefSize(88, 88);
        box.setMinSize(88, 88);
        box.setMaxSize(88, 88);

        javafx.scene.image.ImageView photo = com.sport.util.ImageUtil.circularAvatar(currentAvatar[0], 88);
        if (currentAvatar[0] != null) {
            box.getChildren().add(photo);
            box.setStyle("-fx-background-radius: 44px;");
        } else {
            Label init = new Label(initials(displayName));
            init.setAlignment(Pos.CENTER);
            init.setPrefSize(88, 88);
            init.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
            init.setStyle(
                    "-fx-background-color: linear-gradient(to bottom right, #238636, #1f6feb);" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 60px;");
            box.getChildren().add(init);
        }
        return box;
    }

    /** File picker for a profile picture (jpg/jpeg/png only); saves circular avatar. */
    private void chooseAvatar(StackPane avatarBox, String role, String email, String displayName,
                              Button changePhoto, Button removePhoto, Label photoMsg) {
        boolean canEdit = ("PLAYER".equalsIgnoreCase(role) || "COACH".equalsIgnoreCase(role))
                && email != null && !email.trim().isEmpty();
        if (!canEdit) {
            photoMsg.setText("Log in as a player or coach to set a profile picture.");
            photoMsg.setStyle("-fx-text-fill: #d29922; -fx-font-size: 12px;");
            return;
        }

        javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
        chooser.setTitle("Choose profile picture");
        chooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("Images (JPG / JPEG / PNG)", "*.jpg", "*.jpeg", "*.png"),
                new javafx.stage.FileChooser.ExtensionFilter("All files", "*.*"));
        java.io.File picked = chooser.showOpenDialog(Homepage.mystage);
        if (picked == null) {
            return;
        }
        if (!com.sport.util.ImageUtil.hasAllowedExtension(picked.getName())) {
            photoMsg.setText("✗ Only .jpeg, .jpg or .png image files are accepted.");
            photoMsg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            return;
        }
        String data = com.sport.util.ImageUtil.encodeAvatar(picked);
        if (data == null) {
            photoMsg.setText("✗ " + com.sport.util.ImageUtil.getLastError());
            photoMsg.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
            return;
        }

        boolean saved;
        if ("COACH".equalsIgnoreCase(role)) {
            saved = com.sport.controller.CoachController.CoachController.updateAvatar(email.trim().toLowerCase(), data);
            if (activeCoach != null) {
                activeCoach.setAvatarData(data);
            }
        } else {
            saved = com.sport.controller.PlayerController.PlayerController.updateAvatar(email.trim().toLowerCase(), data);
            if (activePlayer != null) {
                activePlayer.setAvatarData(data);
            }
        }

        currentAvatar[0] = data;
        refreshAvatar(avatarBox, displayName);
        changePhoto.setText("📷 Change photo");
        removePhoto.setVisible(true);
        removePhoto.setManaged(true);
        photoMsg.setText(saved ? "✓ Profile picture updated." : "✓ Picture set (account not found to persist).");
        photoMsg.setStyle("-fx-text-fill: " + (saved ? "#3fb950" : "#d29922") + "; -fx-font-size: 12px;");
    }

    /** Removes the profile picture (back to initials) and persists the clear. */
    private void clearAvatar(StackPane avatarBox, String role, String email, String displayName,
                             Button changePhoto, Button removePhoto, Label photoMsg) {
        if ("COACH".equalsIgnoreCase(role)) {
            com.sport.controller.CoachController.CoachController.updateAvatar(email.trim().toLowerCase(), null);
            if (activeCoach != null) {
                activeCoach.setAvatarData(null);
            }
        } else if ("PLAYER".equalsIgnoreCase(role)) {
            com.sport.controller.PlayerController.PlayerController.updateAvatar(email.trim().toLowerCase(), null);
            if (activePlayer != null) {
                activePlayer.setAvatarData(null);
            }
        }
        currentAvatar[0] = null;
        refreshAvatar(avatarBox, displayName);
        changePhoto.setText("📷 Add photo");
        removePhoto.setVisible(false);
        removePhoto.setManaged(false);
        photoMsg.setText("Profile picture removed.");
        photoMsg.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
    }

    private void refreshAvatar(StackPane avatarBox, String displayName) {
        avatarBox.getChildren().clear();
        if (currentAvatar[0] != null) {
            avatarBox.getChildren().add(com.sport.util.ImageUtil.circularAvatar(currentAvatar[0], 88));
        } else {
            Label init = new Label(initials(displayName));
            init.setAlignment(Pos.CENTER);
            init.setPrefSize(88, 88);
            init.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
            init.setStyle(
                    "-fx-background-color: linear-gradient(to bottom right, #238636, #1f6feb);" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 60px;");
            avatarBox.getChildren().add(init);
        }
    }

    private String initials(String name) {
        String cleaned = safe(name);

        if (cleaned.isBlank()) {
            return "GU";
        }

        String[] parts = cleaned.split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }

        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }

        for (String value : values) {
            String safeValue = safe(value);

            if (!safeValue.isBlank()) {
                return safeValue;
            }
        }

        return "";
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
