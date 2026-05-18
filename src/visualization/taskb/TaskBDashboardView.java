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

    private final Label selectedCaseValue;
    private final Label startEndValue;
    private final Label totalCostValue;
    private final Label waypointValue;

    private final RouteVisualizationView routeVisualizationView;
    private final RouteResultTableView routeResultTableView;
    private final PathComparisonChartView pathComparisonChartView;
    private final CaseSummaryTableView caseSummaryTableView;

    public TaskBDashboardView() {
        adapter = new TaskBResultAdapter();

        getStyleClass().addAll("root-dark", "content-root", "taskb-page");
        setPadding(new Insets(34, 36, 24, 36));

        VBox page = new VBox(20);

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

        HBox summaryRow = new HBox(18);
        VBox selectedCaseCard = summaryCard("Selected Case", "summary-accent-blue");
        selectedCaseValue = valueLabel();
        selectedCaseCard.getChildren().add(selectedCaseValue);

        VBox startEndCard = summaryCard("Start / End", "summary-accent-green");
        startEndValue = valueLabel();
        startEndCard.getChildren().add(startEndValue);

        VBox totalCostCard = summaryCard("Total Cost", "summary-accent-green");
        totalCostValue = valueLabel();
        totalCostCard.getChildren().add(totalCostValue);

        VBox waypointCard = summaryCard("Waypoints", "summary-accent-purple");
        waypointValue = valueLabel();
        waypointCard.getChildren().add(waypointValue);

        summaryRow.getChildren().addAll(selectedCaseCard, startEndCard, totalCostCard, waypointCard);
        HBox.setHgrow(selectedCaseCard, Priority.ALWAYS);
        HBox.setHgrow(startEndCard, Priority.ALWAYS);
        HBox.setHgrow(totalCostCard, Priority.ALWAYS);
        HBox.setHgrow(waypointCard, Priority.ALWAYS);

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

        page.getChildren().addAll(header, controls, summaryRow, middleRow, bottomRow);
        setCenter(page);

        caseSelector.setOnAction(event -> refreshCase());
        refreshCase();
    }

    private VBox summaryCard(String titleText, String accentClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("card", "summary-card", accentClass);
        card.setPadding(new Insets(20));
        card.setMinHeight(100);

        Label title = new Label(titleText);
        title.getStyleClass().add("summary-title");
        card.getChildren().add(title);

        return card;
    }

    private Label valueLabel() {
        Label label = new Label("-");
        label.getStyleClass().add("summary-value");
        return label;
    }

    private void refreshCase() {
        TaskBResultAdapter.RouteCase routeCase = adapter.getCaseByName(caseSelector.getValue());

        selectedCaseValue.setText(routeCase.caseLabel());
        startEndValue.setText(routeCase.startId() + " -> " + routeCase.endId());
        totalCostValue.setText(routeCase.totalCostText());
        waypointValue.setText(routeCase.waypoints().isEmpty() ? "-" : String.join(", ", routeCase.waypoints()));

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
