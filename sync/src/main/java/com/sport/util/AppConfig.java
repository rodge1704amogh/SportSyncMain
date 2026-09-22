package com.sport.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * One place that answers "what is SPORTSYNC_XYZ set to?" for every integration
 * (e-mail, Firebase, ...). Until now each client read {@code System.getenv}
 * directly, which silently returns null when the app is launched from an IDE /
 * {@code mvn javafx:run} without the variables exported - the feature then
 * looks "present but never called".
 *
 * Resolution order for a key such as {@code SPORTSYNC_EMAIL_KEY}:
 * <ol>
 * <li>JVM system property with the same name
 * ({@code -DSPORTSYNC_EMAIL_KEY=...})</li>
 * <li>environment variable</li>
 * <li>{@code sportsync.env} next to {@code pom.xml} (the working directory), or
 * the
 * file named by {@code -Dsportsync.env=/path/to/file}</li>
 * <li>{@code ~/.sportsync/sportsync.env}</li>
 * </ol>
 * The env files use plain {@code KEY=value} lines ({@code #} comments and an
 * optional {@code export } prefix are allowed). They are re-read automatically
 * when they change on disk, so a key can be added while the app is running.
 */
public final class AppConfig {

    public static final String FILE_NAME = "sportsync.env";

    private static final long RECHECK_MS = 2000L;

    private static final Object LOCK = new Object();
    private static Map<String, String> fileValues = new LinkedHashMap<>();
    private static Map<String, String> fileSourceOf = new LinkedHashMap<>();
    private static List<Path> loadedFiles = new ArrayList<>();
    private static long lastCheck = 0L;
    private static String signature = null;
    private static boolean announced = false;

    private AppConfig() {
    }

    /**
     * Value for the key, or {@code null} when it is not set anywhere. Blank values
     * count as unset.
     */
    public static String get(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        String k = key.trim();
        String v = clean(System.getProperty(k));
        if (v != null) {
            return v;
        }
        v = clean(System.getenv(k));
        if (v != null) {
            return v;
        }
        ensureLoaded();
        synchronized (LOCK) {
            return clean(fileValues.get(k));
        }
    }

    public static String get(String key, String fallback) {
        String v = get(key);
        return v == null ? fallback : v;
    }

    public static boolean has(String key) {
        return get(key) != null;
    }

    /** Where the value came from - for status lines and help text. */
    public static String sourceOf(String key) {
        if (key == null) {
            return "not set";
        }
        String k = key.trim();
        if (clean(System.getProperty(k)) != null) {
            return "JVM property";
        }
        if (clean(System.getenv(k)) != null) {
            return "environment variable";
        }
        ensureLoaded();
        synchronized (LOCK) {
            String src = fileSourceOf.get(k);
            return src != null && clean(fileValues.get(k)) != null ? src : "not set";
        }
    }

    /** Candidate env files in priority order (existing or not). */
    public static List<Path> candidateFiles() {
        List<Path> out = new ArrayList<>();
        String explicit = clean(System.getProperty("sportsync.env"));
        if (explicit != null) {
            out.add(Paths.get(explicit));
        }
        out.add(Paths.get(System.getProperty("user.dir", "."), FILE_NAME));
        out.add(Paths.get(System.getProperty("user.dir", "."), ".env"));
        String home = System.getProperty("user.home");
        if (home != null && !home.isEmpty()) {
            out.add(Paths.get(home, ".sportsync", FILE_NAME));
        }
        return out;
    }

    /** Env files that currently exist and were parsed. */
    public static List<Path> loadedFiles() {
        ensureLoaded();
        synchronized (LOCK) {
            return new ArrayList<>(loadedFiles);
        }
    }

    /**
     * The file a user should create/edit to add keys: the first existing candidate,
     * else the project-root one.
     */
    public static Path preferredFile() {
        List<Path> c = candidateFiles();
        for (Path p : c) {
            if (Files.isRegularFile(p)) {
                return p;
            }
        }
        return c.get(0);
    }

    /**
     * Forces the env files to be re-read now (normally they are re-checked every
     * couple of seconds).
     */
    public static void reload() {
        synchronized (LOCK) {
            lastCheck = 0L;
            signature = null;
        }
        ensureLoaded();
    }

    /**
     * One-line human summary, e.g. for logs: which files were found and how many
     * keys they hold.
     */
    public static String describe() {
        ensureLoaded();
        synchronized (LOCK) {
            if (loadedFiles.isEmpty()) {
                return "no " + FILE_NAME + " found (looked in " + joinPaths(candidateFiles())
                        + ") - using JVM properties / environment only";
            }
            return FILE_NAME + " loaded from " + joinPaths(loadedFiles) + " (" + fileValues.size() + " key(s))";
        }
    }

    // ------------------------------------------------------------------ internals

    private static void ensureLoaded() {
        long now = System.currentTimeMillis();
        synchronized (LOCK) {
            if (now - lastCheck < RECHECK_MS) {
                return;
            }
            lastCheck = now;
            List<Path> files = candidateFiles();
            String sig = signatureOf(files);
            if (sig.equals(signature)) {
                return;
            }
            signature = sig;
            Map<String, String> values = new LinkedHashMap<>();
            Map<String, String> sources = new LinkedHashMap<>();
            List<Path> loaded = new ArrayList<>();
            // Lower priority files first so higher priority ones overwrite.
            for (int i = files.size() - 1; i >= 0; i--) {
                Path p = files.get(i);
                if (!Files.isRegularFile(p)) {
                    continue;
                }
                Map<String, String> parsed = parse(p);
                if (parsed == null) {
                    continue;
                }
                loaded.add(0, p);
                String label = p.toAbsolutePath().normalize().toString();
                for (Map.Entry<String, String> e : parsed.entrySet()) {
                    values.put(e.getKey(), e.getValue());
                    sources.put(e.getKey(), label);
                }
            }
            fileValues = values;
            fileSourceOf = sources;
            loadedFiles = loaded;
            if (!announced) {
                announced = true;
                System.out.println("SportSync config: " + (loaded.isEmpty()
                        ? "no " + FILE_NAME + " found - using JVM properties / environment only"
                        : FILE_NAME + " loaded from " + joinPaths(loaded) + " (" + values.size() + " key(s))"));
            }
        }
    }

    private static String signatureOf(List<Path> files) {
        StringBuilder sb = new StringBuilder();
        for (Path p : files) {
            sb.append(p.toAbsolutePath()).append('=');
            try {
                if (Files.isRegularFile(p)) {
                    sb.append(Files.size(p)).append('@').append(Files.getLastModifiedTime(p).toMillis());
                } else {
                    sb.append("missing");
                }
            } catch (IOException e) {
                sb.append("err");
            }
            sb.append(';');
        }
        return sb.toString();
    }

    /** Parses KEY=value lines; returns null when the file cannot be read. */
    static Map<String, String> parse(Path file) {
        try {
            Map<String, String> out = new LinkedHashMap<>();
            for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                    continue;
                }
                if (line.toLowerCase(Locale.ROOT).startsWith("export ")) {
                    line = line.substring(7).trim();
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                if (!key.isEmpty()) {
                    out.put(key, value);
                }
            }
            return out;
        } catch (IOException e) {
            System.out.println("SportSync config: could not read " + file + " - " + e.getMessage());
            return null;
        }
    }

    private static String clean(String v) {
        return v == null || v.trim().isEmpty() ? null : v.trim();
    }

    private static String joinPaths(List<Path> paths) {
        StringBuilder sb = new StringBuilder();
        for (Path p : paths) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(p.toAbsolutePath().normalize());
        }
        return sb.toString();
    }
}
