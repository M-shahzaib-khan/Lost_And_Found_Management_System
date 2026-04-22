package SparkAI.ui;

import SparkAI.model.User;
import SparkAI.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class DashboardScreen {
    private final Stage stage;
    public DashboardScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("SparkAI — Dashboard");
        User user = SessionManager.getInstance().getCurrentUser();
        String name = user != null ? user.getFullName() : "User";
        boolean isAdmin = SessionManager.getInstance().isAdmin();

        VBox sidebar = buildSidebar(stage, "home");
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #EEF2F7;");

        VBox banner = new VBox(6);
        banner.setStyle("-fx-background-color:linear-gradient(to right,#0F2A45,#1E5A96);-fx-background-radius:12;-fx-padding:26 28;");
        Text welcome = new Text("Welcome back, " + name + " 👋");
        welcome.setStyle("-fx-fill:white;-fx-font-size:22px;-fx-font-weight:bold;");
        Text subW = new Text("Sprint 2 complete — Item reporting, search & matching are live.");
        subW.setStyle("-fx-fill:#A8C8E8;-fx-font-size:13px;");
        banner.getChildren().addAll(welcome, subW);

        Text actTitle = new Text("Quick Actions");
        actTitle.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-fill:#0F2A45;");

        HBox actions = new HBox(16);
        actions.getChildren().addAll(
            actionCard("📋","Report Lost Item",  "#E8F4FD", e -> new ScreenNavigator(stage).goToReportLost()),
            actionCard("📦","Report Found Item", "#E8F8F5", e -> new ScreenNavigator(stage).goToReportFound()),
            actionCard("🔎","Search Items",      "#FEF9E7", e -> new ScreenNavigator(stage).goToSearch()),
            actionCard("🔗","View Matches",      "#F4ECFF", e -> new ScreenNavigator(stage).goToMatches())
        );

        // Sprint status card
        VBox s2Card = new VBox(10);
        s2Card.setStyle("-fx-background-color:white;-fx-background-radius:10;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.07),8,0,0,2);-fx-padding:22;");
        Text s2Title = new Text("✅ Sprint 2 — New Features");
        s2Title.setStyle("-fx-font-size:14px;-fx-font-weight:bold;-fx-fill:#27AE60;");
        VBox feats = new VBox(6);
        for (String f : new String[]{
            "✓ Report Lost Item (with category, location, date)",
            "✓ Report Found Item (with category, location, date)",
            "✓ Search Items by keyword, category, location",
            "✓ Automatic Item Matching Engine (score-based)",
            "✓ Admin — Confirm or Reject matches"
        }) { Label l = new Label(f); l.setStyle("-fx-font-size:13px;-fx-text-fill:#2C3E50;"); feats.getChildren().add(l); }
        s2Card.getChildren().addAll(s2Title, new Separator(), feats);

        content.getChildren().addAll(banner, actTitle, actions, s2Card);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:#EEF2F7;-fx-border-color:transparent;");
        HBox.setHgrow(scroll, Priority.ALWAYS);

        HBox root = new HBox(sidebar, scroll);
        Scene scene = new Scene(root, 1000, 660);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene); stage.show();
    }

    // ── Static sidebar builder used by ALL screens ────────────────────────────
    public static VBox buildSidebar(Stage stage, String active) {
        VBox sidebar = new VBox(0);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(210); sidebar.setMinWidth(180); sidebar.setMaxWidth(220);

        Label title = new Label("🔍 SparkAI");
        title.getStyleClass().add("sidebar-title");
        title.setPadding(new Insets(20,16,16,16));

        boolean isAdmin = SessionManager.getInstance().isAdmin();

        Button[] btns = {
            sBtn("🏠  Dashboard",        "home",    active, e -> new ScreenNavigator(stage).goToDashboard()),
            sBtn("📋  Report Lost Item",  "lost",    active, e -> new ScreenNavigator(stage).goToReportLost()),
            sBtn("📦  Report Found Item", "found",   active, e -> new ScreenNavigator(stage).goToReportFound()),
            sBtn("🔎  Search Items",      "search",  active, e -> new ScreenNavigator(stage).goToSearch()),
            sBtn("🔗  Matches",           "matches", active, e -> new ScreenNavigator(stage).goToMatches()),
        };

        Button adminBtn = sBtn("⚙️  Admin Panel", "admin", active, e -> new ScreenNavigator(stage).goToAdminPanel());
        adminBtn.setVisible(isAdmin); adminBtn.setManaged(isAdmin);

        Button logoutBtn = sBtn("🚪  Logout", "logout", active, e -> {
            SessionManager.getInstance().logout();
            new ScreenNavigator(stage).goToLogin();
        });

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(title);
        sidebar.getChildren().add(new Separator());
        for (Button b : btns) sidebar.getChildren().add(b);
        if (isAdmin) sidebar.getChildren().add(adminBtn);
        sidebar.getChildren().addAll(spacer, logoutBtn);
        return sidebar;
    }

    private static Button sBtn(String text, String key, String active,
                                javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button b = new Button(text);
        b.getStyleClass().add(key.equals(active) ? "sidebar-btn-active" : "sidebar-btn");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(handler);
        return b;
    }

    private VBox actionCard(String icon, String title, String color,
                             javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        VBox c = new VBox(7); c.setAlignment(Pos.CENTER_LEFT);
        c.setPrefWidth(170); c.setMaxWidth(190);
        c.setStyle("-fx-background-color:"+color+";-fx-background-radius:10;-fx-padding:18;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.06),5,0,0,2);-fx-cursor:hand;");
        Text ico = new Text(icon); ico.setStyle("-fx-font-size:24px;");
        Label t = new Label(title); t.setStyle("-fx-font-weight:bold;-fx-font-size:13px;-fx-text-fill:#1A3C5E;");
        c.getChildren().addAll(ico, t);
        c.setOnMouseClicked(e -> handler.handle(null));
        return c;
    }
}
