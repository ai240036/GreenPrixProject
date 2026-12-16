import java.io.*;
import java.util.ArrayList;

public class SurveillanceManager {
    private ArrayList<AcousticZone> zones;
    private ArrayList<NoiseIncidentLog> incidentLogs;

    public SurveillanceManager() {
        zones = new ArrayList<>();
        incidentLogs = new ArrayList<>();
    }

    // CREATE
    public void addZone(AcousticZone zone) {
        zones.add(zone);
    }

    // READ
    public void displayAllZones() {
        if (zones.isEmpty()) {
            System.out.println("No acoustic zones registered.");
            return;
        }
        System.out.println("\n--- SEPANG PERIMETER ACOUSTIC ZONES ---");
        for (AcousticZone z : zones) {
            System.out.println(z.toString());
        }
    }

    // SEARCH
    public AcousticZone searchZoneById(String id) {
        for (AcousticZone z : zones) {
            if (z.getZoneId().equalsIgnoreCase(id)) {
                return z;
            }
        }
        return null;
    }

    // UPDATE
    public boolean updateZoneReading(String id, double newDb) {
        AcousticZone z = searchZoneById(id);
        if (z != null) {
            z.setCurrentDbReading(newDb);
            return true;
        }
        return false;
    }

    // DELETE
    public boolean deleteZone(String id) {
        AcousticZone z = searchZoneById(id);
        if (z != null) {
            zones.remove(z);
            return true;
        }
        return false;
    }

    // SORTING (Bubble Sort by Current dB Reading Descending)
    public void sortZonesByNoiseDesc() {
        int n = zones.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (zones.get(j).getCurrentDbReading() < zones.get(j + 1).getCurrentDbReading()) {
                    AcousticZone temp = zones.get(j);
                    zones.set(j, zones.get(j + 1));
                    zones.set(j + 1, temp);
                }
            }
        }
        System.out.println("Zones sorted from highest to lowest noise level (dB).");
    }

    // POLYMORPHIC MITIGATION & LOGGING
    public void runSurveillanceCheck() {
        incidentLogs.clear();
        int counter = 1;
        for (AcousticZone z : zones) {
            double mitigatedDb = z.deployMitigation();
            if (z.isViolation()) {
                String action = (z instanceof ResidentialBufferZone)
                        ? "Adjusted Acoustic Baffles to 45 deg"
                        : "Activated Directional Sound Wall";
                incidentLogs.add(new NoiseIncidentLog("INC-" + counter++, z.getZoneId(),
                        z.getCurrentDbReading(), mitigatedDb, action));
            }
        }
        System.out.println("Automated mitigation protocols executed. Violations logged: " + incidentLogs.size());
    }

    // SDG 11.6 ENVIRONMENTAL CALCULATION: Community Acoustic Exposure Reduction (Person-dB)
    public double calculateTotalExposureReduction() {
        double totalPersonDbSaved = 0.0;
        for (AcousticZone z : zones) {
            double mitigatedDb = z.deployMitigation();
            double dbSaved = Math.max(0, z.getCurrentDbReading() - mitigatedDb);
            totalPersonDbSaved += dbSaved * z.getAffectedPopulation();
        }
        return totalPersonDbSaved;
    }

    // OPERATIONAL CALCULATION 2: Zone Compliance Rate (%)
    public double calculateComplianceRate() {
        if (zones.isEmpty()) return 100.0;
        int compliantCount = 0;
        for (AcousticZone z : zones) {
            double mitigatedDb = z.deployMitigation();
            if (mitigatedDb <= z.getMaxDbLimit()) {
                compliantCount++;
            }
        }
        return ((double) compliantCount / zones.size()) * 100.0;
    }

    // SUMMARY REPORT
    public void generateSummaryReport() {
        runSurveillanceCheck();
        System.out.println("\n=======================================================");
        System.out.println("   PROJECT GREENPRIX SEPANG - SDG 11.6 ACOUSTIC REPORT ");
        System.out.println("=======================================================");
        System.out.println("Total Monitored Zones      : " + zones.size());
        System.out.println("Active Threshold Breaches  : " + incidentLogs.size());
        System.out.printf("Post-Mitigation Compliance : %.2f%%\n", calculateComplianceRate());
        System.out.printf("SDG 11.6 Exposure Saved    : %.2f Person-dB\n", calculateTotalExposureReduction());
        System.out.println("-------------------------------------------------------");
        if (incidentLogs.isEmpty()) {
            System.out.println("All zones operating within safe environmental limits.");
        } else {
            System.out.println("MITIGATION INCIDENT LOGS:");
            for (NoiseIncidentLog log : incidentLogs) {
                System.out.println("  * " + log.toString());
            }
        }
        System.out.println("=======================================================\n");
    }

    // FILE I/O: SAVE
    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (AcousticZone z : zones) {
                writer.println(z.toFileFormat());
            }
            System.out.println("Zone data successfully saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    // FILE I/O: LOAD
    public void loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("No existing save file found (" + filename + "). Starting with default data.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            zones.clear();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                String type = parts[0];
                String id = parts[1];
                String name = parts[2];
                double dist = Double.parseDouble(parts[3]);
                double limit = Double.parseDouble(parts[4]);
                double current = Double.parseDouble(parts[5]);
                int pop = Integer.parseInt(parts[6]);

                if (type.equals("RES")) {
                    zones.add(new ResidentialBufferZone(id, name, dist, limit, current, pop));
                } else if (type.equals("COM")) {
                    zones.add(new CommercialPerimeterZone(id, name, dist, limit, current, pop));
                }
            }
            System.out.println("Loaded " + zones.size() + " zones from " + filename);
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }
}