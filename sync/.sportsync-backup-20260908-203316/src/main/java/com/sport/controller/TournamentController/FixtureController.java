package com.sport.controller.TournamentController;

import com.sport.dao.NotificationDao.NotificationDao;
import com.sport.dao.TournamentDao.FixtureDao;
import com.sport.model.NotificationModel.NotificationModel;
import com.sport.model.TournamentModel.FixtureModel;
import com.sport.model.TournamentModel.TournamentModel;
import com.sport.model.TournamentModel.TournamentRegistrationModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Draw engine. Builds the fixtures of a tournament from its CONFIRMED teams once entries close, records results,
 * advances knockout winners and computes standings. Everything is derived from stored data - no canned brackets.
 *
 * Formats (from the organizer form): "Knockout" (single elimination, byes for non-powers of two, the top seeds get
 * the byes), "Round Robin" (every team plays every other once - circle method), "Groups + Knockout" (groups of up
 * to 4 by snake seeding, round robin inside each group, top two of each group into a knockout).
 * Seeding order = registration order (first confirmed team is seed 1); the pairing within a round is shuffled with
 * a seed derived from the tournament id, so the same draw is reproduced if it has to be rebuilt.
 */
public class FixtureController {

    public static final String SCHEDULED = "SCHEDULED";
    public static final String PLAYED = "PLAYED";
    public static final String BYE = "BYE";

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", java.util.Locale.ENGLISH);

    public static final class Outcome<T> {
        public final T value;
        public final String error;

        private Outcome(T value, String error) {
            this.value = value;
            this.error = error;
        }

        public boolean ok() {
            return error == null;
        }

        static <T> Outcome<T> ok(T v) {
            return new Outcome<>(v, null);
        }

        static <T> Outcome<T> fail(String e) {
            return new Outcome<>(null, e);
        }
    }

    // ------------------------------------------------------------------
    //  Reads
    // ------------------------------------------------------------------

    public static ArrayList<FixtureModel> fixturesFor(String tournamentId) {
        return FixtureDao.getForTournament(tournamentId);
    }

    public static boolean hasDraw(String tournamentId) {
        return !fixturesFor(tournamentId).isEmpty();
    }

    /** True once at least one result has been recorded - the line-up is then final. */
    public static boolean hasResults(String tournamentId) {
        for (FixtureModel f : fixturesFor(tournamentId)) {
            if (PLAYED.equals(f.getStatus())) {
                return true;
            }
        }
        return false;
    }

    /** Fixtures a given player (captain e-mail) is involved in, across tournaments. */
    public static ArrayList<FixtureModel> fixturesForPlayer(String playerEmail) {
        ArrayList<FixtureModel> out = new ArrayList<>();
        if (playerEmail == null || playerEmail.trim().isEmpty()) {
            return out;
        }
        ArrayList<String> myRegs = new ArrayList<>();
        for (TournamentRegistrationModel r : TournamentController.registrationsBy(playerEmail)) {
            if (r != null && r.getRegistrationId() != null) {
                myRegs.add(r.getRegistrationId().toUpperCase());
            }
        }
        if (myRegs.isEmpty()) {
            return out;
        }
        for (FixtureModel f : FixtureDao.getAll()) {
            if (f == null) {
                continue;
            }
            String h = f.getHomeRegId() == null ? "" : f.getHomeRegId().toUpperCase();
            String a = f.getAwayRegId() == null ? "" : f.getAwayRegId().toUpperCase();
            if (myRegs.contains(h) || myRegs.contains(a)) {
                out.add(f);
            }
        }
        return out;
    }

    /** Distinct stage names in play order. */
    public static ArrayList<String> stagesOf(List<FixtureModel> fixtures) {
        ArrayList<String> out = new ArrayList<>();
        ArrayList<FixtureModel> sorted = new ArrayList<>(fixtures);
        sorted.sort((x, y) -> x.getRound() != y.getRound() ? Integer.compare(x.getRound(), y.getRound()) : Integer.compare(x.getMatchNo(), y.getMatchNo()));
        for (FixtureModel f : sorted) {
            if (f.getStage() != null && !out.contains(f.getStage())) {
                out.add(f.getStage());
            }
        }
        return out;
    }

