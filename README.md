# 🚗 Smart Parking Lot Management System

A Java-based multi-level parking lot management application demonstrating core Object-Oriented Programming (OOP) principles, the **Strategy Design Pattern**, **Java DateTime API**, and **JDBC with PostgreSQL**.

---

## 🏗️ Architecture & Project Structure

```
smart-parking/
├── pom.xml                                  ← Maven dependencies (PostgreSQL JDBC driver)
├── schema.sql                               ← Database DDL and initial slot seeding
├── README.md                                ← Setup and manual testing guide
└── src/main/java/com/smartparking/
    ├── model/
    │   ├── Vehicle.java                     ← Abstract base class
    │   ├── Bike.java                        ← Vehicle subclass (Bike)
    │   ├── Car.java                         ← Vehicle subclass (Car)
    │   ├── Truck.java                       ← Vehicle subclass (Truck)
    │   ├── ParkingRecord.java               ← DTO for parking sessions
    │   ├── VehicleType.java                 ← Enum (BIKE, CAR, TRUCK)
    │   └── SlotStatus.java                  ← Enum (EMPTY, OCCUPIED)
    ├── strategy/
    │   ├── FeeStrategy.java                 ← Strategy interface
    │   ├── BikeFeeStrategy.java             ← Bike rate: 30m free, then Rs 10/hr
    │   ├── CarFeeStrategy.java              ← Car rate: 30m free, then Rs 20/hr
    │   └── TruckFeeStrategy.java            ← Truck rate: 30m free, then Rs 40/hr
    ├── exception/
    │   └── ParkingFullException.java        ← Custom exception for full slots
    ├── db/
    │   └── DBConnection.java                ← JDBC Connection factory
    ├── dao/
    │   └── ParkingDAO.java                  ← Data Access Object (PreparedStatement & CRUD)
    ├── service/
    │   └── ParkingService.java              ← Core business logic
    └── Main.java                            ← Interactive CLI Menu
```

---

## 🛠️ Requirements

- **Java JDK 17** or higher
- **Apache Maven 3.8+**
- **PostgreSQL 12+**

---

## 🐘 Step 1: PostgreSQL Setup

### 1. Start PostgreSQL Server
Ensure your PostgreSQL service is running on your machine (default port: `5432`).

### 2. Create Database
Open your terminal / command prompt or `pgAdmin` and execute:

```sql
CREATE DATABASE smart_parking;
```

If using `psql` shell:
```bash
psql -U postgres
# Password: enter your postgres user password
CREATE DATABASE smart_parking;
\q
```

### 3. Apply SQL Schema
Run the provided `schema.sql` script to create tables (`parking_slots`, `parking_records`) and insert initial slot data:

**Command line:**
```bash
psql -U postgres -d smart_parking -f schema.sql
```

**pgAdmin / GUI:**
- Open `smart_parking` database in pgAdmin.
- Open **Query Tool**.
- Copy and paste the contents of [schema.sql](file:///c:/Users/bhask/Desktop/smart-parking/schema.sql) and press **Run (F5)**.

---

## 🔑 Step 2: Configure Database Credentials

The default connection details in [DBConnection.java](file:///c:/Users/bhask/Desktop/smart-parking/src/main/java/com/smartparking/db/DBConnection.java) are:
- **URL**: `jdbc:postgresql://localhost:5432/smart_parking`
- **User**: `postgres`
- **Password**: `postgres`

### Option A: Edit Code (Quickest)
If your PostgreSQL password is non-default, update lines 8–10 in `src/main/java/com/smartparking/db/DBConnection.java`:
```java
private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/smart_parking";
private static final String DEFAULT_USER = "postgres";
private static final String DEFAULT_PASSWORD = "YOUR_POSTGRES_PASSWORD";
```

### Option B: Set Environment Variables
Or pass custom credentials without modifying code:
```bash
# Windows PowerShell
$env:DB_URL="jdbc:postgresql://localhost:5432/smart_parking"
$env:DB_USER="postgres"
$env:DB_PASSWORD="your_password"

# Linux / Mac
export DB_URL="jdbc:postgresql://localhost:5432/smart_parking"
export DB_USER="postgres"
export DB_PASSWORD="your_password"
```

---

## ⚙️ Step 3: Build the Application

Navigate to the project root directory (`c:\Users\bhask\Desktop\smart-parking`) and run Maven compile:

```bash
mvn clean compile
```

---

## 🚀 Step 4: Run the Application

Execute the application via Maven:

```bash
mvn exec:java
```

---

## 🧪 Step 5: Manual Testing Guide

Follow these manual testing scenarios in the CLI menu:

### Scenario 1: Park Vehicles
1. Choose Option `1` (**Park Vehicle**).
2. Select `1` for **Bike**, enter number `MH-12-BK-1111`.
3. Choose `N` (use current entry time).
4. **Expected Result**: System assigns slot `B-101`.
5. Choose Option `3` (**View Parking Slot Statuses**).
6. **Expected Result**: `B-101` shows status `OCCUPIED`.

### Scenario 2: Test Fee Strategy & Vehicle Exit
1. Choose Option `1` (**Park Vehicle**).
2. Select `2` for **Car**, enter number `KA-01-CR-9999`.
3. Choose `y` to simulate past entry time, enter `2` (entered 2 hours ago).
4. **Expected Result**: Assigned slot `C-201`.
5. Choose Option `2` (**Exit Vehicle & Calculate Fee**).
6. Enter `KA-01-CR-9999`.
7. **Expected Receipt**:
   - Total Duration: ~120 minutes (2 hours).
   - Rate: First 30 min free + 2 hours @ Rs. 20/hr = **Rs. 40.00**.
   - Slot `C-201` is released back to `EMPTY`.

### Scenario 3: Test `ParkingFullException`
1. Park a Bike in slot 1 (`MH-01-BK-0001` -> gets `B-101`).
2. Park a second Bike (`MH-01-BK-0002` -> gets `B-102`).
3. Attempt to park a third Bike (`MH-01-BK-0003`).
4. **Expected Result**: `[PARKING FULL] No slots available for vehicle type: BIKE`.

### Scenario 4: Verify Database Persistence
Open `psql` or `pgAdmin` and check logged records:

```sql
SELECT * FROM parking_slots;
SELECT * FROM parking_records;
```

---

## 💡 Key Design Highlights & Interview Q&A

| Question | Answer |
|---|---|
| **Why use an abstract class for `Vehicle`?** | `Vehicle` encapsulates common state (`vehicleNumber`, `entryTime`) while enforcing contract method `getFeeStrategy()` implemented by specific subclasses (`Bike`, `Car`, `Truck`). |
| **Why use the Strategy Pattern for fee calculation?** | Keeps fee calculation logic extensible and decoupled from model classes, adhering to the Open/Closed Principle. New vehicle types or pricing rules can be added without modifying existing logic. |
| **Why `PreparedStatement` over `Statement`?** | Prevents SQL Injection attacks and provides performance gains via query execution plan caching. |
| **What is try-with-resources?** | Automatically closes resources (`Connection`, `PreparedStatement`, `ResultSet`) upon exiting the try block to prevent memory and connection leaks. |
| **How does `Duration.between()` work?** | Calculates exact time elapsed between entry `LocalDateTime` and exit `LocalDateTime`, from which `.toMinutes()` is extracted. |
