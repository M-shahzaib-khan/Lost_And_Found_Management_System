package com.example.demo3.ui;


import com.example.demo3.service.AuthService;
import com.example.demo3.service.AuthService.RegisterResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * RegisterScreen - New user registration UI for SparkAI.
 */
public class RegisterScreen {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    public RegisterScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("SparkAI — Create Account");

        // ── Left Branding Panel ───────────────────────────────────────────
        VBox leftPanel = new VBox(16);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(320);
        leftPanel.setStyle("-fx-background-color: #1A3C5E;");
        leftPanel.setPadding(new Insets(60, 30, 60, 30));

        Text logoText = new Text("🔍 SparkAI");
        logoText.setStyle("-fx-fill: white; -fx-font-size: 34px; -fx-font-weight: bold;");
        Text tagline = new Text("Create your account to\nreport or find lost items.");
        tagline.setStyle("-fx-fill: #A8C8E8; -fx-font-size: 14px; -fx-text-alignment: center;");
        leftPanel.getChildren().addAll(logoText, tagline);

        // ── Registration Form ─────────────────────────────────────────────
        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(480);
        card.setPadding(new Insets(40, 50, 40, 50));

        Text heading = new Text("Create Account");
        heading.getStyleClass().add("section-heading");
        Text subheading = new Text("Fill in your details to register with SparkAI.");
        subheading.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        // Full Name
        Label nameLabel = new Label("Full Name");
        nameLabel.getStyleClass().add("field-label");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Shahzaib Khan");

        // Student ID
        Label sidLabel = new Label("Student ID");
        sidLabel.getStyleClass().add("field-label");
        TextField sidField = new TextField();
        sidField.setPromptText("e.g. 23i-0850");

        // Email
        Label emailLabel = new Label("Email Address");
        emailLabel.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g. student@uni.edu");

        // Password
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Min 8 chars, 1 uppercase, 1 digit, 1 special char");

        // Confirm Password
        Label confLabel = new Label("Confirm Password");
        confLabel.getStyleClass().add("field-label");
        PasswordField confField = new PasswordField();
        confField.setPromptText("Re-enter your password");

        // Message
        Label msgLabel = new Label("");
        msgLabel.setWrapText(true);

        // Register Button
        Button registerBtn = new Button("Create Account");
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setPrefWidth(380);

        // Back to login
        Label backLink = new Label("← Back to Login");
        backLink.getStyleClass().add("link-label");
        backLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToLogin());

        card.getChildren().addAll(
                heading, subheading, new Separator(),
                nameLabel, nameField,
                sidLabel, sidField,
                emailLabel, emailField,
                passLabel, passField,
                confLabel, confField,
                msgLabel, registerBtn, backLink
        );

        // ── Root Layout ───────────────────────────────────────────────────
        StackPane rightWrapper = new StackPane(card);
        rightWrapper.setStyle("-fx-background-color: #F0F4F8;");
        HBox root = new HBox(leftPanel, rightWrapper);
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);

        Scene scene = new Scene(root, 900, 650);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // ── Event Handler ─────────────────────────────────────────────────
        registerBtn.setOnAction(e -> handleRegister(
                nameField, sidField, emailField, passField, confField, msgLabel
        ));
    }

    private void handleRegister(TextField nameField, TextField sidField, TextField emailField,
                                PasswordField passField, PasswordField confField, Label msgLabel) {
        // Clear previous errors
        for (TextField f : new TextField[]{nameField, sidField, emailField, passField, confField}) {
            f.getStyleClass().remove("text-field-error");
        }
        msgLabel.getStyleClass().removeAll("msg-error", "msg-success");
        msgLabel.setText("");

        RegisterResult result = authService.register(
                nameField.getText(), sidField.getText(),
                emailField.getText(), passField.getText(), confField.getText()
        );

        switch (result) {
            case SUCCESS -> {
                msgLabel.getStyleClass().add("msg-success");
                msgLabel.setText("✓ Account created successfully! You can now log in.");
                passField.clear(); confField.clear();
            }
            case EMPTY_FIELDS -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Please fill in all required fields.");
                if (nameField.getText().isBlank())  nameField.getStyleClass().add("text-field-error");
                if (sidField.getText().isBlank())   sidField.getStyleClass().add("text-field-error");
                if (emailField.getText().isBlank()) emailField.getStyleClass().add("text-field-error");
                if (passField.getText().isBlank())  passField.getStyleClass().add("text-field-error");
            }
            case INVALID_NAME -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Name must contain only letters and spaces (2–100 characters).");
                nameField.getStyleClass().add("text-field-error");
            }
            case INVALID_STUDENT_ID -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Student ID must be 4–20 alphanumeric characters (hyphens allowed).");
                sidField.getStyleClass().add("text-field-error");
            }
            case INVALID_EMAIL -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Please enter a valid email address.");
                emailField.getStyleClass().add("text-field-error");
            }
            case WEAK_PASSWORD -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Password must be at least 8 characters with 1 uppercase, 1 digit, and 1 special character.");
                passField.getStyleClass().add("text-field-error");
            }
            case PASSWORDS_DONT_MATCH -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("Passwords do not match.");
                confField.getStyleClass().add("text-field-error");
            }
            case EMAIL_TAKEN -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("This email is already registered. Please log in.");
                emailField.getStyleClass().add("text-field-error");
            }
            case STUDENT_ID_TAKEN -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("This Student ID is already registered.");
                sidField.getStyleClass().add("text-field-error");
            }
            case DB_ERROR -> {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("A server error occurred. Please try again.");
            }
        }
    }
}

