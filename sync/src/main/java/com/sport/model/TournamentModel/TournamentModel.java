package com.sport.model.TournamentModel;

public class TournamentModel {
    private String tournamentId;
    private String name;
    private String sport;
    private String format;
    private String venue;
    private String date;
    private String slot;
    private int maxTeams;
    private String entryFee;
    private String prizes;
    private String organizerEmail;
    private String organizerName;
    private String organizerRole;
    private String status;
    private String createdAt;
    /** Last day teams may register ("dd MMM yyyy"); null/blank = the day before the tournament. */
    private String registrationDeadline;
    /** Optional last day of a multi-day tournament ("dd MMM yyyy"); null/blank = same as date. */
    private String endDate;
    /** Set once the lifecycle engine has posted the "entries closed" notices for this tournament. */
    private boolean closeAnnounced;
    /** Set once the lifecycle engine has posted the "tournament completed" notices for this tournament. */
    private boolean completionAnnounced;

    public TournamentModel() {
    }

    public TournamentModel(String tournamentId, String name, String sport, String format, String venue,
                           String date, String slot, int maxTeams, String entryFee, String prizes,
                           String organizerEmail, String organizerName, String organizerRole,
                           String status, String createdAt) {
        this.tournamentId = tournamentId;
        this.name = name;
        this.sport = sport;
        this.format = format;
        this.venue = venue;
        this.date = date;
        this.slot = slot;
        this.maxTeams = maxTeams;
        this.entryFee = entryFee;
        this.prizes = prizes;
        this.organizerEmail = organizerEmail;
        this.organizerName = organizerName;
        this.organizerRole = organizerRole;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getSlot() { return slot; }
    public void setSlot(String slot) { this.slot = slot; }
    public int getMaxTeams() { return maxTeams; }
    public void setMaxTeams(int maxTeams) { this.maxTeams = maxTeams; }
    public String getEntryFee() { return entryFee; }
    public void setEntryFee(String entryFee) { this.entryFee = entryFee; }
    public String getPrizes() { return prizes; }
    public void setPrizes(String prizes) { this.prizes = prizes; }
    public String getOrganizerEmail() { return organizerEmail; }
    public void setOrganizerEmail(String organizerEmail) { this.organizerEmail = organizerEmail; }
    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
    public String getOrganizerRole() { return organizerRole; }
    public void setOrganizerRole(String organizerRole) { this.organizerRole = organizerRole; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(String registrationDeadline) { this.registrationDeadline = registrationDeadline; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public boolean isCloseAnnounced() { return closeAnnounced; }
    public void setCloseAnnounced(boolean closeAnnounced) { this.closeAnnounced = closeAnnounced; }
    public boolean isCompletionAnnounced() { return completionAnnounced; }
    public void setCompletionAnnounced(boolean completionAnnounced) { this.completionAnnounced = completionAnnounced; }
}
