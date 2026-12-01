package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.ChargingStation;
import com.evlocator.model.SocCalculator;
import com.evlocator.model.User;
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
import javafx.scene.web.WebView;

import java.util.Comparator;
import java.util.List;

/**
 * Nearby Station Location Page matching Figure 9.5 of the Project Report.
 * Left: scrollable station cards with "Get to Location" & "Book Slot".
 * Right: embedded WebView displaying Google Maps for the selected station.
 */
public final class NearbyStationsView {

    private NearbyStationsView() {}

    public static Scene createScene() {
        User current = SceneNavigator.getCurrentUser();
        double userLat = current != null ? current.getLatitude() : 18.5204;
        double userLon = current != null ? current.getLongitude() : 73.8567;

        BorderPane root = new BorderPane();

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 20, 12, 20));
        topBar.setStyle("-fx-background-color: #eceff1;");

        Button backBtn = new Button("< Back");
        backBtn.setStyle("-fx-background-color: #b3e5fc; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        backBtn.setOnAction(e -> SceneNavigator.show(DashboardView.createScene(), "User Dashboard - EV Charger Locator"));

        Label title = new Label("Nearby EV Charging Stations");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0d1b2a;");

        Label coordsLabel = new Label(String.format("Your GPS: %.4f, %.4f", userLat, userLon));
        coordsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #455a64;");

        topBar.getChildren().addAll(backBtn, title, coordsLabel);
        root.setTop(topBar);

        WebView mapView = new WebView();
        mapView.getEngine().load("https://www.google.com/maps/@18.457189,73.805629,14z");

        VBox listBox = new VBox(10);
        listBox.setPadding(new Insets(10));

        List<ChargingStation> stations = DataService.getAllStations();
        stations.sort(Comparator.comparingDouble(
                s -> SocCalculator.distanceKm(userLat, userLon, s.getLatitude(), s.getLongitude())));

        for (ChargingStation s : stations) {
            double dist = SocCalculator.distanceKm(userLat, userLon, s.getLatitude(), s.getLongitude());
            VBox card = new VBox(5);
            card.setPadding(new Insets(12));
            card.setStyle("-fx-background-color: #b2ebf2; -fx-background-radius: 8; -fx-border-color: #80deea; -fx-border-radius: 8;");

            Label company = new Label("Company: " + s.getCompanyName());
            company.setStyle("-fx-font-weight: bold; -fx-text-fill: #004d40;");
            Label name = new Label("Name: " + s.getName());
            Label addr = new Label("Address: " + s.getAddress());
            addr.setWrapText(true);
            Label meta = new Label(String.format("Distance: %.2f km | Voltage: %s | Status: %s",
                    dist, s.getChargingVoltage(), s.isOnline() ? "ONLINE" : "OFFLINE"));
            meta.setStyle("-fx-font-size: 11px; -fx-text-fill: #00695c;");

            Button locateBtn = new Button("Get to Location");
            locateBtn.setStyle("-fx-background-color: #8bc34a; -fx-text-fill: #0d1b2a; -fx-font-weight: bold; -fx-cursor: hand;");
            locateBtn.setOnAction(e -> mapView.getEngine().load(
                    "https://www.google.com/maps/search/?api=1&query=" + s.getLatitude() + "," + s.getLongitude()));

            Button bookBtn = new Button("Book Slot");
            bookBtn.setStyle("-fx-background-color: #0288d1; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
            bookBtn.setOnAction(e -> SceneNavigator.show(BookingAndSocView.createScene(), "SOC & Slot Bookings - EV Charger Locator"));

            HBox actions = new HBox(8, locateBtn, bookBtn);
            card.getChildren().addAll(company, name, addr, meta, actions);
            listBox.getChildren().add(card);
        }

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setPrefWidth(360);
        scroll.setMinWidth(320);

        HBox split = new HBox(scroll, mapView);
        HBox.setHgrow(mapView, Priority.ALWAYS);
        root.setCenter(split);

        return new Scene(root, 1120, 700);
    }
}
