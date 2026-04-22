package SparkAI.ui;

import SparkAI.service.ItemService;
import SparkAI.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.time.LocalDate;

public class ReportLostScreen {
    private final Stage stage;
    private final ItemService svc = new ItemService();

    public ReportLostScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("SparkAI — Report Lost Item");

        VBox sidebar = DashboardScreen.buildSidebar(stage, "lost");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #EEF2F7;");
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("📋 Report a Lost Item");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("Fill in the details of your lost item so others can help you find it.");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        VBox card = new VBox(13);
        card.getStyleClass().add("card");
        card.setMaxWidth(600);

        // Title
        Label titleLbl = new Label("Item Title *"); titleLbl.getStyleClass().add("field-label");
        TextField titleField = new TextField(); titleField.setPromptText("e.g. Black Leather Wallet");
        titleField.setMaxWidth(Double.MAX_VALUE);

        // Category
        Label catLbl = new Label("Category *"); catLbl.getStyleClass().add("field-label");
        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll(ItemService.CATEGORIES);
        catBox.setPromptText("Select category");
        catBox.setMaxWidth(Double.MAX_VALUE);

        // Location
        Label locLbl = new Label("Last Seen Location *"); locLbl.getStyleClass().add("field-label");
        TextField locField = new TextField(); locField.setPromptText("e.g. CS Department Lab, Block B");
        locField.setMaxWidth(Double.MAX_VALUE);

        // Date
        Label dateLbl = new Label("Date Lost *"); dateLbl.getStyleClass().add("field-label");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);

        // Description
        Label descLbl = new Label("Description"); descLbl.getStyleClass().add("field-label");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Provide any additional details (colour, brand, distinguishing features)...");
        descArea.setPrefRowCount(3); descArea.setWrapText(true);
        descArea.setMaxWidth(Double.MAX_VALUE);

        Label msgLbl = new Label(""); msgLbl.setWrapText(true); msgLbl.setMaxWidth(Double.MAX_VALUE); msgLbl.setMinHeight(18);

        Button submitBtn = new Button("Submit Lost Item Report");
        submitBtn.getStyleClass().add("btn-primary"); submitBtn.setMaxWidth(Double.MAX_VALUE);

        Button backBtn = new Button("← Back to Dashboard");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setOnAction(e -> new ScreenNavigator(stage).goToDashboard());

        card.getChildren().addAll(titleLbl, titleField, catLbl, catBox,
            locLbl, locField, dateLbl, datePicker, descLbl, descArea,
            msgLbl, submitBtn, backBtn);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#EEF2F7;-fx-border-color:transparent;");
        HBox.setHgrow(scroll, Priority.ALWAYS);

        content.getChildren().addAll(heading, sub, card);

        HBox root = new HBox(sidebar, scroll);
        Scene scene = new Scene(root, 980, 660);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene); stage.show();

        submitBtn.setOnAction(e -> {
            msgLbl.getStyleClass().removeAll("msg-success","msg-error");
            for (Control c2 : new Control[]{titleField, locField})
                c2.getStyleClass().remove("text-field-error");

            int uid = SessionManager.getInstance().getCurrentUser().getId();
            ItemService.ReportResult r = svc.reportLostItem(uid,
                titleField.getText(), catBox.getValue(),
                descArea.getText(), locField.getText(), datePicker.getValue());

            switch (r) {
                case SUCCESS -> {
                    msgLbl.getStyleClass().add("msg-success");
                    msgLbl.setText("✓ Lost item reported successfully! We will notify you if a match is found.");
                    titleField.clear(); locField.clear(); descArea.clear();
                    catBox.setValue(null); datePicker.setValue(LocalDate.now());
                }
                case EMPTY_FIELDS -> {
                    msgLbl.getStyleClass().add("msg-error");
                    msgLbl.setText("Please fill in all required fields (*).");
                    if (titleField.getText().isBlank()) titleField.getStyleClass().add("text-field-error");
                    if (locField.getText().isBlank())   locField.getStyleClass().add("text-field-error");
                }
                case INVALID_DATE -> { msgLbl.getStyleClass().add("msg-error"); msgLbl.setText("Date lost cannot be in the future."); }
                case DB_ERROR     -> { msgLbl.getStyleClass().add("msg-error"); msgLbl.setText("Server error. Please try again."); }
            }
        });
    }
}
