/**
 * Abstract superclass for every vehicle in the system.
 *
 * Vehicle is abstract because a "general vehicle" does not exist on its
 * own: you can't start an engine without knowing what kind of vehicle it
 * is. The class therefore declares startEngine() and stopEngine() as
 * abstract methods that every subclass must override, while sharing the
 * common data (brand, year) and the concrete displayInfo() method.
 *
 * Access levels used in this class:
 *   protected  brand, year     - visible to subclasses (and the package)
 *   (default)  engineRunning   - visible only inside this package
 *   public     methods         - the interface other classes use
 */
public abstract class Vehicle {

    /** The first petrol car was built in 1886, so no vehicle is older. */
    public static final int MIN_YEAR = 1886;

    /** Latest model year we accept (next year's models are sold early). */
    public static final int MAX_YEAR = 2027;

    protected String brand;
    protected int year;

    /** Package-private (default access): subclasses in this package update it. */
    boolean engineRunning;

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
