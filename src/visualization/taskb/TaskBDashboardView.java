package visualization.taskb;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import visualization.common.AnimationUtils;

/**
 * Task B visualization dashboard page.
 */
public class TaskBDashboardView extends BorderPane {
    private static final double MIDDLE_RIGHT_WIDTH = 370;
    private static final double BOTTOM_RIGHT_WIDTH = 560;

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
        page.setMaxWidth(1230);

        HBox header = new HBox(14);
        Label title = new Label("Task B - Shortest Path Analysis");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Shortest path computation, route visualization, and result comparison");
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setWrapText(false);

        HBox.setHgrow(title, Priority.NEVER);
        HBox.setHgrow(subtitle, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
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
        runButton.setOnAction(event -> runAnalysisAndRefresh());

        Label hint = new Label("Run path analysis to compute shortest routes and refresh the case overview.");
        hint.getStyleClass().add("hint-inline");

        controls.getChildren().addAll(caseLabel, caseSelector, runButton, hint);

        routeVisualizationView = new RouteVisualizationView();
        routeResultTableView = new RouteResultTableView();
        routeVisualizationView.setMinWidth(0);
        routeResultTableView.setPrefWidth(MIDDLE_RIGHT_WIDTH);
        routeResultTableView.setMaxWidth(MIDDLE_RIGHT_WIDTH);
        routeResultTableView.prefHeightProperty().bind(routeVisualizationView.heightProperty());

        HBox middleRow = new HBox(18, routeVisualizationView, routeResultTableView);
        middleRow.setAlignment(Pos.TOP_LEFT);
        middleRow.setMaxWidth(Double.MAX_VALUE);
        middleRow.setFillHeight(false);
        HBox.setHgrow(routeVisualizationView, Priority.ALWAYS);
        HBox.setHgrow(routeResultTableView, Priority.NEVER);

        pathComparisonChartView = new PathComparisonChartView();
        caseSummaryTableView = new CaseSummaryTableView();
        caseSummaryTableView.setPrefWidth(BOTTOM_RIGHT_WIDTH);
        caseSummaryTableView.setMaxWidth(BOTTOM_RIGHT_WIDTH);

        HBox bottomRow = new HBox(18, pathComparisonChartView, caseSummaryTableView);
        bottomRow.setAlignment(Pos.TOP_LEFT);
        bottomRow.setMaxWidth(Double.MAX_VALUE);
        bottomRow.setFillHeight(false);
        HBox.setHgrow(pathComparisonChartView, Priority.ALWAYS);
        HBox.setHgrow(caseSummaryTableView, Priority.NEVER);

        page.getChildren().addAll(header, controls, middleRow, bottomRow);
        StackPane wrapper = new StackPane(page);
        StackPane.setAlignment(page, Pos.TOP_LEFT);
        wrapper.setAlignment(Pos.TOP_LEFT);
        setCenter(wrapper);

        caseSelector.setOnAction(event -> refreshCaseViewOnly());
        refreshCase();
    }

    private void runAnalysisAndRefresh() {
        adapter.rerunRuntimeMeasurements();
        refreshCase();
    }

    private void refreshCaseViewOnly() {
        refreshCase();
    }

    private void refreshCase() {
        TaskBResultAdapter.RouteCase routeCase = adapter.getCaseByName(caseSelector.getValue());

        routeVisualizationView.update(routeCase);
        routeResultTableView.update(routeCase);
        pathComparisonChartView.update(routeCase.caseName(), adapter.getRuntimeComparisonDataForCase(routeCase.caseName()));
        caseSummaryTableView.update(adapter);

        AnimationUtils.fadeIn(routeVisualizationView);
        AnimationUtils.fadeIn(routeResultTableView);
        AnimationUtils.fadeIn(pathComparisonChartView);
        AnimationUtils.fadeIn(caseSummaryTableView);
    }
}
