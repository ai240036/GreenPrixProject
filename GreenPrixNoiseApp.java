import java.util.InputMismatchException;
import java.util.Scanner;

public class GreenPrixNoiseApp {
    private static final String DATA_FILE = "sepang_acoustic_zones.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SurveillanceManager manager = new SurveillanceManager();

        // Pre-populate realistic Sepang perimeter data
        manager.addZone(new ResidentialBufferZone("Z01", "Kota Warisan", 2.5, 65.0, 74.5, 18000));
        manager.addZone(new ResidentialBufferZone("Z02", "Bandar Enstek", 3.2, 65.0, 62.0, 14500));
        manager.addZone(new CommercialPerimeterZone("Z03", "KLIA East Gateway", 1.8, 75.0, 82.0, 25000));
        manager.addZone(new ResidentialBufferZone("Z04", "Kg. Labu Lanjut", 1.5, 65.0, 78.2, 6200));

        int choice;
        do {
            System.out.println("\n=== GREENPRIX SEPANG: URBAN NOISE SURVEILLANCE ===");
            System.out.println("1. Display All Acoustic Zones");
            System.out.println("2. Add New Acoustic Zone");
            System.out.println("3. Search Zone by ID");
            System.out.println("4. Update Zone Sensor dB Reading");
            System.out.println("5. Delete Acoustic Zone");
            System.out.println("6. Sort Zones by Noise Level (Highest dB First)");
            System.out.println("7. Run Mitigation & Generate SDG 11.6 Summary Report");
            System.out.println("8. Save Records to File");
            System.out.println("9. Load Records from File");
            System.out.println("0. Exit");
            choice = getValidInt(scanner, "Select an option: ");

            switch (choice) {
                case 1:
                    manager.displayAllZones();
                    break;
                case 2:
                    addNewZoneMenu(scanner, manager);
                    break;
                case 3:
                    System.out.print("Enter Zone ID to search (e.g., Z01): ");
                    String searchId = scanner.nextLine().trim();
                    AcousticZone found = manager.searchZoneById(searchId);
                    System.out.println(found != null ? "Found: " + found : "Zone ID not found.");
                    break;
                case 4:
                    System.out.print("Enter Zone ID to update: ");
                    String updateId = scanner.nextLine().trim();
                    double newDb = getValidDouble(scanner, "Enter new sensor reading (dB): ");
                    if (manager.updateZoneReading(updateId, newDb)) {
                        System.out.println("Sensor reading updated successfully.");
                    } else {
                        System.out.println("Zone ID not found.");
                    }
                    break;
                case 5:
                    System.out.print("Enter Zone ID to delete: ");
                    String deleteId = scanner.nextLine().trim();
                    System.out.println(manager.deleteZone(deleteId) ? "Zone deleted." : "Zone ID not found.");
                    break;
                case 6:
                    manager.sortZonesByNoiseDesc();
                    manager.displayAllZones();
                    break;
                case 7:
                    manager.generateSummaryReport();
                    break;
                case 8:
                    manager.saveToFile(DATA_FILE);
                    break;
                case 9:
                    manager.loadFromFile(DATA_FILE);
                    break;
                case 0:
                    System.out.println("Exiting GreenPrix Sepang Acoustic Surveillance System.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 0-9.");
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void addNewZoneMenu(Scanner scanner, SurveillanceManager manager) {
        int type = getValidInt(scanner, "Zone Type (1 = Residential Buffer, 2 = Commercial Perimeter): ");
        System.out.print("Enter Zone ID (e.g., Z05): ");
        String id = scanner.nextLine().trim();
        System.out.print("Enter Zone Name: ");
        String name = scanner.nextLine().trim();
        double dist = getValidDouble(scanner, "Distance from Track (km): ");
        double limit = getValidDouble(scanner, "Max Allowed Noise Limit (dB): ");
        double current = getValidDouble(scanner, "Current Sensor Reading (dB): ");

        if (type == 1) {
            int pop = getValidInt(scanner, "Residential Population: ");
            manager.addZone(new ResidentialBufferZone(id, name, dist, limit, current, pop));
            System.out.println("Residential Buffer Zone added.");
        } else if (type == 2) {
            int footfall = getValidInt(scanner, "Estimated Commercial Footfall: ");
            manager.addZone(new CommercialPerimeterZone(id, name, dist, limit, current, footfall));
            System.out.println("Commercial Perimeter Zone added.");
        } else {
            System.out.println("Invalid zone type. Operation cancelled.");
        }
    }

    // Input Validation + Exception Handling
    private static int getValidInt(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int val = scanner.nextInt();
                scanner.nextLine(); // Clear buffer
                return val;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine();
            }
        }
    }

    private static double getValidDouble(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double val = scanner.nextDouble();
                scanner.nextLine(); // Clear buffer
                if (val < 0) {
                    System.out.println("Value cannot be negative.");
                    continue;
                }
                return val;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid decimal number.");
                scanner.nextLine();
            }
        }
    }
}