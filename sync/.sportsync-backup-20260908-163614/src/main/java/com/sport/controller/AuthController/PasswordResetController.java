package com.sport.controller.AuthController;

import com.sport.controller.BusinessController.BusinessController;
import com.sport.controller.CoachController.CoachController;
import com.sport.controller.PlayerController.PlayerController;
import com.sport.dao.BusinessDao.BusinessDao;
import com.sport.dao.BusinessDao.BusinessFirestoreDao;
import com.sport.dao.CoachDao.CoachDao;
import com.sport.dao.CoachDao.CoachFirestoreDao;
import com.sport.dao.EmailDao.EmailApiClient;
import com.sport.dao.PlayerDao.PlayerDao;
import com.sport.dao.PlayerDao.PlayerFirestoreDao;
import com.sport.model.BusinessModel.BusinessModel;
import com.sport.model.CoachModel.CoachModel;
import com.sport.model.PlayerModel.PlayerModel;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Forgot-password flow shared by the Player, Coach and Partner consoles.
 *
 * <pre>
 *   requestCode(role, email)  -> looks the account up, generates a 6-digit code
 *                                (valid 10 min, 5 attempts), emails it when the
 *                                email API is configured, otherwise returns it so
 *                                the UI can show it (offline / demo mode).
 *   verifyAndReset(role, email, code, newPassword)
 *                             -> checks the code, writes the new password to the
 *                                cloud record (Firestore set-overwrite) AND the
 *                                local record, then invalidates the code.
 * </pre>
 *
 * Nothing here is role-specific beyond the three account look-ups; the same
 * dialog ({@code view.Shared.ForgotPasswordDialog}) drives all consoles.
 */
public final class PasswordResetController {

    public static final long CODE_TTL_MILLIS = 10 * 60 * 1000L;
    public static final int MAX_ATTEMPTS = 5;
    public static final int MIN_PASSWORD_LENGTH = 4;

    /** Outcome of {@link #requestCode(String, String)}. */
    public static final class CodeRequest {
        public final boolean ok;
        public final boolean emailed;
        /** Only set when the code could NOT be emailed (shown on screen instead). */
        public final String codeForDisplay;
        public final String message;

        CodeRequest(boolean ok, boolean emailed, String codeForDisplay, String message) {
            this.ok = ok;
            this.emailed = emailed;
            this.codeForDisplay = codeForDisplay;
            this.message = message;
        }
    }

    /** Outcome of {@link #verifyAndReset(String, String, String, String)}. */
    public static final class ResetResult {
        public final boolean ok;
        public final String message;

