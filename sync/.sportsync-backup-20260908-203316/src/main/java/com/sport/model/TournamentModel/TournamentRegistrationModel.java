package com.sport.model.TournamentModel;

/**
 * A real team registration for a tournament. Persisted to Firestore when
 * connected (collection "tournament_registrations"), otherwise held in memory
 * for the session. One document per registration id; uniqueness per player is
 * enforced by TournamentController before writing.
 */
public class TournamentRegistrationModel {
    private String registrationId;
    private String tournamentId;
    private String tournamentName;
    private String teamName;
    private String playerName;
    private String playerEmail;
    private String entryFee;
    private String registeredAt;
    private String status;
    private String bookingId;   // entry-fee booking (null for free tournaments)
    private int teamSize;       // players in the squad as declared by the captain (0 = not given)

    public TournamentRegistrationModel() {
    }

    public TournamentRegistrationModel(String registrationId, String tournamentId, String tournamentName,
                                       String teamName, String playerName, String playerEmail,
                                       String entryFee, String registeredAt, String status) {
        this.registrationId = registrationId;
        this.tournamentId = tournamentId;
        this.tournamentName = tournamentName;
        this.teamName = teamName;
        this.playerName = playerName;
        this.playerEmail = playerEmail;
        this.entryFee = entryFee;
        this.registeredAt = registeredAt;
        this.status = status;
    }

    public String getRegistrationId() { return registrationId; }
    public void setRegistrationId(String registrationId) { this.registrationId = registrationId; }
    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }
    public String getTournamentName() { return tournamentName; }
    public void setTournamentName(String tournamentName) { this.tournamentName = tournamentName; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public String getPlayerEmail() { return playerEmail; }
    public void setPlayerEmail(String playerEmail) { this.playerEmail = playerEmail; }
    public String getEntryFee() { return entryFee; }
    public void setEntryFee(String entryFee) { this.entryFee = entryFee; }
    public String getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(String registeredAt) { this.registeredAt = registeredAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }
}
