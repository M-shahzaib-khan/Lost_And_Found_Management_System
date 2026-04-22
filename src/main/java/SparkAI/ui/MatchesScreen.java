package SparkAI.ui;

import SparkAI.model.ItemMatch;
import SparkAI.service.ItemService;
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

public class MatchesScreen {
    private final Stage stage;
    private final ItemService svc = new ItemService();

    public MatchesScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("SparkAI — Item Matches");
        VBox sidebar = DashboardScreen.buildSidebar(stage, "matches");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #EEF2F7;");
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("🔗 Item Matches");
        heading.getStyleClass().add("section-heading");
        Text sub = new Text("Automatically detected potential matches between lost and found items.");
        sub.setStyle("-fx-fill: #7A8FA6; -fx-font-size: 13px;");

        TableView<MatchRow> table = new TableView<>();
        table.getStyleClass().add("table-view");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        String[][] cols = {{"#","id","50"},{"Lost Item","lostTitle","0"},{"Found Item","foundTitle","0"},
                           {"Match Score","score","100"},{"Status","status","100"}};
        for (String[] c : cols) {
            TableColumn<MatchRow,?> col = new TableColumn<>(c[0]);
            col.setCellValueFactory(new PropertyValueFactory<>(c[1]));
            if (!c[2].equals("0")) col.setMaxWidth(Integer.parseInt(c[2]));
            table.getColumns().add(col);
        }

        ObservableList<MatchRow> data = FXCollections.observableArrayList();
        table.setItems(data);

        Label statusLbl = new Label(""); statusLbl.setStyle("-fx-font-size:12px;"); statusLbl.setMinHeight(18);

        Button confirmBtn = new Button("✓ Confirm Match");
        confirmBtn.getStyleClass().add("btn-primary"); confirmBtn.setPrefWidth(160);
        Button rejectBtn = new Button("✗ Reject Match");
        rejectBtn.getStyleClass().add("btn-danger");
        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.getStyleClass().add("btn-secondary");

        HBox btnBar = new HBox(12, confirmBtn, rejectBtn, refreshBtn);
        btnBar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(heading, sub, table, btnBar, statusLbl);

        HBox root = new HBox(sidebar, content);
        Scene scene = new Scene(root, 1050, 660);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene); stage.show();

        loadMatches(data);

        refreshBtn.setOnAction(e -> { data.clear(); loadMatches(data); });

        confirmBtn.setOnAction(e -> {
            MatchRow sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setMsg(statusLbl, "Select a match first.", false); return; }
            svc.confirmMatch(sel.getId(), sel.getLostId(), sel.getFoundId());
            setMsg(statusLbl, "✓ Match confirmed! Both items marked as matched/claimed.", true);
            data.clear(); loadMatches(data);
        });

        rejectBtn.setOnAction(e -> {
            MatchRow sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setMsg(statusLbl, "Select a match first.", false); return; }
            svc.rejectMatch(sel.getId());
            setMsg(statusLbl, "Match rejected.", false);
            data.clear(); loadMatches(data);
        });
    }

    private void loadMatches(ObservableList<MatchRow> data) {
        List<ItemMatch> matches = svc.getAllMatches();
        for (ItemMatch m : matches)
            data.add(new MatchRow(m.getId(), m.getLostItemId(), m.getFoundItemId(),
                m.getLostTitle(), m.getFoundTitle(), m.getScore(), m.getStatus().name()));
    }

    private void setMsg(Label l, String t, boolean ok) {
        l.setStyle(ok ? "-fx-text-fill:#1B7A3E;-fx-font-size:12px;" : "-fx-text-fill:#C62828;-fx-font-size:12px;");
        l.setText(t);
    }

    public static class MatchRow {
        private final int id, lostId, foundId, score;
        private final String lostTitle, foundTitle, status;
        public MatchRow(int id,int li,int fi,String lt,String ft,int sc,String st){
            this.id=id;lostId=li;foundId=fi;lostTitle=lt;foundTitle=ft;score=sc;status=st;}
        public int getId(){return id;} public int getLostId(){return lostId;} public int getFoundId(){return foundId;}
        public String getLostTitle(){return lostTitle;} public String getFoundTitle(){return foundTitle;}
        public int getScore(){return score;} public String getStatus(){return status;}
    }
}
