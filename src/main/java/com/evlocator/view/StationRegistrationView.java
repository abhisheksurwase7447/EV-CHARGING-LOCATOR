package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.ChargingStation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * EV Station Registration screen matching Figure 9.4 of the Project Report.
 */
public final class StationRegistrationView {

    private StationRegistrationView() {}

    public static Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #cfd8dc, #e3f2fd);");

        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 10, 24));

        Button backBtn = new Button("< BACK");
        backBtn.setStyle("-fx-background-color: #b3e5fc; -fx-text-fill: #0d1b2a; -fx-font-weight: bold; "
                + "-fx-background-radius: 6; -fx-padding: 8 16; -fx-cursor: hand;");
        backBtn.setOnAction(e -> SceneNavigator.show(DashboardView.createScene(), "User Dashboard - EV Charger Locator"));

        Label title = new Label("EV REGISTRATION");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0d1b2a;");
        topBar.getChildren().addAll(backBtn, title);
        root.setTop(topBar);

        VBox form = new VBox(10);
        form.setMaxWidth(480);
        form.setPadding(new Insets(24, 32, 24, 32));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 14;");

        TextField nameField = field("Station Name (e.g., KJ College)");
        TextField addressField = field("Address (e.g., Kondhwa-Saswad Road, Pune)");
        TextField cityField = field("City (e.g., Pune)");
        TextField gmapField = field("Coordinates / Google Map Link (e.g., 18.421443, 73.903416)");
        TextField companyField = field("Company Name (e.g., Evigo)");
        TextField modelField = field("Charger Model (e.g., CCS2)");
        TextField voltageField = field("Charging Voltage (e.g., 220V)");
        TextField phoneField = field("Phone Number");
        TextField emailField = field("Email ID");

        Button submitBtn = new Button("SUBMIT");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setStyle("-fx-background-color: #8bc34a; -fx-text-fill: #0d1b2a; -fx-font-weight: bold; "
                + "-fx-padding: 11 20; -fx-background-radius: 8; -fx-cursor: hand;");

        submitBtn.setOnAction(e -> {
            if (nameField.getText().isBlank() || addressField.getText().isBlank() || cityField.getText().isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Name, Address, and City are required.");
                return;
            }
            double lat = 18.5204;
            double lon = 73.8567;
            String gmap = gmapField.getText().trim();
            if (gmap.contains(",")) {
                try {
                    String[] parts = gmap.split(",");
                    lat = Double.parseDouble(parts[0].trim());
                    lon = Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException ignored) {}
            }

            ChargingStation station = new ChargingStation(
                    null,
                    nameField.getText().trim(),
                    addressField.getText().trim(),
                    cityField.getText().trim(),
                    gmap.isBlank() ? lat + ", " + lon : gmap,
                    lat, lon,
                    companyField.getText().trim(),
                    modelField.getText().trim(),
                    voltageField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    4, 7.0
            );
            DataService.registerStation(station);
            showAlert(Alert.AlertType.INFORMATION, "Registered", "EV Charging Station registered successfully!");
            SceneNavigator.show(NearbyStationsView.createScene(), "Nearby Stations - EV Charger Locator");
        });

        form.getChildren().addAll(
                label("NAME"), nameField,
                label("ADDRESS"), addressField,
                label("CITY"), cityField,
                label("GOOGLE MAP LINK (lat, lon)"), gmapField,
                label("COMPANY NAME"), companyField,
                label("CHARGER MODEL"), modelField,
                label("CHARGING VOLTAGE"), voltageField,
                label("PHONE NUMBER"), phoneField,
                label("EMAIL ID"), emailField,
                submitBtn
        );

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox wrapper = new VBox(scroll);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(10, 40, 20, 40));
        root.setCenter(wrapper);

        return new Scene(root, 1040, 680);
    }

    private static Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #455a64;");
        return l;
    }

    private static TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-padding: 8; -fx-background-radius: 6;");
        return tf;
    }

    private static void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
