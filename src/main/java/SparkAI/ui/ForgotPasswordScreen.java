package SparkAI.ui;

import SparkAI.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * ForgotPasswordScreen - Password reset. Fixed layout + ScrollPane.
 */
public class ForgotPasswordScreen {
    private final Stage stage;
    private final AuthService authService = new AuthService();

    public ForgotPasswordScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("SparkAI — Reset Password");

        VBox card = new VBox(13);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(34, 36, 34, 36));
        card.setMaxWidth(420);

        Text heading = new Text("Reset Your Password");
        heading.getStyleClass().add("section-heading");

        Text sub = new Text("Enter your registered email. A reset token will be generated.\n(Email delivery is Sprint 2.)");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 12px;");
        sub.setWrappingWidth(350);

        Label emailLbl = new Label("Registered Email Address");
        emailLbl.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("student@uni.edu");
        emailField.setMaxWidth(Double.MAX_VALUE);

        Label msgLbl = new Label("");
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(Double.MAX_VALUE);
        msgLbl.setMinHeight(18);

        Button sendBtn = new Button("Generate Reset Token");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setMaxWidth(Double.MAX_VALUE);

        // Token + new password section (hidden until token generated)
        VBox tokenBox = new VBox(11);
        tokenBox.setVisible(false);
        tokenBox.setManaged(false);

        Label tokenLbl = new Label("Your Reset Token:");
        tokenLbl.getStyleClass().add("field-label");
        TextField tokenField = new TextField();
        tokenField.setEditable(false);
        tokenField.setStyle("-fx-background-color:#EBF5FB;-fx-border-color:#2E75B6;-fx-border-radius:8;-fx-background-radius:8;-fx-padding:8;");
        tokenField.setMaxWidth(Double.MAX_VALUE);

        Label newPassLbl = new Label("New Password");
        newPassLbl.getStyleClass().add("field-label");
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("8+ chars, 1 upper, 1 digit, 1 special");
        newPassField.setMaxWidth(Double.MAX_VALUE);

        Label confPassLbl = new Label("Confirm New Password");
        confPassLbl.getStyleClass().add("field-label");
        PasswordField confPassField = new PasswordField();
        confPassField.setPromptText("Re-enter new password");
        confPassField.setMaxWidth(Double.MAX_VALUE);

        Label resetMsg = new Label("");
        resetMsg.setWrapText(true);
        resetMsg.setMaxWidth(Double.MAX_VALUE);
        resetMsg.setMinHeight(18);

        Button resetBtn = new Button("Set New Password");
        resetBtn.getStyleClass().add("btn-primary");
        resetBtn.setMaxWidth(Double.MAX_VALUE);

        tokenBox.getChildren().addAll(new Separator(), tokenLbl, tokenField,
            newPassLbl, newPassField, confPassLbl, confPassField, resetMsg, resetBtn);

        Label backLink = new Label("← Back to Login");
        backLink.getStyleClass().add("link-label");
        backLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToLogin());

        card.getChildren().addAll(heading, sub, new Separator(),
            emailLbl, emailField, msgLbl, sendBtn, tokenBox, backLink);

        // Scroll so nothing clips on small windows
        ScrollPane scroll = new ScrollPane(card);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#F0F4F8;-fx-border-color:transparent;");

        StackPane root = new StackPane(scroll);
        root.setStyle("-fx-background-color: #F0F4F8;");
        root.setPadding(new Insets(30));

        Scene scene = new Scene(root, 800, 540);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        sendBtn.setOnAction(e -> {
            msgLbl.getStyleClass().removeAll("msg-success", "msg-error");
            emailField.getStyleClass().remove("text-field-error");
            String token = authService.requestPasswordReset(emailField.getText().trim());
            if (token != null) {
                msgLbl.getStyleClass().add("msg-success");
                msgLbl.setText("✓ Token generated. Enter it below to set a new password.");
                tokenField.setText(token);
                tokenBox.setVisible(true);
                tokenBox.setManaged(true);
                sendBtn.setDisable(true);
            } else {
                msgLbl.getStyleClass().add("msg-error");
                msgLbl.setText("No account found with this email address.");
                emailField.getStyleClass().add("text-field-error");
            }
        });

        resetBtn.setOnAction(e -> {
            resetMsg.getStyleClass().removeAll("msg-success", "msg-error");
            AuthService.ResetPasswordResult res = authService.resetPassword(
                tokenField.getText().trim(), newPassField.getText(), confPassField.getText());
            switch (res) {
                case SUCCESS -> { resetMsg.getStyleClass().add("msg-success"); resetMsg.setText("✓ Password reset! You can now log in."); resetBtn.setDisable(true); }
                case PASSWORDS_DONT_MATCH -> { resetMsg.getStyleClass().add("msg-error"); resetMsg.setText("Passwords do not match."); }
                case WEAK_PASSWORD -> { resetMsg.getStyleClass().add("msg-error"); resetMsg.setText("Password too weak. Use 8+ chars, 1 upper, 1 digit, 1 special."); }
                case INVALID_TOKEN -> { resetMsg.getStyleClass().add("msg-error"); resetMsg.setText("Token is invalid or expired."); }
                case DB_ERROR -> { resetMsg.getStyleClass().add("msg-error"); resetMsg.setText("Server error. Please try again."); }
            }
        });
    }
}
