package com.sport.dao.TournamentDao;

import com.sport.model.TournamentModel.TournamentModel;

import java.util.ArrayList;

public class TournamentDao {
    private static final ArrayList<TournamentModel> tournamentList = new ArrayList<>();

    public static void add(TournamentModel tournament) {
        tournamentList.add(0, tournament);
    }

    public static ArrayList<TournamentModel> getAll() {
        return tournamentList;
    }

    /** Replaces the stored tournament with the same ID locally and, when connected, in Firestore. */
    public static void update(TournamentModel tournament) {
        if (tournament == null || tournament.getTournamentId() == null) {
            return;
        }
        if (TournamentFirestoreDao.isAvailable()) {
            TournamentFirestoreDao.add(tournament); // set() on the same doc ID = overwrite
        }
        for (int i = 0; i < tournamentList.size(); i++) {
            if (tournament.getTournamentId().equals(tournamentList.get(i).getTournamentId())) {
                tournamentList.set(i, tournament);
                return;
            }
        }
        tournamentList.add(0, tournament);
    }

    public static void closeRegistration(String tournamentId) {
        setStatus(tournamentId, "CLOSED");
    }

    /** Sets the stored status (OPEN / CLOSED / CANCELLED) of the tournament with the given id. */
    public static void setStatus(String tournamentId, String status) {
        for (TournamentModel tournament : tournamentList) {
            if (tournament.getTournamentId() != null && tournament.getTournamentId().equals(tournamentId)) {
                tournament.setStatus(status);
                return;
            }
        }
    }

    public static TournamentModel getById(String tournamentId) {
        if (tournamentId == null) {
            return null;
        }
        for (TournamentModel tournament : tournamentList) {
            if (tournamentId.equalsIgnoreCase(tournament.getTournamentId())) {
                return tournament;
            }
        }
        return null;
    }
}
