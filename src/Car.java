/**
 * A passenger car. Direct subclass of Vehicle.
 */
public class Car extends Vehicle {

    private final int doors;
    private final String fuelType;

    /**
     * @param doors    number of doors (2 to 5)
     * @param fuelType e.g. "Petrol", "Diesel", "Hybrid", "Electric"
     */
    public Car(String brand, int year, int doors, String fuelType) {
        super(brand, year);   // constructor chaining: Vehicle sets brand and year
        if (doors < 2 || doors > 5) {
            throw new IllegalArgumentException("A car must have 2 to 5 doors, got " + doors);
        }
        if (fuelType == null || fuelType.trim().isEmpty()) {
            throw new IllegalArgumentException("Fuel type cannot be null or empty");
        }
        this.doors = doors;
        this.fuelType = fuelType.trim();
    }

    @Override
    public void startEngine() {
        engineRunning = true;   // default-access field from Vehicle (same package)
        System.out.println("  [START] " + brand + " car: key turned, " + fuelType
                + " engine starts with a smooth hum.");
    }

    @Override
    public void stopEngine() {
        engineRunning = false;
        System.out.println("  [STOP]  " + brand + " car: engine switched off, parking brake on.");
    }

    @Override
    public void displayInfo() {
        super.displayInfo();    // prints type, brand and year from Vehicle
        System.out.println("          Doors: " + doors + " | Fuel: " + fuelType);
    }

    public int getDoors() {
        return doors;
    }

    public String getFuelType() {
        return fuelType;
    }
}
