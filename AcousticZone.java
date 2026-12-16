public abstract class AcousticZone {
    private String zoneId;
    private String zoneName;
    private double distanceFromTrackKm;
    private double maxDbLimit;
    private double currentDbReading;

    public AcousticZone(String zoneId, String zoneName, double distanceFromTrackKm, double maxDbLimit, double currentDbReading) {
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.distanceFromTrackKm = distanceFromTrackKm;
        this.maxDbLimit = maxDbLimit;
        this.currentDbReading = currentDbReading;
    }

    // Encapsulation: Getters and Setters
    public String getZoneId() { return zoneId; }
    public String getZoneName() { return zoneName; }
    public double getDistanceFromTrackKm() { return distanceFromTrackKm; }
    public double getMaxDbLimit() { return maxDbLimit; }
    public double getCurrentDbReading() { return currentDbReading; }

    public void setCurrentDbReading(double currentDbReading) {
        if (currentDbReading >= 0) {
            this.currentDbReading = currentDbReading;
        }
    }

    public boolean isViolation() {
        return currentDbReading > maxDbLimit;
    }

    // Operational Calculation 1: Distance Attenuation (reference d0 = 0.5 km)
    public double calculateDistanceAttenuation() {
        double effectiveDistance = Math.max(distanceFromTrackKm, 0.5);
        return 20.0 * Math.log10(effectiveDistance / 0.5);
    }

    // Abstract methods to be overridden by subclasses (Polymorphism)
    public abstract double deployMitigation();
    public abstract int getAffectedPopulation();
    public abstract String toFileFormat();

    @Override
    public String toString() {
        String status = isViolation() ? "VIOLATION!" : "SAFE";
        return String.format("[%s] %-22s | Dist: %.1f km | Limit: %.1f dB | Current: %.1f dB | Status: %s",
                zoneId, zoneName, distanceFromTrackKm, maxDbLimit, currentDbReading, status);
    }
}