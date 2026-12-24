/**
 * Abstract superclass for every vehicle in the system.
 *
 * Vehicle is abstract because a "general vehicle" does not exist on its
 * own: you can't start an engine without knowing what kind of vehicle it
 * is. The class therefore declares startEngine() and stopEngine() as
 * abstract methods that every subclass must override, while sharing the
 * common data (brand, year) and the concrete displayInfo() method.
 *
 * Every vehicle has a Driver (a "has-a" relationship):
 *   - composition: the vehicle creates its own Driver in the constructor
 *     that takes driver details, so that Driver belongs to this vehicle;
 *   - aggregation: an existing Driver is passed in with assignDriver(),
 *     so the same Driver can be shared by several vehicles.
 *
 * Access levels used in this class:
 *   private    driver          - only reachable through methods
 *   protected  brand, year     - visible to subclasses (and the package)
 *   (default)  engineRunning   - visible only inside this package
 *   public     methods         - the interface other classes use
 */
public abstract class Vehicle {

    /** The first petrol car was built in 1886, so no vehicle is older. */
    public static final int MIN_YEAR = 1886;

    /** Latest model year we accept (next year's models are sold early). */
    public static final int MAX_YEAR = 2027;

    protected final String brand;
    protected final int year;

    /** Package-private (default access): subclasses in this package update it. */
    boolean engineRunning;

    /** Private: changed only through assignDriver(). Can be null (no driver yet). */
    private Driver driver;

    /**
     * Creates a vehicle. Subclasses call this with super(brand, year).
     *
     * @throws IllegalArgumentException if brand is blank or year is out of range
     */
    public Vehicle(String brand, int year) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty");
        }
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new IllegalArgumentException(
                    "Year must be between " + MIN_YEAR + " and " + MAX_YEAR + ", got " + year);
        }
        this.brand = brand.trim();
        this.year = year;
        this.engineRunning = false;
        this.driver = null;
    }

    /**
     * Creates a vehicle together with its own Driver (composition):
     * the Driver object is created here, inside the vehicle.
     */
    public Vehicle(String brand, int year, String driverName, String licenseNumber) {
        this(brand, year);   // reuse the validation in the main constructor
        this.driver = new Driver(driverName, licenseNumber);
    }

    // ---------------------------------------------------------------
    // Abstract methods: each subclass decides how its engine works
    // ---------------------------------------------------------------

    public abstract void startEngine();

    public abstract void stopEngine();

    // ---------------------------------------------------------------
    // Concrete methods: shared by every subclass
    // ---------------------------------------------------------------

    /** Prints the vehicle's brand and year. Subclasses extend it with super.displayInfo(). */
    public void displayInfo() {
        System.out.println("  " + getVehicleType() + " | Brand: " + brand + " | Year: " + year);
    }

    /**
     * Shows who drives this vehicle. Safe when no driver is assigned.
     */
    public void displayDriverInfo() {
        if (driver == null) {
            System.out.println("  Driver: (none assigned)");
        } else {
            driver.displayDriverInfo();
        }
    }

    /**
     * Links an existing Driver to this vehicle (aggregation). The same
     * Driver may be assigned to several vehicles. Pass null to remove
     * the current driver.
     */
    public void assignDriver(Driver driver) {
        this.driver = driver;
    }

    /** @return the assigned driver, or null if there is none */
    public Driver getDriver() {
        return driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    /** @return the class name, e.g. "Car" or "Truck" */
    public String getVehicleType() {
        return getClass().getSimpleName();
    }

    public String getBrand() {
        return brand;
    }

    public int getYear() {
        return year;
    }

    public boolean isEngineRunning() {
        return engineRunning;
    }

    @Override
    public String toString() {
        return getVehicleType() + "(" + brand + ", " + year + ")";
    }
}
