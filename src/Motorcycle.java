/**
 * A motorcycle, with or without a sidecar. Direct subclass of Vehicle.
 */
public class Motorcycle extends Vehicle {

    private boolean hasSidecar;

    public Motorcycle(String brand, int year, boolean hasSidecar) {
        super(brand, year);   // constructor chaining
        this.hasSidecar = hasSidecar;
    }

    @Override
    public void startEngine() {
        engineRunning = true;
        System.out.println("  [START] " + brand + " motorcycle: kick-start, engine roars to life.");
    }

    @Override
    public void stopEngine() {
        engineRunning = false;
        System.out.println("  [STOP]  " + brand + " motorcycle: engine off, kickstand down.");
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("          Sidecar: " + (hasSidecar ? "Yes" : "No"));
    }

    public boolean hasSidecar() {
        return hasSidecar;
    }
}