        ResetResult(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    private static final class Pending {
        final String code;
        final long expiresAt;
        int attemptsLeft = MAX_ATTEMPTS;

        Pending(String code, long expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
        }
    }

    private static final Map<String, Pending> PENDING = new HashMap<>();
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordResetController() {
    }

    // ------------------------------------------------------------------
    //  Step 1 - request a code
    // ------------------------------------------------------------------

    public static synchronized CodeRequest requestCode(String role, String email) {
        String r = normaliseRole(role);
        String e = normaliseEmail(email);
        if (e.isEmpty() || !e.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return new CodeRequest(false, false, null, "Please enter a valid email address.");
        }
        if (!accountExists(r, e)) {
            return new CodeRequest(false, false, null,
                    "No " + r.toLowerCase(Locale.ROOT) + " account found for " + e + ".");
        }

        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        PENDING.put(key(r, e), new Pending(code, System.currentTimeMillis() + CODE_TTL_MILLIS));

        boolean emailed = false;
        if (EmailApiClient.isConfigured()) {
            String html = "<p>Hi,</p><p>Your SportSync " + r.toLowerCase(Locale.ROOT)
                    + " password reset code is:</p><h2 style='letter-spacing:4px'>" + code + "</h2>"
                    + "<p>It is valid for 10 minutes. If you did not request this, you can ignore this email.</p>"
                    + "<p>- SportSync</p>";
            try {
                emailed = EmailApiClient.send(e, "SportSync password reset code", html);
            } catch (Exception ex) {
                emailed = false;
            }
        }
        if (emailed) {
            return new CodeRequest(true, true, null,
                    "We emailed a 6-digit code to " + e + ". Enter it below (valid 10 minutes).");
        }
        // Email not configured (or failed): surface the code in the app so the flow still works.
        return new CodeRequest(true, false, code,
                "Email delivery is not configured on this machine, so here is your one-time code (valid 10 minutes).");
    }

    // ------------------------------------------------------------------
    //  Step 2 - verify + reset
    // ------------------------------------------------------------------

    public static synchronized ResetResult verifyAndReset(String role, String email, String code, String newPassword) {
        String r = normaliseRole(role);
        String e = normaliseEmail(email);
        Pending p = PENDING.get(key(r, e));
        if (p == null) {
            return new ResetResult(false, "Request a code first.");
        }
        if (System.currentTimeMillis() > p.expiresAt) {
            PENDING.remove(key(r, e));
            return new ResetResult(false, "That code has expired. Request a new one.");
        }
        String c = code == null ? "" : code.trim();
        if (!p.code.equals(c)) {
            p.attemptsLeft--;
            if (p.attemptsLeft <= 0) {
                PENDING.remove(key(r, e));
                return new ResetResult(false, "Too many wrong attempts. Request a new code.");
            }
            return new ResetResult(false, "Incorrect code. " + p.attemptsLeft + " attempt(s) left.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            return new ResetResult(false, "New password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        boolean saved = updatePassword(r, e, newPassword);
        if (!saved) {
            return new ResetResult(false, "Could not update the password - the account was not found.");
        }
        PENDING.remove(key(r, e));
        com.sport.controller.NotificationController.Notify.passwordChanged(email, role);
        return new ResetResult(true, "Password updated. You can sign in with your new password now.");
    }

    /** Test/diagnostic hook: the currently pending code (null when none). */
    public static synchronized String peekCode(String role, String email) {
        Pending p = PENDING.get(key(normaliseRole(role), normaliseEmail(email)));
        return p == null ? null : p.code;
    }

    // ------------------------------------------------------------------
    //  Account plumbing (cloud + local, same pattern as updateAvatar)
    // ------------------------------------------------------------------

    public static boolean accountExists(String role, String email) {
        String r = normaliseRole(role);
        String e = normaliseEmail(email);
        switch (r) {
            case "PLAYER":
                return PlayerController.getPlayerByEmail(e) != null;
            case "COACH":
                return CoachController.getCoachByEmail(e) != null;
            case "PARTNER":
                return BusinessController.getBusinessByEmail(e) != null;
            default:
                return false;
        }
    }

    public static boolean updatePassword(String role, String email, String newPassword) {
        String r = normaliseRole(role);
        String e = normaliseEmail(email);
        boolean updated = false;
        switch (r) {
            case "PLAYER": {
                PlayerModel player = PlayerController.getPlayerByEmail(e);
                if (player != null) {
                    player.setPassword(newPassword);
                    PlayerFirestoreDao.add(player); // set() = overwrite cloud
                    PlayerDao.add(player);          // upsert local
                    updated = true;
                }
                for (PlayerModel local : PlayerDao.getAll()) {
                    if (local != null && e.equalsIgnoreCase(local.getEmail())) {
                        local.setPassword(newPassword);
                        updated = true;
                    }
                }
                break;
            }
            case "COACH": {
                CoachModel cloud = CoachFirestoreDao.isAvailable() ? CoachFirestoreDao.getByEmail(e) : null;
                if (cloud != null) {
                    cloud.setPassword(newPassword);
                    CoachFirestoreDao.add(cloud);
                    updated = true;
                }
                for (CoachModel c : CoachDao.getAll()) {
                    if (c != null && e.equalsIgnoreCase(c.getEmail())) {
                        c.setPassword(newPassword);
                        CoachFirestoreDao.add(c);
                        updated = true;
                    }
                }
                break;
            }
            case "PARTNER": {
                BusinessModel cloud = BusinessFirestoreDao.isAvailable() ? BusinessFirestoreDao.getByEmail(e) : null;
                if (cloud != null) {
                    cloud.setPassword(newPassword);
                    BusinessFirestoreDao.add(cloud);
                    updated = true;
                }
                for (BusinessModel b : BusinessDao.getAll()) {
                    if (b != null && e.equalsIgnoreCase(b.getEmail())) {
                        b.setPassword(newPassword);
                        BusinessFirestoreDao.add(b);
                        updated = true;
                    }
                }
                break;
            }
            default:
                break;
        }
        return updated;
    }

    private static String key(String role, String email) {
        return role + "|" + email;
    }

    private static String normaliseRole(String role) {
        String r = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);
        if (r.equals("BUSINESS") || r.equals("VENUE")) {
            r = "PARTNER";
        }
        return r;
    }

    private static String normaliseEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
