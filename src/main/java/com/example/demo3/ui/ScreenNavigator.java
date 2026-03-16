package com.example.demo3.ui;


import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * ScreenNavigator - handles screen transitions across the app.
 */
public class ScreenNavigator {

    private final Stage stage;

    public ScreenNavigator(Stage stage) {
        this.stage = stage;
    }

    public void goToLogin() {
        new LoginScreen(stage).show();
    }

    public void goToRegister() {
        new RegisterScreen(stage).show();
    }

    public void goToDashboard() {
        new DashboardScreen(stage).show();
    }

    public void goToForgotPassword() {
        new ForgotPasswordScreen(stage).show();
    }

    public void goToAdminPanel() {
        new AdminPanelScreen(stage).show();
    }

    public Stage getStage() {
        return stage;
    }

    /**
     * Applies the SparkAI stylesheet to any scene.
     */
    public static void applyStyle(Scene scene) {
        String css = ScreenNavigator.class.getResource("/com/example/demo3/style.css").toExternalForm();
        scene.getStylesheets().add(css);
    }
}
