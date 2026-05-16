package visualization.home;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * Small rounded workflow step pill.
 */
public class WorkflowStepView extends StackPane {
    public WorkflowStepView(String text) {
        setPadding(new Insets(6, 10, 6, 10));
        getStyleClass().addAll("workflow-step", "home-workflow-step");

        Label label = new Label(text);
        getChildren().add(label);
    }
}
