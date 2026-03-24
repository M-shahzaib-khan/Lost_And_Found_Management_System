package SparkAI.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class ScreenNavigator {
    private final Stage stage;
    public ScreenNavigator(Stage stage) { this.stage = stage; }

    public void goToLogin()         { new LoginScreen(stage).show(); }
    public void goToRegister()      { new RegisterScreen(stage).show(); }
    public void goToDashboard()     { new DashboardScreen(stage).show(); }
    public void goToForgotPassword(){ new ForgotPasswordScreen(stage).show(); }
    public void goToAdminPanel()    { new AdminPanelScreen(stage).show(); }
    public void goToReportLost()    { new ReportLostScreen(stage).show(); }
    public void goToReportFound()   { new ReportFoundScreen(stage).show(); }
    public void goToSearch()        { new SearchScreen(stage).show(); }
    public void goToMatches()       { new MatchesScreen(stage).show(); }

    public Stage getStage() { return stage; }

    public static void applyStyle(Scene scene) {
        String css = ScreenNavigator.class.getResource("/SparkAI/style.css").toExternalForm();
        scene.getStylesheets().add(css);
    }
}
