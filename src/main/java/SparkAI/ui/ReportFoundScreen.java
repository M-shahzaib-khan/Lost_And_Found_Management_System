package SparkAI.ui;

import SparkAI.service.ItemService;
import SparkAI.util.SessionManager;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.time.LocalDate;

public class ReportFoundScreen {
    private final Stage stage;
    private final ItemService svc = new ItemService();

    public ReportFoundScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("TraceIT — Report Found Item");

        VBox sidebar = DashboardScreen.buildSidebar(stage, "found");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #EEF2F7;");
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("📦 Report a Found Item");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("Help reunite someone with their lost item by logging what you found.");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        VBox card = new VBox(13);
        card.getStyleClass().add("card");
        card.setMaxWidth(600);

        Label titleLbl = new Label("Item Title *"); titleLbl.getStyleClass().add("field-label");
        TextField titleField = new TextField(); titleField.setPromptText("e.g. Blue Backpack");
        titleField.setMaxWidth(Double.MAX_VALUE);

        Label catLbl = new Label("Category *"); catLbl.getStyleClass().add("field-label");
        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll(ItemService.CATEGORIES);
        catBox.setPromptText("Select category"); catBox.setMaxWidth(Double.MAX_VALUE);

        Label locLbl = new Label("Where Found *"); locLbl.getStyleClass().add("field-label");
        TextField locField = new TextField(); locField.setPromptText("e.g. Library 2nd Floor, near reading area");
        locField.setMaxWidth(Double.MAX_VALUE);

        Label dateLbl = new Label("Date Found *"); dateLbl.getStyleClass().add("field-label");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);

        Label descLbl = new Label("Description"); descLbl.getStyleClass().add("field-label");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Describe the item in detail (colour, brand, condition, contents if any)...");
        descArea.setPrefRowCount(3); descArea.setWrapText(true); descArea.setMaxWidth(Double.MAX_VALUE);

        Label msgLbl = new Label(""); msgLbl.setWrapText(true); msgLbl.setMaxWidth(Double.MAX_VALUE); msgLbl.setMinHeight(18);

        Button submitBtn = new Button("Submit Found Item Report");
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
            ItemService.ReportResult r = svc.reportFoundItem(uid,
                titleField.getText(), catBox.getValue(),
                descArea.getText(), locField.getText(), datePicker.getValue());

            switch (r) {
                case SUCCESS -> {
                    msgLbl.getStyleClass().add("msg-success");
                    msgLbl.setText("✓ Found item reported! The system will check for matches.");
                    titleField.clear(); locField.clear(); descArea.clear();
                    catBox.setValue(null); datePicker.setValue(LocalDate.now());
                }
                case EMPTY_FIELDS -> {
                    msgLbl.getStyleClass().add("msg-error"); msgLbl.setText("Please fill in all required fields (*).");
                    if (titleField.getText().isBlank()) titleField.getStyleClass().add("text-field-error");
                    if (locField.getText().isBlank())   locField.getStyleClass().add("text-field-error");
                }
                case INVALID_DATE -> { msgLbl.getStyleClass().add("msg-error"); msgLbl.setText("Date found cannot be in the future."); }
                case DB_ERROR     -> { msgLbl.getStyleClass().add("msg-error"); msgLbl.setText("Server error. Please try again."); }
            }
        });
    }
}
