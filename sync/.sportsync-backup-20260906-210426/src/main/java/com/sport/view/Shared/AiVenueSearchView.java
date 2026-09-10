package com.sport.view.Shared;

import com.sport.controller.VenueController.VenueController;
import com.sport.dao.AiDao.AiApiClient;
import com.sport.model.VenueModel.VenueModel;
import com.sport.view.Homepage.VenueDetailView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Locale;

public class AiVenueSearchView extends VBox {

    private final TextField query = new TextField();
    private final Button askButton = PremiumUI.blueButton("Ask AI");
    private final VBox results = new VBox(8);
    private final Label status = PremiumUI.small("Ask in plain English - AI picks venues and explains why");

    public AiVenueSearchView() {
        setSpacing(10);
        setPadding(new Insets(18));
        setStyle("-fx-background-color:#161b22;-fx-border-color:#30363d;-fx-background-radius:14px;-fx-border-radius:14px;");

        Label title = PremiumUI.title("AI Venue Finder", 18);
        Label hint = PremiumUI.small("e.g. box cricket tonight under Rs 1000 near Baner");

        query.setPromptText("Type what you need...");
        query.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-text-fill:#c9d1d9;-fx-prompt-text-fill:#8b949e;-fx-background-radius:10px;-fx-padding:10 14;");
        query.setOnAction(e -> search());

        askButton.setOnAction(e -> search());

        HBox row = new HBox(10, query, askButton);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(query, javafx.scene.layout.Priority.ALWAYS);

        getChildren().addAll(title, hint, row, status, results);
    }

    private void search() {
        String text = query.getText();
        if (text == null || text.trim().isEmpty()) {
            status.setText("Type a request first, like: badminton under Rs 500 in Kothrud");
            return;
        }

        final String question = text.trim();
        final boolean aiOn = AiApiClient.isConfigured();

        status.setText(aiOn ? "Thinking..." : "AI key not set - using offline smart matching...");
        results.getChildren().clear();
        askButton.setDisable(true);

        new Thread(() -> {
            ArrayList<VenueModel> venues = VenueController.getAllVenues();
            ArrayList<VenuePick> picks = pick(question, venues, aiOn);

            Platform.runLater(() -> {
                askButton.setDisable(false);
                if (picks.isEmpty()) {
                    status.setText("No venue matched that - try mentioning a sport or area");
                    return;
                }
                status.setText(picks.size() + " pick(s) for: " + question);
                for (VenuePick pick : picks) {
                    results.getChildren().add(pickCard(pick));
                }
            });
        }).start();
    }

