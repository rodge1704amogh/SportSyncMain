package com.sport.controller.PlayerController;


import com.sport.dao.PlayerDao.PlayerDao; 
import com.sport.model.PlayerModel.PlayerModel; 
/*import java.util.ArrayList;

public class PlayerController {

    public static ArrayList<PlayerModel> getAllPlayers() {

        return PlayerDao.getAllPlayers(); 
    }
public static PlayerModel getPlayerById(int id) { return PlayerDao.getPlayerById(id);
}
public static PlayerModel getPlayerByEmail(String email) { return PlayerDao.getPlayerByEmail(email);
}
public static void addPlayer(PlayerModel player) { PlayerDao.addPlayer(player);
}
public static void updatePlayer(PlayerModel player) { PlayerDao.updatePlayer(player);
}
public static boolean emailExists(String email) { return PlayerDao.getPlayerByEmail(email) != null;
} }
*/


import java.util.ArrayList;
public class PlayerController {
    public static ArrayList<PlayerModel> getAllPlayers() { return PlayerDao.getAll(); }
    public static PlayerModel getPlayerById(int id) { return PlayerDao.getById(id); }
    public static void addPlayer(PlayerModel player) { PlayerDao.add(player); }
    public static PlayerModel getPlayerByEmail(String email) { return PlayerDao.getByEmail(email); }
    public static boolean login(String email, String password) { return PlayerDao.login(email, password) != null; }


    public static PlayerModel authenticate(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        PlayerModel player = getPlayerByEmail(email.trim().toLowerCase());

        if (player == null) {
            return null;
        }

        String storedPassword = player.getPassword();

        if (storedPassword != null && storedPassword.equals(password.trim())) {
            return player;
        }

        return null;
    }

    /**
     * Sets (or clears, when avatarData is null) a player's circular profile
     * picture and persists it to local storage and Firestore. Returns true if
     * the player account was found and updated.
     */
    public static boolean updateAvatar(String email, String avatarData) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        PlayerModel player = getPlayerByEmail(email.trim().toLowerCase());
        if (player == null) {
            return false;
        }
        player.setAvatarData(avatarData);
        com.sport.dao.PlayerDao.PlayerFirestoreDao.add(player); // set() overwrites cloud
        com.sport.dao.PlayerDao.PlayerDao.add(player);          // upsert local
        return true;
    }
}