package com.sport.model.TournamentModel;

/**
 * One match of a tournament draw. Plain bean (Firestore-mappable): no overloaded setters,
 * no computed getters. Teams are referenced by registration id; names are copied for display.
 * A match with an empty side is a BYE (the other team advances automatically).
 */
public class FixtureModel {
    private String fixtureId;
    private String tournamentId;
    private String stage;        // "Round of 16", "Quarter-final", "Semi-final", "Final", "Group A", "League"
    private int round;           // 1-based order of stages
    private int matchNo;         // 1-based within the whole draw
    private String group;        // group letter for group stages ("A"), "" otherwise
    private String homeRegId;    // registration id of the first team ("" = TBD / bye)
    private String homeTeam;     // display name ("TBD" until known, "BYE" for a bye)
    private String awayRegId;
    private String awayTeam;
    private String winnerRegId;  // "" until a result is recorded
    private String winnerTeam;
    private int homeScore;       // -1 = not recorded
    private int awayScore;
    private String status;       // SCHEDULED / PLAYED / BYE
    private String feedsFixtureId; // knockout: the fixture the winner advances into ("" for the final)
    private String feedsSide;      // "HOME" / "AWAY"
    private String createdAt;

    public FixtureModel() {
        // same defaults as the full constructor so a document mapped back from the cloud never has null strings
        this.group = "";
        this.homeRegId = "";
        this.homeTeam = "";
        this.awayRegId = "";
        this.awayTeam = "";
        this.winnerRegId = "";
        this.winnerTeam = "";
        this.homeScore = -1;
        this.awayScore = -1;
        this.status = "SCHEDULED";
        this.feedsFixtureId = "";
        this.feedsSide = "";
    }

    public FixtureModel(String fixtureId, String tournamentId, String stage, int round, int matchNo, String group,
                        String homeRegId, String homeTeam, String awayRegId, String awayTeam, String status, String createdAt) {
        this.fixtureId = fixtureId;
        this.tournamentId = tournamentId;
        this.stage = stage;
        this.round = round;
        this.matchNo = matchNo;
        this.group = group == null ? "" : group;
        this.homeRegId = homeRegId == null ? "" : homeRegId;
        this.homeTeam = homeTeam == null ? "" : homeTeam;
        this.awayRegId = awayRegId == null ? "" : awayRegId;
        this.awayTeam = awayTeam == null ? "" : awayTeam;
        this.winnerRegId = "";
        this.winnerTeam = "";
        this.homeScore = -1;
        this.awayScore = -1;
        this.status = status;
        this.feedsFixtureId = "";
        this.feedsSide = "";
        this.createdAt = createdAt;
    }

    public String getFixtureId() { return fixtureId; }
    public void setFixtureId(String fixtureId) { this.fixtureId = fixtureId; }
    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public int getRound() { return round; }
    public void setRound(int round) { this.round = round; }
    public int getMatchNo() { return matchNo; }
    public void setMatchNo(int matchNo) { this.matchNo = matchNo; }
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group == null ? "" : group; }
    public String getHomeRegId() { return homeRegId; }
    public void setHomeRegId(String homeRegId) { this.homeRegId = homeRegId == null ? "" : homeRegId; }
    public String getHomeTeam() { return homeTeam; }
    public void setHomeTeam(String homeTeam) { this.homeTeam = homeTeam == null ? "" : homeTeam; }
    public String getAwayRegId() { return awayRegId; }
    public void setAwayRegId(String awayRegId) { this.awayRegId = awayRegId == null ? "" : awayRegId; }
    public String getAwayTeam() { return awayTeam; }
    public void setAwayTeam(String awayTeam) { this.awayTeam = awayTeam == null ? "" : awayTeam; }
    public String getWinnerRegId() { return winnerRegId; }
    public void setWinnerRegId(String winnerRegId) { this.winnerRegId = winnerRegId == null ? "" : winnerRegId; }
    public String getWinnerTeam() { return winnerTeam; }
    public void setWinnerTeam(String winnerTeam) { this.winnerTeam = winnerTeam == null ? "" : winnerTeam; }
    public int getHomeScore() { return homeScore; }
    public void setHomeScore(int homeScore) { this.homeScore = homeScore; }
    public int getAwayScore() { return awayScore; }
    public void setAwayScore(int awayScore) { this.awayScore = awayScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFeedsFixtureId() { return feedsFixtureId; }
    public void setFeedsFixtureId(String feedsFixtureId) { this.feedsFixtureId = feedsFixtureId == null ? "" : feedsFixtureId; }
    public String getFeedsSide() { return feedsSide; }
    public void setFeedsSide(String feedsSide) { this.feedsSide = feedsSide == null ? "" : feedsSide; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
