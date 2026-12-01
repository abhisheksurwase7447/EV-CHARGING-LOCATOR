package com.evlocator.view;

import com.evlocator.model.User;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Manages JavaFX Stage navigation and the active authenticated User session.
 */
public final class SceneNavigator {
    private static Stage primaryStage;
    private static User currentUser;

    private SceneNavigator() {}

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void show(Scene scene, String title) {
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
        show(LoginView.createScene(), "Login - EV Charger Locator");
    }
}
