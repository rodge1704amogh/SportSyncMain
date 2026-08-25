package com.sport.view.Shared;

import com.sport.view.Homepage.HomeView;
import com.sport.view.PlayerView.PlayerDashboardView;

public final class PlayerNavigation {

    private PlayerNavigation() {
    }

    public static void goBack() {
        if (AppSession.isPlayerLoggedIn()) {
            new PlayerDashboardView().run();
        } else {
            new HomeView().run();
        }
    }

    public static String backLabel() {
        if (AppSession.isPlayerLoggedIn()) {
            return "← Back to Player Dashboard";
        }

        return "← Back to Home";
    }
}
