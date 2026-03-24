package SparkAI.ui;

import SparkAI.dao.UserDAO;
import SparkAI.model.User;
import SparkAI.service.AuthService;
import SparkAI.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.List;

/**
 * AdminPanelScreen - Admin user management. Fixed: table grows to fill space.
 */
public class AdminPanelScreen {
    private final Stage stage;
    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    public AdminPanelScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("TraceIT — Admin Panel");

        // ── Sidebar ───────────────────────────────────────────────────────
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(210);
        sidebar.setMinWidth(180);
        sidebar.setMaxWidth(220);

        Label sideTitle = new Label("🔍 TraceIT");
        sideTitle.getStyleClass().add("sidebar-title");
        sideTitle.setPadding(new Insets(20, 16, 16, 16));

        Button dashBtn   = sideBtn("🏠  Dashboard");
        Button adminBtn  = sideBtn("⚙️  Admin Panel");
        adminBtn.getStyleClass().add("sidebar-btn-active");
        Button logoutBtn = sideBtn("🚪  Logout");
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(sideTitle, new Separator(), dashBtn, adminBtn, spacer, logoutBtn);

        // ── Main Content ──────────────────────────────────────────────────
        VBox content = new VBox(14);
        content.setPadding(new Insets(28, 28, 28, 28));
        content.setStyle("-fx-background-color: #F0F4F8;");
        VBox.setVgrow(content, Priority.ALWAYS);
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("User Management");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("View and manage all registered user accounts.");
        sub.setStyle("-fx-fill:#7A8FA6;-fx-font-size:13px;");

        // Table — fills all available height
        TableView<UserRow> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setMinHeight(200);

        addCol(table, "ID",         "id",         80);
        addCol(table, "Full Name",  "fullName",   0);
        addCol(table, "Student ID", "studentId",  120);
        addCol(table, "Email",      "email",      0);
        addCol(table, "Role",       "role",       80);
        addCol(table, "Status",     "status",     80);

        ObservableList<UserRow> data = FXCollections.observableArrayList();
        refreshTable(data);
        table.setItems(data);

        // Action bar
        Label statusMsg = new Label("");
        statusMsg.setWrapText(true);
        statusMsg.setMinHeight(18);

        Button deactivateBtn = new Button("Deactivate");
        deactivateBtn.getStyleClass().add("btn-secondary");
        Button activateBtn = new Button("Activate");
        activateBtn.getStyleClass().add("btn-secondary");
        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");

        HBox btnBar = new HBox(10, deactivateBtn, activateBtn, deleteBtn, refreshBtn);
        btnBar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(heading, sub, new Separator(), table, btnBar, statusMsg);

        // Root
        HBox root = new HBox(sidebar, content);
        Scene scene = new Scene(root, 1000, 640);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // Handlers
        dashBtn.setOnAction(e -> new ScreenNavigator(stage).goToDashboard());
        logoutBtn.setOnAction(e -> { SessionManager.getInstance().logout(); new ScreenNavigator(stage).goToLogin(); });
        refreshBtn.setOnAction(e -> { data.clear(); refreshTable(data); });

        deactivateBtn.setOnAction(e -> {
            UserRow sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setMsg(statusMsg, "Please select a user first.", false); return; }
            if (authService.deactivateUser(sel.getId())) {
                setMsg(statusMsg, "✓ '" + sel.getFullName() + "' deactivated.", true);
                data.clear(); refreshTable(data);
            }
        });

        activateBtn.setOnAction(e -> {
            UserRow sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setMsg(statusMsg, "Please select a user first.", false); return; }
            if (authService.activateUser(sel.getId())) {
                setMsg(statusMsg, "✓ '" + sel.getFullName() + "' activated.", true);
                data.clear(); refreshTable(data);
            }
        });

        deleteBtn.setOnAction(e -> {
            UserRow sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setMsg(statusMsg, "Please select a user first.", false); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Permanently delete '" + sel.getFullName() + "'? This cannot be undone.",
                ButtonType.YES, ButtonType.CANCEL);
            confirm.setTitle("Confirm Delete"); confirm.setHeaderText("Delete User Account");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES && authService.deleteUser(sel.getId())) {
                    setMsg(statusMsg, "User deleted.", false); data.clear(); refreshTable(data);
                }
            });
        });
    }

    @SuppressWarnings("unchecked")
    private <T> void addCol(TableView<UserRow> table, String title, String prop, int maxW) {
        TableColumn<UserRow, T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        if (maxW > 0) col.setMaxWidth(maxW);
        table.getColumns().add(col);
    }

    private void setMsg(Label lbl, String text, boolean success) {
        lbl.setStyle(success ? "-fx-text-fill:#27AE60;-fx-font-size:13px;" : "-fx-text-fill:#E74C3C;-fx-font-size:13px;");
        lbl.setText(text);
    }

    private void refreshTable(ObservableList<UserRow> data) {
        for (User u : userDAO.getAllUsers())
            data.add(new UserRow(u.getId(), u.getFullName(), u.getStudentId(),
                u.getEmail(), u.getRole().name(), u.isActive() ? "Active" : "Inactive"));
    }

    private Button sideBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("sidebar-btn");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    public static class UserRow {
        private final int id;
        private final String fullName, studentId, email, role, status;
        public UserRow(int id, String fn, String sid, String em, String ro, String st) {
            this.id=id; this.fullName=fn; this.studentId=sid; this.email=em; this.role=ro; this.status=st;
        }
        public int getId()          { return id; }
        public String getFullName() { return fullName; }
        public String getStudentId(){ return studentId; }
        public String getEmail()    { return email; }
        public String getRole()     { return role; }
        public String getStatus()   { return status; }
    }
}
