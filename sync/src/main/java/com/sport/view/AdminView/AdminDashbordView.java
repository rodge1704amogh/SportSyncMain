package com.sport.view.AdminView;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.BookingController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.controller.SupportController.SupportController;
import com.sport.model.PlayerModel.BookingModel;
import com.sport.model.SupportModel.SupportModel;
import com.sport.view.Shared.PremiumUI;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

public class AdminDashbordView extends BorderPane {

    public AdminDashbordView() {
        setStyle("-fx-background-color: " + PremiumUI.BG + ";");
        setStyle(getStyle() + "; -fx-padding: 24;");

        VBox head = PremiumUI.glassCard(
                PremiumUI.badge("ADMIN CONSOLE", PremiumUI.BLUE),
                PremiumUI.title("Platform overview", 30),
                PremiumUI.subtitle("Live counters from the Firestore-backed DAOs. Use the sidebar to open users, listings, bookings, analytics and the support desk.")
        );

        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(
                PremiumUI.statCard(String.valueOf(safePlayers()), "Registered players", PremiumUI.BLUE),
                PremiumUI.statCard(String.valueOf(safeBookings()), "Total bookings", PremiumUI.GREEN),
                PremiumUI.statCard(String.valueOf(safeCoaches()), "Coaches onboard", PremiumUI.PURPLE),
                PremiumUI.statCard(String.valueOf(safeBusinesses()), "Partner venues", PremiumUI.GOLD));

        VBox content = new VBox(16, head, kpis, supportCard());

        VBox recent = recentBookingsCard();
        if (recent != null) {
            content.getChildren().add(recent);
        }

        setCenter(content);
    }

    private int safePlayers() {
        try {
            return PlayerController.getAllPlayers().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private int safeBookings() {
        try {
            return BookingController.getAllBookings().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private int safeCoaches() {
        try {
            return CoachController.getAllCoaches().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private int safeBusinesses() {
        try {
            return BusinessController.getAllBusinesses().size();
        } catch (Exception e) {
            return 0;
        }
    }

    private VBox supportCard() {
        int open = 0;
        int resolved = 0;

        try {
            for (SupportModel ticket : SupportController.getAllTickets()) {
                if (ticket.getStatus() != null && ticket.getStatus().equalsIgnoreCase("RESOLVED")) {
                    resolved++;
                } else {
                    open++;
                }
            }
        } catch (Exception ignored) {
        }

        HBox badges = new HBox(10,
                PremiumUI.badge(open + " OPEN", open > 0 ? PremiumUI.GOLD : PremiumUI.GREEN),
                PremiumUI.badge(resolved + " RESOLVED", PremiumUI.GREEN));

        return PremiumUI.card(
                PremiumUI.title("Support desk", 20),
                PremiumUI.subtitle("User-submitted help requests. Open Support requests in the sidebar to resolve them."),
                badges);
    }

    private VBox recentBookingsCard() {
        try {
            ArrayList<BookingModel> bookings = BookingController.getAllBookings();

            VBox card = PremiumUI.card(PremiumUI.title("Recent bookings", 20));

            if (bookings == null || bookings.isEmpty()) {
                card.getChildren().add(PremiumUI.subtitle("No bookings yet."));
                return card;
            }

            int shown = 0;
            for (BookingModel booking : bookings) {
                if (shown >= 5) {
                    break;
                }

                HBox row = new HBox(10);
                row.setStyle("-fx-background-color: #161b22; -fx-background-radius: 10; -fx-padding: 10 14 10 14;");
                Label who = new Label(booking.getPlayerName() + "  -  " + booking.getVenueName()
                        + "  -  " + booking.getBookingDate());
                who.setStyle("-fx-text-fill: #c9d1d9; -fx-font-size: 13px;");
                row.getChildren().addAll(who, PremiumUI.spacer(),
                        PremiumUI.badge(booking.getStatus() == null ? "NEW" : booking.getStatus().toUpperCase(), PremiumUI.BLUE));
                card.getChildren().add(row);
                shown++;
            }

            return card;
        } catch (Exception e) {
            return null;
        }
    }
}
