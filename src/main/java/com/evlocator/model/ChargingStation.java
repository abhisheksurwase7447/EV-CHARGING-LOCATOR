package com.evlocator.model;

/**
 * Represents an EV Charging Station stored in Firestore 'locations' collection.
 */
public class ChargingStation {
    private String id;
    private String name;
    private String address;
    private String city;
    private String gmapLink;
    private String companyName;
    private String chargerModel;
    private String chargingVoltage;
    private String phoneNumber;
    private String email;
    private double latitude;
    private double longitude;
    private int maxSlots;
    private int availableSlots;
    private double tariffPerKwh;
    private String status; // ONLINE or OFFLINE (Boot Notification)

    public ChargingStation() {
        this.maxSlots = 4;
        this.availableSlots = 4;
        this.tariffPerKwh = 7.0;
        this.status = "ONLINE";
    }

    public ChargingStation(String id, String name, String address, String city, String gmapLink,
                           double latitude, double longitude, String companyName,
                           String chargerModel, String chargingVoltage, String phoneNumber,
                           String email, int maxSlots, double tariffPerKwh) {
        this(id, name, address, city, gmapLink, companyName, chargerModel, chargingVoltage,
                phoneNumber, email, latitude, longitude, maxSlots, maxSlots, tariffPerKwh);
    }

    public boolean isOnline() {
        return "ONLINE".equalsIgnoreCase(this.status);
    }

    public void setOnline(boolean online) {
        this.status = online ? "ONLINE" : "OFFLINE";
    }

    public ChargingStation(String id, String name, String address, String city, String gmapLink,
                           String companyName, String chargerModel, String chargingVoltage,
                           String phoneNumber, String email, double latitude, double longitude,
                           int maxSlots, int availableSlots, double tariffPerKwh) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.gmapLink = gmapLink;
        this.companyName = companyName;
        this.chargerModel = chargerModel;
        this.chargingVoltage = chargingVoltage;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxSlots = maxSlots;
        this.availableSlots = availableSlots;
        this.tariffPerKwh = tariffPerKwh;
        this.status = "ONLINE";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getGmapLink() { return gmapLink; }
    public void setGmapLink(String gmapLink) { this.gmapLink = gmapLink; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getChargerModel() { return chargerModel; }
    public void setChargerModel(String chargerModel) { this.chargerModel = chargerModel; }

    public String getChargingVoltage() { return chargingVoltage; }
    public void setChargingVoltage(String chargingVoltage) { this.chargingVoltage = chargingVoltage; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getMaxSlots() { return maxSlots; }
    public void setMaxSlots(int maxSlots) { this.maxSlots = maxSlots; }

    public int getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(int availableSlots) { this.availableSlots = availableSlots; }

    public double getTariffPerKwh() { return tariffPerKwh; }
    public void setTariffPerKwh(double tariffPerKwh) { this.tariffPerKwh = tariffPerKwh; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
