package com.evlocator.FirebaseConfig;

import com.evlocator.model.Booking;
import com.evlocator.model.ChargingStation;
import com.evlocator.model.User;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * DataService handles Firebase Firestore initialization (Report §6.2, Fig. 6.1)
 * and provides a local JSON persistence fallback when ev-locator.json is not present.
 */
public class DataService {

    public static Firestore db;
    private static boolean firebaseConnected = false;

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.json";
    private static final String STATIONS_FILE = DATA_DIR + File.separator + "locations.json";
    private static final String BOOKINGS_FILE = DATA_DIR + File.separator + "bookings.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static List<User> users = new ArrayList<>();
    private static List<ChargingStation> stations = new ArrayList<>();
    private static List<Booking> bookings = new ArrayList<>();

    static {
        try {
            initializeFirebase();
        } catch (IOException e) {
            System.out.println("[DataService] Firebase key not found or offline (" + e.getMessage()
                    + "). Using local JSON persistence in ./data/");
        }
        loadLocalData();
    }

    @SuppressWarnings("deprecation")
    private static void initializeFirebase() throws IOException {
        File keyFile = new File("src/main/resources/ev-locator.json");
        if (!keyFile.exists()) {
            keyFile = new File("ev-locator.json");
        }
        if (!keyFile.exists()) {
            throw new IOException("ev-locator.json not found");
        }

        try (FileInputStream serviceAccount = new FileInputStream(keyFile)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            db = FirestoreClient.getFirestore();
            firebaseConnected = true;
            System.out.println("[DataService] Connected to Firebase Firestore.");
        }
    }

