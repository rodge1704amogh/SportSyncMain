package com.sport.view.Shared;

import com.sport.controller.SlotController.SlotController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Reusable "Publish / Add Slot" form used by both the partner (venue) and coach
 * consoles. On a successful add it stores the slot, notifies every player
 * (notification center + email) and runs {@code onAdded} so the console refreshes.
 * The date comes from a real calendar that always reflects the current date and
 * forbids past days; start times that have already elapsed today are blocked.
 */
public class AddSlotCard {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    public static VBox build(String providerType, String providerName, Runnable onAdded) {
        boolean coach = SlotController.COACH.equalsIgnoreCase(providerType);
        String accent = coach ? "#a371f7" : "#d29922";

        VBox card = PremiumUI.card();
        card.setPadding(new Insets(22));

        Label title = PremiumUI.title(coach ? "Publish a coaching slot" : "Add a venue slot", 20);
        Label sub = PremiumUI.small(
                coach
                        ? "Publish a session window - every player gets notified instantly."
                        : "Open a new bookable slot - every player gets notified instantly.");

        // Real calendar picker: always reflects the CURRENT day (re-evaluated
        // dynamically so it rolls over even if the app stays open past midnight)
        // and never allows picking a past date.
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setShowWeekNumbers(false);
        datePicker.setStyle(
                "-fx-background-color: #161b22; -fx-control-inner-background: #161b22;"
                        + " -fx-text-fill: #c9d1d9; -fx-border-color: #30363d;"
                        + " -fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 13px;");
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                // Evaluate "today" on every render so past dates stay disabled
                // automatically after a day change (no stale captured value).
                if (d != null && d.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #21262d; -fx-text-fill: #6b7280;");
                }
            }
        });
        // When the calendar opens, snap a blank/past value to the current day so
        // the picker auto-updates each new day.
        datePicker.showingProperty().addListener((obs, was, showing) -> {
            if (Boolean.TRUE.equals(showing)) {
                LocalDate now = LocalDate.now();
                if (datePicker.getValue() == null || datePicker.getValue().isBefore(now)) {
                    datePicker.setValue(now);
                }
            }
        });

        String[] times = {
                "06:00 AM", "07:00 AM", "08:00 AM", "09:00 AM", "12:00 PM",
                "05:00 PM", "06:00 PM", "07:00 PM", "08:00 PM", "09:00 PM"
        };
        ComboBox<String> timeBox = combo(times);
        timeBox.getSelectionModel().select(0);
        Runnable refreshTimeState = () -> applyTimeAvailability(timeBox, times, datePicker.getValue());
        refreshTimeState.run();

        ComboBox<String> durationBox = combo("1 hour", "2 hours", "90 minutes");
        durationBox.getSelectionModel().select(0);

        TextField sportField = input(coach ? "Sport (e.g. Badminton)" : "Sport (e.g. Football)");

        Label message = PremiumUI.small("");

        Button add = PremiumUI.primaryButton(coach ? "Publish Slot & Notify Players" : "Add Slot & Notify Players");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setStyle(add.getStyle() + " -fx-background-color: " + accent + ";");

        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            refreshTimeState.run();
            message.setText("");
        });

        add.setOnAction(e -> {
            LocalDate picked = datePicker.getValue();
            String time = timeBox.getValue();
            String duration = durationBox.getValue();
            String sport = sportField.getText() == null ? "" : sportField.getText().trim();

            if (picked == null) {
                message.setText("Please pick a date from the calendar.");
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            if (picked.isBefore(LocalDate.now())) {
                message.setText("You cannot publish a slot for a past date.");
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            if (time == null || duration == null) {
                message.setText("Please pick a time and duration.");
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }
            if (SlotController.isStartTimeInPast(time, picked)) {
                message.setText("That start time has already passed today - pick a later hour.");
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                refreshTimeState.run();
                return;
            }

            String date = picked.format(DATE_FMT);

            // The controller is the single guard (duplicate hour, already-booked hour,
            // past start time) and publishes + broadcasts under one lock, so a slot can
            // never be double-offered whichever screen asks.
            SlotController.PublishResult result = SlotController.publish(providerType, providerName, date, time, duration, sport);
            if (!result.ok()) {
                message.setText("\u26a0 " + result.error);
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }

            String notice = "Slot published for " + date + " at " + time + " - "
                    + result.playersNotified + (result.playersNotified == 1 ? " player" : " players") + " notified in-app"
                    + (result.emailQueued ? " and by e-mail." : " (e-mail off - see status below).");
            message.setText(notice);
            message.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");

            datePicker.setValue(LocalDate.now());
            sportField.clear();
            refreshTimeState.run();

            // The console re-renders itself after a publish (so lists/counters update). Keep the
            // confirmation visible on the rebuilt card instead of losing it with the old page.
            rememberNotice(providerType, providerName, notice);
            if (onAdded != null) {
                onAdded.run();
            }
        });
        String earlier = consumeNotice(providerType, providerName);
        if (earlier != null) {
            message.setText(earlier);
            message.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
        }

        // Live delivery status: who gets told, and whether e-mail is actually wired up on this machine.
        Label delivery = PremiumUI.small(deliveryLine());
        delivery.setWrapText(true);
        delivery.setId("slot-delivery-status");
        delivery.setStyle("-fx-text-fill: " + (SlotController.emailBroadcastEnabled() ? "#3fb950" : "#d29922") + "; -fx-font-size: 11px;");

        card.getChildren().addAll(
                title,
                sub,
                PremiumUI.small("Date (today or a future day)"), datePicker,
                PremiumUI.small("Start time"), timeBox,
                PremiumUI.small("Duration"), durationBox,
                PremiumUI.small("Sport"), sportField,
                add,
                message,
                delivery
        );
        return card;
    }

    /* ---- last publish confirmation survives the console's own re-render (per provider, short-lived) ---- */
    private static final java.util.Map<String, String[]> NOTICES = new java.util.concurrent.ConcurrentHashMap<>();
    private static final long NOTICE_TTL_MS = 20_000L;

    private static String noticeKey(String providerType, String providerName) {
        return (providerType == null ? "" : providerType.toUpperCase()) + "|" + (providerName == null ? "" : providerName.trim().toLowerCase());
    }

    static void rememberNotice(String providerType, String providerName, String text) {
        NOTICES.put(noticeKey(providerType, providerName), new String[]{text, String.valueOf(System.currentTimeMillis())});
    }

    /** The last confirmation for this provider while it is still fresh (the console may rebuild the card several times). */
    static String consumeNotice(String providerType, String providerName) {
        String key = noticeKey(providerType, providerName);
        String[] n = NOTICES.get(key);
        if (n == null) {
            return null;
        }
        long at = Long.parseLong(n[1]);
        if (System.currentTimeMillis() - at > NOTICE_TTL_MS) {
            NOTICES.remove(key);
            return null;
        }
        return n[0];
    }

    /** "Every publish notifies N players in-app" + e-mail on/off with the reason, read live from the config. */
    public static String deliveryLine() {
        int players = SlotController.playerAudienceSize();
        String base = "Each publish notifies " + players + (players == 1 ? " player" : " players")
                + " in-app (one booking per hour, duplicates refused). ";
        return base + com.sport.dao.EmailDao.EmailApiClient.status();
    }

    /** Disables start times that have already elapsed when today is selected. */
    private static void applyTimeAvailability(ComboBox<String> timeBox, String[] times, LocalDate picked) {
        timeBox.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setDisable(false);
                    return;
                }
                setText(item);
                if (SlotController.isStartTimeInPast(item, picked)) {
                    setDisable(true);
                    setStyle("-fx-text-fill: #6b7280;");
                } else {
                    setStyle(null);
                }
            }
        });
        // If the currently selected time is now invalid (e.g. it passed), move
        // selection to the first still-valid time.
        String current = timeBox.getValue();
        if (current != null && SlotController.isStartTimeInPast(current, picked)) {
            String next = null;
            for (String t : times) {
                if (!SlotController.isStartTimeInPast(t, picked)) {
                    next = t;
                    break;
                }
            }
            timeBox.setValue(next);
        }
    }

    private static TextField input(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                + " -fx-border-color: #30363d; -fx-border-radius: 8; -fx-background-radius: 8;"
                + " -fx-padding: 10 12 10 12; -fx-prompt-text-fill: #8b949e; -fx-font-size: 13px;");
        return f;
    }

    @SuppressWarnings("unchecked")
    private static ComboBox<String> combo(String... items) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll(items);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle("-fx-background-color: #161b22; -fx-text-fill: #c9d1d9;"
                + " -fx-border-color: #30363d; -fx-border-radius: 8; -fx-background-radius: 8;"
                + " -fx-font-size: 13px;");
        return box;
    }
}
