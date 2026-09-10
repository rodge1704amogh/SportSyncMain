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

        try {
            InputStream serviceAccount;

            String configPath = com.sport.util.AppConfig.get("SPORTSYNC_FIREBASE_CONFIG");

            if (configPath != null && !configPath.trim().isEmpty()) {
                serviceAccount = new FileInputStream(configPath.trim());
            } else {
                serviceAccount = FirebaseService.class.getResourceAsStream("/firebase-service-account.json");
            }

            if (serviceAccount == null) {
                System.out.println("Firebase not configured. Using local demo DAO data.");
                available = false;
                return false;
            }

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
