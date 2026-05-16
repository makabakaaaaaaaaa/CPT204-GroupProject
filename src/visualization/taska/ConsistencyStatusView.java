package visualization.taska;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Badge view for Task A top-10 consistency status.
 */
public class ConsistencyStatusView extends HBox {
    private final Label badge;

    public ConsistencyStatusView() {
        getStyleClass().add("card");
        badge = new Label("Top 10 Consistency: Unknown");
        getChildren().add(badge);
    }

    public void updateStatus(String status) {
        badge.getStyleClass().removeAll("status-completed", "status-progress");
        if ("Passed".equalsIgnoreCase(status)) {
            badge.getStyleClass().add("status-completed");
        } else {
            badge.getStyleClass().add("status-progress");
        }
        badge.setText("Top 10 Consistency: " + status);
    }
}
