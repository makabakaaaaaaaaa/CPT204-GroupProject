package visualization.common;

import javafx.scene.Node;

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
        node.setOpacity(1);
    }

    public static void scaleOnHover(Node node) {
        if (node == null) {
            return;
        }
        node.setOnMouseEntered(null);
        node.setOnMouseExited(null);
        node.setScaleX(1.0);
        node.setScaleY(1.0);
    }

    public static void pulse(Node node) {
        if (node == null) {
            return;
        }
        node.setScaleX(1.0);
        node.setScaleY(1.0);
    }
}
