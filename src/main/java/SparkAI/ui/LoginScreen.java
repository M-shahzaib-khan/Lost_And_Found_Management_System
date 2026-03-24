package SparkAI.ui;

import SparkAI.service.AuthService;
import SparkAI.service.AuthService.LoginResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * LoginScreen - User login UI. Fixed: responsive, no overflow.
 */
public class LoginScreen {
    private final Stage stage;
    private final AuthService authService = new AuthService();

    public LoginScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("TraceIT — Login");

        // Left branding panel
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(280);
        leftPanel.setMinWidth(200);
        leftPanel.setMaxWidth(300);
        leftPanel.setStyle("-fx-background-color: #1A3C5E;");
        leftPanel.setPadding(new Insets(50, 25, 50, 25));

        Text logoText = new Text("🔍 TraceIT");
        logoText.setStyle("-fx-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");
        Text tagline = new Text("Lost & Found\nManagement System");
        tagline.setStyle("-fx-fill: #A8C8E8; -fx-font-size: 13px; -fx-text-alignment: center;");
        Text uni = new Text("CS3009 · Spring 2026");
        uni.setStyle("-fx-fill: #7A9EBE; -fx-font-size: 11px;");
        leftPanel.getChildren().addAll(logoText, tagline, new Separator(), uni);

        // Form card
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(32, 32, 32, 32));
        card.setMaxWidth(360);

        Text heading = new Text("Welcome Back");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("Sign in to your TraceIT account");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        Label emailLbl = new Label("Email Address");
        emailLbl.getStyleClass().add("field-label");
        TextField emailField = new TextField();
        emailField.setPromptText("student@uni.edu");
        emailField.setMaxWidth(Double.MAX_VALUE);

        Label passLbl = new Label("Password");
        passLbl.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Your password");
        passField.setMaxWidth(Double.MAX_VALUE);

        Label errorLbl = new Label("");
        errorLbl.getStyleClass().add("msg-error");
        errorLbl.setWrapText(true);
        errorLbl.setMaxWidth(Double.MAX_VALUE);
        errorLbl.setMinHeight(18);

        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        HBox links = new HBox(12);
        links.setAlignment(Pos.CENTER);
        Label forgotLnk = new Label("Forgot Password?");
        forgotLnk.getStyleClass().add("link-label");
        Label pipe = new Label("|");
        pipe.setStyle("-fx-text-fill: #CBD5E0;");
        Label regLnk = new Label("Create Account");
        regLnk.getStyleClass().add("link-label");
        links.getChildren().addAll(forgotLnk, pipe, regLnk);

        card.getChildren().addAll(heading, sub, new Separator(),
            emailLbl, emailField, passLbl, passField, errorLbl, loginBtn, links);

        // Right wrapper — centers the card
        StackPane right = new StackPane(card);
        right.setStyle("-fx-background-color: #F0F4F8;");
        right.setPadding(new Insets(30));
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox root = new HBox(leftPanel, right);
        Scene scene = new Scene(root, 800, 520);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        loginBtn.setOnAction(e -> handleLogin(emailField, passField, errorLbl));
        passField.setOnAction(e -> handleLogin(emailField, passField, errorLbl));
        forgotLnk.setOnMouseClicked(e -> new ScreenNavigator(stage).goToForgotPassword());
        regLnk.setOnMouseClicked(e -> new ScreenNavigator(stage).goToRegister());
    }

    private void handleLogin(TextField ef, PasswordField pf, Label err) {
        err.setText("");
        ef.getStyleClass().remove("text-field-error");
        pf.getStyleClass().remove("text-field-error");
        LoginResult r = authService.login(ef.getText().trim(), pf.getText());
        switch (r) {
            case SUCCESS -> new ScreenNavigator(stage).goToDashboard();
            case EMPTY_FIELDS -> {
                err.setText("Please fill in all fields.");
                if (ef.getText().isBlank()) ef.getStyleClass().add("text-field-error");
                if (pf.getText().isBlank()) pf.getStyleClass().add("text-field-error");
            }
            case INVALID_EMAIL_FORMAT -> { err.setText("Enter a valid email address."); ef.getStyleClass().add("text-field-error"); }
            case USER_NOT_FOUND, WRONG_PASSWORD -> err.setText("Incorrect email or password.");
            case ACCOUNT_INACTIVE -> err.setText("Account deactivated. Contact admin.");
        }
    }
}
