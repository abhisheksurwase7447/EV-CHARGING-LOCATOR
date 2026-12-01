# Testing Report — EV Charger Locator

## 1. Test Environment
- **OS:** Windows 11
- **Build Tool:** Apache Maven (`pom.xml` configured for Java 17 + JavaFX 21.0.2 + Firebase Admin 9.2.0 + JUnit 5.10.2)
- **Test Execution Status:** `mvn test` could not be executed in this environment because `mvn` is not installed/on PATH.

## 2. Automated Unit Tests Written (`EvLocatorTest.java`)
| Test Case | Module | Expected Result | Status |
| :--- | :--- | :--- | :--- |
| `testCoulombCountingSoc` | `SocCalculator` | Decreases SOC from 80% after 20s at 0.17A | Written (Pending `mvn test`) |
| `testDistanceAndPriorityEligibility` | `SocCalculator` | Haversine distance = 0.0 km; priority booking when `SOC < 30%` and `distance <= 5 km` | Written (Pending `mvn test`) |
| `testAuthenticationAndRegistration` | `DataService` | Registers new user, rejects duplicate, validates password hash | Written (Pending `mvn test`) |
| `testBookingConstraintsAndPayment` | `DataService` | Books slot, enforces 1 active slot per user, marks booking PAID & COMPLETED | Written (Pending `mvn test`) |

## 3. Known Limitations
- **Maven/JDK:** Install JDK 17+ and Apache Maven, then run `mvn test` and `mvn javafx:run` to verify locally.
- **Firebase Credentials:** Place your `ev-locator.json` service account key in `src/main/resources/` to enable live Firestore sync; otherwise, `DataService` runs with local JSON persistence in `./data/`.
- **Hardware:** Physical Arduino Uno / OLED / GPS hardware is simulated in software via `BookingAndSocView`.
