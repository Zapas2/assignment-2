# Assignment 2: Vehicle Management System

**Course:** Object-Oriented Programming (Java)
**Student:** Nurlybay Nurkhat, group BDA2605
**Version:** v1.0

A Java console application that models a small vehicle fleet. It uses an **abstract superclass** (`Vehicle`), several **subclasses** that override its abstract methods (`Car`, `Motorcycle`, `Truck` and the bonus `ElectricCar`), and a `Driver` class that is linked to vehicles through **composition** and **aggregation**. All vehicles are processed together in one `Vehicle[]` array.

---

## Table of Contents

1. [Project Overview](#a-project-overview)
2. [Class Hierarchy](#b-class-hierarchy)
3. [Instructions to Compile and Run](#c-instructions-to-compile-and-run)
4. [Screenshots](#d-screenshots)
5. [Reflection](#e-reflection)
6. [Testing](#testing)
7. [Repository Structure and Git Workflow](#repository-structure-and-git-workflow)

---

## A. Project Overview

### Purpose

The program simulates a company fleet. It can:

- create different types of vehicles that share common data (brand, year) but start and stop in their own way;
- create drivers and assign them to vehicles, including one driver who drives several vehicles;
- store all vehicles in a single `Vehicle[]` array and, in one loop, start each engine, display its information and stop it;
- show who drives each vehicle, safely handling vehicles with no driver and empty array slots;
- reject invalid data such as a car from 1850, a truck with one axle or a driver with no license.

### How the OOP concepts are used

| Concept | Where it is used |
|---------|------------------|
| **Abstraction** | `Vehicle` is an `abstract` class with two `abstract` methods, `startEngine()` and `stopEngine()`. It can't be created with `new Vehicle(...)`; it only defines what every vehicle must be able to do. |
| **Inheritance** | `Car`, `Motorcycle` and `Truck` extend `Vehicle` and inherit `brand`, `year`, `displayInfo()` and the driver methods. |
| **Direct vs indirect inheritance** | `Car extends Vehicle` (direct). `ElectricCar extends Car`, so it inherits from `Vehicle` **indirectly**. This is a multi-level hierarchy. |
| **Constructor chaining (`super`)** | Every subclass constructor starts with `super(brand, year)`. `ElectricCar` calls `super(...)` on `Car`, which calls `super(...)` on `Vehicle`. |
| **Method overriding** | Each subclass overrides `startEngine()`, `stopEngine()` and `displayInfo()` with `@Override`. |
| **Polymorphism** | The loop calls `v.startEngine()` on a `Vehicle` reference, and Java runs the version of the real object (Car, Truck, ...). |
| **Composition** | A `Motorcycle` can be created with driver details; the `Vehicle` constructor then creates its own `Driver` object inside the vehicle. |
| **Aggregation** | An existing `Driver` is linked with `assignDriver(...)`. The same driver (Aidar) is shared by the Toyota and the Volvo, and exists independently of them. |
| **Encapsulation** | Subclass fields and `Vehicle.driver` are `private`; `brand` and `year` are `protected`; values are validated in constructors. |
| **Arrays of objects** | `Vehicle[] fleet` stores five different vehicle types plus one empty (`null`) slot. |

---

## B. Class Hierarchy

![UML class diagram](docs/uml-diagram.png)

```
                    Vehicle  (abstract)  ─── has-a ───  Driver
                  /    |     \
               Car  Motorcycle  Truck
                |
           ElectricCar          (multi-level: Vehicle ← Car ← ElectricCar)
```

### Superclass: `Vehicle` (abstract)

| Member | Access | Purpose |
|--------|--------|---------|
| `brand : String` | `protected` | Manufacturer. Subclasses use it directly in their engine messages. |
| `year : int` | `protected` | Model year, validated to be between 1886 and 2027. |
| `engineRunning : boolean` | default (package) | Engine state. Subclasses in the same package set it in `startEngine()`/`stopEngine()`. |
| `driver : Driver` | `private` | The vehicle's driver. Changed only through `assignDriver()`. May be `null`. |
| `Vehicle(brand, year)` | `public` | Validates and sets the common fields. Called by every subclass with `super(brand, year)`. |
| `Vehicle(brand, year, driverName, licenseNumber)` | `public` | Calls `this(brand, year)`, then **creates** a `Driver` inside the vehicle (composition). |
| `startEngine()`, `stopEngine()` | `public abstract` | No body. Every concrete subclass must override them. |
| `displayInfo()` | `public` | Concrete method: prints type, brand and year. Subclasses extend it. |
| `displayDriverInfo()` | `public` | Prints the driver, or `(none assigned)` if the driver is `null`. |
| `assignDriver(Driver)`, `getDriver()`, `hasDriver()` | `public` | Aggregation: link, read or remove (`null`) a shared driver. |

**Why is Vehicle abstract?** A "vehicle in general" has no real engine behavior. Making the class abstract stops anyone from creating a plain `Vehicle`, and the compiler forces every subclass to implement `startEngine()` and `stopEngine()`.

### Subclasses

| Class | Extends | Extra fields | Constructor |
|-------|---------|--------------|-------------|
| `Car` | `Vehicle` | `doors : int` (2 to 5), `fuelType : String` | `super(brand, year)`, then validates doors and fuel type |
| `Motorcycle` | `Vehicle` | `hasSidecar : boolean` | Two constructors: `super(brand, year)`, or `super(brand, year, driverName, licenseNumber)` for composition |
| `Truck` | `Vehicle` | `capacity : double` (tonnes, > 0), `numAxles : int` (≥ 2) | `super(brand, year)`, then validates capacity and axles |
| `ElectricCar` (bonus) | `Car` | `batteryKwh : int` (> 0) | `super(brand, year, doors, "Electric")`, which chains Car → Vehicle |

### Overridden methods

| Method | Car | Motorcycle | Truck | ElectricCar |
|--------|-----|------------|-------|-------------|
| `startEngine()` | Key turned, engine hums (shows fuel type) | Kick-start, engine roars | Air brakes charged, diesel rumbles | Silent start, shows battery size |
| `stopEngine()` | Engine off, parking brake on | Engine off, kickstand down | Engine cools down, then off | Motor off, regenerative braking |
| `displayInfo()` | `super.displayInfo()` + doors and fuel | `super.displayInfo()` + sidecar | `super.displayInfo()` + capacity and axles | `super.displayInfo()` (Car's, which calls Vehicle's) + battery |

Every override sets `engineRunning`, so `isEngineRunning()` reports the real state. `displayInfo()` shows how `super.method()` reuses the parent's code instead of repeating it: for an `ElectricCar`, three classes each add their own line.

### Access modifiers used

| Modifier | Used for | Why |
|----------|----------|-----|
| `private` | Subclass fields (`doors`, `capacity`, ...), `Vehicle.driver`, `Driver` fields | Full data hiding; access only through methods. |
| `protected` | `Vehicle.brand`, `Vehicle.year` | Subclasses need them in their own messages (`brand + " truck: ..."`) without a getter, while other classes outside the package can't change them. |
| default (no modifier) | `Vehicle.engineRunning` | Visible only inside the package. Subclasses (same package) update it; it is not part of the public interface. |
| `public` | Classes, constructors, methods | The operations other classes are meant to use. |
| `final` (with the above) | `brand`, `year` and every subclass field (`doors`, `fuelType`, `hasSidecar`, `capacity`, `numAxles`, `batteryKwh`) | These values are fixed once the vehicle is built ("minimize mutability"). Subclasses can read `brand` and `year` but can never change them. Only `engineRunning` and `driver` change over time. |

> Note: in Java, `protected` also grants access to every class in the **same package**. Because this project uses the default package, `Main` could technically read `brand` directly. It never does; it always uses `getBrand()`. In a larger project each class group would go into its own package to make the difference between `protected` and default access fully visible.

### Driver class and the Vehicle–Driver relationship

`Driver` has two private fields, `name` and `licenseNumber`, a validating constructor, getters/setters and `displayDriverInfo()`.

- **Composition (has-a, owned):** `new Motorcycle("Harley-Davidson", 2019, true, "Yerlan Abenov", "KZ-DL-155820")` passes driver details to `Vehicle`'s constructor, which runs `this.driver = new Driver(...)`. That Driver object is created inside the vehicle and no other object holds it.
- **Aggregation (has-a, shared):** `toyota.assignDriver(aidar)` and `volvo.assignDriver(aidar)` link the **same** `Driver` object to two vehicles. Aidar was created before the vehicles and keeps existing if a vehicle drops him with `assignDriver(null)`. `Main.countVehiclesFor(...)` confirms Aidar drives 2 vehicles.
- **Null safety:** the Yamaha has no driver, so `displayDriverInfo()` prints `(none assigned)` instead of throwing a `NullPointerException`. The main loop also skips the empty `fleet[5]` slot.

---

## C. Instructions to Compile and Run

**Requirements:** Java JDK 8 or newer (tested with OpenJDK 21).

```bash
# 1. Clone the repository
git clone https://github.com/Zapas2/assignment2-vehicle-system.git
cd assignment2-vehicle-system

# 2. Compile and run the program
cd src
javac *.java
java Main
```

To run the tests (from the project root):

```bash
javac -d out src/*.java test/*.java
java -cp out VehicleSystemTest
```

Compiled `.class` files and the `out/` folder are listed in `.gitignore`.

---

## D. Screenshots

### 1. Drivers and driver assignment

Two independent drivers are created. Aidar is assigned to two vehicles (aggregation), while the Harley-Davidson creates its own driver (composition). The Yamaha has no driver yet.

![Drivers and assignment](docs/screenshots/01-drivers-and-assignment.png)

### 2. The `Vehicle[]` loop (polymorphism)

One loop over the array calls `startEngine()`, `displayInfo()` and `stopEngine()` on each element. The same call produces a different message for each type, and the `ElectricCar` shows lines from all three levels of its hierarchy. The empty slot 5 is skipped safely.

![Vehicle array loop](docs/screenshots/02-vehicle-array-loop.png)

### 3. Driver information for each vehicle

Every vehicle displays its driver, the vehicle without a driver is handled safely, and the count shows one driver linked to multiple vehicles.

![Driver information](docs/screenshots/03-driver-info-aggregation.png)

### 4. Validation

Invalid data is rejected in the constructors with a clear message, so an invalid object is never created.

![Validation](docs/screenshots/04-validation.png)

### 5. Test results

All 56 checks pass. See [Testing](#testing) for what they cover.

![Test results](docs/screenshots/05-tests.png)

---

## E. Reflection

Inheritance made the design much simpler than writing four separate classes. Everything that every vehicle shares (brand, year, validation, displaying basic information and handling the driver) is written once in `Vehicle`, and each subclass adds only what makes it different: doors for a car, axles for a truck. Adding `ElectricCar` took very little code because it reused everything from `Car` and only changed the engine behavior. Method overriding is what made one loop over a `Vehicle[]` array possible: `Main` doesn't need to check what type each vehicle is, it just calls `startEngine()` and each object responds in its own way. Using `super.displayInfo()` inside the overrides also showed me that overriding doesn't have to replace the parent's code; it can extend it.

The access modifiers were the most confusing part. I expected `protected` to mean "only subclasses", but in Java it also gives access to the whole package, and since all my classes are in the default package, `protected` and default access behave almost the same here. I made the choice based on intent: `brand` and `year` are `protected` because they are part of what subclasses are designed to use, while `engineRunning` has default access because it is an internal detail. Another challenge was the difference between composition and aggregation, because in code both are just a field holding a `Driver`. What makes the difference is who creates the object and whether it can be shared, which is why I gave `Vehicle` two ways to get a driver.

---

## Testing

`test/VehicleSystemTest.java` is a plain-Java test program (no external libraries) with 56 checks, matching the assignment's testing requirements:

| Requirement | What is checked |
|-------------|-----------------|
| Test each subclass independently | Separate sections for `Car`, `ElectricCar`, `Motorcycle` and `Truck`: fields, engine state, messages |
| Overridden methods behave correctly | The output of `startEngine()` contains the subclass's own message; engine state changes on start/stop |
| Constructor chaining with `super` | `getBrand()`/`getYear()` return the values passed to each subclass; `ElectricCar` gets `"Electric"` from `Car` and brand/year from `Vehicle` |
| Abstract class | `Vehicle`, `startEngine()` and `stopEngine()` are abstract; `displayInfo()` is concrete; `brand`/`year` are protected |
| Driver–Vehicle relationships | Shared driver is the same object on two vehicles; a change to it is visible from both; composition constructor creates a driver; removing a driver is safe |
| Array processing | The array stores four different types; the loop runs without errors and skips `null`; `countVehiclesFor` counts correctly |
| Validation | Invalid year, doors, axles, capacity, battery, brand and license are all rejected |

The program exits with code 1 if any check fails.

---

## Repository Structure and Git Workflow

```
assignment2-vehicle-system/
├── src/
│   ├── Vehicle.java          # Abstract superclass
│   ├── Car.java              # Subclass of Vehicle
│   ├── ElectricCar.java      # Subclass of Car (bonus multi-level inheritance)
│   ├── Motorcycle.java       # Subclass of Vehicle
│   ├── Truck.java            # Subclass of Vehicle
│   ├── Driver.java           # Composition and aggregation with Vehicle
│   └── Main.java             # Driver program with the Vehicle[] array
├── test/
│   └── VehicleSystemTest.java
├── docs/
│   ├── screenshots/          # Program and test output
│   ├── uml-diagram.png       # UML class diagram (bonus)
│   └── uml-diagram.dot       # Graphviz source of the diagram
├── README.md
└── .gitignore
```

### Branch strategy

Work was done on feature branches and merged into `main` with merge commits, so the history shows each stage:

| Branch | Content |
|--------|---------|
| `main` | Working release, tagged `v1.0` |
| `feature/vehicle` | `Vehicle` superclass and the `Car`, `Motorcycle`, `Truck`, `ElectricCar` subclasses |
| `feature/driver` | `Driver` class, composition and aggregation |
| `feature/main` | `Main` program with the `Vehicle[]` array, and the test program |
| `feature/docs` | README, screenshots and UML diagram |

View the history with:

```bash
git log --oneline --graph --all
```
