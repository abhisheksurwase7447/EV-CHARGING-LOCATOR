package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * Login screen matching Figure 9.2 of the Project Report.
 */
public final class LoginView {

    private LoginView() {}

    public static Scene createScene() {
        VBox root = new VBox(18);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0a1929, #102a43, #07131f);");

        Label title = new Label("EV CHARGER LOCATOR");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #64ffda;");

        Label subtitle = new Label("Smart EV Charging Station Locator & Slot Booking System");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #b0bec5;");

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(360);
        card.setPadding(new Insets(28));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-background-radius: 12; "
                + "-fx-border-color: rgba(100,255,218,0.25); -fx-border-radius: 12;");

        Label userLabel = new Label("USERNAME");
        userLabel.setStyle("-fx-text-fill: #e0f2f1; -fx-font-weight: bold; -fx-font-size: 12px;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username (e.g. rohan, operator, admin)");
        usernameField.setStyle("-fx-background-radius: 6; -fx-padding: 8;");

        Label passLabel = new Label("PASSWORD");
        passLabel.setStyle("-fx-text-fill: #e0f2f1; -fx-font-weight: bold; -fx-font-size: 12px;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setStyle("-fx-background-radius: 6; -fx-padding: 8;");

        Button loginBtn = new Button("LOGIN");
        loginBtn.setStyle("-fx-background-color: #8bc34a; -fx-text-fill: #0a1929; "
                + "-fx-font-weight: bold; -fx-padding: 9 24; -fx-background-radius: 6; -fx-cursor: hand;");

        Button signupBtn = new Button("SIGNUP");
        signupBtn.setStyle("-fx-background-color: #aed581; -fx-text-fill: #0a1929; "
                + "-fx-font-weight: bold; -fx-padding: 9 24; -fx-background-radius: 6; -fx-cursor: hand;");

        HBox buttons = new HBox(12, loginBtn, signupBtn);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(8, 0, 0, 0));

        Label demoHint = new Label("Demo: rohan/12345 | operator/operator123 | admin/admin123");
        demoHint.setStyle("-fx-text-fill: #80cbc4; -fx-font-size: 11px;");

        loginBtn.setOnAction(e -> {
            String user = usernameField.getText();
            String pass = passwordField.getText();
            Optional<User> auth = DataService.authenticate(user, pass);
            if (auth.isPresent()) {
                SceneNavigator.setCurrentUser(auth.get());
                SceneNavigator.show(DashboardView.createScene(), "User Dashboard - EV Charger Locator");
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText("Invalid Credentials");
                alert.setContentText("Please check your username and password and try again.");
                alert.showAndWait();
            }
        });

        signupBtn.setOnAction(e ->
                SceneNavigator.show(SignupView.createScene(), "Signup - EV Charger Locator"));

        card.getChildren().addAll(userLabel, usernameField, passLabel, passwordField, buttons, demoHint);
        root.getChildren().addAll(title, subtitle, card);
        return new Scene(root, 1000, 660);
    }
}
