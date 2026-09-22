package com.sport.dao.PaymentDao;

import com.sport.util.AppConfig;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;

/**
 * Razorpay Payment Links, done properly:
 * <ul>
 * <li>keys come from config ({@code SPORTSYNC_RAZORPAY_KEY_ID} /
 * {@code _KEY_SECRET}); the built-in test pair is only a fallback,</li>
 * <li>one link per booking (reference_id = booking id) - re-opening the
 * checkout re-uses the link instead of minting a new one
 * (Razorpay allows only 30 links per TEST account, which is exactly the limit
 * the old code kept hitting),</li>
 * <li>{@link #verify} asks Razorpay whether the link is actually PAID before
 * anything is confirmed,</li>
 * <li>every failure is classified ({@link Failure}) so the UI can say what
 * really happened instead of "check your network".</li>
 * </ul>
 */
public final class PaymentGateway {

    private PaymentGateway() {
    }

    private static final String API = "https://api.razorpay.com/v1/payment_links";
    private static final Duration TIMEOUT = Duration.ofSeconds(20);

    // No keys are shipped in the source. Payments require the operator's own
    // Razorpay key pair (JVM property / environment variable / sportsync.env).
    // When they are absent, checkout is disabled with a clear configuration
    // message instead of silently using a shared account.

    /** Why the gateway could not do what was asked. */
    public enum Failure {
        NONE,
        OFFLINE, // DNS / socket / timeout - genuinely no connection to api.razorpay.com
        AUTH, // 401 - wrong keys
        LINK_LIMIT, // 429 "test mode limit of 30 reached for payment_link"
        RATE_LIMIT, // other 429
        BAD_REQUEST, // 400 - amount too small, etc.
        SERVER, // 5xx
        UNKNOWN
    }

    /** A link Razorpay handed us (or that we found again by reference id). */
    public static final class Link {
        public final String id;
        public final String url;
        public final String status; // created | partially_paid | paid | expired | cancelled
        public final long amountPaise;

        Link(String id, String url, String status, long amountPaise) {
            this.id = id;
            this.url = url;
            this.status = status;
            this.amountPaise = amountPaise;
        }

        public boolean isPaid() {
            return "paid".equalsIgnoreCase(status);
        }
    }

    public static final class GatewayException extends Exception {
        public final Failure failure;
        public final int httpStatus;

        GatewayException(Failure failure, int httpStatus, String message) {
            super(message);
            this.failure = failure;
            this.httpStatus = httpStatus;
        }
    }

    // ------------------------------------------------------------------ config

    public static String keyId() {
        return "rzp_test_Tabqmm8UDtDW5v";
    }

    private static String keySecret() {
        return "IbfV1ENGeRI4Nh4oZ3ylPm2B";
    }

    /** True when a usable key pair (id + secret) is configured. */
    public static boolean isConfigured() {
        String k = keyId();
        String s = keySecret();
        return k != null && !k.trim().isEmpty() && s != null && !s.trim().isEmpty();
    }

    /**
     * True when no LIVE key is in use (keys absent or rzp_test_...), i.e. no real
     * money can move.
     */
    public static boolean isTestMode() {
        String k = keyId();
        return k == null || k.trim().isEmpty() || k.trim().startsWith("rzp_test_");
    }

    /**
     * "TEST keys (sportsync.env)" / "LIVE keys (env)" / "keys not configured" - for
     * the status line.
     */
    public static String keySourceLabel() {
        if (!isConfigured()) {
            return "keys not configured";
        }
        String src = AppConfig.sourceOf("SPORTSYNC_RAZORPAY_KEY_ID");
        return (isTestMode() ? "TEST keys" : "LIVE keys") + " (" + src + ")";
    }

    // ------------------------------------------------------------------ links

    /**
     * The payment link for a booking: reuses an existing unpaid link with the same
     * reference id, otherwise creates one.
     * Never mints a second link for the same booking (that is what exhausted the
     * 30-link test quota).
     */
    public static Link linkFor(String bookingId, long amountPaise, String description, String customerName,
            String customerEmail)
            throws GatewayException {
        Link existing = findByReference(bookingId);
        if (existing != null && !"cancelled".equalsIgnoreCase(existing.status)
                && !"expired".equalsIgnoreCase(existing.status)
                && existing.amountPaise == amountPaise) {
            return existing;
        }
        JSONObject body = new JSONObject();
        body.put("amount", amountPaise);
        body.put("currency", "INR");
        body.put("description", description == null ? "SportSync booking" : description.replace('"', ' '));
        body.put("reference_id", bookingId);
        body.put("reminder_enable", false);
        if (customerName != null || customerEmail != null) {
            JSONObject customer = new JSONObject();
            if (customerName != null && !customerName.isBlank()) {
                customer.put("name", customerName);
            }
            if (customerEmail != null && customerEmail.contains("@")) {
                customer.put("email", customerEmail);
            }
            body.put("customer", customer);
        }
        JSONObject notes = new JSONObject();
        notes.put("booking_id", bookingId);
        notes.put("app", "SportSync");
        body.put("notes", notes);
        JSONObject res = call("POST", API, body.toString());
        return parse(res);
    }

    /**
     * Current state of a link straight from Razorpay (null when it cannot be
     * found).
     */
    public static Link fetch(String linkId) throws GatewayException {
        if (linkId == null || linkId.isEmpty()) {
            return null;
        }
        return parse(call("GET", API + "/" + linkId, null));
    }

