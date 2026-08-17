import java.util.*;

/**
 * ================================================================
 *  VEHICLE RENTAL SYSTEM
 * ================================================================
 *  Demonstrates:
 *    - ABSTRACTION : Vehicle is an abstract class exposing only
 *                     what subclasses/clients need (calculateCost,
 *                     getDetails), hiding the "how" of each
 *                     vehicle type's cost calculation.
 *    - ENCAPSULATION: All fields are private, accessed/modified
 *                     only via getters/setters or controlled
 *                     methods (e.g. rent()/returnVehicle()),
 *                     with validation enforced at the boundary.
 * ================================================================
 */
public class VehicleRentalSystem {

    public static void main(String[] args) {
        RentalManager manager = new RentalManager();
        Menu menu = new Menu(manager);
        menu.run();
    }
}

/* =====================================================================
 * ABSTRACT BASE CLASS: Vehicle
 * ---------------------------------------------------------------------
 * Encapsulates the common attributes shared by every vehicle type and
 * declares the abstract behavior (calculateCost, getVehicleType) that
 * each concrete subclass must implement in its own way. This is the
 * core of ABSTRACTION: client code only needs to know a Vehicle can
 * calculateCost(days) and getDetails() -- it doesn't need to know
 * which formula is used underneath.
 * =====================================================================
 */
abstract class Vehicle {
    // ENCAPSULATION: fields are private; only accessible through methods below
    private final String plateNumber;
    private String model;
    private double baseRatePerDay;
    private boolean available;

    public Vehicle(String plateNumber, String model, double baseRatePerDay) {
        this.plateNumber = plateNumber;
        this.model = model;
        this.baseRatePerDay = baseRatePerDay;
        this.available = true; // new vehicles start out available
    }

    // ---- Controlled access (getters) ----
    public String getPlateNumber() {
        return plateNumber;
    }

    public String getModel() {
        return model;
    }

    public double getBaseRatePerDay() {
        return baseRatePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    // ---- Controlled mutators (encapsulation: no raw field access) ----
    protected void setModel(String model) {
        this.model = model;
    }

    protected void setBaseRatePerDay(double baseRatePerDay) {
        this.baseRatePerDay = baseRatePerDay;
    }

    /** Marks the vehicle as rented. Only succeeds if currently available. */
    public boolean rent() {
        if (!available) {
            return false;
        }
        available = false;
        return true;
    }

    /** Marks the vehicle as returned. Only succeeds if currently rented. */
    public boolean returnVehicle() {
        if (available) {
            return false;
        }
        available = true;
        return true;
    }

    // ---- ABSTRACTION: subclasses define their own pricing rule ----
    public abstract double calculateCost(int days);

    // ---- ABSTRACTION: subclasses define their own type label ----
    public abstract String getVehicleType();

    // ---- ABSTRACTION: subclasses may add extra info to the summary ----
    public abstract String getExtraDetail();

    /** Common formatted row used for the "View All Vehicles" table. */
    public String getDetails() {
        return String.format("%-12s %-10s %-12s %-10.2f %-20s %-12s",
                plateNumber,
                getVehicleType(),
                model,
                baseRatePerDay,
                getExtraDetail(),
                available ? "Available" : "Rented");
    }
}

/* =====================================================================
 * CAR
 * =====================================================================
 */
class Car extends Vehicle {
    private int numberOfSeats;

    public Car(String plateNumber, String model, double baseRatePerDay, int numberOfSeats) {
        super(plateNumber, model, baseRatePerDay);
        this.numberOfSeats = numberOfSeats;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    @Override
    public double calculateCost(int days) {
        return getBaseRatePerDay() * days;
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }

    @Override
    public String getExtraDetail() {
        return numberOfSeats + " seats";
    }
}

/* =====================================================================
 * MOTORCYCLE
 * =====================================================================
 */
class Motorcycle extends Vehicle {
    private int engineDisplacementCc;

    public Motorcycle(String plateNumber, String model, double baseRatePerDay, int engineDisplacementCc) {
        super(plateNumber, model, baseRatePerDay);
        this.engineDisplacementCc = engineDisplacementCc;
    }

    public int getEngineDisplacementCc() {
        return engineDisplacementCc;
    }

    @Override
    public double calculateCost(int days) {
        return getBaseRatePerDay() * days;
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }

    @Override
    public String getExtraDetail() {
        return engineDisplacementCc + " cc";
    }
}

/* =====================================================================
 * VAN
 * =====================================================================
 */
class Van extends Vehicle {
    private static final double DRIVER_FEE = 500.0;
    private int cargoCapacityKg;

    public Van(String plateNumber, String model, double baseRatePerDay, int cargoCapacityKg) {
        super(plateNumber, model, baseRatePerDay);
        this.cargoCapacityKg = cargoCapacityKg;
    }

    public int getCargoCapacityKg() {
        return cargoCapacityKg;
    }

    @Override
    public double calculateCost(int days) {
        return (getBaseRatePerDay() * days) + DRIVER_FEE;
    }

    @Override
    public String getVehicleType() {
        return "Van";
    }

    @Override
    public String getExtraDetail() {
        return cargoCapacityKg + " kg cargo";
    }
}

/* =====================================================================
 * RentalManager
 * ---------------------------------------------------------------------
 * Encapsulates the collection of vehicles and all business rules
 * (duplicate checks, renting, returning, listing). The menu/UI layer
 * never touches the vehicle list directly.
 * =====================================================================
 */
class RentalManager {
    private final List<Vehicle> vehicles = new ArrayList<>();

