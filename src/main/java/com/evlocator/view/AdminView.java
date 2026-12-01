package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.Booking;
import com.evlocator.model.ChargingStation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Admin & Operator Monitoring Dashboard (Report §5.3, §9.1).
 * Monitors station Boot Notifications (online/offline) and all slot bookings/payments.
 */
public final class AdminView {

    private AdminView() {}

    public static Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f7fa;");

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle("-fx-background-color: #eceff1;");

        Button backBtn = new Button("< Back");
        backBtn.setStyle("-fx-background-color: #b3e5fc; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        backBtn.setOnAction(e -> SceneNavigator.show(DashboardView.createScene(), "User Dashboard - EV Charger Locator"));

        Label title = new Label("Admin & Operator Monitoring Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0d1b2a;");
        topBar.getChildren().addAll(backBtn, title);
        root.setTop(topBar);

        VBox stationsBox = new VBox(8);
        stationsBox.setPadding(new Insets(14));
        Label stHeader = new Label("Charging Stations (Boot Notification & Status)");
        stHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");
        stationsBox.getChildren().add(stHeader);

        for (ChargingStation s : DataService.getAllStations()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: white; -fx-background-radius: 8;");

            Label info = new Label(s.getId() + " | " + s.getName() + " | Status: " + (s.isOnline() ? "ONLINE" : "OFFLINE"));
            Button toggleBtn = new Button(s.isOnline() ? "Set Offline" : "Send Boot Notification (Online)");
            toggleBtn.setStyle("-fx-background-color: #ffb300; -fx-font-weight: bold; -fx-cursor: hand;");
            toggleBtn.setOnAction(e -> {
                DataService.toggleStationOnline(s.getId(), !s.isOnline());
                SceneNavigator.show(AdminView.createScene(), "Admin Panel - EV Charger Locator");
            });
            row.getChildren().addAll(info, toggleBtn);
            stationsBox.getChildren().add(row);
        }

        VBox bookingsBox = new VBox(8);
        bookingsBox.setPadding(new Insets(14));
        Label bkHeader = new Label("All System Bookings & Payments");
        bkHeader.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");
        bookingsBox.getChildren().add(bkHeader);

        for (Booking b : DataService.getAllBookings()) {
            Label row = new Label(String.format("%s | User: %s | Station: %s | Slot: %s | ₹%.2f | %s | %s",
                    b.getBookingId(), b.getUsername(), b.getStationName(),
                    b.getSlotTime(), b.getTotalCost(), b.getStatus(), b.getPaymentStatus()));
            row.setPadding(new Insets(8));
            row.setStyle("-fx-background-color: white; -fx-background-radius: 6;");
            bookingsBox.getChildren().add(row);
        }

        HBox content = new HBox(16, new ScrollPane(stationsBox), new ScrollPane(bookingsBox));
        content.setPadding(new Insets(16));
        HBox.setHgrow(content.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(content.getChildren().get(1), Priority.ALWAYS);
        root.setCenter(content);

        return new Scene(root, 1080, 680);
    }
}
