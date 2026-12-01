package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.Booking;
import com.evlocator.model.ChargingStation;
import com.evlocator.model.SocCalculator;
import com.evlocator.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Combines:
 * 1. Coulomb Counting SOC Monitoring & GPS Simulator (Report §1.3, §9.1)
 * 2. Real-Time Slot Booking (FCFS), Cancellation, Payment & Booking History (Report §6.1, §9.1)
 */
public final class BookingAndSocView {

    private BookingAndSocView() {}

    public static Scene createScene() {
        User current = SceneNavigator.getCurrentUser();
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f7fa;");

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle("-fx-background-color: #eceff1;");

        Button backBtn = new Button("< Back");
        backBtn.setStyle("-fx-background-color: #b3e5fc; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        backBtn.setOnAction(e -> SceneNavigator.show(DashboardView.createScene(), "User Dashboard - EV Charger Locator"));

        Label title = new Label("SOC Monitor, GPS & Slot Booking");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0d1b2a;");
        topBar.getChildren().addAll(backBtn, title);
        root.setTop(topBar);

        // Left: SOC & GPS Simulator
        VBox socPanel = new VBox(10);
        socPanel.setPadding(new Insets(18));
        socPanel.setPrefWidth(360);
        socPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label socHeader = new Label("Battery SOC (Coulomb Counting)");
        socHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");

        double initialSoc = current != null ? current.getSoc() : 80.0;
        Label socValueLabel = new Label(String.format("Current SOC: %.2f%%", initialSoc));
        socValueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

        TextField currentAmpsField = new TextField("0.17");
        TextField durationSecField = new TextField("20");
        TextField capacityMahField = new TextField("100");
        Button calcSocBtn = new Button("Simulate Discharge (Coulomb Count)");
        calcSocBtn.setStyle("-fx-background-color: #ffb300; -fx-font-weight: bold; -fx-cursor: hand;");

        calcSocBtn.setOnAction(e -> {
            if (current == null) return;
            try {
                double amps = Double.parseDouble(currentAmpsField.getText().trim());
                double secs = Double.parseDouble(durationSecField.getText().trim());
                double cap = Double.parseDouble(capacityMahField.getText().trim());
                double updated = SocCalculator.calculateSocCoulombCounting(current.getSoc(), amps, secs, cap);
                current.setSoc(updated);
                DataService.updateUserSoc(current.getUsername(), updated);
                socValueLabel.setText(String.format("Current SOC: %.2f%%", updated));
                socValueLabel.setStyle(updated < 30.0
                        ? "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #c62828;"
                        : "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Enter valid numeric values for SOC calculation.");
            }
        });

        Label gpsHeader = new Label("GPS Coordinates");
        gpsHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");
        gpsHeader.setPadding(new Insets(12, 0, 0, 0));

        TextField latField = new TextField(current != null ? String.valueOf(current.getLatitude()) : "18.5204");
        TextField lonField = new TextField(current != null ? String.valueOf(current.getLongitude()) : "73.8567");
        Button updateGpsBtn = new Button("Update GPS Location");
        updateGpsBtn.setStyle("-fx-background-color: #29b6f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        updateGpsBtn.setOnAction(e -> {
            if (current == null) return;
            try {
                double lat = Double.parseDouble(latField.getText().trim());
                double lon = Double.parseDouble(lonField.getText().trim());
                current.setLatitude(lat);
                current.setLongitude(lon);
                DataService.updateUserLocation(current.getUsername(), lat, lon);
                showAlert(Alert.AlertType.INFORMATION, "GPS Updated", "Location updated to " + lat + ", " + lon);
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "GPS Error", "Invalid latitude/longitude.");
            }
        });

        socPanel.getChildren().addAll(
                socHeader, socValueLabel,
                new Label("Discharge Current (A):"), currentAmpsField,
                new Label("Duration (seconds):"), durationSecField,
                new Label("Battery Capacity (mAh):"), capacityMahField,
                calcSocBtn,
                gpsHeader,
                new Label("Latitude:"), latField,
                new Label("Longitude:"), lonField,
                updateGpsBtn
        );

        // Right: Slot Booking & History
        VBox bookingPanel = new VBox(12);
        bookingPanel.setPadding(new Insets(18));
        bookingPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label bookHeader = new Label("Book a Charging Slot (FCFS)");
        bookHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");

