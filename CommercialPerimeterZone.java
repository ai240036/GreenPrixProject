public class CommercialPerimeterZone extends AcousticZone {
    private int estimatedFootfall;
    private boolean activeSoundWall;

    public CommercialPerimeterZone(String zoneId, String zoneName, double distanceFromTrackKm,
                                   double maxDbLimit, double currentDbReading, int estimatedFootfall) {
        super(zoneId, zoneName, distanceFromTrackKm, maxDbLimit, currentDbReading);
        this.estimatedFootfall = estimatedFootfall;
        this.activeSoundWall = false;
    }

    public boolean isActiveSoundWall() { return activeSoundWall; }

    @Override
    public int getAffectedPopulation() {
        return estimatedFootfall;
    }

    @Override
    public double deployMitigation() {
        double distLoss = calculateDistanceAttenuation();
        if (isViolation()) {
            this.activeSoundWall = true; // Engage active noise-canceling wall
            double activeWallReduction = 15.0; // 15 dB reduction
            return Math.max(0, getCurrentDbReading() - (activeWallReduction + distLoss));
        } else {
            this.activeSoundWall = false;
            return Math.max(0, getCurrentDbReading() - distLoss);
        }
    }

    @Override
    public String toFileFormat() {
        return String.format("COM,%s,%s,%.2f,%.2f,%.2f,%d",
                getZoneId(), getZoneName(), getDistanceFromTrackKm(),
                getMaxDbLimit(), getCurrentDbReading(), estimatedFootfall);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Type: Commercial (Footfall: %d, SoundWall: %s)",
                estimatedFootfall, activeSoundWall ? "ON" : "OFF");
    }
}