    public boolean plateExists(String plateNumber) {
        return findVehicle(plateNumber) != null;
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    public Vehicle findVehicle(String plateNumber) {
        for (Vehicle v : vehicles) {
            if (v.getPlateNumber().equalsIgnoreCase(plateNumber)) {
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> getAllVehicles() {
        return vehicles;
    }

    public boolean isEmpty() {
        return vehicles.isEmpty();
    }
}

/* =====================================================================
 * Menu
 * ---------------------------------------------------------------------
 * Handles all console I/O and input validation, delegating business
 * logic to RentalManager and cost logic to each Vehicle subclass.
 * =====================================================================
 */
class Menu {
    private final RentalManager manager;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(RentalManager manager) {
        this.manager = manager;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addVehicle();
                    break;
                case "2":
                    viewAllVehicles();
                    break;
                case "3":
                    rentVehicle();
                    break;
                case "4":
                    returnVehicle();
                    break;
                case "5":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n===== VEHICLE RENTAL SYSTEM =====");
        System.out.println("1. Add Vehicle");
        System.out.println("2. View All Vehicles");
        System.out.println("3. Rent a Vehicle");
        System.out.println("4. Return a Vehicle");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    // ---------------------------------------------------------------
    // 1. ADD VEHICLE
    // ---------------------------------------------------------------
    private void addVehicle() {
        System.out.println("\nSelect vehicle type:");
        System.out.println("1. Car");
        System.out.println("2. Motorcycle");
        System.out.println("3. Van");
        System.out.print("Enter choice: ");
        String typeChoice = scanner.nextLine().trim();

        if (!typeChoice.equals("1") && !typeChoice.equals("2") && !typeChoice.equals("3")) {
            System.out.println("Invalid vehicle type.");
            return;
        }

        String plateNumber = readUniquePlateNumber();
        if (plateNumber == null) {
            return; // user cancelled / too many failed attempts avoided by loop below
        }

        String model = readNonEmptyString("Enter Model: ");
        double baseRate = readPositiveDouble("Enter Base Rate per Day (Php): ");

        Vehicle vehicle;
        switch (typeChoice) {
            case "1": {
                int seats = readPositiveInt("Enter Number of Seats: ");
                vehicle = new Car(plateNumber, model, baseRate, seats);
                break;
            }
            case "2": {
                int cc = readPositiveInt("Enter Engine Displacement (cc): ");
                vehicle = new Motorcycle(plateNumber, model, baseRate, cc);
                break;
            }
            default: {
                int cargo = readPositiveInt("Enter Cargo Capacity (kg): ");
                vehicle = new Van(plateNumber, model, baseRate, cargo);
                break;
            }
        }

        manager.addVehicle(vehicle);
        System.out.println("Vehicle added successfully!");
    }

    // ---------------------------------------------------------------
    // 2. VIEW ALL VEHICLES
    // ---------------------------------------------------------------
    private void viewAllVehicles() {
        if (manager.isEmpty()) {
            System.out.println("\nNo vehicles registered yet.");
            return;
        }

        System.out.println();
        System.out.printf("%-12s %-10s %-12s %-10s %-20s %-12s%n",
                "Plate", "Type", "Model", "Rate/Day", "Extra Detail", "Status");
        System.out.println("-".repeat(80));
        for (Vehicle v : manager.getAllVehicles()) {
            System.out.println(v.getDetails());
        }
    }

    // ---------------------------------------------------------------
    // 3. RENT A VEHICLE
    // ---------------------------------------------------------------
    private void rentVehicle() {
        System.out.print("\nEnter Plate Number: ");
        String plate = scanner.nextLine().trim();

        Vehicle vehicle = manager.findVehicle(plate);
        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return;
        }
        if (!vehicle.isAvailable()) {
            System.out.println("Vehicle not available!");
            return;
        }

        int days = readPositiveInt("Enter number of rental days: ");
        double cost = vehicle.calculateCost(days);
        vehicle.rent();

        System.out.printf("Total rental cost for %d day(s): Php %.2f%n", days, cost);
        System.out.println("Vehicle is now marked as rented.");
    }

    // ---------------------------------------------------------------
    // 4. RETURN A VEHICLE
    // ---------------------------------------------------------------
    private void returnVehicle() {
        System.out.print("\nEnter Plate Number: ");
        String plate = scanner.nextLine().trim();

        Vehicle vehicle = manager.findVehicle(plate);
        if (vehicle == null) {
            System.out.println("Vehicle not found!");
            return;
        }
        if (vehicle.returnVehicle()) {
            System.out.println("Vehicle returned successfully!");
        } else {
            System.out.println("Vehicle was not rented.");
        }
    }

    // ---------------------------------------------------------------
    // INPUT VALIDATION HELPERS
    // ---------------------------------------------------------------

    /** Reads a non-empty alphanumeric plate number that isn't already registered. */
    private String readUniquePlateNumber() {
        while (true) {
            System.out.print("Enter Plate Number (e.g. ABC1234): ");
            String plate = scanner.nextLine().trim();

            if (plate.isEmpty() || !plate.matches("[a-zA-Z0-9]+")) {
                System.out.println("Invalid plate number. Use letters/numbers only (e.g. ABC1234), no spaces or symbols.");
                continue;
            }
            if (manager.plateExists(plate)) {
                System.out.println("Duplicate Plate Number! A vehicle with this plate already exists.");
                continue;
            }
            return plate;
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid decimal value.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a whole number.");
            }
        }
    }
}