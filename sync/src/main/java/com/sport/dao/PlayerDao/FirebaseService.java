package com.sport.dao.PlayerDao;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import java.io.FileInputStream;
import java.io.InputStream;

public final class FirebaseService {

    private static boolean initialized = false;
    private static boolean available = false;
    private static Firestore firestore;

    private FirebaseService() {
    }

    public static synchronized boolean initialize() {
        if (initialized) {
            return available;
        }
        initialized = true;

        InputStream serviceAccount = null;
        String configPath = com.sport.util.AppConfig.get("SPORTSYNC_FIREBASE_CONFIG");

        // Outer Layer: Directing the loading strategies
        try {
            // Strategy 1: Try loading from an absolute external file path configuration
            if (configPath != null && !configPath.trim().isEmpty()) {
                try {
                    System.out.println("Attempting to load Firebase config from external path: " + configPath.trim());
                    serviceAccount = new FileInputStream(configPath.trim());
                } catch (Exception e) {
                    System.err.println("Failed to load external config file: " + e.getMessage());
                    System.out.println("Falling back to internal resource classpath options...");
                }
            }

            // Strategy 2: If external file loading skipped or failed, check resource
            // options
            if (serviceAccount == null) {
                // Nested Block A: Standard production/JAR resource lookup format
                try {
                    System.out.println("Attempting Strategy A: Classpath root file lookup...");
                    serviceAccount = FirebaseService.class.getResourceAsStream("/firebase-service-account.json");
                } catch (Exception e) {
                    System.err.println("Strategy A classpath lookup failed: " + e.getMessage());
                }

                // Nested Block B: Standard IDE/Maven development source file lookup fallback
                if (serviceAccount == null) {
                    try {
                        System.out.println("Attempting Strategy B: Development project directory fallback path...");
                        // Note: Fixed backslashes to forward slashes for cross-platform compliance
                        serviceAccount = FirebaseService.class
                                .getResourceAsStream("/src/main/resources/firebase-service-account.json");
                    } catch (Exception e) {
                        System.err.println("Strategy B folder lookup failed: " + e.getMessage());
                    }
                }
            }

            // Validation: Final check to ensure one of the streams successfully initialized
            if (serviceAccount == null) {
                System.out.println("Firebase not configured. Using local demo DAO data.");
                available = false;
                return false;
            }

            // Strategy 3: Connect to Firebase with the verified stream
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();
                FirebaseApp.initializeApp(options);
            }

            firestore = FirestoreClient.getFirestore();
            available = true;
            System.out.println("Firebase Firestore connected successfully.");
            return true;

        } catch (Exception e) {
            System.out.println("Firebase initialization failed. Using local demo DAO data.");
            System.out.println("Reason: " + e.getMessage());
            available = false;
            return false;
        } finally {
            // Safeguard: Ensure stream resource is safely closed if opened
            if (serviceAccount != null) {
                try {
                    serviceAccount.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static boolean isAvailable() {
        return initialize();
    }

    public static Firestore getFirestore() {
        if (!initialize()) {
            return null;
        }
        return firestore;
    }
}
