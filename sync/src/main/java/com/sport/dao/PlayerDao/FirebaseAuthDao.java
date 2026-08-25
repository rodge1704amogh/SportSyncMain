package com.sport.dao.PlayerDao;

import com.sport.model.PlayerModel.PlayerModel;

public class FirebaseAuthDao {

    public static boolean isFirebaseConfigured() {
        return PlayerFirestoreDao.isAvailable();
    }

    public static PlayerModel loginPlayer(String email, String password) {
        return PlayerFirestoreDao.login(email, password);
    }

    public static void registerPlayer(PlayerModel player) {
        PlayerFirestoreDao.add(player);
    }
}
