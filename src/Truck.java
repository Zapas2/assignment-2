/**
 * A cargo truck. Direct subclass of Vehicle.
 */
public class Truck extends Vehicle {

    private final double capacity;   // cargo capacity in tonnes
    private final int numAxles;

    /**
     * @param capacity cargo capacity in tonnes (must be greater than 0)
     * @param numAxles number of axles (at least 2)
     */
    public Truck(String brand, int year, double capacity, int numAxles) {
        super(brand, year);   // constructor chaining
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive, got " + capacity);
        }
        if (numAxles < 2) {
            throw new IllegalArgumentException("A truck needs at least 2 axles, got " + numAxles);
        }
        this.capacity = capacity;
        this.numAxles = numAxles;
    }

    @Override
    public void startEngine() {
        engineRunning = true;
        System.out.println("  [START] " + brand + " truck: air brakes charged, diesel engine rumbles on.");
    }

    @Override
    public void stopEngine() {
        engineRunning = false;
        System.out.println("  [STOP]  " + brand + " truck: engine cools down, then shuts off.");
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("          Capacity: %.1f t | Axles: %d%n", capacity, numAxles);
    }

    public double getCapacity() {
        return capacity;
    }

    public int getNumAxles() {
        return numAxles;
    }
}
