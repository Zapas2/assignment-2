/**
 * An electric car. Subclass of Car, so it inherits from Vehicle indirectly:
 *
 *     Vehicle  <-  Car  <-  ElectricCar
 *
 * This is the bonus multi-level inheritance example. ElectricCar reuses
 * everything from Car (doors, fuel type, display) and only overrides the
 * engine behavior, because an electric motor starts silently.
 */
public class ElectricCar extends Car {

    private final int batteryKwh;

    /**
     * @param batteryKwh battery size in kilowatt-hours (must be greater than 0)
     */
    public ElectricCar(String brand, int year, int doors, int batteryKwh) {
        super(brand, year, doors, "Electric");   // chains to Car, which chains to Vehicle
        if (batteryKwh <= 0) {
            throw new IllegalArgumentException("Battery size must be positive, got " + batteryKwh);
        }
        this.batteryKwh = batteryKwh;
    }

    @Override
    public void startEngine() {
        engineRunning = true;
        System.out.println("  [START] " + brand + " electric car: silent start, "
                + batteryKwh + " kWh battery ready.");
    }

    @Override
    public void stopEngine() {
        engineRunning = false;
        System.out.println("  [STOP]  " + brand + " electric car: motor off, regenerative braking complete.");
    }

    @Override
    public void displayInfo() {
        super.displayInfo();    // runs Car's version, which runs Vehicle's version
        System.out.println("          Battery: " + batteryKwh + " kWh");
    }

    public int getBatteryKwh() {
        return batteryKwh;
    }
}
