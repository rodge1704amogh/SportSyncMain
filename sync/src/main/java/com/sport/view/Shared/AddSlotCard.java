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
import javafx.scene.control.Tooltip;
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
        // Dynamic calendar: past days are disabled; every other day is colour
        // coded by how many standard hours the provider can still publish
        // (green = plenty, gold = few, red = last hour); fully booked days are
        // disabled. All counts come live from SlotController.
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                if (d == null) {
                    return;
                }
                if (d.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #21262d; -fx-text-fill: #6b7280;");
                    setTooltip(null);
                    return;
                }
                int open = SlotController.openHourCount(providerType, providerName, d);
                if (open <= 0) {
                    setDisable(true);
                    setStyle("-fx-background-color: #21262d; -fx-text-fill: #6b7280;");
                    setTooltip(new Tooltip("Fully booked - no hours left to publish"));
                } else {
                    String color = open >= 6 ? "#3fb950" : (open >= 3 ? "#d29922" : "#f85149");
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
                    setTooltip(new Tooltip(open + " hour(s) open on this day"));
                }
            }
        });
        // Dark-theme the control: light editor text, visible calendar button
        // and a light-on-dark calendar popup.
        PremiumUI.themeDatePicker(datePicker);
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

        String[] times = SlotController.STANDARD_TIMES;
        ComboBox<String> timeBox = combo(times);
        timeBox.getSelectionModel().select(0);
        Label dayHint = PremiumUI.small("");
        Runnable refreshTimeState = () -> applyTimeAvailability(providerType, providerName, timeBox, times, datePicker.getValue());
        Runnable refreshDayHint = () -> {
            LocalDate d = datePicker.getValue();
            if (d == null || d.isBefore(LocalDate.now())) {
                dayHint.setText("");
                return;
            }
            int open = SlotController.openHourCount(providerType, providerName, d);
            dayHint.setText(open > 0
                    ? open + " of " + times.length + " hours open on " + d.format(DATE_FMT) + "."
                    : "Fully booked on " + d.format(DATE_FMT) + " - no hours left to publish.");
            dayHint.setStyle("-fx-text-fill: " + (open > 0 ? "#3fb950" : "#f85149") + "; -fx-font-size: 12px;");
        };
        refreshTimeState.run();
        refreshDayHint.run();

        ComboBox<String> durationBox = combo("1 hour", "2 hours", "90 minutes");
        durationBox.getSelectionModel().select(0);

        TextField sportField = input(coach ? "Sport (e.g. Badminton)" : "Sport (e.g. Football)");

        Label message = PremiumUI.small("");

        Button add = PremiumUI.primaryButton(coach ? "Publish Slot & Notify Players" : "Add Slot & Notify Players");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setStyle(add.getStyle() + " -fx-background-color: " + accent + ";");

        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            refreshTimeState.run();
            refreshDayHint.run();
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

            // Block duplicate / already-booked hours so a slot can never be
            // double-offered (a published+booked hour stays locked).
            String conflict = SlotController.slotConflict(providerType, providerName, date, time);
            if (conflict != null) {
                message.setText("⚠ " + conflict);
                message.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                return;
            }

            SlotController.addSlot(providerType, providerName, date, time, duration, sport);

            message.setText("Slot published for " + date + " - all players notified.");
            message.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");

            datePicker.setValue(LocalDate.now());
            sportField.clear();
            refreshTimeState.run();
            refreshDayHint.run();

            if (onAdded != null) {
                onAdded.run();
            }
        });

        card.getChildren().addAll(
                title,
                sub,
                PremiumUI.small("Date (today or a future day)"), datePicker, dayHint,
                PremiumUI.small("Start time"), timeBox,
                PremiumUI.small("Duration"), durationBox,
                PremiumUI.small("Sport"), sportField,
                add,
                message
        );
        return card;
    }

    /** Disables start times that have already elapsed today, or that the provider
     *  has already published / that are already booked for the selected date. */
    private static void applyTimeAvailability(String providerType, String providerName,
                                              ComboBox<String> timeBox, String[] times, LocalDate picked) {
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
                if (picked == null) {
                    setStyle(null);
                    return;
                }
                String dateStr = picked.format(DATE_FMT);
                boolean past = SlotController.isStartTimeInPast(item, picked);
                boolean taken = !past && SlotController.slotConflict(providerType, providerName, dateStr, item) != null;
                if (past || taken) {
                    setDisable(true);
                    setText(item + (taken ? "  (Taken)" : "  (Passed)"));
                    setStyle("-fx-text-fill: #6b7280;");
                } else {
                    setDisable(false);
                    setStyle(null);
                }
            }
        });
        // If the currently selected time is now invalid (passed or taken), move
        // selection to the first still-open time.
        String current = timeBox.getValue();
        String dateStr = picked == null ? "" : picked.format(DATE_FMT);
        if (current != null && (SlotController.isStartTimeInPast(current, picked)
                || SlotController.slotConflict(providerType, providerName, dateStr, current) != null)) {
            String next = null;
            for (String t : times) {
                if (!SlotController.isStartTimeInPast(t, picked)
                        && SlotController.slotConflict(providerType, providerName, dateStr, t) == null) {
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
        box.setStyle("-fx-background-color: #161b22; -fx-control-inner-background: #161b22; -fx-text-base-color: #c9d1d9; -fx-text-fill: #c9d1d9;"
                + " -fx-border-color: #30363d; -fx-border-radius: 8; -fx-background-radius: 8;"
                + " -fx-font-size: 13px;");
        return box;
    }
}
