# PROJECT_ANALYSIS.md — EV Charger Locator

## 1. Final Understanding of the Project
**Project Title:** EV Charger Locator (EV Charging Station Locator with Slot Booking System)  
**Institution:** KJEI's Trinity Academy of Engineering, Pune (Department of Information Technology, SPPU, 2024–2025)  
**Authors:** Rohan Doltade, Alfarha Shaikh, Harsh Sonar, Abhishek Surwase  
**Guide:** Mrs. Sumaira Shaikh  

The **EV Charger Locator** is a desktop/web-integrated application designed to help Electric Vehicle (EV) drivers:
1. Locate nearby EV charging stations using GPS/map coordinates.
2. Register new EV charging stations into the system.
3. Monitor EV battery State of Charge (SOC) and pre-book charging slots in real time to reduce waiting times and range anxiety.
4. Provide role-based access for **EV Users**, **EV Station Operators**, and **Admins**.

---

## 2. Technology Stack Extracted from Documents
| Layer | Technology / Tool | Source Reference |
| :--- | :--- | :--- |
| **Language** | Java (Maven project) | PPT Slide 11, Report Sec 4.1, Sec 6.2, Fig 6.1 |
| **Desktop UI** | JavaFX (MVC Architecture) | Report Sec 6.3, Fig 9.1–9.5 |
| **Cloud Database** | Firebase Firestore (`DataService.java` with `ev-locator.json`) | PPT Slide 11, Report Sec 4.1, Sec 6.2, Fig 6.1–6.2 |
| **Web / Local DB (Secondary)** | WAMP (Windows, Apache, MySQL, PHP) & HTML/CSS | PPT Slide 11, Report Sec 6.1, Sec 8.2.2, Sec 8.9 |
| **Maps** | Google Maps (embedded WebView / coordinate links) | Report Fig 9.5, PPT Slide 21 |
| **Hardware (Simulated/Optional)** | Arduino Uno, OLED Display, GPS Module, CAN Bus (Coulomb Counting SOC) | Report Sec 1.3, Sec 8.9, Sec 9.1 |
| **Design & Testing** | Figma, Postman, VS Code | PPT Slide 11, Report Sec 4.1, Sec 8.2.2 |

---

## 3. Complete Feature List & Traceability Table

| Feature Name | Source Document | Page / Slide / Section | Module | Implementation Status |
| :--- | :--- | :--- | :--- | :--- |
| User Sign Up | Report & PPT | Report Fig 9.1 / PPT Slide 19 | Authentication | Planned (Phase 4) |
| User Login & Validation | Report & PPT | Report Sec 5.3, Fig 9.2 / PPT Slide 15, 19 | Authentication | Planned (Phase 4) |
| User Logout | Report & PPT | Report Sec 5.2.1, 5.3 / PPT Slide 15, 16 | Authentication | Planned (Phase 4) |
| User Dashboard (Home) | Report & PPT | Report Fig 9.3 / PPT Slide 20 | Dashboard / Navigation | Planned (Phase 4) |
| Nearby Charging Stations & Map | Report & PPT | Report Fig 9.5 / PPT Slide 21 | Station Locator | Planned (Phase 4) |
| EV / Station Registration (`ADD-NEW`) | Report & PPT | Report Fig 9.4 / PPT Slide 20, 21 | Station Management | Planned (Phase 4) |
| Real-time Slot Booking & Cancellation | Report & PPT | Report Sec 6.1, 9.1 / PPT Slide 12–16 | Slot Booking | Planned (Phase 4) |
| Mathematical Booking Constraints (`SOC < 30%`, `Distance <= 5 km`, 1 slot/user) | PPT | PPT Slide 12–14 | Slot Booking | Planned (Phase 4) |
| SOC Monitoring (Coulomb Counting) | Report & PPT | Report Sec 1.3, 9.1 / PPT Slide 6, 8 | SOC Monitor | Planned (Phase 4) |
| Payment Processing | Report & PPT | Report Sec 5.2.1, 5.3 / PPT Slide 16 | Payment | Planned (Phase 4) |
| Admin Dashboard (Monitoring & Boot Notification) | Report | Report Sec 5.3, 8.9, 9.1 | Admin Module | Planned (Phase 4) |
| Contact Page | Report & PPT | Report Fig 9.3 / PPT Slide 20 | Dashboard / Navigation | Planned (Phase 4) |

