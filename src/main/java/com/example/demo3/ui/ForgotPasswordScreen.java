package com.example.demo3.ui;


import com.example.demo3.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * ForgotPasswordScreen - allows users to request a password reset.
 * Sprint 1: generates token. Email delivery is Sprint 2.
 */
public class ForgotPasswordScreen {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    public ForgotPasswordScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("TraceIT — Reset Password");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(440);
        card.setPadding(new Insets(50, 50, 50, 50));

        Text heading = new Text("Reset Your Password");
        heading.getStyleClass().add("section-heading");

        Text subheading = new Text("Enter your registered email address. A reset token will be generated.\n(Email delivery coming in Sprint 2)");
        subheading.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");
        subheading.setWrappingWidth(340);

        Label emailLabel = new Label("Registered Email Address");
        emailLabel.getStyleClass().add("field-label");

        TextField emailField = new TextField();
        emailField.setPromptText("e.g. student@uni.edu");
        emailField.setPrefWidth(340);

        Label msgLabel = new Label("");
        msgLabel.setWrapText(true);
        msgLabel.setMaxWidth(340);

        // Token display area (shown after successful request)
        VBox tokenBox = new VBox(8);
        tokenBox.setVisible(false);
        Label tokenTitle = new Label("Your Reset Token (use below):");
        tokenTitle.getStyleClass().add("field-label");
        TextField tokenField = new TextField();
        tokenField.setEditable(false);
        tokenField.setStyle("-fx-background-color: #EBF5FB; -fx-border-color: #2E75B6; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10;");

        Label newPassLabel = new Label("New Password");
        newPassLabel.getStyleClass().add("field-label");
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Min 8 chars, 1 uppercase, 1 digit, 1 special");

        Label confPassLabel = new Label("Confirm New Password");
        confPassLabel.getStyleClass().add("field-label");
        PasswordField confPassField = new PasswordField();
        confPassField.setPromptText("Re-enter new password");

        Button resetBtn = new Button("Set New Password");
        resetBtn.getStyleClass().add("btn-primary");
        resetBtn.setPrefWidth(340);

        Label resetMsg = new Label("");
        resetMsg.setWrapText(true);

        tokenBox.getChildren().addAll(tokenTitle, tokenField,
                new Separator(), newPassLabel, newPassField,
                confPassLabel, confPassField, resetMsg, resetBtn);

        Button sendBtn = new Button("Generate Reset Token");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setPrefWidth(340);

        Label backLink = new Label("← Back to Login");
        backLink.getStyleClass().add("link-label");
        backLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToLogin());

        card.getChildren().addAll(heading, subheading, new Separator(),
                emailLabel, emailField, msgLabel, sendBtn, tokenBox, backLink);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #F0F4F8;");

        Scene scene = new Scene(root, 900, 650);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // ── Send Token Handler ────────────────────────────────────────────
        sendBtn.setOnAction(e -> {
            msgLabel.getStyleClass().removeAll("msg-success", "msg-error");
            emailField.getStyleClass().remove("text-field-error");
            String email = emailField.getText().trim();
            String token = authService.requestPasswordReset(email);
            if (token != null) {
                msgLabel.getStyleClass().add("msg-success");
                msgLabel.setText("✓ Token generated. Enter it below to set a new password.");
                tokenField.setText(token);
                tokenBox.setVisible(true);
                sendBtn.setDisable(true);
            } else {
                msgLabel.getStyleClass().add("msg-error");
                msgLabel.setText("No account found with this email address.");
                emailField.getStyleClass().add("text-field-error");
            }
        });

        // ── Reset Password Handler ────────────────────────────────────────
        resetBtn.setOnAction(e -> {
            resetMsg.getStyleClass().removeAll("msg-success", "msg-error");
            String token   = tokenField.getText().trim();
            String newPass = newPassField.getText();
            String conf    = confPassField.getText();

            AuthService.ResetPasswordResult res = authService.resetPassword(token, newPass, conf);
            switch (res) {
                case SUCCESS -> {
                    resetMsg.getStyleClass().add("msg-success");
                    resetMsg.setText("✓ Password reset successfully! You can now log in.");
                    resetBtn.setDisable(true);
                }
                case PASSWORDS_DONT_MATCH -> {
                    resetMsg.getStyleClass().add("msg-error");
                    resetMsg.setText("Passwords do not match.");
                }
                case WEAK_PASSWORD -> {
                    resetMsg.getStyleClass().add("msg-error");
                    resetMsg.setText("Password is too weak. Use 8+ chars, 1 uppercase, 1 digit, 1 special.");
                }
                case INVALID_TOKEN -> {
                    resetMsg.getStyleClass().add("msg-error");
                    resetMsg.setText("Token is invalid or has expired.");
                }
                case DB_ERROR -> {
                    resetMsg.getStyleClass().add("msg-error");
                    resetMsg.setText("A server error occurred. Please try again.");
                }
            }
        });
    }
}

