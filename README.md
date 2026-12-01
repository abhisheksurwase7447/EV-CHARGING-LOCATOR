# EV Charger Locator

**EV Charging Station Locator with Slot Booking System & SOC Monitoring**  
BE Final-Year Project (Information Technology) — KJEI's Trinity Academy of Engineering, Pune (SPPU, 2024–2025)

## Overview
EV Charger Locator helps Electric Vehicle (EV) drivers monitor their battery State of Charge (SOC), locate nearby charging stations on an interactive map, and pre-book charging slots on a first-come, first-served (FCFS) basis.

## Features & Modules
- **Authentication & Role-Based Access:** Sign Up, Login, and Logout for `EV_USER`, `OPERATOR`, and `ADMIN` roles.
- **User Dashboard:** Navigation to Home, Nearby Points, Add-New Station, SOC & Bookings, and Admin Panel.
- **EV Station Registration:** Register charging stations with address, city, GPS/Google Map coordinates, company, charger model, voltage, phone, and email.
- **Nearby Station Locator & Map:** Lists stations sorted by Haversine distance from user GPS coordinates with embedded Google Maps (`WebView`) navigation.
- **Slot Booking & Payment:** FCFS slot booking enforcing one active slot per user and station capacity limits, plus cancellation, payment, and booking history.
- **SOC Monitoring (Coulomb Counting):** Simulates battery discharge using the Coulomb Counting method and flags low SOC (`< 30%`).
- **Admin & Operator Panel:** Monitor station online/offline status (Boot Notification) and view all bookings/payments.

## Technology Stack
- **Language:** Java 17
- **UI Framework:** JavaFX 21 (`javafx-controls`, `javafx-fxml`, `javafx-web`)
- **Database:** Firebase Firestore (`firebase-admin`) with local JSON persistence fallback (`gson`)
- **Build & Test:** Apache Maven, JUnit 5

## Installation & How to Run
1. Install **JDK 17+** and **Apache Maven**.
2. *(Optional)* Place your Firebase service account key at `src/main/resources/ev-locator.json` (excluded from Git via `.gitignore`). Without it, the app uses local JSON storage in `./data/`.
3. Run unit tests:
   ```bash
   mvn test
   ```
4. Run the application:
   ```bash
   mvn javafx:run
   ```
5. **Demo Credentials:**
   - EV User: `rohan` / `12345`
   - Station Operator: `operator` / `operator123`
   - Admin: `admin` / `admin123`
