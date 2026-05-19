package visualization.taskb;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * Case summary table under the comparison chart.
 */
public class CaseSummaryTableView extends VBox {
    private final TableView<TaskBResultAdapter.CaseSummaryRow> table;

    public CaseSummaryTableView() {
        getStyleClass().addAll("card", "taskb-result-card");
        setSpacing(10);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        Label title = new Label("Case Summary");
        title.getStyleClass().add("page-subtitle");

        table = new TableView<>();
        table.getStyleClass().add("taska-table");

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> caseCol = new TableColumn<>("Case");
        caseCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCaseLabel()));
        caseCol.setPrefWidth(220);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, Number> nodesCol = new TableColumn<>("Nodes");
        nodesCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getNodes()));
        nodesCol.setPrefWidth(90);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, Number> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getTotalCost()));
        costCol.setPrefWidth(120);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> waypointCol = new TableColumn<>("Waypoints");
        waypointCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getWaypoint()));
        waypointCol.setPrefWidth(120);

        table.getColumns().addAll(caseCol, nodesCol, costCol, waypointCol);
        table.setPrefHeight(220);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        getChildren().addAll(title, table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    public void update(TaskBResultAdapter adapter) {
        table.setItems(adapter.getSummaryRows());
    }
}
