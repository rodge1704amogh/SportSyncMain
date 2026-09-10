package com.sport.dao.TournamentDao;

import com.sport.model.TournamentModel.FixtureModel;

import java.util.ArrayList;

/** Fixtures store: local list + Firestore mirror (cloud-first with local merge by id, like the other DAOs). */
public class FixtureDao {
    private static final ArrayList<FixtureModel> list = new ArrayList<>();

    public static synchronized ArrayList<FixtureModel> getAll() {
        if (FixtureFirestoreDao.isAvailable()) {
            ArrayList<FixtureModel> cloud = FixtureFirestoreDao.getAll();
            if (!cloud.isEmpty()) {
                // merge: cloud wins, local-only rows (written while offline) are kept
                ArrayList<FixtureModel> merged = new ArrayList<>(cloud);
                for (FixtureModel l : list) {
                    boolean seen = false;
                    for (FixtureModel c : cloud) {
                        if (c.getFixtureId() != null && c.getFixtureId().equalsIgnoreCase(l.getFixtureId())) {
                            seen = true;
                            break;
                        }
                    }
                    if (!seen) {
                        merged.add(l);
                    }
                }
                return merged;
            }
        }
        return new ArrayList<>(list);
    }

    public static synchronized ArrayList<FixtureModel> getForTournament(String tournamentId) {
        ArrayList<FixtureModel> out = new ArrayList<>();
        if (tournamentId == null) {
            return out;
        }
        for (FixtureModel f : getAll()) {
            if (f != null && tournamentId.equalsIgnoreCase(f.getTournamentId())) {
                out.add(f);
            }
        }
        out.sort((a, b) -> a.getMatchNo() != b.getMatchNo() ? Integer.compare(a.getMatchNo(), b.getMatchNo())
                : Integer.compare(a.getRound(), b.getRound()));
        return out;
    }

    public static synchronized FixtureModel getById(String fixtureId) {
        if (fixtureId == null) {
            return null;
        }
        for (FixtureModel f : list) {
            if (f.getFixtureId() != null && f.getFixtureId().equalsIgnoreCase(fixtureId)) {
                return f;
            }
        }
        if (FixtureFirestoreDao.isAvailable()) {
            for (FixtureModel f : FixtureFirestoreDao.getAll()) {
                if (f.getFixtureId() != null && f.getFixtureId().equalsIgnoreCase(fixtureId)) {
                    list.add(f);
                    return f;
                }
            }
        }
        return null;
    }

    public static synchronized void add(FixtureModel f) {
        if (f == null || f.getFixtureId() == null) {
            return;
        }
        if (FixtureFirestoreDao.isAvailable()) {
            FixtureFirestoreDao.add(f);
        }
        for (int i = 0; i < list.size(); i++) {
            if (f.getFixtureId().equalsIgnoreCase(list.get(i).getFixtureId())) {
                list.set(i, f);
                return;
            }
        }
        list.add(f);
    }

    public static synchronized void update(FixtureModel f) {
        add(f); // set() on the same id = overwrite
    }

    /** Removes every fixture of a tournament (used when a draw is regenerated). */
    public static synchronized int removeForTournament(String tournamentId) {
        int n = 0;
        if (tournamentId == null) {
            return 0;
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            if (tournamentId.equalsIgnoreCase(list.get(i).getTournamentId())) {
                if (FixtureFirestoreDao.isAvailable()) {
                    FixtureFirestoreDao.remove(list.get(i).getFixtureId());
                }
                list.remove(i);
                n++;
            }
        }
        if (FixtureFirestoreDao.isAvailable()) {
            for (FixtureModel c : FixtureFirestoreDao.getAll()) {
                if (tournamentId.equalsIgnoreCase(c.getTournamentId())) {
                    FixtureFirestoreDao.remove(c.getFixtureId());
                    n++;
                }
            }
        }
        return n;
    }
}
