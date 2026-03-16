package com.example.demo3;


import com.example.demo3.ui.LoginScreen;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * MainApp - Entry point for TraceIT Lost & Found Management System.
 * Sprint 1: User Registration & Authentication Module.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("SparkAI — Lost & Found Management System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setResizable(true);

        // Start at the Login screen
        LoginScreen loginScreen = new LoginScreen(primaryStage);
        loginScreen.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
