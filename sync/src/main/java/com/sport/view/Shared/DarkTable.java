package com.sport.view.Shared;

import javafx.scene.Parent;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

public class DarkTable {

    // -fx-text-background-color is the looked-up color that default (un-styled) table
    // cells and labels use for their text fill. Setting it light makes the whole table
    // readable on the dark theme, even for columns without a custom cell factory.
    private static final String BASE =
            "-fx-background-color: #161b22; -fx-border-color: #30363d;"
            + "-fx-border-radius: 10; -fx-background-radius: 10;"
            + "-fx-text-fill: #e6edf3; -fx-text-background-color: #e6edf3;";

    private static final String ROW =
            "-fx-background-color: #161b22; -fx-border-color: transparent transparent #21262d transparent;"
            + " -fx-text-fill: #e6edf3; -fx-text-background-color: #e6edf3;";

    private static final String ROW_SELECTED =
            "-fx-background-color: #0c2c5e; -fx-border-color: transparent transparent #21262d transparent;"
            + " -fx-text-fill: #f0f6fc; -fx-text-background-color: #f0f6fc;";

    private static final String HEADER =
            "-fx-background-color: #21262d; -fx-border-color: transparent transparent #30363d transparent;";

    public static <T> TableView<T> styled(TableView<T> table) {
        style(table);
        return table;
    }

    public static <T> void style(final TableView<T> table) {
        table.setStyle(BASE);

        table.setRowFactory(view -> new TableRow<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(isSelected() ? ROW_SELECTED : ROW);
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                setStyle(selected ? ROW_SELECTED : ROW);
            }
        });

        table.skinProperty().addListener((obs, old, skin) -> {
            if (skin == null) {
                return;
            }
            for (javafx.scene.Node header : table.lookupAll(".column-header")) {
                header.setStyle(HEADER);
                if (header instanceof Parent) {
                    for (javafx.scene.Node child : ((Parent) header).getChildrenUnmodifiable()) {
                        child.setStyle("-fx-text-fill: #8b949e; -fx-font-weight: bold;");
                    }
                }
            }
            for (javafx.scene.Node part : table.lookupAll(".column-header-background")) {
                part.setStyle("-fx-background-color: #21262d;");
            }
            for (javafx.scene.Node filler : table.lookupAll(".filler")) {
                filler.setStyle(HEADER);
            }
        });
    }

    private DarkTable() {
    }
}