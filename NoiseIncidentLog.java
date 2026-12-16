public class NoiseIncidentLog {
    private String logId;
    private String zoneId;
    private double rawDb;
    private double mitigatedDb;
    private String actionTaken;

    public NoiseIncidentLog(String logId, String zoneId, double rawDb, double mitigatedDb, String actionTaken) {
        this.logId = logId;
        this.zoneId = zoneId;
        this.rawDb = rawDb;
        this.mitigatedDb = mitigatedDb;
        this.actionTaken = actionTaken;
    }

    @Override
    public String toString() {
        return String.format("Log [%s] Zone: %s | Raw: %.1f dB -> Mitigated: %.1f dB | Action: %s",
                logId, zoneId, rawDb, mitigatedDb, actionTaken);
    }
}