    /** One-line summary for cards: "Draw: 8 teams · 7 matches · 3 played · Semi-finals next". */
    public static String summary(String tournamentId) {
        ArrayList<FixtureModel> fx = fixturesFor(tournamentId);
        if (fx.isEmpty()) {
            return "";
        }
        int played = 0, byes = 0;
        ArrayList<String> teams = new ArrayList<>();
        String next = null;
        for (FixtureModel f : fx) {
            if (PLAYED.equals(f.getStatus())) {
                played++;
            } else if (BYE.equals(f.getStatus())) {
                byes++;
            } else if (next == null && !f.getHomeRegId().isEmpty() && !f.getAwayRegId().isEmpty()) {
                next = f.getStage();
            }
            for (String id : new String[]{f.getHomeRegId(), f.getAwayRegId()}) {
                if (id != null && !id.isEmpty() && !teams.contains(id)) {
                    teams.add(id);
                }
            }
        }
        int matches = fx.size() - byes;
        String champion = championOf(tournamentId);
        return "Draw: " + teams.size() + " teams \u2022 " + matches + " match" + (matches == 1 ? "" : "es") + " \u2022 " + played + " played"
                + (champion != null ? " \u2022 Champion: " + champion : next != null ? " \u2022 next: " + next : "");
    }

    /** Winner of the final (knockout) or league leader once every match is played; null while undecided. */
    public static String championOf(String tournamentId) {
        ArrayList<FixtureModel> fx = fixturesFor(tournamentId);
        if (fx.isEmpty()) {
            return null;
        }
        FixtureModel finalMatch = null;
        for (FixtureModel f : fx) {
            if ("Final".equals(f.getStage())) {
                finalMatch = f;
            }
        }
        if (finalMatch != null) {
            return PLAYED.equals(finalMatch.getStatus()) && !finalMatch.getWinnerTeam().isEmpty() ? finalMatch.getWinnerTeam() : null;
        }
        // pure league: champion once all matches are played
        for (FixtureModel f : fx) {
            if (SCHEDULED.equals(f.getStatus())) {
                return null;
            }
        }
        ArrayList<Standing> table = standings(fx, null);
        return table.isEmpty() ? null : table.get(0).team;
    }

    // ------------------------------------------------------------------
    //  Generation
    // ------------------------------------------------------------------

    /**
     * Builds the draw for a tournament whose entries are closed. Refused while entries are still open, when fewer
     * than 2 teams are confirmed, or when a draw already exists (use {@link #regenerate} for that).
     */
    public static synchronized Outcome<ArrayList<FixtureModel>> generate(String tournamentId) {
        TournamentModel t = TournamentController.getById(tournamentId);
        if (t == null) {
            return Outcome.fail("Tournament not found.");
        }
        String eff = TournamentController.snapshot().effectiveStatus(t);
        if ("OPEN".equals(eff) || "FULL".equals(eff)) {
            return Outcome.fail("Entries are still open - the draw is made once registration closes.");
        }
        if ("CANCELLED".equals(eff)) {
            return Outcome.fail("The tournament was cancelled.");
        }
        if (hasDraw(tournamentId)) {
            return Outcome.fail("The draw already exists.");
        }
        ArrayList<TournamentRegistrationModel> teams = confirmedTeams(tournamentId);
        if (teams.size() < 2) {
            return Outcome.fail("At least 2 confirmed teams are needed for a draw (" + teams.size() + " confirmed).");
        }
        ArrayList<FixtureModel> fx = build(t, teams);
        for (FixtureModel f : fx) {
            FixtureDao.add(f);
        }
        announceDraw(t, teams, fx);
        return Outcome.ok(fx);
    }

