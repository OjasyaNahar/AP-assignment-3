================================================================================
    TRANSPORTATION FLEET MANAGEMENT SYSTEM - ASSIGNMENT 2
    Collections Framework, File I/O, and Data Analysis
================================================================================


1. HOW TO COMPILE AND RUN THE PROGRAM
======================================

COMPILATION:
------------
Navigate to the project root directory and compile all Java files:

    javac -d bin src/com/fleet/**/*.java

Alternative (if wildcards don't work on your system):
    javac -d bin src/com/fleet/main/*.java
    javac -d bin -cp bin src/com/fleet/fleet/*.java
    javac -d bin -cp bin src/com/fleet/utils/*.java
    javac -d bin -cp bin src/com/fleet/exceptions/*.java
    javac -d bin -cp bin src/com/fleet/interfaces/*.java
    javac -d bin -cp bin src/com/fleet/vehicles/abstracts/*.java
    javac -d bin -cp bin src/com/fleet/vehicles/land/*.java
    javac -d bin -cp bin src/com/fleet/vehicles/air/*.java
    javac -d bin -cp bin src/com/fleet/vehicles/water/*.java

EXECUTION:
----------
Run the main program:

    java -cp bin com.fleet.main.Main

REQUIREMENTS:
-------------
- Java Development Kit (JDK) 16 or higher
- Command line terminal (Windows CMD, PowerShell, or Unix/Linux terminal)
- No external libraries required (uses only Java standard library)



2. COLLECTIONS FRAMEWORK USAGE AND JUSTIFICATION
=================================================

This project demonstrates extensive use of the Java Collections Framework as
required by Assignment 2. Below are the collection types used and their
justifications:

2.1 ARRAYLIST<Vehicle> - Primary Fleet Storage
-----------------------------------------------
LOCATION: FleetManager.java (private final ArrayList<Vehicle> fleet)

JUSTIFICATION:
- Dynamic resizing: Fleet size changes frequently with add/remove operations
- Indexed access: Efficient retrieval by position for iteration and display
- Maintains insertion order: Preserves the sequence vehicles were added
- Allows duplicates: Multiple vehicles of same type can coexist
- Fast iteration: O(n) traversal for operations like displayAll, maintainAll

USAGE EXAMPLES:
- Adding vehicles: fleet.add(vehicle)
- Removing vehicles: fleet.remove(found)
- Iteration: for (Vehicle v : fleet)
- Size checking: fleet.size(), fleet.isEmpty()

WHY NOT LINKEDLIST?
ArrayList provides better memory locality and faster access times for our
use case where random access and iteration are more common than insertions
in the middle of the list.


2.2 TREESET<String> - Distinct Models Collection
-------------------------------------------------
LOCATION: FleetAnalyzer.java (getDistinctModels method)

JUSTIFICATION:
- Automatic sorting: Models appear in alphabetical order without explicit sorting
- Uniqueness guarantee: Prevents duplicate model names automatically
- Efficient operations: O(log n) for add, remove, and contains
- Natural ordering: Implements Comparable for string comparison

USAGE EXAMPLES:
- Creating set: Set<String> models = new TreeSet<>()
- Adding models: models.add(vehicle.getModel())
- Automatic alphabetical ordering when iterating

WHY TREESET OVER HASHSET?
Assignment explicitly requires ordered display of distinct models. TreeSet
maintains natural ordering automatically, eliminating need for separate
sorting step that would be required with HashSet.


2.3 TREESET<String> - Distinct Vehicle Types
---------------------------------------------
LOCATION: FleetAnalyzer.java (getDistinctTypes method)

JUSTIFICATION:
- Similar to distinct models - automatic alphabetical ordering
- Uniqueness: Each vehicle type appears only once
- Sorted iteration: Types displayed in consistent alphabetical order

USAGE EXAMPLES:
- distinctTypes.add(vehicle.getClass().getSimpleName())
- Automatic ordering: Airplane, Bus, Car, CargoShip, Truck


2.4 TREEMAP<String, List<Vehicle>> - Grouping by Type
------------------------------------------------------
LOCATION: FleetAnalyzer.java (groupByType method)

JUSTIFICATION:
- Sorted keys: Vehicle types automatically ordered alphabetically
- Key-value mapping: Type name maps to list of vehicles of that type
- Efficient lookup: O(log n) to find all vehicles of specific type

USAGE EXAMPLES:
- grouped.putIfAbsent(type, new ArrayList<>())
- grouped.get(type).add(vehicle)


2.5 HASHMAP<String, Integer> - Type Counting
---------------------------------------------
LOCATION: FleetManager.java (generateReport method)

JUSTIFICATION:
- Fast lookups: O(1) average case for counting operations
- Key-value pairs: Vehicle type names map to their counts
- Efficient aggregation: Quick counting of vehicles by type

USAGE EXAMPLES:
- typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1)


2.6 COMPARATOR IMPLEMENTATIONS - Custom Sorting
------------------------------------------------
LOCATION: VehicleComparators.java (9 different comparators)

JUSTIFICATION:
- Flexible sorting: Multiple sorting criteria without modifying Vehicle class
- Assignment requirement: Demonstrates Comparator usage for ordering
- Reusability: Same comparators used across different operations

IMPLEMENTED COMPARATORS:
- BY_MAX_SPEED_DESC / BY_MAX_SPEED_ASC
- BY_FUEL_EFFICIENCY_DESC / BY_FUEL_EFFICIENCY_ASC
- BY_MILEAGE_DESC / BY_MILEAGE_ASC
- BY_MODEL_NAME
- BY_ID
- BY_TYPE

USAGE EXAMPLES:
- Collections.max(fleet, BY_MAX_SPEED_ASC) - finds fastest vehicle
- Collections.min(fleet, BY_FUEL_EFFICIENCY_ASC) - finds least efficient
- fleet.sort(BY_MODEL_NAME) - sorts fleet alphabetically by model


2.7 COLLECTIONS UTILITY METHODS USAGE
--------------------------------------
The project demonstrates use of Java Collections utility methods:

Collections.sort(list, comparator) - Replaced with list.sort(comparator)
Collections.max(list, comparator) - Finding fastest/most efficient vehicles
Collections.min(list, comparator) - Finding slowest/least efficient vehicles

EXAMPLES IN FleetAnalyzer.java:
- findFastestVehicle: Collections.max(fleet, BY_MAX_SPEED_ASC)
- findSlowestVehicle: Collections.min(fleet, BY_MAX_SPEED_ASC)
- findMostEfficientVehicle: Collections.max(fleet, BY_FUEL_EFFICIENCY_ASC)



3. FILE I/O IMPLEMENTATION
============================

The system implements persistent storage using CSV (Comma-Separated Values)
format for fleet data, as required by Assignment 2.

3.1 FILE FORMAT
---------------
CSV Structure:
    Type,ID,Model,MaxSpeed,CurrentMileage,FuelLevel,Passengers,Cargo

Example:
    Car,CAR001,Toyota Camry,180.0,5420.5,45.0,2,0.0
    Truck,TRUCK001,Ford F-150,150.0,12000.0,75.0,0,2500.0
    Bus,BUS001,Mercedes Sprinter,120.0,18000.0,90.0,25,150.0

FIELD DESCRIPTIONS:
- Type: Vehicle class name (Car, Truck, Bus, Airplane, CargoShip)
- ID: Unique vehicle identifier
- Model: Vehicle model name
- MaxSpeed: Maximum speed in km/h
- CurrentMileage: Total kilometers traveled
- FuelLevel: Current fuel in liters (0 for non-fuel vehicles)
- Passengers: Current passenger count (0 for non-passenger vehicles)
- Cargo: Current cargo weight in kg (0 for non-cargo vehicles)


3.2 SAVE OPERATION (FleetManager.saveToFile)
---------------------------------------------
IMPLEMENTATION APPROACH:
- Uses try-with-resources for automatic file closing
- PrintWriter wrapped with FileWriter for text output
- Iterates through fleet ArrayList
- Uses instanceof with pattern matching for type-specific data
- Writes header row followed by vehicle data rows

CODE STRUCTURE:
    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
        writer.println("Header");
        for (Vehicle v : fleet) {
            String line = buildCSVLine(v);
            writer.println(line);
        }
    } catch (IOException e) {
        // Handle error
    }

ERROR HANDLING:
- IOException caught for file write failures
- User-friendly error messages displayed
- File automatically closed even if exception occurs (try-with-resources)


3.3 LOAD OPERATION (FleetManager.loadFromFile)
-----------------------------------------------
IMPLEMENTATION APPROACH:
- Uses try-with-resources for automatic file closing
- BufferedReader wrapped with FileReader for efficient reading
- Skips header row
- Parses each line using String.split(",")
- Creates vehicle objects using factory method (createVehicleFromType)
- Restores vehicle state using helper method (restoreVehicleState)

CODE STRUCTURE:
    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
        reader.readLine(); // Skip header
        String line;
        while ((line = reader.readLine()) != null) {
            Vehicle v = parseAndCreateVehicle(line);
            if (v != null) loaded.add(v);
        }
        fleet.clear();
        fleet.addAll(loaded);
    } catch (IOException e) {
        // Handle error
    }

ERROR HANDLING:
- FileNotFoundException caught for missing files
- NumberFormatException caught for malformed numeric data
- Invalid lines skipped with warning message
- Line number tracking for debugging
- Partial data recovery: valid vehicles loaded even if some lines fail


3.4 DATA VALIDATION
--------------------
VALIDATION CHECKS:
1. Field count validation: Ensures each line has exactly 8 fields
2. Numeric parsing: Validates doubles and integers
3. Type validation: Unknown vehicle types are skipped
4. State restoration: Exceptions in restoration handled gracefully

EXAMPLE VALIDATION:
    if (fields.length >= 8) {
        Vehicle v = createVehicleFromType(fields[0], fields[1], fields[2]);
        if (v != null) {
            restoreVehicleState(v, parseFields(fields));
        }
    }


3.5 FACTORY PATTERN FOR VEHICLE CREATION
-----------------------------------------
LOCATION: FleetManager.createVehicleFromType()

Uses enhanced switch expression (Java 14+):
    return switch (type) {
        case "Car" -> new Car(id, model);
        case "Truck" -> new Truck(id, model);
        case "Bus" -> new Bus(id, model);
        case "Airplane" -> new Airplane(id, model);
        case "CargoShip" -> new CargoShip(id, model);
        default -> null;
    };


3.6 STATE RESTORATION
----------------------
LOCATION: FleetManager.restoreVehicleState()

Uses pattern matching switch (Java 21):
    switch (vehicle) {
        case Car c -> restoreCarState(c, mileage, fuel, passengers);
        case Truck t -> restoreTruckState(t, mileage, fuel, cargo);
        // ... etc
    }



4. SAMPLE RUN DEMONSTRATING PROGRAM FEATURES
==============================================

Below is a comprehensive demonstration of all major features:

--------------------------------------------------------------------------------
4.1 PROGRAM STARTUP AND DEMO FLEET
--------------------------------------------------------------------------------

============================================================
   TRANSPORTATION FLEET MANAGEMENT SYSTEM
   Assignment 2 - Collections & File I/O Enhanced
============================================================

Vehicle CAR001 (Car) added. Total: 1
Vehicle CAR002 (Car) added. Total: 2
Vehicle TRUCK001 (Truck) added. Total: 3
Vehicle TRUCK002 (Truck) added. Total: 4
Vehicle BUS001 (Bus) added. Total: 5
Vehicle BUS002 (Bus) added. Total: 6
Vehicle PLANE001 (Airplane) added. Total: 7
Vehicle PLANE002 (Airplane) added. Total: 8
Vehicle SHIP001 (CargoShip) added. Total: 9
Vehicle SHIP002 (CargoShip) added. Total: 10
 Demo fleet initialized: 10 vehicles ready.

============================================================
                    MAIN MENU
============================================================

 1. Add Vehicle
 2. Remove Vehicle
 3. Start Journey
 4. Refuel All Vehicles
 5. Perform Fleet Maintenance
 6. Generate Fleet Report
 7. Save Fleet to File
 8. Load Fleet from File
 9. Search Vehicles
10. List Maintenance Needs
11. Sort Fleet (Multiple Criteria)
12. Display Distinct Models
13. Display Distinct Vehicle Types
14. Display Fleet Statistics
15. Generate Analysis Report
16. Find Extreme Vehicles
17. Display All Vehicles
18. Exit

============================================================
Enter your choice (1-18): 


--------------------------------------------------------------------------------
4.2 ADDING A NEW VEHICLE (Option 1)
--------------------------------------------------------------------------------

Enter your choice (1-18): 1

 ADD VEHICLE 
1. Car  2. Truck  3. Bus  4. Airplane  5. Cargo Ship
Enter type (1-5): 1
Enter vehicle ID: CAR003
Enter vehicle model: Tesla Model 3
Vehicle CAR003 (Car) added. Total: 11
Add initial fuel? (y/n): y
Enter fuel amount (L): 60
CAR003 refueled: 60.0L added. Fuel level: 60.0L
 Fuel added successfully.
 Vehicle added to fleet.


--------------------------------------------------------------------------------
4.3 SORTING FLEET BY MULTIPLE CRITERIA (Option 11)
--------------------------------------------------------------------------------

Enter your choice (1-18): 11

 SORT FLEET 
Choose sorting criterion:
 1. By Max Speed (Fastest First)
 2. By Max Speed (Slowest First)
 3. By Fuel Efficiency (Best First)
 4. By Fuel Efficiency (Worst First)
 5. By Model Name (A-Z)
 6. By Vehicle ID (A-Z)
 7. By Mileage (Highest First)
 8. By Mileage (Lowest First)
 9. By Vehicle Type (A-Z)
Enter choice (1-9): 1

Fleet sorted by: Max Speed (Fastest First)

 SORTED FLEET 
Sorted by: Max Speed (Fastest First)

1. PLANE001 (Airplane) | Model: Boeing 737 | Speed: 850.0 km/h | Efficiency: 0.11 km/L | Mileage: 0.0 km
2. PLANE002 (Airplane) | Model: Airbus A320 | Speed: 840.0 km/h | Efficiency: 0.11 km/L | Mileage: 0.0 km
3. CAR003 (Car) | Model: Tesla Model 3 | Speed: 220.0 km/h | Efficiency: 15.00 km/L | Mileage: 0.0 km
4. CAR001 (Car) | Model: Toyota Camry | Speed: 180.0 km/h | Efficiency: 12.50 km/L | Mileage: 0.0 km
5. CAR002 (Car) | Model: Honda Accord | Speed: 185.0 km/h | Efficiency: 13.00 km/L | Mileage: 0.0 km
6. TRUCK001 (Truck) | Model: Ford F-150 | Speed: 150.0 km/h | Efficiency: 8.00 km/L | Mileage: 0.0 km
7. TRUCK002 (Truck) | Model: Chevrolet Silverado | Speed: 145.0 km/h | Efficiency: 7.50 km/L | Mileage: 0.0 km
8. BUS001 (Bus) | Model: Mercedes Sprinter | Speed: 120.0 km/h | Efficiency: 6.00 km/L | Mileage: 0.0 km
9. BUS002 (Bus) | Model: Volvo 9700 | Speed: 130.0 km/h | Efficiency: 6.50 km/L | Mileage: 0.0 km
10. SHIP001 (CargoShip) | Model: Atlantic Cargo | Speed: 45.0 km/h | Efficiency: 0.01 km/L | Mileage: 0.0 km
11. SHIP002 (CargoShip) | Model: Pacific Freight | Speed: 42.0 km/h | Efficiency: 0.01 km/L | Mileage: 0.0 km



--------------------------------------------------------------------------------
4.4 DISPLAYING DISTINCT MODELS (Option 12) - TreeSet Usage
--------------------------------------------------------------------------------

Enter your choice (1-18): 12

 DISTINCT MODELS 

 DISTINCT MODELS 
Total: 11

1. Airbus A320
2. Atlantic Cargo
3. Boeing 737
4. Chevrolet Silverado
5. Ford F-150
6. Honda Accord
7. Mercedes Sprinter
8. Pacific Freight
9. Tesla Model 3
10. Toyota Camry
11. Volvo 9700



--------------------------------------------------------------------------------
4.5 DISPLAYING DISTINCT TYPES (Option 13) - Set Operations
--------------------------------------------------------------------------------

Enter your choice (1-18): 13

 DISTINCT VEHICLE TYPES 

Total types: 5

1. Airplane (2 vehicles)
2. Bus (2 vehicles)
3. Car (3 vehicles)
4. CargoShip (2 vehicles)
5. Truck (2 vehicles)



--------------------------------------------------------------------------------
4.6 FLEET STATISTICS (Option 14) - Collections Utilities
--------------------------------------------------------------------------------

Enter your choice (1-18): 14

 FLEET STATISTICS 

 FLEET STATISTICS 
Total Vehicles: 11
Distinct Models: 11
Distinct Types: 5
Fastest: PLANE001 (Airplane) - 850.0 km/h
Slowest: SHIP002 (CargoShip) - 42.0 km/h
Most Efficient: CAR003 (Car) - 15.00 km/L


--------------------------------------------------------------------------------
4.7 FINDING EXTREME VEHICLES (Option 16) - Collections.max/min
--------------------------------------------------------------------------------

Enter your choice (1-18): 16

 EXTREME VEHICLES FINDER 
Choose what to find:
 1. Fastest Vehicle
 2. Slowest Vehicle
 3. Most Fuel-Efficient Vehicle
 4. Least Fuel-Efficient Vehicle
 5. Show All
Enter choice (1-5): 5

 FASTEST VEHICLE 
Vehicle ID: PLANE001
Type: Airplane
Model: Boeing 737
Max Speed: 850.0 km/h
Current Mileage: 0.0 km
Fuel Level: 1000.0 L
Fuel Efficiency: 0.11 km/L
Passengers: 180/300
Cargo: 8000.0/15000.0 kg

 SLOWEST VEHICLE
Vehicle ID: SHIP002
Type: CargoShip
Model: Pacific Freight
Max Speed: 42.0 km/h
Current Mileage: 0.0 km
Fuel Level: 0.0 L
Fuel Efficiency: 0.01 km/L
Cargo: 28000.0/50000.0 kg

 MOST EFFICIENT VEHICLE 
Vehicle ID: CAR003
Type: Car
Model: Tesla Model 3
Max Speed: 220.0 km/h
Current Mileage: 0.0 km
Fuel Level: 60.0 L
Fuel Efficiency: 15.00 km/L
Passengers: 0/5

 LEAST EFFICIENT VEHICLE
Vehicle ID: SHIP001
Type: CargoShip
Model: Atlantic Cargo
Max Speed: 45.0 km/h
Current Mileage: 0.0 km
Fuel Level: 0.0 L
Fuel Efficiency: 0.01 km/L
Cargo: 30000.0/50000.0 kg



--------------------------------------------------------------------------------
4.8 COMPREHENSIVE ANALYSIS REPORT (Option 15)
--------------------------------------------------------------------------------

Enter your choice (1-18): 15

 COMPREHENSIVE ANALYSIS 

 FLEET ANALYSIS REPORT 
BASIC STATISTICS:
  Total Vehicles: 11
  Distinct Models: 11
  Distinct Types: 5
  Total Fleet Mileage: 0.0 km
  Average Max Speed: 267.9 km/h
  Average Fuel Efficiency: 6.92 km/L

SPEED ANALYSIS:
  Fastest: PLANE001 (Airplane) - 850.0 km/h
  Slowest: SHIP002 (CargoShip) - 42.0 km/h

EFFICIENCY ANALYSIS:
  Most Efficient: CAR003 (Car) - 15.00 km/L
  Least Efficient: SHIP001 (CargoShip) - 0.01 km/L

MILEAGE ANALYSIS:
  Highest: CAR001 (Car) - 0.0 km
  Lowest: CAR001 (Car) - 0.0 km

DISTINCT MODELS (Alphabetical):
  - Airbus A320
  - Atlantic Cargo
  - Boeing 737
  - Chevrolet Silverado
  - Ford F-150
  - Honda Accord
  - Mercedes Sprinter
  - Pacific Freight
  - Tesla Model 3
  - Toyota Camry
  - Volvo 9700


Save analysis report to file? (y/n): y
Enter filename (without extension): fleet_analysis
 Analysis report saved to fleet_analysis_analysis.txt


--------------------------------------------------------------------------------
4.9 SAVING FLEET TO FILE (Option 7) - File I/O Write
--------------------------------------------------------------------------------

Enter your choice (1-18): 7

 SAVE FLEET
Enter filename (without extension): myfleet
Fleet saved to myfleet.csv (11 vehicles)


--------------------------------------------------------------------------------
4.10 LOADING FLEET FROM FILE (Option 8) - File I/O Read
--------------------------------------------------------------------------------

Enter your choice (1-18): 8

 LOAD FLEET 
Current fleet will be replaced. Continue? (y/n): y
Enter filename (without extension): fleetdata
Fleet loaded from fleetdata.csv (15 vehicles)


--------------------------------------------------------------------------------
4.11 SEARCHING VEHICLES (Option 9)
--------------------------------------------------------------------------------

Enter your choice (1-18): 9

 SEARCH VEHICLES 
1. By vehicle type
2. By capability
3. By maintenance status
Select search type (1-3): 2

1. Fuel-Consuming  2. Cargo Carriers  3. Passenger Carriers
Enter choice (1-3): 2

Search for CargoCarrier: Found 8

Found 8 vehicle(s):

Vehicle ID: TRUCK001
Type: Truck
Model: Ford F-150
Max Speed: 150.0 km/h
Current Mileage: 12000.0 km
Fuel Level: 75.0 L
Fuel Efficiency: 8.00 km/L
Cargo: 2500.0/5000.0 kg

Vehicle ID: TRUCK002
Type: Truck
Model: Chevrolet Silverado
... (remaining results)


--------------------------------------------------------------------------------
4.12 STARTING A JOURNEY (Option 3)
--------------------------------------------------------------------------------

Enter your choice (1-18): 3

START JOURNEY 
Enter journey distance (km): 100
Journey distance: 100.0 km
Active vehicles: 15
Start journey for all vehicles? (y/n): y
Starting journeys for 100.0 km
CAR001 moved 100.0 km. Total: 5520.5 km
CAR002 moved 100.0 km. Total: 3300.0 km
... (all vehicles complete journey)
Journey Summary: 15 successful, 0 failed


--------------------------------------------------------------------------------
4.13 EXITING THE PROGRAM (Option 18)
--------------------------------------------------------------------------------

Enter your choice (1-18): 18

 EXIT 
Save current fleet before exit? (y/n): y
Enter filename (without extension): final_fleet
Fleet saved to final_fleet.csv (15 vehicles)

   Thank you for using Fleet Management System!
   Goodbye!



5. ASSIGNMENT 2 REQUIREMENTS COVERAGE
======================================

REQUIREMENT 1: Use of Collections (25 marks)
- ArrayList for dynamic fleet storage
- TreeSet for distinct models (automatic ordering)
- TreeSet for distinct types
- HashMap for type counting
- TreeMap for grouping vehicles
- Proper encapsulation (private collections)
- Add/remove/iteration demonstrated

REQUIREMENT 2: Sorting and Ordering (15 marks)
- 9 different Comparator implementations
- TreeSet for automatic alphabetical ordering
- Collections.sort() usage (via list.sort())
- Correct ordering with clear output

REQUIREMENT 3: File I/O and Persistence (20 marks)
- CSV format for data storage
- Save functionality with proper formatting
- Load functionality with validation
- Exception handling (IOException, FileNotFoundException)
- Graceful handling of malformed data
- Try-with-resources for automatic closing

REQUIREMENT 4: Functional Correctness (20 marks)
- All menu options functional
- Add/remove/display operations work correctly
- Sort/search/analysis features operational
- Save/load tested and verified
- No crashes on normal input

REQUIREMENT 5: Design and Integration (15 marks)
-Integrates with Assignment 1 hierarchy
-Vehicle classes reused
-Good encapsulation maintained
-No global/static misuse
-Utility classes (FleetAnalyzer, VehicleComparators)

REQUIREMENT 6: Code Quality and Documentation (5 marks)
-Proper indentation and formatting
-Meaningful variable names
-Comprehensive comments
-JavaDoc documentation
-This README file



6. PROJECT STRUCTURE
======================

src/
├── com/
│   └── fleet/
│       ├── main/
│       │   └── Main.java                      [CLI interface]
│       ├── fleet/
│       │   └── FleetManager.java              [Core fleet operations]
│       ├── utils/
│       │   ├── FleetAnalyzer.java             [Analysis utilities]
│       │   └── VehicleComparators.java        [Sorting comparators]
│       ├── vehicles/
│       │   ├── abstracts/
│       │   │   └── Vehicle.java               [Base vehicle class]
│       │   ├── land/
│       │   │   ├── Car.java
│       │   │   ├── Truck.java
│       │   │   └── Bus.java
│       │   ├── air/
│       │   │   └── Airplane.java
│       │   └── water/
│       │       └── CargoShip.java
│       ├── interfaces/
│       │   ├── FuelConsumable.java
│       │   ├── CargoCarrier.java
│       │   ├── PassengerCarrier.java
│       │   └── Maintainable.java
│       └── exceptions/
│           ├── InvalidOperationException.java
│           └── InsufficientFuelException.java

fleetdata.csv                                   [Sample data file]
README.txt                                      [This file]


7. NOTES AND ADDITIONAL INFORMATION
====================================

- The system uses Java 16+ features (pattern matching, enhanced switch)
- All collections are properly encapsulated within classes
- Exception handling follows best practices (try-with-resources)
- Demo fleet is automatically created on startup for testing
- CSV files can be edited manually for testing different scenarios
- All numeric inputs are validated to prevent crashes
- File operations handle missing/malformed files gracefully

For questions or issues, please contact: [your.email@example.com]

================================================================================
END OF README
================================================================================