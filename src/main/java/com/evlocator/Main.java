package com.evlocator;

import com.evlocator.FirebaseConfig.DataService;
import com.evlocator.view.LoginView;
import com.evlocator.view.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the EV Charger Locator JavaFX application.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Trigger DataService static initialization
        DataService.isFirebaseConnected();

        SceneNavigator.init(primaryStage);
        primaryStage.setTitle("EV Charger Locator");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(640);
        SceneNavigator.show(LoginView.createScene(), "Login - EV Charger Locator");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
