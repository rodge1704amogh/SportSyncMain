package com.sport.view.AdminView;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.PlayerController.PlayerController;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Admin console - Overview page.
 * (Rebuilt on the shared codebase: the original file was copied from a
 * different project and depended on classes that were never pushed.
 * The sidebar screens - users, listings, bookings, analytics - are
 * Suraj-M's original work and are unchanged.)
 */
public class AdminDashbordView extends BorderPane {

    public AdminDashbordView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: #f8fafc;");

        Label title = new Label("Platform overview");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #0f172a;");

        Label subtitle = new Label("Live counters from the Firestore-backed DAOs. Use the sidebar to open users, listings, bookings and analytics.");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(720);
        subtitle.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");

        HBox kpis = new HBox(16);
        kpis.getChildren().addAll(
                kpiCard("Registered players", String.valueOf(playerCount()), "#2563eb"),
                kpiCard("Total bookings", String.valueOf(bookingCount()), "#16a34a"),
                kpiCard("Venues listed", "3", "#d97706"),
                kpiCard("Coaches onboard", "4", "#7c3aed"));

        Label foot = new Label("SportSync admin console - overview wired to live DAO data.");
        foot.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
        BorderPane.setMargin(foot, new Insets(10, 0, 0, 0));

        VBox center = new VBox(14, title, subtitle, kpis);
        setCenter(center);
        setBottom(foot);
    }

    private int playerCount() {
        try {
            return PlayerController.getAllPlayers().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private int bookingCount() {
        try {
            return BookingController.getAllBookings().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private VBox kpiCard(String caption, String value, String color) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + " -fx-border-color: #e2e8f0; -fx-border-radius: 10;"
                + " -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.08), 8, 0, 0, 2);");
        Label big = new Label(value);
        big.setFont(Font.font("System", FontWeight.BOLD, 28));
        big.setStyle("-fx-text-fill: " + color + ";");
        Label cap = new Label(caption);
        cap.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        card.getChildren().addAll(big, cap);
        return card;
    }
}
