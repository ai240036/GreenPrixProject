public class ResidentialBufferZone extends AcousticZone {
    private int populationDensity;
    private double baffleAngleDeg;

    public ResidentialBufferZone(String zoneId, String zoneName, double distanceFromTrackKm,
                                 double maxDbLimit, double currentDbReading, int populationDensity) {
        super(zoneId, zoneName, distanceFromTrackKm, maxDbLimit, currentDbReading);
        this.populationDensity = populationDensity;
        this.baffleAngleDeg = 0.0; // Default neutral angle
    }

    public double getBaffleAngleDeg() { return baffleAngleDeg; }

    @Override
    public int getAffectedPopulation() {
        return populationDensity;
    }

    @Override
    public double deployMitigation() {
        double distLoss = calculateDistanceAttenuation();
        if (isViolation()) {
            this.baffleAngleDeg = 45.0; // Tilt acoustic baffles to 45 degrees
            double baffleInsertionLoss = 12.0; // 12 dB reduction from angled barriers
            return Math.max(0, getCurrentDbReading() - (baffleInsertionLoss + distLoss));
        } else {
            this.baffleAngleDeg = 0.0;
            return Math.max(0, getCurrentDbReading() - distLoss);
        }
    }

    @Override
    public String toFileFormat() {
        return String.format("RES,%s,%s,%.2f,%.2f,%.2f,%d",
                getZoneId(), getZoneName(), getDistanceFromTrackKm(),
                getMaxDbLimit(), getCurrentDbReading(), populationDensity);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Type: Residential (Pop: %d, Baffle: %.0f deg)",
                populationDensity, baffleAngleDeg);
    }
}