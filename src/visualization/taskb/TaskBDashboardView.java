package visualization.taskb;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import visualization.common.AnimationUtils;

/**
 * Task B visualization dashboard page.
 */
public class TaskBDashboardView extends BorderPane {
    private final TaskBResultAdapter adapter;
    private final ComboBox<String> caseSelector;

    private final RouteVisualizationView routeVisualizationView;
    private final RouteResultTableView routeResultTableView;
    private final PathComparisonChartView pathComparisonChartView;
    private final CaseSummaryTableView caseSummaryTableView;

    public TaskBDashboardView() {
        adapter = new TaskBResultAdapter();

        getStyleClass().addAll("root-dark", "content-root", "taskb-page");
        setPadding(new Insets(34, 36, 24, 36));

        VBox page = new VBox(24);

        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Task B - Shortest Path Analysis");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Shortest path computation, route visualization, and result comparison");
        subtitle.getStyleClass().add("page-subtitle");

        header.getChildren().addAll(title, subtitle);

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);

        Label caseLabel = new Label("Case:");
        caseLabel.getStyleClass().add("summary-title");

        caseSelector = new ComboBox<>();
        caseSelector.getItems().addAll(adapter.getCaseNames());
        caseSelector.setValue("Case 3");
        caseSelector.getStyleClass().add("dataset-combo");

        Button runButton = new Button("Run Path Analysis");
        runButton.getStyleClass().add("primary-button");
        runButton.setOnAction(event -> refreshCase());

        Label hint = new Label("Run path analysis to compute shortest routes and refresh the case overview.");
        hint.getStyleClass().add("hint-inline");

        controls.getChildren().addAll(caseLabel, caseSelector, runButton, hint);

        routeVisualizationView = new RouteVisualizationView();
        routeResultTableView = new RouteResultTableView();
        routeVisualizationView.setMinWidth(0);
        routeResultTableView.setMinWidth(340);
        HBox middleRow = new HBox(18, routeVisualizationView, routeResultTableView);
        HBox.setHgrow(routeVisualizationView, Priority.ALWAYS);
        HBox.setHgrow(routeResultTableView, Priority.NEVER);
        routeResultTableView.setPrefWidth(370);

        pathComparisonChartView = new PathComparisonChartView();
        caseSummaryTableView = new CaseSummaryTableView();

        HBox bottomRow = new HBox(18, pathComparisonChartView, caseSummaryTableView);
        HBox.setHgrow(pathComparisonChartView, Priority.ALWAYS);
        HBox.setHgrow(caseSummaryTableView, Priority.ALWAYS);

        page.getChildren().addAll(header, controls, middleRow, bottomRow);
        setCenter(page);

        caseSelector.setOnAction(event -> refreshCase());
        refreshCase();
    }

    private void refreshCase() {
        TaskBResultAdapter.RouteCase routeCase = adapter.getCaseByName(caseSelector.getValue());

        routeVisualizationView.update(routeCase);
        routeResultTableView.update(routeCase);
        pathComparisonChartView.update(adapter.getComparisonData());
        caseSummaryTableView.update(adapter);

        AnimationUtils.fadeIn(routeVisualizationView);
        AnimationUtils.fadeIn(routeResultTableView);
        AnimationUtils.fadeIn(pathComparisonChartView);
        AnimationUtils.fadeIn(caseSummaryTableView);
    }
}
