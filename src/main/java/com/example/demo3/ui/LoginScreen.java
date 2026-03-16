package com.example.demo3.ui;

import com.example.demo3.service.AuthService;
import com.example.demo3.service.AuthService.LoginResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * LoginScreen - User login UI for TraceIT.
 */
public class LoginScreen {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    public LoginScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("SparkAI — Login");

        // ── Left Panel (Branding) ──────────────────────────────────────────
        VBox leftPanel = new VBox(16);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(380);
        leftPanel.setStyle("-fx-background-color: #1A3C5E;");
        leftPanel.setPadding(new Insets(60, 40, 60, 40));

        Text logoText = new Text("🔍 SparkAI");
        logoText.getStyleClass().add("logo-title");
        logoText.setStyle("-fx-fill: white; -fx-font-size: 38px; -fx-font-weight: bold;");

        Text tagline = new Text("Lost & Found Management System");
        tagline.setStyle("-fx-fill: #A8C8E8; -fx-font-size: 15px;");

        Text uni = new Text("CS3009 — Software Engineering\nSpring 2026");
        uni.setStyle("-fx-fill: #7A9EBE; -fx-font-size: 13px; -fx-text-alignment: center;");

        leftPanel.getChildren().addAll(logoText, tagline, new Separator(), uni);

        // ── Right Panel (Form) ────────────────────────────────────────────
        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        card.setMaxWidth(420);
        card.setPadding(new Insets(50, 50, 50, 50));

        Text heading = new Text("Welcome Back");
        heading.getStyleClass().add("section-heading");

        Text subheading = new Text("Sign in to your SparkAI account");
        subheading.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 14px;");

        // Email
        Label emailLabel = new Label("Email Address");
        emailLabel.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g. student@uni.edu");
        emailField.setPrefWidth(320);

        // Password
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.setPrefWidth(320);

        // Error message
        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("msg-error");
        errorLabel.setWrapText(true);

        // Login Button
        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setPrefWidth(320);

        // Links
        HBox linksBox = new HBox(20);
        linksBox.setAlignment(Pos.CENTER);
        Label forgotLink = new Label("Forgot Password?");
        forgotLink.getStyleClass().add("link-label");
        Label registerLink = new Label("Create Account");
        registerLink.getStyleClass().add("link-label");
        linksBox.getChildren().addAll(forgotLink, new Label("|"), registerLink);

        card.getChildren().addAll(
                heading, subheading, new Separator(),
                emailLabel, emailField,
                passLabel, passField,
                errorLabel,
                loginBtn, linksBox
        );

        // ── Root Layout ───────────────────────────────────────────────────
        HBox root = new HBox();
        root.getChildren().addAll(leftPanel, new StackPane(card));
        HBox.setHgrow(card.getParent() != null ? (StackPane)card.getParent() : new StackPane(card), Priority.ALWAYS);
        StackPane rightWrapper = new StackPane(card);
        rightWrapper.setStyle("-fx-background-color: #F0F4F8;");
        root.getChildren().set(1, rightWrapper);
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);

        Scene scene = new Scene(root, 900, 600);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // ── Event Handlers ────────────────────────────────────────────────
        loginBtn.setOnAction(e -> handleLogin(emailField, passField, errorLabel));
        passField.setOnAction(e -> handleLogin(emailField, passField, errorLabel));

        forgotLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToForgotPassword());
        registerLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToRegister());
    }

    private void handleLogin(TextField emailField, PasswordField passField, Label errorLabel) {
        errorLabel.setText("");
        emailField.getStyleClass().remove("text-field-error");
        passField.getStyleClass().remove("text-field-error");

        String email    = emailField.getText().trim();
        String password = passField.getText();

        LoginResult result = authService.login(email, password);

        switch (result) {
            case SUCCESS -> new ScreenNavigator(stage).goToDashboard();
            case EMPTY_FIELDS -> {
                errorLabel.setText("Please fill in all fields.");
                if (email.isBlank())    emailField.getStyleClass().add("text-field-error");
                if (password.isBlank()) passField.getStyleClass().add("text-field-error");
            }
            case INVALID_EMAIL_FORMAT -> {
                errorLabel.setText("Please enter a valid email address.");
                emailField.getStyleClass().add("text-field-error");
            }
            case USER_NOT_FOUND, WRONG_PASSWORD ->
                    errorLabel.setText("Incorrect email or password. Please try again.");
            case ACCOUNT_INACTIVE ->
                    errorLabel.setText("Your account has been deactivated. Contact admin.");
        }
    }
}

