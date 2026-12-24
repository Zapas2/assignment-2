/**
 * A person who can drive vehicles.
 *
 * A Driver exists independently of any vehicle. The same Driver object
 * can be assigned to several vehicles at once (aggregation), and a
 * vehicle can also create and own a Driver of its own (composition, see
 * the Vehicle constructor that takes driver details).
 */
public class Driver {

    private String name;
    private String licenseNumber;

    /**
     * @throws IllegalArgumentException if name or license number is blank
     */
    public Driver(String name, String licenseNumber) {
        this.name = requireText(name, "Driver name");
        this.licenseNumber = requireText(licenseNumber, "License number");
    }

    /** Prints the driver's name and license number. */
    public void displayDriverInfo() {
        System.out.println("  Driver: " + name + " | License: " + licenseNumber);
    }

    public String getName() {
        return name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setName(String name) {
        this.name = requireText(name, "Driver name");
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = requireText(licenseNumber, "License number");
    }

    @Override
    public String toString() {
        return "Driver(" + name + ", " + licenseNumber + ")";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
        return value.trim();
    }
}
