/**
 * Driver program for the Vehicle Management System.
 *
 * 1. Creates drivers and vehicles (Car, ElectricCar, Motorcycle, Truck).
 * 2. Assigns drivers: shared drivers (aggregation) and a vehicle that
 *    creates its own driver (composition).
 * 3. Stores every vehicle in one Vehicle[] array and, in a loop, calls
 *    startEngine(), displayInfo() and stopEngine() on each of them.
 * 4. Displays the driver of each vehicle.
 * 5. Shows that invalid data is rejected.
 */
public class Main {

    private static final String LINE = "======================================================================";

    public static void main(String[] args) {

        // -----------------------------------------------------------
        // 1. Drivers (created on their own, independent of vehicles)
        // -----------------------------------------------------------
        printHeader("1. Creating drivers");

        Driver masha = new Driver("Masha Mashova", "KZ-DL-482913");
        Driver misha = new Driver("Misha Mishova", "KZ-DL-730154");
        masha.displayDriverInfo();
        misha.displayDriverInfo();

        // -----------------------------------------------------------
        // 2. Vehicles and driver assignment
        // -----------------------------------------------------------
        printHeader("2. Creating vehicles and assigning drivers");

        Car toyota = new Car("Toyota", 2021, 4, "Hybrid");
        ElectricCar tesla = new ElectricCar("Tesla", 2023, 4, 75);
        Truck volvo = new Truck("Volvo", 2018, 18.5, 3);

        // Composition: this motorcycle creates and owns its Driver.
        Motorcycle harley = new Motorcycle("Harley-Davidson", 2019, true, "Mesha Meshova", "KZ-DL-155820");

        // No driver yet, used to show safe handling of null references.
        Motorcycle yamaha = new Motorcycle("Yamaha", 2022, false);

        // Aggregation: existing drivers are linked to vehicles.
        // Masha is shared by two vehicles.
        toyota.assignDriver(masha);
        volvo.assignDriver(masha);
        tesla.assignDriver(misha);

        System.out.println("  Toyota  -> " + toyota.getDriver().getName() + " (shared driver, aggregation)");
        System.out.println("  Volvo   -> " + volvo.getDriver().getName() + " (shared driver, aggregation)");
        System.out.println("  Tesla   -> " + tesla.getDriver().getName() + " (aggregation)");
        System.out.println("  Harley  -> " + harley.getDriver().getName() + " (created by the vehicle, composition)");
        System.out.println("  Yamaha  -> no driver assigned yet");

        // -----------------------------------------------------------
        // 3. Array of Vehicle objects + loop (polymorphism)
        // -----------------------------------------------------------
        printHeader("3. Running every vehicle in the Vehicle[] array");

        Vehicle[] fleet = new Vehicle[6];   // slot 5 stays empty on purpose
        fleet[0] = toyota;
        fleet[1] = tesla;
        fleet[2] = harley;
        fleet[3] = volvo;
        fleet[4] = yamaha;

        for (int i = 0; i < fleet.length; i++) {
            Vehicle v = fleet[i];
            if (v == null) {
                System.out.println("Slot " + i + ": empty, skipped safely");
                continue;
            }
            System.out.println("Slot " + i + ": " + v.getVehicleType());
            v.startEngine();    // each subclass runs its own overridden version
            v.displayInfo();
            v.stopEngine();
            System.out.println();
        }

        // -----------------------------------------------------------
        // 4. Driver information for each vehicle
        // -----------------------------------------------------------
        printHeader("4. Driver information for each vehicle");

        for (Vehicle v : fleet) {
            if (v != null) {
                System.out.printf("%-35s", v.toString());
                v.displayDriverInfo();   // safe even when the driver is null
            }
        }

        System.out.println();
        System.out.println("Vehicles per driver (aggregation: one driver, many vehicles):");
        Driver[] drivers = {masha, misha, harley.getDriver()};
        for (Driver d : drivers) {
            System.out.println("  " + d.getName() + ": " + countVehiclesFor(fleet, d) + " vehicle(s)");
        }

        // -----------------------------------------------------------
        // 5. Invalid data is rejected
        // -----------------------------------------------------------
        printHeader("5. Validation of invalid data");

        tryCreate("Car from year 1850", () -> new Car("Ford", 1850, 4, "Petrol"));
        tryCreate("Car with 7 doors", () -> new Car("Kia", 2020, 7, "Petrol"));
        tryCreate("Truck with 1 axle", () -> new Truck("MAN", 2015, 10.0, 1));
        tryCreate("Truck with 0 t capacity", () -> new Truck("Scania", 2016, 0, 2));
        tryCreate("Vehicle with blank brand", () -> new Motorcycle("  ", 2020, false));
        tryCreate("Driver with no license", () -> new Driver("Musha Mushova", ""));

        System.out.println();
        System.out.println(LINE);
        System.out.println("Program finished successfully.");
        System.out.println(LINE);
    }

    /**
     * Counts how many vehicles in the array have this exact Driver object.
     * Uses == because we want the same object, not just an equal name.
     */
    public static int countVehiclesFor(Vehicle[] fleet, Driver driver) {
        int count = 0;
        for (Vehicle v : fleet) {
            if (v != null && v.getDriver() == driver) {
                count++;
            }
        }
        return count;
    }

    private static void printHeader(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println(title);
        System.out.println(LINE);
    }

    /** Runs code that should fail and prints why it was rejected. */
    private static void tryCreate(String description, Runnable action) {
        try {
            action.run();
            System.out.printf("  %-26s -> accepted%n", description);
        } catch (IllegalArgumentException e) {
            System.out.printf("  %-26s -> REJECTED: %s%n", description, e.getMessage());
        }
    }
}