    public static boolean isFirebaseConnected() {
        return firebaseConnected;
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    // ==================== User Authentication ====================

    public static synchronized boolean registerUser(String username, String password, User.Role role) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        boolean exists = users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username.trim()));
        if (exists) {
            return false;
        }
        User user = new User(username.trim(), hashPassword(password), role);
        users.add(user);
        saveUsers();
        syncUserToFirebase(user);
        return true;
    }

    public static synchronized Optional<User> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        String hashed = hashPassword(password);
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim())
                        && u.getPasswordHash().equals(hashed))
                .findFirst();
    }

    public static synchronized void updateUserSoc(String username, double soc) {
        users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .ifPresent(u -> {
                    u.setSoc(soc);
                    saveUsers();
                });
    }

    public static synchronized void updateUserLocation(String username, double lat, double lon) {
        users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .ifPresent(u -> {
                    u.setLatitude(lat);
                    u.setLongitude(lon);
                    saveUsers();
                });
    }

    // ==================== Charging Stations ====================

    public static synchronized List<ChargingStation> getAllStations() {
        return new ArrayList<>(stations);
    }

    public static synchronized ChargingStation registerStation(ChargingStation station) {
        if (station.getId() == null || station.getId().isBlank()) {
            station.setId("CS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        stations.add(station);
        saveStations();
        syncStationToFirebase(station);
        return station;
    }

    public static synchronized void toggleStationOnline(String stationId, boolean online) {
        stations.stream()
                .filter(s -> s.getId().equals(stationId))
                .findFirst()
                .ifPresent(s -> {
                    s.setOnline(online);
                    saveStations();
                });
    }

    // ==================== Slot Booking & Payment ====================

    public static synchronized List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public static synchronized List<Booking> getBookingsForUser(String username) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUsername().equalsIgnoreCase(username)) {
                result.add(b);
            }
        }
        return result;
    }

    public static synchronized int getActiveBookingsCount(String stationId, String slotTime) {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getStationId().equals(stationId)
                    && b.getSlotTime().equals(slotTime)
                    && b.getStatus() == Booking.Status.BOOKED) {
                count++;
            }
        }
        return count;
    }

    public static synchronized boolean hasActiveBooking(String username) {
        return bookings.stream()
                .anyMatch(b -> b.getUsername().equalsIgnoreCase(username)
                        && b.getStatus() == Booking.Status.BOOKED);
    }

    /**
     * Books a slot enforcing:
     * 1. One active slot per user (x_ust <= 1)
     * 2. Station max capacity (sum(x_ust) <= maxSlots)
     * 3. Station must be online
     */
    public static synchronized Booking bookSlot(User user, ChargingStation station,
                                                String slotTime, double kwhAmount) throws IllegalStateException {
        if (!station.isOnline()) {
            throw new IllegalStateException("Station is currently offline.");
        }
        if (hasActiveBooking(user.getUsername())) {
            throw new IllegalStateException("You already have an active booking. Cancel or complete it first.");
        }
        int currentCount = getActiveBookingsCount(station.getId(), slotTime);
        if (currentCount >= station.getMaxSlots()) {
            throw new IllegalStateException("No slots available at " + station.getName() + " for " + slotTime);
        }
        double cost = Math.round(kwhAmount * station.getTariffPerKwh() * 100.0) / 100.0;
        String id = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Booking booking = new Booking(id, user.getUsername(), station.getId(),
                station.getName(), slotTime, kwhAmount, cost);
        bookings.add(booking);
        saveBookings();
        return booking;
    }

    public static synchronized void cancelBooking(String bookingId) {
        bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst()
                .ifPresent(b -> {
                    b.setStatus(Booking.Status.CANCELLED);
                    saveBookings();
                });
    }

    public static synchronized void markBookingPaid(String bookingId) {
        bookings.stream()
                .filter(b -> b.getBookingId().equals(bookingId))
                .findFirst()
                .ifPresent(b -> {
                    b.setPaymentStatus(Booking.PaymentStatus.PAID);
                    b.setStatus(Booking.Status.COMPLETED);
                    saveBookings();
                });
    }

    // ==================== Local Persistence ====================

    private static void loadLocalData() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        users = loadList(USERS_FILE, new TypeToken<List<User>>() {}.getType());
        if (users.isEmpty()) {
            users.add(new User("rohan", hashPassword("12345"), User.Role.EV_USER));
            users.add(new User("operator", hashPassword("operator123"), User.Role.OPERATOR));
            users.add(new User("admin", hashPassword("admin123"), User.Role.ADMIN));
            saveUsers();
        }

        stations = loadList(STATIONS_FILE, new TypeToken<List<ChargingStation>>() {}.getType());
        if (stations.isEmpty()) {
            seedDefaultStations();
            saveStations();
        }

        bookings = loadList(BOOKINGS_FILE, new TypeToken<List<Booking>>() {}.getType());
    }

    private static void seedDefaultStations() {
        stations.add(new ChargingStation("CS-101", "Acumen Furniture Wall Charger",
                "Dhayari Phata, Sinhgad Rd, Pune", "Pune", "18.457189, 73.805629",
                18.457189, 73.805629, "Acumen", "Wall Charger 22kW", "220V",
                "9822001101", "acumen@evlocator.in", 4, 7.0));
        stations.add(new ChargingStation("CS-102", "Arav Enterprises (Narhe)",
                "Narhe Industrial Area, Pune", "Pune", "18.448200, 73.821400",
                18.448200, 73.821400, "Arav Enterprises", "Fast DC 30kW", "400V",
                "9822001102", "arav@evlocator.in", 4, 7.0));
        stations.add(new ChargingStation("CS-103", "Shell Petrol Pump EV",
                "Sinhgad Rd, Wadgaon Bk, Pune", "Pune", "18.468500, 73.828900",
                18.468500, 73.828900, "Shell", "Ather Grid", "230V",
                "9822001103", "shell@evlocator.in", 3, 6.0));
        stations.add(new ChargingStation("CS-104", "Bijlify Charging Station",
                "Near Navale Bridge Parking, Pune", "Pune", "18.460766, 73.896132",
                18.460766, 73.896132, "Bijlify", "Chetak 540V", "540V",
                "1234567890", "bijlify@evlocator.in", 5, 5.0));
        stations.add(new ChargingStation("CS-105", "Siddhivinayak EVRS-Evigo 30kWh",
                "Kondhwa-Saswad Road, Pune", "Pune", "18.421443, 73.903416",
                18.421443, 73.903416, "Evigo", "CCS2 30kW", "400V",
                "9815515258", "evigo@evlocator.in", 4, 7.0));
    }

    private static <T> List<T> loadList(String path, Type type) {
        File file = new File(path);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (FileReader reader = new FileReader(file)) {
            List<T> list = GSON.fromJson(reader, type);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private static void saveUsers() { saveList(USERS_FILE, users); }
    private static void saveStations() { saveList(STATIONS_FILE, stations); }
    private static void saveBookings() { saveList(BOOKINGS_FILE, bookings); }

    private static <T> void saveList(String path, List<T> list) {
        try (FileWriter writer = new FileWriter(path)) {
            GSON.toJson(list, writer);
        } catch (IOException e) {
            System.err.println("[DataService] Failed to save " + path + ": " + e.getMessage());
        }
    }

    private static void syncUserToFirebase(User user) {
        if (!firebaseConnected || db == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("role", user.getRole().name());
        data.put("soc", user.getSoc());
        db.collection("users").document(user.getUsername()).set(data);
    }

    private static void syncStationToFirebase(ChargingStation s) {
        if (!firebaseConnected || db == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("Name", s.getName());
        data.put("companyName", s.getCompanyName());
        data.put("address", s.getAddress());
        data.put("city", s.getCity());
        data.put("gmaplink", s.getGmapLink());
        data.put("chargingType", s.getChargingVoltage());
        data.put("Pho_num", s.getPhoneNumber());
        data.put("email", s.getEmail());
        db.collection("locations").document(s.getId()).set(data);
    }
}
