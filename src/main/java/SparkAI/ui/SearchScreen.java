package SparkAI.ui;

import SparkAI.model.FoundItem;
import SparkAI.model.LostItem;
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

public class SearchScreen {
    private final Stage stage;
    private final ItemService svc = new ItemService();

    public SearchScreen(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setTitle("TraceIT — Search Items");
        VBox sidebar = DashboardScreen.buildSidebar(stage, "search");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #EEF2F7;");
        HBox.setHgrow(content, Priority.ALWAYS);

        Text heading = new Text("🔎 Search Lost & Found Items");
        heading.getStyleClass().add("section-heading");

        // Search bar
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Search by title, category, location, or description...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setMaxWidth(Double.MAX_VALUE);
        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setPrefWidth(100);
        Button showAllBtn = new Button("Show All");
        showAllBtn.getStyleClass().add("btn-secondary");
        searchBar.getChildren().addAll(searchField, searchBtn, showAllBtn);

        // Tabs for Lost / Found
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        // Lost Items tab
        TableView<LostRow> lostTable = buildLostTable();
        VBox lostContent = new VBox(8, lostTable);
        VBox.setVgrow(lostTable, Priority.ALWAYS);
        Tab lostTab = new Tab("📋 Lost Items", lostContent);

        // Found Items tab
        TableView<FoundRow> foundTable = buildFoundTable();
        VBox foundContent = new VBox(8, foundTable);
        VBox.setVgrow(foundTable, Priority.ALWAYS);
        Tab foundTab = new Tab("📦 Found Items", foundContent);

        tabs.getTabs().addAll(lostTab, foundTab);

        Label statusLbl = new Label(""); statusLbl.setStyle("-fx-text-fill:#7A8FA6;-fx-font-size:12px;");

        content.getChildren().addAll(heading, searchBar, statusLbl, tabs);

        HBox root = new HBox(sidebar, content);
        Scene scene = new Scene(root, 1050, 680);
        ScreenNavigator.applyStyle(scene);
        stage.setScene(scene); stage.show();

        // Load all on open
        loadAll(lostTable, foundTable, statusLbl);

        searchBtn.setOnAction(e -> {
            String kw = searchField.getText().trim();
            if (kw.isBlank()) { loadAll(lostTable, foundTable, statusLbl); return; }
            List<LostItem>  lost  = svc.searchLost(kw);
            List<FoundItem> found = svc.searchFound(kw);
            populateLost(lostTable, lost);
            populateFound(foundTable, found);
            statusLbl.setText("Found " + lost.size() + " lost and " + found.size() + " found items for \"" + kw + "\"");
        });
        searchField.setOnAction(e -> searchBtn.fire());
        showAllBtn.setOnAction(e -> { searchField.clear(); loadAll(lostTable, foundTable, statusLbl); });
    }

    private void loadAll(TableView<LostRow> lt, TableView<FoundRow> ft, Label lbl) {
        List<LostItem> lost = svc.getAllLost(); List<FoundItem> found = svc.getAllFound();
        populateLost(lt, lost); populateFound(ft, found);
        lbl.setText("Showing all " + lost.size() + " lost and " + found.size() + " found items.");
    }

    private void populateLost(TableView<LostRow> t, List<LostItem> items) {
        ObservableList<LostRow> d = FXCollections.observableArrayList();
        for (LostItem i : items)
            d.add(new LostRow(i.getId(), i.getTitle(), i.getCategory(),
                i.getLocation(), i.getDateLost() != null ? i.getDateLost().toString() : "",
                i.getStatus().name(), i.getReporterName() != null ? i.getReporterName() : ""));
        t.setItems(d);
    }

    private void populateFound(TableView<FoundRow> t, List<FoundItem> items) {
        ObservableList<FoundRow> d = FXCollections.observableArrayList();
        for (FoundItem i : items)
            d.add(new FoundRow(i.getId(), i.getTitle(), i.getCategory(),
                i.getLocation(), i.getDateFound() != null ? i.getDateFound().toString() : "",
                i.getStatus().name(), i.getReporterName() != null ? i.getReporterName() : ""));
        t.setItems(d);
    }

    @SuppressWarnings("unchecked")
    private TableView<LostRow> buildLostTable() {
        TableView<LostRow> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(t, Priority.ALWAYS);
        String[][] cols = {{"#","id","50"},{"Title","title","0"},{"Category","category","120"},
            {"Location","location","0"},{"Date Lost","dateLost","100"},{"Status","status","90"},{"Reporter","reporter","120"}};
        for (String[] c : cols) {
            TableColumn<LostRow,?> col = new TableColumn<>(c[0]);
            col.setCellValueFactory(new PropertyValueFactory<>(c[1]));
            if (!c[2].equals("0")) col.setMaxWidth(Integer.parseInt(c[2]));
            t.getColumns().add(col);
        }
        return t;
    }

    @SuppressWarnings("unchecked")
    private TableView<FoundRow> buildFoundTable() {
        TableView<FoundRow> t = new TableView<>();
        t.getStyleClass().add("table-view");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(t, Priority.ALWAYS);
        String[][] cols = {{"#","id","50"},{"Title","title","0"},{"Category","category","120"},
            {"Location","location","0"},{"Date Found","dateFound","100"},{"Status","status","90"},{"Reporter","reporter","120"}};
        for (String[] c : cols) {
            TableColumn<FoundRow,?> col = new TableColumn<>(c[0]);
            col.setCellValueFactory(new PropertyValueFactory<>(c[1]));
            if (!c[2].equals("0")) col.setMaxWidth(Integer.parseInt(c[2]));
            t.getColumns().add(col);
        }
        return t;
    }

    // Row beans
    public static class LostRow {
        private final int id;
        private final String title,category,location,dateLost,status,reporter;
        public LostRow(int id,String t,String c,String l,String d,String s,String r){this.id=id;title=t;category=c;location=l;dateLost=d;status=s;reporter=r;}
        public int getId(){return id;} public String getTitle(){return title;} public String getCategory(){return category;}
        public String getLocation(){return location;} public String getDateLost(){return dateLost;}
        public String getStatus(){return status;} public String getReporter(){return reporter;}
    }
    public static class FoundRow {
        private final int id;
        private final String title,category,location,dateFound,status,reporter;
        public FoundRow(int id,String t,String c,String l,String d,String s,String r){this.id=id;title=t;category=c;location=l;dateFound=d;status=s;reporter=r;}
        public int getId(){return id;} public String getTitle(){return title;} public String getCategory(){return category;}
        public String getLocation(){return location;} public String getDateFound(){return dateFound;}
        public String getStatus(){return status;} public String getReporter(){return reporter;}
    }
}
