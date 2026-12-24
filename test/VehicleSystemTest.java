import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Modifier;

/**
 * Plain-Java tests for the Vehicle Management System (no libraries needed).
 *
 * Covers the assignment's testing requirements:
 *   - each subclass tested independently
 *   - overridden methods behave correctly
 *   - constructor chaining with super
 *   - Driver-Vehicle relationships
 *   - the Vehicle[] array and loop-based calls
 *
 * Run from the project root:
 *   javac -d out src/*.java test/*.java
 *   java -cp out VehicleSystemTest
 */
public class VehicleSystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testAbstractVehicle();
        testCar();
        testElectricCar();
        testMotorcycle();
        testTruck();
        testDriverRelationships();
        testVehicleArray();
        testValidation();

        System.out.println();
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------

    private static void testAbstractVehicle() {
        section("Abstract Vehicle class");
        check("Vehicle is abstract", Modifier.isAbstract(Vehicle.class.getModifiers()));
        check("startEngine() is abstract", isAbstractMethod("startEngine"));
        check("stopEngine() is abstract", isAbstractMethod("stopEngine"));
        check("displayInfo() is concrete", !isAbstractMethod("displayInfo"));
        check("brand is protected", isProtectedField("brand"));
        check("year is protected", isProtectedField("year"));
    }

    private static void testCar() {
        section("Car");
        Car car = new Car("Toyota", 2021, 4, "Hybrid");
        check("super() set brand", car.getBrand().equals("Toyota"));
        check("super() set year", car.getYear() == 2021);
        check("doors stored", car.getDoors() == 4);
        check("fuel type stored", car.getFuelType().equals("Hybrid"));
        checkEngine(car, "car");
        check("displayInfo shows brand and doors",
                output(car::displayInfo).contains("Toyota") && output(car::displayInfo).contains("Doors: 4"));
    }

    private static void testElectricCar() {
        section("ElectricCar (multi-level inheritance)");
        ElectricCar tesla = new ElectricCar("Tesla", 2023, 4, 75);
        check("is a Car (direct superclass)", tesla instanceof Car);
        check("is a Vehicle (indirect superclass)", tesla instanceof Vehicle);
        check("chained to Vehicle: brand", tesla.getBrand().equals("Tesla"));
        check("chained to Car: fuel type is Electric", tesla.getFuelType().equals("Electric"));
        check("battery stored", tesla.getBatteryKwh() == 75);
        check("overrides Car's startEngine", output(tesla::startEngine).contains("silent start"));
        String info = output(tesla::displayInfo);
        check("displayInfo runs Vehicle, Car and ElectricCar parts",
                info.contains("Year: 2023") && info.contains("Doors: 4") && info.contains("Battery: 75"));
    }

    private static void testMotorcycle() {
        section("Motorcycle");
        Motorcycle m = new Motorcycle("Yamaha", 2022, false);
        check("super() set brand and year", m.getBrand().equals("Yamaha") && m.getYear() == 2022);
        check("sidecar stored", !m.hasSidecar());
        check("no driver by default", !m.hasDriver());
        checkEngine(m, "motorcycle");
    }

    private static void testTruck() {
        section("Truck");
        Truck t = new Truck("Volvo", 2018, 18.5, 3);
        check("super() set brand and year", t.getBrand().equals("Volvo") && t.getYear() == 2018);
        check("capacity stored", t.getCapacity() == 18.5);
        check("axles stored", t.getNumAxles() == 3);
        checkEngine(t, "truck");
    }

    private static void testDriverRelationships() {
        section("Driver-Vehicle relationships");
        Driver shared = new Driver("Masha Mashova", "KZ-DL-482913");
        Car car = new Car("Toyota", 2021, 4, "Hybrid");
        Truck truck = new Truck("Volvo", 2018, 18.5, 3);
        car.assignDriver(shared);
        truck.assignDriver(shared);
        check("aggregation: same Driver object on two vehicles", car.getDriver() == truck.getDriver());

        shared.setName("Masha M.");
        check("aggregation: change to driver visible from both vehicles",
                car.getDriver().getName().equals("Masha M.") && truck.getDriver().getName().equals("Masha M."));

        Motorcycle owned = new Motorcycle("Harley-Davidson", 2019, true, "Mesha Meshova", "KZ-DL-155820");
        check("composition: vehicle created its own Driver",
                owned.hasDriver() && owned.getDriver().getName().equals("Mesha Meshova"));

        car.assignDriver(null);
        check("driver can be removed", !car.hasDriver());
        check("truck keeps the shared driver after car loses it", truck.getDriver() == shared);
        check("displayDriverInfo is safe with no driver",
                output(car::displayDriverInfo).contains("none assigned"));
    }

    private static void testVehicleArray() {
        section("Vehicle[] array and loop");
        Vehicle[] fleet = {
                new Car("Toyota", 2021, 4, "Hybrid"),
                new ElectricCar("Tesla", 2023, 4, 75),
                new Motorcycle("Yamaha", 2022, false),
                new Truck("Volvo", 2018, 18.5, 3),
                null
        };
        check("array stores Car", fleet[0] instanceof Car);
        check("array stores ElectricCar", fleet[1] instanceof ElectricCar);
        check("array stores Motorcycle", fleet[2] instanceof Motorcycle);
        check("array stores Truck", fleet[3] instanceof Truck);

        boolean noErrors = true;
        try {
            output(() -> {
                for (Vehicle v : fleet) {
                    if (v != null) {
                        v.startEngine();
                        v.displayInfo();
                        v.stopEngine();
                        v.displayDriverInfo();
                    }
                }
            });
        } catch (RuntimeException e) {
            noErrors = false;
        }
        check("loop calls run without errors (null slot skipped)", noErrors);
        check("all engines stopped after loop",
                !fleet[0].isEngineRunning() && !fleet[3].isEngineRunning());
        check("countVehiclesFor counts shared driver", countShared() == 2);
    }

    private static void testValidation() {
        section("Validation");
        check("rejects year before 1886", throwsError(() -> new Car("Ford", 1850, 4, "Petrol")));
        check("rejects 7 doors", throwsError(() -> new Car("Kia", 2020, 7, "Petrol")));
        check("rejects 1 axle", throwsError(() -> new Truck("MAN", 2015, 10.0, 1)));
        check("rejects zero capacity", throwsError(() -> new Truck("Scania", 2016, 0, 2)));
        check("rejects blank brand", throwsError(() -> new Motorcycle(" ", 2020, false)));
        check("rejects blank license", throwsError(() -> new Driver("Musha Mushova", "")));
        check("rejects zero battery", throwsError(() -> new ElectricCar("BYD", 2024, 4, 0)));
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static int countShared() {
        Driver d = new Driver("Misha Mishova", "KZ-DL-730154");
        Car a = new Car("Toyota", 2021, 4, "Hybrid");
        Truck b = new Truck("Volvo", 2018, 18.5, 3);
        a.assignDriver(d);
        b.assignDriver(d);
        return Main.countVehiclesFor(new Vehicle[]{a, b, new Motorcycle("Yamaha", 2022, false)}, d);
    }

    /** Checks that start/stop change the engine state and print the subclass's own message. */
    private static void checkEngine(Vehicle v, String keyword) {
        check("engine off after creation", !v.isEngineRunning());
        String startText = output(v::startEngine);
        check("startEngine() turns engine on", v.isEngineRunning());
        check("startEngine() uses " + keyword + " version", startText.contains(keyword));
        output(v::stopEngine);
        check("stopEngine() turns engine off", !v.isEngineRunning());
    }

    /** Runs an action and returns what it printed. */
    private static String output(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private static boolean throwsError(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static boolean isAbstractMethod(String name) {
        try {
            return Modifier.isAbstract(Vehicle.class.getDeclaredMethod(name).getModifiers());
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static boolean isProtectedField(String name) {
        try {
            return Modifier.isProtected(Vehicle.class.getDeclaredField(name).getModifiers());
        } catch (NoSuchFieldException e) {
            return false;
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }
}
