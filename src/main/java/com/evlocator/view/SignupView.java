package com.evlocator.view;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Signup screen matching Figure 9.1 of the Project Report.
 */
public final class SignupView {

    private SignupView() {}

    public static Scene createScene() {
        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #5c6bc0, #29b6f6);");

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(340);
        card.setPadding(new Insets(28));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 12;");

        Label userLabel = new Label("UserName");
        userLabel.setStyle("-fx-text-fill: #0d1b2a; -fx-font-weight: bold; -fx-font-size: 14px;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");

        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-text-fill: #0d1b2a; -fx-font-weight: bold; -fx-font-size: 14px;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");

        Label roleLabel = new Label("Role");
        roleLabel.setStyle("-fx-text-fill: #0d1b2a; -fx-font-weight: bold; -fx-font-size: 14px;");
        ComboBox<User.Role> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(User.Role.EV_USER, User.Role.OPERATOR, User.Role.ADMIN);
        roleBox.setValue(User.Role.EV_USER);
        roleBox.setMaxWidth(Double.MAX_VALUE);

        Button signupBtn = new Button("Signup");
        signupBtn.setStyle("-fx-background-color: #8bc34a; -fx-text-fill: #0d1b2a; "
                + "-fx-font-weight: bold; -fx-padding: 9 24; -fx-background-radius: 6; -fx-cursor: hand;");

        Button backBtn = new Button("Back to Login");
        backBtn.setStyle("-fx-background-color: #eceff1; -fx-text-fill: #0d1b2a; "
                + "-fx-padding: 9 18; -fx-background-radius: 6; -fx-cursor: hand;");

        HBox buttons = new HBox(12, signupBtn, backBtn);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        signupBtn.setOnAction(e -> {
            String u = usernameField.getText();
            String p = passwordField.getText();
            if (u == null || u.isBlank() || p == null || p.isBlank()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Username and password are required.");
                return;
            }
            boolean ok = DataService.registerUser(u, p, roleBox.getValue());
            if (ok) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Account created! You can now log in.");
                SceneNavigator.show(LoginView.createScene(), "Login - EV Charger Locator");
            } else {
                showAlert(Alert.AlertType.ERROR, "Signup Failed", "Username already exists.");
            }
        });

        backBtn.setOnAction(e ->
                SceneNavigator.show(LoginView.createScene(), "Login - EV Charger Locator"));

        card.getChildren().addAll(userLabel, usernameField, passLabel, passwordField, roleLabel, roleBox, buttons);
        root.getChildren().add(card);
        return new Scene(root, 1000, 660);
    }

    private static void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
