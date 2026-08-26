package com.sport.view.BusinessView;

import com.sport.view.Homepage.Footer;
import com.sport.view.Homepage.Homepage;
import com.sport.view.Homepage.Navbar;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PartnerPricingView implements Runnable {

    @Override
    public void run() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 40, 25, 40));
        content.setStyle("-fx-background-color: #0d1117;");

        HBox topBar = new HBox();
        Button backBtn = new Button("← Back to Partner Dashboard");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #58a6ff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new PartnerDashboardView().run());
        topBar.getChildren().add(backBtn);

        Label title = new Label("Pricing Rules & Peak Multipliers");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #c9d1d9;");

        VBox form = new VBox(14);
        form.setMaxWidth(450);

        Label l1 = new Label("Base Hourly Rate (₹)");
        l1.setStyle("-fx-text-fill: #c9d1d9;");
        TextField t1 = new TextField("900");
        t1.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-padding: 8 12;");

        Label l2 = new Label("Peak Multiplier (6 PM - 10 PM)");
        l2.setStyle("-fx-text-fill: #c9d1d9;");
        TextField t2 = new TextField("1.25x");
        t2.setStyle("-fx-background-color: #1c2333; -fx-text-fill: #c9d1d9; -fx-border-color: #30363d; -fx-padding: 8 12;");

        Button btnSave = new Button("Save Pricing Configuration");
        btnSave.setStyle("-fx-background-color: #2d5a4a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 18; -fx-background-radius: 6px; -fx-cursor: hand;");

        form.getChildren().addAll(l1, t1, l2, t2, btnSave);
        content.getChildren().addAll(topBar, title, form);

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
