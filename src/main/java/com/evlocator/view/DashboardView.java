package com.evlocator.view;

import com.evlocator.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * User Dashboard matching Figure 9.3 of the Project Report.
 */
public final class DashboardView {

    private DashboardView() {}

    public static Scene createScene() {
        User current = SceneNavigator.getCurrentUser();
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to right, #e3f2fd, #f1f8e9);");

        // Top Navigation Bar
        HBox navbar = new HBox(20);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(16, 28, 16, 28));
        navbar.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-border-color: #cfd8dc; -fx-border-width: 0 0 1 0;");

        Label brand = new Label("EV-LOCATOR");
        brand.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0277bd;");

        Button homeBtn = navButton("HOME");
        Button nearbyBtn = navButton("NEARBY POINTS");
        Button addNewBtn = navButton("ADD-NEW");
        Button socBookBtn = navButton("SOC & BOOKINGS");
        Button adminBtn = navButton("ADMIN PANEL");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String roleText = current != null ? current.getUsername() + " (" + current.getRole() + ")" : "Guest";
        Label userBadge = new Label(roleText);
        userBadge.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #37474f;");

        Button logoutBtn = new Button("LOGOUT");
        logoutBtn.setStyle("-fx-background-color: #ef5350; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-background-radius: 6; -fx-padding: 6 14; -fx-cursor: hand;");

        navbar.getChildren().addAll(brand, homeBtn, nearbyBtn, addNewBtn, socBookBtn);
        if (current != null && (current.getRole() == User.Role.ADMIN || current.getRole() == User.Role.OPERATOR)) {
            navbar.getChildren().add(adminBtn);
        }
        navbar.getChildren().addAll(spacer, userBadge, logoutBtn);
        root.setTop(navbar);

        // Center Hero Section (Figure 9.3)
        VBox hero = new VBox(16);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(60, 80, 60, 80));

        Label eyebrow = new Label("L E T ' S   C R E A T E");
        eyebrow.setStyle("-fx-font-size: 15px; -fx-text-fill: #37474f;");

        Label headline = new Label("F U T U R E");
        headline.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-text-fill: #0d1b2a;");

        Label sub = new Label("EV-Charging Point Locator");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #455a64;");

        double socVal = current != null ? current.getSoc() : 80.0;
        Label socStatus = new Label(String.format("Current Vehicle SOC: %.1f%% %s",
                socVal, socVal < 30.0 ? "(LOW - Charging Recommended!)" : "(Healthy)"));
        socStatus.setStyle(socVal < 30.0
                ? "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #c62828;"
                : "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

        Button goToMapBtn = new Button("GO-TO-MAP");
        goToMapBtn.setStyle("-fx-background-color: #8bc34a; -fx-text-fill: #0d1b2a; -fx-font-weight: bold; "
                + "-fx-font-size: 14px; -fx-padding: 12 28; -fx-background-radius: 8; -fx-cursor: hand;");

        Label tagline = new Label("'EMPOWERING ELECTRIC JOURNEYS, EVERYWHERE'");
        tagline.setStyle("-fx-font-size: 13px; -fx-font-style: italic; -fx-text-fill: #546e7a;");
        tagline.setPadding(new Insets(30, 0, 0, 0));

        hero.getChildren().addAll(eyebrow, headline, sub, socStatus, goToMapBtn, tagline);
        root.setCenter(hero);

        // Navigation Actions
        nearbyBtn.setOnAction(e -> SceneNavigator.show(NearbyStationsView.createScene(), "Nearby Stations - EV Charger Locator"));
        goToMapBtn.setOnAction(e -> SceneNavigator.show(NearbyStationsView.createScene(), "Nearby Stations - EV Charger Locator"));
        addNewBtn.setOnAction(e -> SceneNavigator.show(StationRegistrationView.createScene(), "EV Registration - EV Charger Locator"));
        socBookBtn.setOnAction(e -> SceneNavigator.show(BookingAndSocView.createScene(), "SOC & Slot Bookings - EV Charger Locator"));
        adminBtn.setOnAction(e -> SceneNavigator.show(AdminView.createScene(), "Admin Panel - EV Charger Locator"));
        logoutBtn.setOnAction(e -> SceneNavigator.logout());

        return new Scene(root, 1040, 680);
    }

    private static Button navButton(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #1b263b; "
                + "-fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand;");
        return b;
    }
}
