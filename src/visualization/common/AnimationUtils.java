package visualization.common;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * Reusable lightweight animation helpers for visualization pages.
 */
public final class AnimationUtils {
    private AnimationUtils() {
        // Utility class.
    }

    public static void fadeIn(Node node) {
        if (node == null) {
            return;
        }
        node.setOpacity(0);
        FadeTransition transition = new FadeTransition(Duration.millis(320), node);
        transition.setFromValue(0);
        transition.setToValue(1);
        transition.play();
    }

    public static void scaleOnHover(Node node) {
        if (node == null) {
            return;
        }
        node.setOnMouseEntered(event -> {
            ScaleTransition transition = new ScaleTransition(Duration.millis(160), node);
            transition.setToX(1.02);
            transition.setToY(1.02);
            transition.play();
        });

        node.setOnMouseExited(event -> {
            ScaleTransition transition = new ScaleTransition(Duration.millis(160), node);
            transition.setToX(1.0);
            transition.setToY(1.0);
            transition.play();
        });
    }

    public static void pulse(Node node) {
        if (node == null) {
            return;
        }
        ScaleTransition pulse = new ScaleTransition(Duration.millis(140), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.play();
    }
}
