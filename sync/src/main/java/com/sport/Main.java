package com.sport;

import com.sport.view.Homepage.Homepage;

import javafx.application.Application;

public class Main {
    public static void main(String[] args) {
        // PERMANENT FIX - JavaFX rendering corruption (mouse-move repaint bug).
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.dirtyopts", "false");
        System.setProperty("prism.lcdtext", "false");
        System.out.println("[SportSync] RENDERING FIX ACTIVE: prism.order=sw (software).");
        Application.launch(Homepage.class, args);
    }
}
