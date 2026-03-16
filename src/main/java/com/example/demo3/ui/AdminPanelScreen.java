package com.example.demo3.ui;


import com.example.demo3.dao.UserDAO;
import com.example.demo3.model.User;
import com.example.demo3.service.AuthService;
import com.example.demo3.util.SessionManager;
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
 * AdminPanelScreen - Admin view to manage user accounts.
 * Supports: view all users, deactivate, activate, delete.
 */
public class AdminPanelScreen {

    private final Stage stage;
    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();

    public AdminPanelScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("SparkAI — Admin Panel");

        // ── Sidebar ───────────────────────────────────────────────────────
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");
        Label sideTitle = new Label("🔍 SparkAI");
        sideTitle.getStyleClass().add("sidebar-title");
        Button dashBtn  = makeSideBtn("🏠  Dashboard");
        Button adminBtn = makeSideBtn("⚙️  Admin Panel");
        adminBtn.getStyleClass().add("sidebar-btn-active");
        Button logoutBtn = makeSideBtn("🚪  Logout");
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(sideTitle, new Separator(), dashBtn, adminBtn, spacer, logoutBtn);

        // ── Content ───────────────────────────────────────────────────────
        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setStyle("-fx-background-color: #F0F4F8;");
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("User Management");
        heading.getStyleClass().add("section-heading");

        Text subheading = new Text("View and manage all registered user accounts.");
        subheading.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        // ── User Table ────────────────────────────────────────────────────
        TableView<UserRow> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<UserRow, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setMaxWidth(60);

        TableColumn<UserRow, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<UserRow, String> sidCol = new TableColumn<>("Student ID");
        sidCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));

        TableColumn<UserRow, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<UserRow, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setMaxWidth(80);

        TableColumn<UserRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setMaxWidth(80);

        table.getColumns().addAll(idCol, nameCol, sidCol, emailCol, roleCol, statusCol);

        // Load users
        ObservableList<UserRow> data = FXCollections.observableArrayList();
        refreshTable(data);
        table.setItems(data);

        // ── Action Buttons ────────────────────────────────────────────────
        Label statusMsg = new Label("");
        statusMsg.setWrapText(true);

        Button deactivateBtn = new Button("Deactivate User");
        deactivateBtn.getStyleClass().add("btn-secondary");

        Button activateBtn = new Button("Activate User");
        activateBtn.getStyleClass().add("btn-secondary");

        Button deleteBtn = new Button("Delete User");
        deleteBtn.getStyleClass().add("btn-danger");

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");

        HBox btnBar = new HBox(12, deactivateBtn, activateBtn, deleteBtn, refreshBtn);
        btnBar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(heading, subheading, new Separator(), table, btnBar, statusMsg);

        // ── Root ──────────────────────────────────────────────────────────
        HBox root = new HBox(sidebar, content);
        Scene scene = new Scene(root, 1050, 680);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // ── Handlers ─────────────────────────────────────────────────────
        dashBtn.setOnAction(e -> new ScreenNavigator(stage).goToDashboard());

        logoutBtn.setOnAction(e -> {
            SessionManager.getInstance().logout();
            new ScreenNavigator(stage).goToLogin();
        });

        refreshBtn.setOnAction(e -> { data.clear(); refreshTable(data); });

        deactivateBtn.setOnAction(e -> {
            UserRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { statusMsg.setText("Please select a user first."); return; }
            if (authService.deactivateUser(selected.getId())) {
                statusMsg.setStyle("-fx-text-fill: #27AE60;");
                statusMsg.setText("✓ User '" + selected.getFullName() + "' has been deactivated.");
                data.clear(); refreshTable(data);
            }
        });

        activateBtn.setOnAction(e -> {
            UserRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { statusMsg.setText("Please select a user first."); return; }
            if (authService.activateUser(selected.getId())) {
                statusMsg.setStyle("-fx-text-fill: #27AE60;");
                statusMsg.setText("✓ User '" + selected.getFullName() + "' has been activated.");
                data.clear(); refreshTable(data);
            }
        });

        deleteBtn.setOnAction(e -> {
            UserRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { statusMsg.setText("Please select a user first."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Permanently delete '" + selected.getFullName() + "'? This cannot be undone.",
                    ButtonType.YES, ButtonType.CANCEL);
            confirm.setTitle("Confirm Delete");
            confirm.setHeaderText("Delete User Account");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES && authService.deleteUser(selected.getId())) {
                    statusMsg.setStyle("-fx-text-fill: #E74C3C;");
                    statusMsg.setText("User deleted.");
                    data.clear(); refreshTable(data);
                }
            });
        });
    }

    private void refreshTable(ObservableList<UserRow> data) {
        List<User> users = userDAO.getAllUsers();
        for (User u : users) {
            data.add(new UserRow(
                    u.getId(), u.getFullName(), u.getStudentId(),
                    u.getEmail(), u.getRole().name(),
                    u.isActive() ? "Active" : "Inactive"
            ));
        }
    }

    private Button makeSideBtn(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("sidebar-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    /**
     * Simple JavaFX-compatible row bean for the TableView.
     */
    public static class UserRow {
        private final int id;
        private final String fullName, studentId, email, role, status;

        public UserRow(int id, String fullName, String studentId, String email, String role, String status) {
            this.id = id; this.fullName = fullName; this.studentId = studentId;
            this.email = email; this.role = role; this.status = status;
        }

        public int getId()          { return id; }
        public String getFullName() { return fullName; }
        public String getStudentId(){ return studentId; }
        public String getEmail()    { return email; }
        public String getRole()     { return role; }
        public String getStatus()   { return status; }
    }
}