    private ArrayList<VenuePick> pick(String question, ArrayList<VenueModel> venues, boolean aiOn) {
        ArrayList<VenuePick> picks = new ArrayList<>();

        if (aiOn) {
            StringBuilder catalog = new StringBuilder();
            for (VenueModel venue : venues) {
                catalog.append(venue.getId()).append("|").append(venue.getName()).append("|")
                        .append(venue.getSport()).append("|").append(venue.getArea()).append("|Rs ")
                        .append(venue.getPrice()).append("/hr|").append(venue.getRating()).append("; ");
            }

            String prompt = "You recommend sports venues in Pune for the SportSync app. "
                    + "Venue catalogue (id|name|sport|area|price per hour|rating): " + catalog + " "
                    + "User request: " + question + ". "
                    + "Pick up to 3 venues that best satisfy the request. "
                    + "Reply with exactly one line per pick and nothing else, format: id|reason "
                    + "where reason is max 16 words and mentions price or area.";

            String reply = AiApiClient.ask(prompt);
            if (reply != null) {
                for (String line : reply.split("\n")) {
                    String clean = line.replace("*", "").trim();
                    int bar = clean.indexOf('|');
                    if (bar <= 0) {
                        continue;
                    }

                    String idPart = clean.substring(0, bar).replaceAll("[^0-9]", "");
                    String reason = clean.substring(bar + 1).trim();
                    if (idPart.isEmpty() || reason.isEmpty()) {
                        continue;
                    }

                    try {
                        VenueModel venue = VenueController.getVenueById(Integer.parseInt(idPart));
                        if (venue != null && !alreadyPicked(picks, venue.getId())) {
                            picks.add(new VenuePick(venue, reason));
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    if (picks.size() == 3) {
                        break;
                    }
                }
                if (!picks.isEmpty()) {
                    return picks;
                }
            }
        }

        return offlinePick(question, venues);
    }

    private ArrayList<VenuePick> offlinePick(String question, ArrayList<VenueModel> venues) {
        String q = question.toLowerCase(Locale.ROOT);

        int budget = -1;
        for (String token : q.split("[^0-9]+")) {
            if (!token.isEmpty()) {
                try {
                    int value = Integer.parseInt(token);
                    if (value >= 100) {
                        budget = value;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        ArrayList<String> tokens = new ArrayList<>();
        for (String token : q.split("[^a-z0-9]+")) {
            if (token.length() > 1 && !isStopWord(token)) {
                tokens.add(token);
            }
        }

        ArrayList<int[]> scored = new ArrayList<>();
        for (int i = 0; i < venues.size(); i++) {
            VenueModel venue = venues.get(i);
            String haystack = (venue.getName() + " " + venue.getSport() + " "
                    + venue.getArea() + " " + venue.getIcon()).toLowerCase(Locale.ROOT);

            int score = 0;
            for (String token : tokens) {
                if (haystack.contains(token)) {
                    score += 2;
                }
            }
            if (budget > 0 && venue.getPrice() <= budget) {
                score += 2;
            }
            scored.add(new int[]{i, score});
        }

        scored.sort((a, b) -> b[1] - a[1]);

        ArrayList<VenuePick> picks = new ArrayList<>();
        for (int[] entry : scored) {
            if (picks.size() == 3) {
                break;
            }
            VenueModel venue = venues.get(entry[0]);
            String reason = entry[1] <= 0
                    ? "Top rated fallback at Rs. " + venue.getPrice() + " per hour in " + venue.getArea()
                    : "Offline match in " + venue.getArea() + " at Rs. " + venue.getPrice() + "/hr"
                    + (budget > 0 && venue.getPrice() <= budget ? ", within budget" : "");
            picks.add(new VenuePick(venue, reason));
        }
        return picks;
    }

    private boolean isStopWord(String token) {
        String[] stops = {"a", "an", "the", "i", "me", "my", "we", "for", "with", "and", "or",
                "of", "in", "on", "at", "to", "near", "under", "below", "than", "around",
                "about", "tonight", "today", "tomorrow", "want", "need", "book", "booking",
                "play", "playing", "venue", "venues", "slot", "slots", "rs", "rupees", "less",
                "cheap", "best", "good", "some", "any", "is", "are", "do", "does", "find",
                "show", "suggest", "please"};
        for (String stop : stops) {
            if (stop.equals(token)) {
                return true;
            }
        }
        return false;
    }

    private boolean alreadyPicked(ArrayList<VenuePick> picks, int id) {
        for (VenuePick pick : picks) {
            if (pick.venue.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private VBox pickCard(VenuePick pick) {
        VenueModel venue = pick.venue;

        VBox card = new VBox(6);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color:#0d1117;-fx-border-color:#30363d;-fx-background-radius:12px;-fx-border-radius:12px;");

        Label name = PremiumUI.title(venue.getName(), 15);
        Label meta = PremiumUI.small(venue.getArea() + " • " + venue.getSport() + " • Rs. "
                + venue.getPrice() + "/hr • rating "
                + String.format(Locale.ROOT, "%.1f", venue.getRating()));
        Label reason = new Label(pick.reason);
        reason.setStyle("-fx-text-fill:#58a6ff;-fx-font-size:13px;");
        reason.setWrapText(true);

        final int venueId = venue.getId();
        final String venueSport = venue.getSport();
        final String venueTitle = venue.getName();
        Button open = PremiumUI.ghostButton("View and Book");
        open.setOnAction(e -> SportSplashView.play(venueSport, venueTitle, SportSplashView.VIEW,
                () -> new VenueDetailView(venueId).run()));
        HBox head = new HBox(10, name, PremiumUI.spacer(), open);
        head.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().addAll(head, meta, reason);
        return card;
    }

    private static class VenuePick {
        final VenueModel venue;
        final String reason;

        VenuePick(VenueModel venue, String reason) {
            this.venue = venue;
            this.reason = reason;
        }
    }
}
