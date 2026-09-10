package com.sport.view.AdminView;

import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.view.Shared.PremiumUI;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class PlatformAnalyticsView extends BorderPane {

    public PlatformAnalyticsView() {
        setPadding(new Insets(24));
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");

        VBox content = new VBox(16);

        content.getChildren().add(PremiumUI.glassCard(
                PremiumUI.badge("PLATFORM ANALYTICS", PremiumUI.PURPLE),
                PremiumUI.title("Pulse of the platform", 30),
                PremiumUI.subtitle("Every number below is computed live from the Firestore bookings and players collections.")
        ));

        int bookingCount = 0;
        int revenue = 0;
        int players = 0;
        int paidCount = 0;
        int pendingCount = 0;

        Map<String, Integer> sportCounts = new LinkedHashMap<>();
        Map<String, Integer> venueCounts = new LinkedHashMap<>();

        try {
            players = PlayerController.getAllPlayers().size();
        } catch (Exception ignored) {
        }

        try {
            ArrayList<BookingModel> bookings = BookingController.getAllBookings();
            bookingCount = bookings.size();

            for (BookingModel booking : bookings) {
                if (booking.getStatus() != null && booking.getStatus().toUpperCase().contains("CANCEL")) {
                    continue; // cancelled bookings are excluded from revenue and payment mix
                }
                revenue += booking.getAmount();

                String payment = booking.getPaymentStatus() == null ? "" : booking.getPaymentStatus().toUpperCase();

                if ("PAID".equals(payment)) {
                    paidCount++;
                } else {
                    pendingCount++;
                }

                String sport = booking.getSport() == null || booking.getSport().trim().isEmpty() ? "Other" : booking.getSport();
                sportCounts.merge(sport, 1, Integer::sum);

                String venue = booking.getVenueName() == null || booking.getVenueName().trim().isEmpty() ? "Unknown" : booking.getVenueName();
                venueCounts.merge(venue, 1, Integer::sum);
            }
        } catch (Exception ignored) {
        }

        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(bookingCount), "Total bookings", PremiumUI.BLUE),
                PremiumUI.statCard("Rs " + revenue, "Total revenue", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(players), "Registered players", PremiumUI.PURPLE),
                PremiumUI.statCard("Rs " + (bookingCount == 0 ? 0 : revenue / bookingCount), "Avg booking value", PremiumUI.GOLD));
        content.getChildren().add(kpis);

        VBox sportsCard = PremiumUI.card(PremiumUI.title("Bookings by sport", 20));

        if (sportCounts.isEmpty()) {
            sportsCard.getChildren().add(PremiumUI.subtitle("No bookings yet."));
        } else {
            for (Map.Entry<String, Integer> entry : sportCounts.entrySet()) {
                HBox row = new HBox(10);
                row.setMaxWidth(Double.MAX_VALUE);
                row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 10; -fx-padding: 10 14 10 14;");
                Label sport = new Label(entry.getKey());
                sport.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
                row.getChildren().addAll(sport, PremiumUI.spacer(),
                        PremiumUI.badge(entry.getValue() + " bookings", PremiumUI.BLUE));
                sportsCard.getChildren().add(row);
            }
        }

        content.getChildren().add(sportsCard);

        VBox venuesCard = PremiumUI.card(PremiumUI.title("Top venues", 20));

        if (venueCounts.isEmpty()) {
            venuesCard.getChildren().add(PremiumUI.subtitle("No bookings yet."));
        } else {
            ArrayList<String> names = new ArrayList<>(venueCounts.keySet());
            names.sort((a, b) -> venueCounts.get(b) - venueCounts.get(a));

            int shown = 0;
            for (String name : names) {
                if (shown >= 3) {
                    break;
                }

                HBox row = new HBox(10);
                row.setMaxWidth(Double.MAX_VALUE);
                row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 10; -fx-padding: 10 14 10 14;");
                Label venue = new Label(name);
                venue.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
                row.getChildren().addAll(venue, PremiumUI.spacer(),
                        PremiumUI.badge(venueCounts.get(name) + " bookings", PremiumUI.GOLD));
                venuesCard.getChildren().add(row);
                shown++;
            }
        }

        content.getChildren().add(venuesCard);

        content.getChildren().add(PremiumUI.card(
                PremiumUI.title("Payment health", 20),
                PremiumUI.subtitle("Paid vs pending across all bookings."),
                new HBox(10,
                        PremiumUI.badge(paidCount + " PAID", PremiumUI.GREEN),
                        PremiumUI.badge(pendingCount + " PENDING", PremiumUI.GOLD))));

        setCenter(content);
    }
}
