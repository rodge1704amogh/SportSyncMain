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

    public static void closeRegistration(String tournamentId) {
        for (TournamentModel tournament : tournamentList) {
            if (tournament.getTournamentId() != null && tournament.getTournamentId().equals(tournamentId)) {
                tournament.setStatus("CLOSED");
                return;
            }
        }
    }
}