---

## 4. Module-Wise Breakdown
1. **Authentication Module (`auth`)**: Sign up, login with retry/validation, role-based routing (EV User, Station Operator, Admin), logout.
2. **Database Service Module (`firebaseConfig`)**: `DataService.java` initializing Firebase Firestore using service account credentials (`ev-locator.json`).
3. **Dashboard & Navigation Module (`dashboard`)**: Home screen with navigation bar (`HOME`, `NEARBY POINTS`, `ADD-NEW`, `CONTACT`) and `GO-TO-MAP` action.
4. **Station Registration Module (`registration`)**: Form to register a charging station (`Name`, `Address`, `City`, `Google Map Link`, `Company Name`, `Charger Model`, `Charging Voltage`, `Phone Number`, `Email ID`).
5. **Nearby Station Locator Module (`locator`)**: Fetches stations from Firestore `locations` collection, displays cards with `Get to Location` button, and renders Google Maps.
6. **Slot Booking & Payment Module (`booking`)**: Enforces mathematical model constraints (availability, `SOC < 30%`, `Distance <= 5 km`, one slot per user, station capacity), booking history, cancellation, and payment tracking.
7. **SOC Monitoring Module (`soc`)**: Coulomb Counting SOC calculation/simulation (`SOC` percentage display).
8. **Admin Module (`admin`)**: View system-wide bookings, manage slot status (`available`/`occupied`), and monitor station boot notifications.

---

## 5. Database Structure (Firebase Firestore)
- **`users` collection**:
  - `username` (String)
  - `password` (String)
  - `role` (String: `EV_USER` | `STATION_OPERATOR` | `ADMIN`)
  - `soc` (Number, %)
- **`locations` collection** (Charging Stations, as seen in Fig 6.2):
  - `Name` (String)
  - `Phn num` (String)
  - `Vehicle model` / `chargerModel` (String)
  - `address` (String)
  - `chargingType` / `chargingVoltage` (String)
  - `city` (String)
  - `companyName` (String)
  - `email` (String)
  - `gmaplink` (String, coordinates)
  - `maxSlots` (Number)
- **`bookings` collection**:
  - `bookingId`, `userId`, `stationId`, `slotTime`, `status` (`booked` | `completed` | `cancelled`), `amount`, `timestamp`

---

## 6. System Architecture (MVC)
- **View:** JavaFX FXML / programmatic JavaFX views matching Figures 9.1–9.5.
- **Controller:** JavaFX controllers handling user events, input validation, and navigation.
- **Model / Service:** `DataService.java` + model classes (`User`, `ChargingStation`, `Booking`) communicating with Firebase Firestore.

---

## 7. Planned Project Folder Structure
```text
ev-charger-locator/
├── pom.xml
├── README.md
├── PROJECT_ANALYSIS.md
├── TESTING_REPORT.md
├── .gitignore
├── src/
│   ├── main/
│   │   ├── java/com/evlocator/
│   │   │   ├── Main.java
│   │   │   ├── firebaseConfig/
│   │   │   │   └── DataService.java
│   │   │   ├── model/
│   │   │   ├── controller/
│   │   │   └── view/
│   │   └── resources/
│   │       ├── ev-locator.example.json
│   │       └── images/
│   └── test/
└── docs/
```

---

## 8. Contradictions & Missing Information Identified
1. **Report Copy-Paste Artifact:** Report Section 1.4 (pp. 3–4) and Section 4.3 (p. 16) contain unrelated text about an "IoT HVAC control system". This is excluded from the EV Charger Locator implementation.
2. **Firebase vs. WAMP:** Screenshots and Chapter 6 (`DataService.java`) use **Java + JavaFX + Firebase Firestore**, while some report sections mention **WAMP (HTML/PHP/MySQL)**.
3. **Firebase Credentials:** `ev-locator.json` is not included in the uploaded PDFs.
4. **Hardware Dependencies:** Arduino Uno, OLED, and GPS hardware are physical components; they will need software simulation unless physical hardware is connected.
