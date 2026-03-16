package com.example.demo3.ui;

import com.example.demo3.model.User;
import com.example.demo3.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * DashboardScreen - Main dashboard shown after successful login.
 * Sprint 1 placeholder for future modules (Sprint 2+).
 */
public class DashboardScreen {

    private final Stage stage;

    public DashboardScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("SparkAI — Dashboard");

        User user = SessionManager.getInstance().getCurrentUser();
        String name = user != null ? user.getFullName() : "User";
        boolean isAdmin = SessionManager.getInstance().isAdmin();

        // ── Sidebar ───────────────────────────────────────────────────────
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");

        Label sideTitle = new Label("🔍 SparkAI");
        sideTitle.getStyleClass().add("sidebar-title");

        Button dashBtn     = makeSideBtn("🏠  Dashboard",     true);
        Button lostBtn     = makeSideBtn("📋  Report Lost Item",  false);
        Button foundBtn    = makeSideBtn("📦  Report Found Item", false);
        Button searchBtn   = makeSideBtn("🔎  Search Items",      false);
        Button profileBtn  = makeSideBtn("👤  My Profile",        false);
        Button adminBtn    = makeSideBtn("⚙️  Admin Panel",       false);
        Button logoutBtn   = makeSideBtn("🚪  Logout",            false);

        adminBtn.setVisible(isAdmin);
        adminBtn.setManaged(isAdmin);

        sidebar.getChildren().addAll(sideTitle, new Separator(),
                dashBtn, lostBtn, foundBtn, searchBtn, profileBtn);
        if (isAdmin) sidebar.getChildren().add(adminBtn);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(spacer, logoutBtn);

        // ── Main Content ──────────────────────────────────────────────────
        VBox content = new VBox(24);
        content.setPadding(new Insets(40));
        content.setStyle("-fx-background-color: #F0F4F8;");
        HBox.setHgrow(content, Priority.ALWAYS);

        // Welcome banner
        VBox banner = new VBox(8);
        banner.setStyle("-fx-background-color: #1A3C5E; -fx-background-radius: 12; -fx-padding: 30;");
        Text welcome = new Text("Welcome back, " + name + "! 👋");
        welcome.setStyle("-fx-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        Text subWelcome = new Text("Sprint 1 complete — User Authentication Module is live.");
        subWelcome.setStyle("-fx-fill: #A8C8E8; -fx-font-size: 14px;");
        banner.getChildren().addAll(welcome, subWelcome);

        // Quick actions
        Text actionsTitle = new Text("Quick Actions");
        actionsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #1A3C5E;");

        HBox actions = new HBox(20);
        actions.getChildren().addAll(
                makeActionCard("📋", "Report Lost Item",  "Coming in Sprint 2", "#E8F4FD"),
                makeActionCard("📦", "Report Found Item", "Coming in Sprint 2", "#E8F8F5"),
                makeActionCard("🔎", "Search Items",      "Coming in Sprint 2", "#FEF9E7")
        );

        // Sprint 1 completion card
        VBox sprint1Card = new VBox(10);
        sprint1Card.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.08),8,0,0,2); -fx-padding: 24;");
        Text sprint1Title = new Text("✅ Sprint 1 — Completed Features");
        sprint1Title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #27AE60;");
        String[] features = {
                "✓ User Registration with input validation",
                "✓ Secure Login with bcrypt password verification",
                "✓ Session Management",
                "✓ Password Reset (token generation — email in Sprint 2)",
                "✓ Admin Account Deactivation / Deletion"
        };
        VBox featureList = new VBox(6);
        for (String f : features) {
            Label lbl = new Label(f);
            lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #2C3E50;");
            featureList.getChildren().add(lbl);
        }
        sprint1Card.getChildren().addAll(sprint1Title, new Separator(), featureList);

        content.getChildren().addAll(banner, actionsTitle, actions, sprint1Card);

        // ── Root ──────────────────────────────────────────────────────────
        HBox root = new HBox(sidebar, content);
        Scene scene = new Scene(root, 1000, 650);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene);
        stage.show();

        // ── Event Handlers ────────────────────────────────────────────────
        logoutBtn.setOnAction(e -> {
            SessionManager.getInstance().logout();
            new ScreenNavigator(stage).goToLogin();
        });

        adminBtn.setOnAction(e -> new ScreenNavigator(stage).goToAdminPanel());

        // Sprint 2+ buttons — show "Coming Soon" alert
        for (Button btn : new Button[]{lostBtn, foundBtn, searchBtn}) {
            btn.setOnAction(e -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "This feature will be available in Sprint 2.", ButtonType.OK);
                alert.setTitle("Coming Soon");
                alert.setHeaderText("Feature Not Yet Available");
                alert.showAndWait();
            });
        }
    }

    private Button makeSideBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.getStyleClass().add(active ? "sidebar-btn-active" : "sidebar-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private VBox makeActionCard(String icon, String title, String subtitle, String color) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10; " +
                "-fx-padding: 20; -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.06),6,0,0,2);");
        Text ico = new Text(icon);
        ico.setStyle("-fx-font-size: 28px;");
        Label t = new Label(title);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1A3C5E;");
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-size: 11px; -fx-text-fill: #7A8FA6;");
        card.getChildren().addAll(ico, t, s);
        return card;
    }
}