        ComboBox<ChargingStation> stationBox = new ComboBox<>();
        stationBox.getItems().addAll(DataService.getAllStations());
        stationBox.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ChargingStation item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName() + " (" + item.getCity() + ")");
            }
        });
        stationBox.setButtonCell(stationBox.getCellFactory().call(null));
        if (!stationBox.getItems().isEmpty()) {
            stationBox.setValue(stationBox.getItems().get(0));
        }

        ComboBox<String> slotBox = new ComboBox<>();
        slotBox.getItems().addAll("09:00-10:00", "10:00-11:00", "11:00-12:00", "14:00-15:00", "17:00-18:00");
        slotBox.setValue("10:00-11:00");

        TextField kwhField = new TextField("15");
        Button bookBtn = new Button("Confirm Slot Booking");
        bookBtn.setStyle("-fx-background-color: #8bc34a; -fx-font-weight: bold; -fx-padding: 9 18; -fx-cursor: hand;");

        VBox historyList = new VBox(8);
        Runnable refreshHistory = () -> {
            historyList.getChildren().clear();
            if (current == null) return;
            List<Booking> userBookings = DataService.getBookingsForUser(current.getUsername());
            if (userBookings.isEmpty()) {
                historyList.getChildren().add(new Label("No bookings yet."));
            }
            for (Booking b : userBookings) {
                VBox item = new VBox(4);
                item.setPadding(new Insets(10));
                item.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 6;");
                Label info = new Label(String.format("%s | %s | %s | %.1f kWh | ₹%.2f | Status: %s | Payment: %s",
                        b.getBookingId(), b.getStationName(), b.getSlotTime(),
                        b.getKwhAmount(), b.getTotalCost(), b.getStatus(), b.getPaymentStatus()));
                info.setWrapText(true);

                HBox itemBtns = new HBox(8);
                if (b.getStatus() == Booking.Status.BOOKED) {
                    Button payBtn = new Button("Pay Now");
                    payBtn.setStyle("-fx-background-color: #0288d1; -fx-text-fill: white; -fx-cursor: hand;");
                    payBtn.setOnAction(ev -> {
                        DataService.markBookingPaid(b.getBookingId());
                        showAlert(Alert.AlertType.INFORMATION, "Payment Successful", "Paid ₹" + b.getTotalCost());
                        SceneNavigator.show(BookingAndSocView.createScene(), "SOC & Slot Bookings - EV Charger Locator");
                    });

                    Button cancelBtn = new Button("Cancel");
                    cancelBtn.setStyle("-fx-background-color: #ef5350; -fx-text-fill: white; -fx-cursor: hand;");
                    cancelBtn.setOnAction(ev -> {
                        DataService.cancelBooking(b.getBookingId());
                        SceneNavigator.show(BookingAndSocView.createScene(), "SOC & Slot Bookings - EV Charger Locator");
                    });
                    itemBtns.getChildren().addAll(payBtn, cancelBtn);
                }
                item.getChildren().addAll(info, itemBtns);
                historyList.getChildren().add(item);
            }
        };
        refreshHistory.run();

        bookBtn.setOnAction(e -> {
            if (current == null || stationBox.getValue() == null) return;
            try {
                double kwh = Double.parseDouble(kwhField.getText().trim());
                if (kwh <= 0) throw new NumberFormatException();
                Booking created = DataService.bookSlot(current, stationBox.getValue(), slotBox.getValue(), kwh);
                showAlert(Alert.AlertType.INFORMATION, "Slot Booked",
                        "Booking ID: " + created.getBookingId() + "\nCost: ₹" + created.getTotalCost());
                refreshHistory.run();
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid kWh", "Enter a positive kWh amount.");
            } catch (IllegalStateException ex) {
                showAlert(Alert.AlertType.WARNING, "Booking Constraint", ex.getMessage());
            }
        });

        Label historyHeader = new Label("Your Booking History");
        historyHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");
        historyHeader.setPadding(new Insets(10, 0, 0, 0));

        ScrollPane historyScroll = new ScrollPane(historyList);
        historyScroll.setFitToWidth(true);
        historyScroll.setPrefHeight(260);

        bookingPanel.getChildren().addAll(
                bookHeader,
                new Label("Select Station:"), stationBox,
                new Label("Select Time Slot:"), slotBox,
                new Label("Enter kWh Amount:"), kwhField,
                bookBtn,
                historyHeader,
                historyScroll
        );

        HBox main = new HBox(18, socPanel, bookingPanel);
        main.setPadding(new Insets(18));
        HBox.setHgrow(bookingPanel, javafx.scene.layout.Priority.ALWAYS);
        root.setCenter(main);

        return new Scene(root, 1080, 680);
    }

    private static void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
