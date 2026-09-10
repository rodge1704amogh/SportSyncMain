package com.sport.view.Shared;

public final class AppSession {
    private static String role = "";
    private static String displayName = "";
    private static String email = "";
    private static String loginNotice = "";
    private static Runnable pendingPlayerAction;

    private AppSession() {
    }

    public static void login(String userRole, String name, String userEmail) {
        role = userRole == null ? "" : userRole.trim().toUpperCase();
        displayName = name == null || name.trim().isEmpty() ? "User" : name.trim();
        email = userEmail == null ? "" : userEmail.trim();
        loginNotice = "";
    }

    public static void logout() {
        try {
            WelcomeOverlay.resetForNewLogin();
        } catch (Throwable ignore) {
            // headless / non-FX callers
        }
        role = "";
        displayName = "";
        email = "";
        loginNotice = "";
        pendingPlayerAction = null;
    }

    public static boolean isLoggedIn() {
        return !role.isEmpty();
    }

    public static boolean isPlayerLoggedIn() {
        return "PLAYER".equalsIgnoreCase(role);
    }

    public static boolean isCoachLoggedIn() {
        return "COACH".equalsIgnoreCase(role);
    }

    public static boolean isPartnerLoggedIn() {
        return "PARTNER".equalsIgnoreCase(role);
    }

    public static boolean isAdminLoggedIn() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public static String getRole() {
        return role;
    }

    public static String getDisplayName() {
        return displayName == null || displayName.trim().isEmpty() ? "Guest" : displayName;
    }

    public static String getEmail() {
        return email;
    }

    public static void setLoginNotice(String notice) {
        loginNotice = notice == null ? "" : notice;
    }

    public static String consumeLoginNotice() {
        String notice = loginNotice;
        loginNotice = "";
        return notice;
    }

    public static void setPendingPlayerAction(Runnable action) {
        pendingPlayerAction = action;
    }

    public static Runnable consumePendingPlayerAction() {
        Runnable action = pendingPlayerAction;
        pendingPlayerAction = null;
        return action;
    }
}
