package visualization.taskb;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Table card for route details.
 */
public class RouteResultTableView extends VBox {
    private final Label fromValue;
    private final Label toValue;
    private final Label viaValue;
    private final Label costValue;

    public RouteResultTableView() {
        getStyleClass().addAll("card", "taskb-result-card");
        setSpacing(10);

        Label title = new Label("Route Result Table");
        title.getStyleClass().add("page-subtitle");

        fromValue = summaryItem();
        toValue = summaryItem();
        viaValue = summaryItem();
        costValue = summaryItem();
        costValue.getStyleClass().add("taskb-cost-value");

        VBox summaryGrid = new VBox(4,
                row("From", fromValue),
                row("To", toValue),
                row("Via", viaValue),
                row("Total Cost", costValue)
        );

        getChildren().addAll(title, summaryGrid);
    }

    public void update(TaskBResultAdapter.RouteCase routeCase) {
        fromValue.setText(routeCase.startId());
        toValue.setText(routeCase.endId());
        viaValue.setText(routeCase.waypoints().isEmpty() ? "-" : String.join(", ", routeCase.waypoints()));
        costValue.setText(routeCase.totalCostText());
    }

    private Label summaryItem() {
        Label label = new Label("-");
        label.getStyleClass().add("taskb-metric-value");
        return label;
    }

    private VBox row(String key, Label value) {
        Label keyLabel = new Label(key);
        keyLabel.getStyleClass().add("summary-title");
        return new VBox(2, keyLabel, value);
    }
}
