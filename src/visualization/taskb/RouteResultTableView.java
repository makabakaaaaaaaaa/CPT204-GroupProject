package visualization.taskb;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Table card for route details.
 */
public class RouteResultTableView extends VBox {
    private static final double PREF_CARD_HEIGHT = 360;

    private final Label fromValue;
    private final Label toValue;
    private final Label viaValue;
    private final Label costValue;
    private final Label caseValue;

    public RouteResultTableView() {
        getStyleClass().addAll("card", "taskb-result-card");
        setSpacing(10);
        setPrefHeight(PREF_CARD_HEIGHT);

        Label title = new Label("Route Result Table");
        title.getStyleClass().add("page-subtitle");
        title.setStyle("-fx-font-weight: 700;");

        fromValue = summaryItem();
        toValue = summaryItem();
        viaValue = summaryItem();
        viaValue.setWrapText(true);
        costValue = summaryItem();
        costValue.getStyleClass().add("taskb-cost-value");
        caseValue = summaryItem();
        caseValue.setWrapText(true);

        VBox leftCard = new VBox(
                10,
                row("From", fromValue),
                row("To", toValue),
                row("Via", viaValue)
        );

        VBox rightTop = row("Selected Case", caseValue);
        VBox rightBottom = row("Total Cost", costValue);
        VBox.setVgrow(rightTop, Priority.NEVER);
        VBox.setVgrow(rightBottom, Priority.NEVER);

        VBox rightCard = new VBox(0, rightTop, rightBottom);

        HBox columns = new HBox(14, leftCard, rightCard);
        columns.getStyleClass().add("taskb-result-columns");
        leftCard.prefWidthProperty().bind(columns.widthProperty().multiply(0.44));
        rightCard.prefWidthProperty().bind(columns.widthProperty().multiply(0.56));

        getChildren().addAll(title, columns);
    }

    public void update(TaskBResultAdapter.RouteCase routeCase) {
        fromValue.setText(routeCase.startId());
        toValue.setText(routeCase.endId());
        viaValue.setText(routeCase.waypoints().isEmpty() ? "-" : String.join(",\n", routeCase.waypoints()));
        costValue.setText(routeCase.totalCostText());
        caseValue.setText(routeCase.caseLabel());
    }

    private Label summaryItem() {
        Label label = new Label("-");
        label.getStyleClass().add("taskb-metric-value");
        return label;
    }

    private VBox row(String key, Label value) {
        Label keyLabel = new Label(key);
        keyLabel.getStyleClass().add("taskb-result-key");
        return new VBox(4, keyLabel, value);
    }
}