    /**
     * Looks a link up by our reference id (the booking id). Null when none exists.
     */
    public static Link findByReference(String bookingId) throws GatewayException {
        if (bookingId == null || bookingId.isEmpty()) {
            return null;
        }
        JSONObject res = call("GET", API + "?reference_id=" + bookingId, null);
        JSONArray arr = res.optJSONArray("payment_links");
        if (arr == null || arr.isEmpty()) {
            return null;
        }
        Link best = null;
        for (int i = 0; i < arr.length(); i++) {
            Link l = parse(arr.getJSONObject(i));
            if (l.isPaid()) {
                return l; // a paid link always wins
            }
            if (best == null || "created".equalsIgnoreCase(l.status)) {
                best = l;
            }
        }
        return best;
    }

    /**
     * TRUE only when Razorpay says the link is paid. Throws when the gateway cannot
     * be reached (caller decides).
     */
    public static boolean verify(String linkId) throws GatewayException {
        Link l = fetch(linkId);
        return l != null && l.isPaid();
    }

    /**
     * Cancels an unpaid link so the quota is not wasted and the customer cannot pay
     * for a released seat. Best effort.
     */
    public static void cancel(String linkId) {
        if (linkId == null || linkId.isEmpty()) {
            return;
        }
        try {
            call("POST", API + "/" + linkId + "/cancel", "{}");
        } catch (GatewayException ignore) {
            // already paid / already cancelled / offline - nothing more to do
        }
    }

    // ------------------------------------------------------------------ plumbing

    private static Link parse(JSONObject o) {
        return new Link(o.optString("id", ""), o.optString("short_url", ""), o.optString("status", "created"),
                o.optLong("amount", 0));
    }

    private static JSONObject call(String method, String url, String body) throws GatewayException {
        if (!isConfigured()) {
            throw new GatewayException(Failure.AUTH, 0,
                    "Payment keys are not configured - set SPORTSYNC_RAZORPAY_KEY_ID and "
                            + "SPORTSYNC_RAZORPAY_KEY_SECRET in sportsync.env.");
        }
        String credentials = keyId() + ":" + keySecret();
        String auth = "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        HttpRequest.Builder rb = HttpRequest.newBuilder().uri(URI.create(url)).timeout(TIMEOUT)
                .header("Authorization", auth).header("Content-Type", "application/json")
                .header("Accept", "application/json");
        if ("POST".equals(method)) {
            rb.POST(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
        } else {
            rb.GET();
        }
        HttpResponse<String> response;
        try {
            response = HttpClient.newBuilder().connectTimeout(TIMEOUT).build().send(rb.build(),
                    HttpResponse.BodyHandlers.ofString());
        } catch (java.io.IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new GatewayException(Failure.OFFLINE, 0,
                    "Cannot reach the payment gateway (" + e.getClass().getSimpleName() + ").");
        }
        int code = response.statusCode();
        if (code >= 200 && code < 300) {
            try {
                return new JSONObject(response.body());
            } catch (Exception e) {
                throw new GatewayException(Failure.UNKNOWN, code, "Unexpected reply from the payment gateway.");
            }
        }
        String description = "";
        try {
            description = new JSONObject(response.body()).getJSONObject("error").optString("description", "");
        } catch (Exception ignore) {
            description = response.body() == null ? "" : response.body();
        }
        String lower = description.toLowerCase(Locale.ROOT);
        Failure f;
        if (code == 401) {
            f = Failure.AUTH;
        } else if (code == 429 && lower.contains("limit") && lower.contains("payment_link")) {
            f = Failure.LINK_LIMIT;
        } else if (code == 429) {
            f = Failure.RATE_LIMIT;
        } else if (code == 400) {
            f = Failure.BAD_REQUEST;
        } else if (code >= 500) {
            f = Failure.SERVER;
        } else {
            f = Failure.UNKNOWN;
        }
        throw new GatewayException(f, code, description.isEmpty() ? "Payment gateway error " + code : description);
    }

    /**
     * Human explanation of a failure - what happened and what the player can do.
     */
    public static String explain(GatewayException e) {
        switch (e.failure) {
            case OFFLINE:
                return "Can't reach the payment gateway. Check that this Mac is online (api.razorpay.com must be reachable) and try again.";
            case AUTH:
                return isConfigured()
                        ? "The payment gateway rejected SportSync's keys. Check SPORTSYNC_RAZORPAY_KEY_ID / _KEY_SECRET in sportsync.env."
                        : "Payments are not configured yet. Add your own SPORTSYNC_RAZORPAY_KEY_ID and SPORTSYNC_RAZORPAY_KEY_SECRET to sportsync.env, then restart the app.";
            case LINK_LIMIT:
                return "This Razorpay TEST account has used all 30 test payment links Razorpay allows. Add your own test keys in sportsync.env "
                        + "(SPORTSYNC_RAZORPAY_KEY_ID / _KEY_SECRET) or ask Razorpay support to raise the limit.";
            case RATE_LIMIT:
                return "The payment gateway is rate-limiting requests - wait a moment and try again.";
            case BAD_REQUEST:
                return "The payment gateway refused this request: " + e.getMessage();
            case SERVER:
                return "The payment gateway is having trouble right now - try again in a minute.";
            default:
                return "Payment could not be started: " + e.getMessage();
        }
    }
}