    /** Organizer rebuilds the draw (e.g. a team withdrew before the first match). Refused once a result is in. */
    public static synchronized Outcome<ArrayList<FixtureModel>> regenerate(String tournamentId, String byEmail) {
        TournamentModel t = TournamentController.getById(tournamentId);
        if (t == null) {
            return Outcome.fail("Tournament not found.");
        }
        if (byEmail == null || t.getOrganizerEmail() == null || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim())) {
            return Outcome.fail("Only the organizer can redraw.");
        }
        if (hasResults(tournamentId)) {
            return Outcome.fail("Results have been recorded - the draw can no longer be rebuilt.");
        }
        FixtureDao.removeForTournament(tournamentId);
        return generate(tournamentId);
    }

    /** Confirmed teams in registration order (seed 1 = first to register). */
    public static ArrayList<TournamentRegistrationModel> confirmedTeams(String tournamentId) {
        ArrayList<TournamentRegistrationModel> teams = new ArrayList<>();
        if (tournamentId == null) {
            return teams;
        }
        for (TournamentRegistrationModel r : com.sport.dao.TournamentDao.TournamentRegistrationDao.getAll()) {
            if (r != null && tournamentId.equalsIgnoreCase(r.getTournamentId()) && "CONFIRMED".equalsIgnoreCase(r.getStatus())) {
                teams.add(r);
            }
        }
        Collections.reverse(teams); // DAO lists newest first -> oldest first
        teams.sort((x, y) -> {
            LocalDateTime a = TournamentController.parseStamp(x.getRegisteredAt());
            LocalDateTime b = TournamentController.parseStamp(y.getRegisteredAt());
            if (a != null && b != null && !a.equals(b)) {
                return a.compareTo(b);
            }
            return 0; // stable sort keeps list order for ties / unparseable stamps
        });
        return teams;
    }

    static ArrayList<FixtureModel> build(TournamentModel t, ArrayList<TournamentRegistrationModel> teams) {
        String format = t.getFormat() == null ? "" : t.getFormat().toLowerCase(java.util.Locale.ROOT);
        if (format.contains("group")) {
            return buildGroupsAndKnockout(t, teams);
        }
        if (format.contains("robin") || format.contains("league")) {
            return buildRoundRobin(t, teams, "League", "", 1, new int[]{1});
        }
        return buildKnockout(t, teams, 1, new int[]{1});
    }

    private static Random rng(TournamentModel t) {
        return new Random((t.getTournamentId() == null ? "x" : t.getTournamentId()).hashCode());
    }

    private static String stageName(int teamsInRound) {
        switch (teamsInRound) {
            case 2: return "Final";
            case 4: return "Semi-final";
            case 8: return "Quarter-final";
            default: return "Round of " + teamsInRound;
        }
    }

    /**
     * Single elimination. Bracket size = next power of two; the top seeds receive the byes; first-round pairings
     * are seed 1 v lowest, seed 2 v second lowest, ... (standard bracket), so byes fall to the best teams.
     */
    static ArrayList<FixtureModel> buildKnockout(TournamentModel t, ArrayList<TournamentRegistrationModel> teams, int firstRound, int[] matchCounter) {
        ArrayList<FixtureModel> out = new ArrayList<>();
        int n = teams.size();
        int size = 2;
        while (size < n) {
            size *= 2;
        }
        // seed positions: standard bracket order (1, size, size/2+1, size/2, ...)
        int[] order = bracketOrder(size);
        String now = LocalDateTime.now().format(STAMP);
        int rounds = 0;
        for (int s = size; s > 1; s /= 2) {
            rounds++;
        }
        // first round
        ArrayList<FixtureModel> previous = new ArrayList<>();
        int round = firstRound;
        String stage = stageName(size);
        for (int i = 0; i < size; i += 2) {
            int seedA = order[i], seedB = order[i + 1];
            TournamentRegistrationModel a = seedA <= n ? teams.get(seedA - 1) : null;
            TournamentRegistrationModel b = seedB <= n ? teams.get(seedB - 1) : null;
            FixtureModel f = new FixtureModel(id(t, matchCounter[0]), t.getTournamentId(), stage, round, matchCounter[0]++, "",
                    a == null ? "" : a.getRegistrationId(), a == null ? "BYE" : a.getTeamName(),
                    b == null ? "" : b.getRegistrationId(), b == null ? "BYE" : b.getTeamName(), SCHEDULED, now);
            if (a == null || b == null) {
                f.setStatus(BYE);
                TournamentRegistrationModel w = a == null ? b : a;
                f.setWinnerRegId(w.getRegistrationId());
                f.setWinnerTeam(w.getTeamName());
            }
            previous.add(f);
            out.add(f);
        }
        // later rounds: TBD slots fed by the previous round
        for (int r = 2; r <= rounds; r++) {
            round++;
            int teamsInRound = size >> (r - 1);
            stage = stageName(teamsInRound);
            ArrayList<FixtureModel> current = new ArrayList<>();
            for (int i = 0; i < previous.size(); i += 2) {
                FixtureModel f = new FixtureModel(id(t, matchCounter[0]), t.getTournamentId(), stage, round, matchCounter[0]++, "",
                        "", "TBD", "", "TBD", SCHEDULED, now);
                FixtureModel p1 = previous.get(i), p2 = previous.get(i + 1);
                p1.setFeedsFixtureId(f.getFixtureId());
                p1.setFeedsSide("HOME");
                p2.setFeedsFixtureId(f.getFixtureId());
                p2.setFeedsSide("AWAY");
                // byes advance immediately
                if (BYE.equals(p1.getStatus())) {
                    f.setHomeRegId(p1.getWinnerRegId());
                    f.setHomeTeam(p1.getWinnerTeam());
                }
                if (BYE.equals(p2.getStatus())) {
                    f.setAwayRegId(p2.getWinnerRegId());
                    f.setAwayTeam(p2.getWinnerTeam());
                }
                current.add(f);
                out.add(f);
            }
            previous = current;
        }
        return out;
    }

    /** Standard bracket seed order for a bracket of {@code size} (power of two): 1,size,size/2+1,size/2,... */
    static int[] bracketOrder(int size) {
        int[] order = {1, 2};
        int current = 2;
        while (current < size) {
            int next = current * 2;
            int[] grown = new int[next];
            for (int i = 0; i < current; i++) {
                grown[2 * i] = order[i];
                grown[2 * i + 1] = next + 1 - order[i];
            }
            order = grown;
            current = next;
        }
        return order;
    }

    /** Circle method: n (or n+1 with a bye) teams, n-1 rounds, every pair exactly once. */
    static ArrayList<FixtureModel> buildRoundRobin(TournamentModel t, ArrayList<TournamentRegistrationModel> teams, String stageLabel,
                                                   String group, int firstRound, int[] matchCounter) {
        ArrayList<FixtureModel> out = new ArrayList<>();
        ArrayList<TournamentRegistrationModel> ring = new ArrayList<>(teams);
        Collections.shuffle(ring, rng(t));
        if (ring.size() % 2 == 1) {
            ring.add(null); // bye marker
        }
        int n = ring.size();
        String now = LocalDateTime.now().format(STAMP);
        int round = firstRound;
        for (int r = 0; r < n - 1; r++) {
            for (int i = 0; i < n / 2; i++) {
                TournamentRegistrationModel a = ring.get(i);
                TournamentRegistrationModel b = ring.get(n - 1 - i);
                if (a == null || b == null) {
                    continue; // the team drawn against the bye marker rests this round
                }
                String stage = stageLabel + " \u2022 Round " + (r + 1);
                out.add(new FixtureModel(id(t, matchCounter[0]), t.getTournamentId(), stage, round, matchCounter[0]++, group,
                        a.getRegistrationId(), a.getTeamName(), b.getRegistrationId(), b.getTeamName(), SCHEDULED, now));
            }
            // rotate all but the first
            TournamentRegistrationModel last = ring.remove(n - 1);
            ring.add(1, last);
            round++;
        }
        return out;
    }

    /** Groups of up to 4 (snake seeding), round robin inside each, top 2 of each group into a knockout. */
    static ArrayList<FixtureModel> buildGroupsAndKnockout(TournamentModel t, ArrayList<TournamentRegistrationModel> teams) {
        ArrayList<FixtureModel> out = new ArrayList<>();
        int n = teams.size();
        if (n < 4) {
            return buildKnockout(t, teams, 1, new int[]{1}); // too few for groups - straight knockout
        }
        int groups = Math.max(2, (int) Math.ceil(n / 4.0));
        ArrayList<ArrayList<TournamentRegistrationModel>> buckets = new ArrayList<>();
        for (int g = 0; g < groups; g++) {
            buckets.add(new ArrayList<>());
        }
        // snake: 1..g, g..1, 1..g ...
        int g = 0, dir = 1;
        for (TournamentRegistrationModel team : teams) {
            buckets.get(g).add(team);
            g += dir;
            if (g == groups) {
                g = groups - 1;
                dir = -1;
            } else if (g < 0) {
                g = 0;
                dir = 1;
            }
        }
        int[] counter = {1};
        int maxRounds = 0;
        for (int i = 0; i < groups; i++) {
            String letter = String.valueOf((char) ('A' + i));
            ArrayList<FixtureModel> gf = buildRoundRobin(t, buckets.get(i), "Group " + letter, letter, 1, counter);
            for (FixtureModel f : gf) {
                maxRounds = Math.max(maxRounds, f.getRound());
            }
            out.addAll(gf);
        }
        // knockout of the group winners + runners-up: placeholders until the groups finish.
        // Virtual seeds: 1..g = group winners A.., seeds g+1..2g = runners-up arranged so that winner of group k
        // meets the runner-up of the NEXT group (never its own) in the first knockout round.
        int qualifiers = groups * 2;
        int size = 2;
        while (size < qualifiers) {
            size *= 2;
        }
        String[] label = new String[size + 1];
        for (int k = 1; k <= groups; k++) {
            label[k] = "Winner Group " + (char) ('A' + k - 1);
            label[2 * groups + 1 - k] = "Runner-up Group " + (char) ('A' + (k % groups));
        }
        for (int k = qualifiers + 1; k <= size; k++) {
            label[k] = "BYE";
        }
        int[] order = bracketOrder(size);
        String now = LocalDateTime.now().format(STAMP);
        int round = maxRounds + 1;
        ArrayList<FixtureModel> previous = new ArrayList<>();
        String stage = stageName(size);
        for (int i = 0; i < size; i += 2) {
            String home = label[order[i]], away = label[order[i + 1]];
            FixtureModel f = new FixtureModel(id(t, counter[0]), t.getTournamentId(), stage, round, counter[0]++, "",
                    "", home, "", away, SCHEDULED, now);
            if ("BYE".equals(home) || "BYE".equals(away)) {
                f.setStatus(BYE);
                f.setWinnerTeam("BYE".equals(home) ? away : home); // resolved once the groups finish
            }
            previous.add(f);
            out.add(f);
        }
        while (previous.size() > 1) {
            round++;
            stage = stageName(previous.size());
            ArrayList<FixtureModel> current = new ArrayList<>();
            for (int i = 0; i < previous.size(); i += 2) {
                FixtureModel f = new FixtureModel(id(t, counter[0]), t.getTournamentId(), stage, round, counter[0]++, "",
                        "", "TBD", "", "TBD", SCHEDULED, now);
                previous.get(i).setFeedsFixtureId(f.getFixtureId());
                previous.get(i).setFeedsSide("HOME");
                previous.get(i + 1).setFeedsFixtureId(f.getFixtureId());
                previous.get(i + 1).setFeedsSide("AWAY");
                current.add(f);
                out.add(f);
            }
            previous = current;
        }
        return out;
    }

    private static String id(TournamentModel t, int matchNo) {
        return "FX-" + (t.getTournamentId() == null ? "X" : t.getTournamentId().replace("TRN-", "")) + "-" + String.format("%02d", matchNo);
    }

    // ------------------------------------------------------------------
    //  Results
    // ------------------------------------------------------------------

    /**
     * Organizer records a score. Knockout: the winner is written into the fixture it feeds; a draw is refused in
     * knockout stages. League/group: table recomputed. Once every group match is played the qualifiers are seeded
     * into the knockout placeholders. Captains of both teams are notified.
     */
    public static synchronized Outcome<FixtureModel> recordResult(String fixtureId, String byEmail, int homeScore, int awayScore) {
        FixtureModel f = FixtureDao.getById(fixtureId);
        if (f == null) {
            return Outcome.fail("Match not found.");
        }
        TournamentModel t = TournamentController.getById(f.getTournamentId());
        if (t == null) {
            return Outcome.fail("Tournament not found.");
        }
        if (byEmail == null || t.getOrganizerEmail() == null || !t.getOrganizerEmail().equalsIgnoreCase(byEmail.trim())) {
            return Outcome.fail("Only the organizer can record results.");
        }
        if ("CANCELLED".equalsIgnoreCase(t.getStatus())) {
            return Outcome.fail("The tournament was cancelled.");
        }
        if (BYE.equals(f.getStatus())) {
            return Outcome.fail("This is a bye - nothing to record.");
        }
        if (f.getHomeRegId().isEmpty() || f.getAwayRegId().isEmpty()) {
            return Outcome.fail("Both teams must be known before a result can be recorded.");
        }
        if (homeScore < 0 || awayScore < 0) {
            return Outcome.fail("Scores cannot be negative.");
        }
        boolean knockout = f.getGroup() == null || f.getGroup().isEmpty();
        boolean league = !knockout || f.getStage() != null && f.getStage().startsWith("League");
        if (!league && homeScore == awayScore) {
            return Outcome.fail("A knockout match needs a winner - enter the result after extra time / shoot-out.");
        }
        if (PLAYED.equals(f.getStatus()) && !f.getFeedsFixtureId().isEmpty()) {
            FixtureModel next = FixtureDao.getById(f.getFeedsFixtureId());
            if (next != null && PLAYED.equals(next.getStatus())) {
                return Outcome.fail("The next round has already been played - this result is locked.");
            }
        }
        if (PLAYED.equals(f.getStatus()) && !knockout && groupStageComplete(t.getTournamentId())) {
            return Outcome.fail("The group stage is complete and the knockout line-up is set - this result is locked.");
        }
        f.setHomeScore(homeScore);
        f.setAwayScore(awayScore);
        f.setStatus(PLAYED);
        if (homeScore > awayScore) {
            f.setWinnerRegId(f.getHomeRegId());
            f.setWinnerTeam(f.getHomeTeam());
        } else if (awayScore > homeScore) {
            f.setWinnerRegId(f.getAwayRegId());
            f.setWinnerTeam(f.getAwayTeam());
        } else {
            f.setWinnerRegId("");
            f.setWinnerTeam("");
        }
        FixtureDao.update(f);
        // advance
        if (!f.getFeedsFixtureId().isEmpty() && !f.getWinnerRegId().isEmpty()) {
            FixtureModel next = FixtureDao.getById(f.getFeedsFixtureId());
            if (next != null) {
                if ("HOME".equals(f.getFeedsSide())) {
                    next.setHomeRegId(f.getWinnerRegId());
                    next.setHomeTeam(f.getWinnerTeam());
                } else {
                    next.setAwayRegId(f.getWinnerRegId());
                    next.setAwayTeam(f.getWinnerTeam());
                }
                FixtureDao.update(next);
            }
        }
        if (!knockout) {
            seedQualifiersIfGroupsDone(t);
        }
        notifyResult(t, f);
        String champion = championOf(t.getTournamentId());
        if (champion != null && "Final".equals(f.getStage()) || champion != null && league && allPlayed(t.getTournamentId())) {
            announceChampion(t, champion);
        }
        return Outcome.ok(f);
    }

    private static boolean allPlayed(String tournamentId) {
        for (FixtureModel f : fixturesFor(tournamentId)) {
            if (SCHEDULED.equals(f.getStatus())) {
                return false;
            }
        }
        return true;
    }

    /** When every group match is played, write group winners / runners-up into the knockout placeholders. */
    private static void seedQualifiersIfGroupsDone(TournamentModel t) {
        ArrayList<FixtureModel> fx = fixturesFor(t.getTournamentId());
        ArrayList<String> groups = new ArrayList<>();
        for (FixtureModel f : fx) {
            if (f.getGroup() != null && !f.getGroup().isEmpty()) {
                if (SCHEDULED.equals(f.getStatus())) {
                    return; // groups still running
                }
                if (!groups.contains(f.getGroup())) {
                    groups.add(f.getGroup());
                }
            }
        }
        java.util.HashMap<String, Standing> byLabel = new java.util.HashMap<>();
        for (String g : groups) {
            ArrayList<Standing> table = standings(fx, g);
            if (table.size() >= 1) {
                byLabel.put("Winner Group " + g, table.get(0));
            }
            if (table.size() >= 2) {
                byLabel.put("Runner-up Group " + g, table.get(1));
            }
        }
        for (FixtureModel f : fx) {
            if (f.getGroup() != null && !f.getGroup().isEmpty()) {
                continue;
            }
            boolean touched = false;
            Standing h = byLabel.get(f.getHomeTeam());
            if (h != null && f.getHomeRegId().isEmpty()) {
                f.setHomeRegId(h.regId);
                f.setHomeTeam(h.team);
                touched = true;
            }
            Standing a = byLabel.get(f.getAwayTeam());
            if (a != null && f.getAwayRegId().isEmpty()) {
                f.setAwayRegId(a.regId);
                f.setAwayTeam(a.team);
                touched = true;
            }
            if (BYE.equals(f.getStatus()) && f.getWinnerRegId().isEmpty()) {
                Standing w = byLabel.get(f.getWinnerTeam());
                if (w != null) {
                    f.setWinnerRegId(w.regId);
                    f.setWinnerTeam(w.team);
                    touched = true;
                    FixtureModel next = f.getFeedsFixtureId().isEmpty() ? null : FixtureDao.getById(f.getFeedsFixtureId());
                    if (next != null) {
                        if ("HOME".equals(f.getFeedsSide())) {
                            next.setHomeRegId(w.regId);
                            next.setHomeTeam(w.team);
                        } else {
                            next.setAwayRegId(w.regId);
                            next.setAwayTeam(w.team);
                        }
                        FixtureDao.update(next);
                    }
                }
            }
            if (touched) {
                FixtureDao.update(f);
            }
        }
    }

    /** True when every group match has been played (the knockout line-up is then fixed). */
    private static boolean groupStageComplete(String tournamentId) {
        boolean any = false;
        for (FixtureModel f : fixturesFor(tournamentId)) {
            if (f.getGroup() != null && !f.getGroup().isEmpty()) {
                any = true;
                if (!PLAYED.equals(f.getStatus())) {
                    return false;
                }
            }
        }
        return any;
    }

    // ------------------------------------------------------------------
    //  Standings
    // ------------------------------------------------------------------

    public static final class Standing {
        public final String regId;
        public final String team;
        public int played, won, drawn, lost, goalsFor, goalsAgainst, points;

        Standing(String regId, String team) {
            this.regId = regId;
            this.team = team;
        }

        public int diff() {
            return goalsFor - goalsAgainst;
        }
    }

    /** Table for a group (letter) or the whole league (null): 3 points a win, 1 a draw; goal difference, goals for. */
    public static ArrayList<Standing> standings(List<FixtureModel> fixtures, String group) {
        java.util.LinkedHashMap<String, Standing> rows = new java.util.LinkedHashMap<>();
        for (FixtureModel f : fixtures) {
            boolean inGroup = group == null ? (f.getGroup() == null || f.getGroup().isEmpty()) && f.getStage() != null && f.getStage().startsWith("League")
                    : group.equalsIgnoreCase(f.getGroup());
            if (!inGroup || f.getHomeRegId().isEmpty() || f.getAwayRegId().isEmpty()) {
                continue;
            }
            Standing h = rows.computeIfAbsent(f.getHomeRegId(), k -> new Standing(k, f.getHomeTeam()));
            Standing a = rows.computeIfAbsent(f.getAwayRegId(), k -> new Standing(k, f.getAwayTeam()));
            if (!PLAYED.equals(f.getStatus())) {
                continue;
            }
            h.played++;
            a.played++;
            h.goalsFor += f.getHomeScore();
            h.goalsAgainst += f.getAwayScore();
            a.goalsFor += f.getAwayScore();
            a.goalsAgainst += f.getHomeScore();
            if (f.getHomeScore() > f.getAwayScore()) {
                h.won++;
                a.lost++;
                h.points += 3;
            } else if (f.getHomeScore() < f.getAwayScore()) {
                a.won++;
                h.lost++;
                a.points += 3;
            } else {
                h.drawn++;
                a.drawn++;
                h.points++;
                a.points++;
            }
        }
        ArrayList<Standing> table = new ArrayList<>(rows.values());
        table.sort((x, y) -> {
            if (y.points != x.points) {
                return Integer.compare(y.points, x.points);
            }
            if (y.diff() != x.diff()) {
                return Integer.compare(y.diff(), x.diff());
            }
            if (y.goalsFor != x.goalsFor) {
                return Integer.compare(y.goalsFor, x.goalsFor);
            }
            return x.team.compareToIgnoreCase(y.team);
        });
        return table;
    }

    // ------------------------------------------------------------------
    //  Notifications
    // ------------------------------------------------------------------

    private static void announceDraw(TournamentModel t, ArrayList<TournamentRegistrationModel> teams, ArrayList<FixtureModel> fx) {
        int matches = 0;
        for (FixtureModel f : fx) {
            if (!BYE.equals(f.getStatus())) {
                matches++;
            }
        }
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-DRAW-" + t.getTournamentId(), "DRAW PUBLISHED",
                t.getName() + " (" + t.getTournamentId() + "): the draw is out - " + teams.size() + " teams, " + matches + " match"
                        + (matches == 1 ? "" : "es") + " (" + t.getFormat() + "). Record results from your console as matches finish.",
                "Just now", "#58a6ff", t.getOrganizerEmail(), false), t.getTournamentId()));
        ArrayList<String> captains = new ArrayList<>();
        for (TournamentRegistrationModel r : teams) {
            if (r.getPlayerEmail() == null || !r.getPlayerEmail().contains("@")) {
                continue;
            }
            captains.add(r.getPlayerEmail());
            String first = firstMatchLine(fx, r.getRegistrationId());
            NotificationDao.add(withAction(new NotificationModel(
                    "TRN-DRAW-" + r.getRegistrationId(), "DRAW PUBLISHED",
                    "The draw for " + t.getName() + " is out. " + r.getTeamName() + ": " + first + " Match day " + t.getDate()
                            + " (" + t.getSlot() + ") at " + t.getVenue() + ".",
                    "Just now", "#58a6ff", r.getPlayerEmail(), false), t.getTournamentId()));
        }
        TournamentController.emailTournamentEvent(t, "Draw published \u2022 " + t.getName(),
                "The draw for " + t.getName() + " is out: " + teams.size() + " teams, " + matches + " matches (" + t.getFormat()
                        + "). Open SportSync \u2192 Tournaments to see your fixtures.",
                t.getOrganizerEmail(), captains);
    }

    private static String firstMatchLine(ArrayList<FixtureModel> fx, String regId) {
        for (FixtureModel f : fx) {
            if (regId.equals(f.getHomeRegId()) || regId.equals(f.getAwayRegId())) {
                if (BYE.equals(f.getStatus())) {
                    return "bye in the " + f.getStage() + " - straight into the next round.";
                }
                String opp = regId.equals(f.getHomeRegId()) ? f.getAwayTeam() : f.getHomeTeam();
                return f.getStage() + " v " + opp + " (match " + f.getMatchNo() + ").";
            }
        }
        return "fixtures are listed on the tournament page.";
    }

    private static void notifyResult(TournamentModel t, FixtureModel f) {
        String score = f.getHomeTeam() + " " + f.getHomeScore() + " - " + f.getAwayScore() + " " + f.getAwayTeam();
        for (String regId : new String[]{f.getHomeRegId(), f.getAwayRegId()}) {
            TournamentRegistrationModel r = registration(regId);
            if (r == null || r.getPlayerEmail() == null || !r.getPlayerEmail().contains("@")) {
                continue;
            }
            boolean won = regId.equals(f.getWinnerRegId());
            boolean drawn = f.getWinnerRegId().isEmpty();
            NotificationDao.add(withAction(new NotificationModel(
                    "TRN-RES-" + f.getFixtureId() + "-" + regId, "MATCH RESULT",
                    f.getStage() + " of " + t.getName() + ": " + score + ". "
                            + (drawn ? "A draw." : won ? "Your team " + r.getTeamName() + " goes through!" : "Hard luck, " + r.getTeamName() + "."),
                    "Just now", drawn ? "#d29922" : won ? "#3fb950" : "#8b949e", r.getPlayerEmail(), false), t.getTournamentId()));
        }
    }

    private static void announceChampion(TournamentModel t, String champion) {
        NotificationDao.add(withAction(new NotificationModel(
                "TRN-CHAMP-" + t.getTournamentId(), "CHAMPIONS CROWNED",
                champion + " won " + t.getName() + " (" + t.getTournamentId() + ")! " + (t.getPrizes() == null || t.getPrizes().isEmpty() ? "" : "Prizes: " + t.getPrizes()),
                "Just now", "#d29922", NotificationDao.ALL_ROLES, false), t.getTournamentId()));
        ArrayList<String> captains = new ArrayList<>();
        for (TournamentRegistrationModel r : confirmedTeams(t.getTournamentId())) {
            if (r.getPlayerEmail() != null && r.getPlayerEmail().contains("@")) {
                captains.add(r.getPlayerEmail());
            }
        }
        TournamentController.emailTournamentEvent(t, "Champions crowned \u2022 " + t.getName(),
                champion + " won " + t.getName() + " at " + t.getVenue() + ". Thank you to every team that took part.",
                t.getOrganizerEmail(), captains);
    }

    private static TournamentRegistrationModel registration(String regId) {
        if (regId == null || regId.isEmpty()) {
            return null;
        }
        for (TournamentRegistrationModel r : com.sport.dao.TournamentDao.TournamentRegistrationDao.getAll()) {
            if (r != null && regId.equalsIgnoreCase(r.getRegistrationId())) {
                return r;
            }
        }
        return null;
    }

    private static NotificationModel withAction(NotificationModel n, String tournamentId) {
        n.setActionType("TOURNAMENT");
        n.setActionRef(tournamentId == null ? "" : tournamentId);
        return n;
    }
}
