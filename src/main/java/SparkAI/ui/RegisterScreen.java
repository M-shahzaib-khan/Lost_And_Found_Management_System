package SparkAI.ui;

import SparkAI.service.AuthService;
import SparkAI.service.AuthService.RegisterResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * RegisterScreen - New user registration UI.
 * Fixed: ScrollPane wraps the form so tall content never clips.
 */
public class RegisterScreen {
    private final Stage stage;
    private final AuthService authService = new AuthService();

    public RegisterScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("TraceIT — Create Account");

        // Left panel
        VBox leftPanel = new VBox(20);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(260);
        leftPanel.setMinWidth(200);
        leftPanel.setMaxWidth(280);
        leftPanel.setStyle("-fx-background-color: #1A3C5E;");
        leftPanel.setPadding(new Insets(50, 22, 50, 22));

        Text logo = new Text("🔍 TraceIT");
        logo.setStyle("-fx-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        Text tag = new Text("Create your account\nto report or find lost items.");
        tag.setStyle("-fx-fill: #A8C8E8; -fx-font-size: 12px; -fx-text-alignment: center;");
        leftPanel.getChildren().addAll(logo, tag);

        // Form card — no fixed widths on children, they grow with the card
        VBox card = new VBox(11);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(30, 32, 30, 32));
        card.setMaxWidth(400);

        Text heading = new Text("Create Account");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("Fill in your details to register.");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        Label nameLbl = new Label("Full Name");        nameLbl.getStyleClass().add("field-label");
        TextField nameField = new TextField();         nameField.setPromptText("e.g. Shahzaib Khan");  nameField.setMaxWidth(Double.MAX_VALUE);

        Label sidLbl = new Label("Student ID");        sidLbl.getStyleClass().add("field-label");
        TextField sidField = new TextField();          sidField.setPromptText("e.g. 23i-0850");        sidField.setMaxWidth(Double.MAX_VALUE);

        Label emailLbl = new Label("Email Address");   emailLbl.getStyleClass().add("field-label");
        TextField emailField = new TextField();        emailField.setPromptText("student@uni.edu");    emailField.setMaxWidth(Double.MAX_VALUE);

        Label passLbl = new Label("Password");         passLbl.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField(); passField.setPromptText("Min 8 chars, 1 upper, 1 digit, 1 special"); passField.setMaxWidth(Double.MAX_VALUE);

        Label confLbl = new Label("Confirm Password"); confLbl.getStyleClass().add("field-label");
        PasswordField confField = new PasswordField(); confField.setPromptText("Re-enter password");   confField.setMaxWidth(Double.MAX_VALUE);

        Label msgLbl = new Label("");
        msgLbl.setWrapText(true);
        msgLbl.setMaxWidth(Double.MAX_VALUE);
        msgLbl.setMinHeight(18);

        Button registerBtn = new Button("Create Account");
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        Label backLink = new Label("← Back to Login");
        backLink.getStyleClass().add("link-label");
        backLink.setOnMouseClicked(e -> new ScreenNavigator(stage).goToLogin());

        card.getChildren().addAll(
            heading, sub, new Separator(),
            nameLbl, nameField, sidLbl, sidField,
            emailLbl, emailField, passLbl, passField,
            confLbl, confField, msgLbl, registerBtn, backLink
        );

        // ScrollPane wraps card so the form is always reachable
        ScrollPane scroll = new ScrollPane(card);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: #F0F4F8; -fx-border-color: transparent;");

        StackPane right = new StackPane(scroll);
        right.setStyle("-fx-background-color: #F0F4F8;");
        right.setPadding(new Insets(30));
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox root = new HBox(leftPanel, right);
        Scene scene = new Scene(root, 800, 580);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        registerBtn.setOnAction(e -> handleRegister(nameField, sidField, emailField, passField, confField, msgLbl));
    }

    private void handleRegister(TextField nf, TextField sf, TextField ef,
                                 PasswordField pf, PasswordField cf, Label msg) {
        for (Control c : new Control[]{nf, sf, ef, pf, cf})
            c.getStyleClass().remove("text-field-error");
        msg.getStyleClass().removeAll("msg-error", "msg-success");
        msg.setText("");

        RegisterResult r = authService.register(nf.getText(), sf.getText(), ef.getText(), pf.getText(), cf.getText());
        switch (r) {
            case SUCCESS -> { msg.getStyleClass().add("msg-success"); msg.setText("✓ Account created! You can now log in."); pf.clear(); cf.clear(); }
            case EMPTY_FIELDS -> {
                msg.getStyleClass().add("msg-error"); msg.setText("Please fill in all required fields.");
                if (nf.getText().isBlank()) nf.getStyleClass().add("text-field-error");
                if (sf.getText().isBlank()) sf.getStyleClass().add("text-field-error");
                if (ef.getText().isBlank()) ef.getStyleClass().add("text-field-error");
                if (pf.getText().isBlank()) pf.getStyleClass().add("text-field-error");
            }
            case INVALID_NAME       -> { msg.getStyleClass().add("msg-error"); msg.setText("Name: letters and spaces only (2–100 chars)."); nf.getStyleClass().add("text-field-error"); }
            case INVALID_STUDENT_ID -> { msg.getStyleClass().add("msg-error"); msg.setText("Student ID: 4–20 alphanumeric chars (hyphens ok)."); sf.getStyleClass().add("text-field-error"); }
            case INVALID_EMAIL      -> { msg.getStyleClass().add("msg-error"); msg.setText("Enter a valid email address."); ef.getStyleClass().add("text-field-error"); }
            case WEAK_PASSWORD      -> { msg.getStyleClass().add("msg-error"); msg.setText("Password needs 8+ chars, 1 uppercase, 1 digit, 1 special."); pf.getStyleClass().add("text-field-error"); }
            case PASSWORDS_DONT_MATCH -> { msg.getStyleClass().add("msg-error"); msg.setText("Passwords do not match."); cf.getStyleClass().add("text-field-error"); }
            case EMAIL_TAKEN        -> { msg.getStyleClass().add("msg-error"); msg.setText("This email is already registered. Please log in."); ef.getStyleClass().add("text-field-error"); }
            case STUDENT_ID_TAKEN   -> { msg.getStyleClass().add("msg-error"); msg.setText("This Student ID is already registered."); sf.getStyleClass().add("text-field-error"); }
            case DB_ERROR           -> { msg.getStyleClass().add("msg-error"); msg.setText("Server error. Please try again."); }
        }
    }
}
