package com.sport.view.Shared;

import com.sport.view.AdminView.AdminLoginView;
import com.sport.view.BusinessView.PartnerLoginView;
import com.sport.view.CoachView.CoachLoginView;
import com.sport.view.PlayerView.PlayerLoginView;

public final class AuthGuard {
    private AuthGuard() {
    }

    public static boolean requirePlayerAccess() {
        if (AppSession.isPlayerLoggedIn()) {
            return true;
        }

        AppSession.setLoginNotice("Please login as a Player to access this premium feature.");
        new PlayerLoginView().run();
        return false;
    }

    public static void requirePlayer(Runnable actionAfterLogin) {
        if (AppSession.isPlayerLoggedIn()) {
            actionAfterLogin.run();
            return;
        }

        AppSession.setPendingPlayerAction(actionAfterLogin);
        AppSession.setLoginNotice("Please login as a Player to continue.");
        new PlayerLoginView().run();
    }

    public static boolean requireCoachAccess() {
        if (AppSession.isCoachLoggedIn()) {
            return true;
        }

        AppSession.setLoginNotice("Please login as a Coach to access the coach console.");
        new CoachLoginView().run();
        return false;
    }

    public static boolean requirePartnerAccess() {
        if (AppSession.isPartnerLoggedIn()) {
            return true;
        }

        AppSession.setLoginNotice("Please login as a Partner to access the venue console.");
        new PartnerLoginView().run();
        return false;
    }

    public static boolean requireAdminAccess() {
        if (AppSession.isAdminLoggedIn()) {
            return true;
        }

        AppSession.setLoginNotice("Please login as Admin to access platform operations.");
        new AdminLoginView().run();
        return false;
    }
}
