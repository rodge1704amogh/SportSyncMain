package com.sport.dao.PlayerDao;

import com.sport.model.PlayerModel.PlayerModel;
import java.util.ArrayList;

public class PlayerDao {
    private static final ArrayList<PlayerModel> playerList = new ArrayList<>();

    static {
        playerList.add(new PlayerModel(1, "Aarav Sharma", "aarav@example.com", "+91 98765 43210", "Football", "password123"));
        playerList.add(new PlayerModel(2, "Priya Patel", "priya@example.com", "+91 98765 43211", "Badminton", "password123"));
        playerList.add(new PlayerModel(3, "Tanvi Bhosale", "tanvi@example.com", "+91 98765 43212", "Cricket", "password123"));
    }

    public static ArrayList<PlayerModel> getAll() {
        if (PlayerFirestoreDao.isAvailable()) {
            ArrayList<PlayerModel> firestorePlayers = PlayerFirestoreDao.getAll();

            if (!firestorePlayers.isEmpty()) {
                return firestorePlayers;
            }
        }

        return new ArrayList<>(playerList);
    }

    public static PlayerModel getById(int id) {
        for (PlayerModel p : getAll()) {
            if (p.getId() == id) {
                return p;
            }
        }

        return null;
    }

    public static void add(PlayerModel player) {
        if (player == null) {
            return;
        }

        if (PlayerFirestoreDao.isAvailable()) {
            PlayerFirestoreDao.add(player);
        }

        if (getLocalByEmail(player.getEmail()) == null) {
            playerList.add(0, player); // newest first
        }
    }

    public static PlayerModel getByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        if (PlayerFirestoreDao.isAvailable()) {
            PlayerModel firestorePlayer = PlayerFirestoreDao.getByEmail(email);

            if (firestorePlayer != null) {
                return firestorePlayer;
            }
        }

        return getLocalByEmail(email);
    }

    public static PlayerModel login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        if (PlayerFirestoreDao.isAvailable()) {
            PlayerModel firebasePlayer = PlayerFirestoreDao.login(email, password);

            if (firebasePlayer != null) {
                return firebasePlayer;
            }
        }

        PlayerModel localPlayer = getLocalByEmail(email);

        if (localPlayer != null && localPlayer.getPassword().equals(password)) {
            return localPlayer;
        }

        return null;
    }

    private static PlayerModel getLocalByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (PlayerModel p : playerList) {
            if (p.getEmail().equalsIgnoreCase(email.trim())) {
                return p;
            }
        }

        return null;
    }
}
