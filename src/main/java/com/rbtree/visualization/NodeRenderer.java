package com.rbtree.visualization;

import com.rbtree.core.Color;
import com.rbtree.core.Node;

import java.awt.*;

/**
 * Static helper class for drawing a single Red-Black Tree node using Graphics2D.
 * Renders nodes as colored circles with their key displayed as centered text.
 *
 * RED nodes are drawn with a red fill and white text.
 * BLACK nodes are drawn with a dark (near-black) fill and white text.
 */
public class NodeRenderer {

    /** The radius of each drawn node circle. */
    public static final int NODE_RADIUS = 22;

    // Colors for rendering
    private static final java.awt.Color NODE_RED_FILL = new java.awt.Color(200, 30, 30);
    private static final java.awt.Color NODE_BLACK_FILL = new java.awt.Color(30, 30, 30);
    private static final java.awt.Color NODE_TEXT_COLOR = java.awt.Color.WHITE;
    private static final java.awt.Color NODE_BORDER_COLOR = new java.awt.Color(60, 60, 60);
    private static final java.awt.Color SELECTED_BORDER_COLOR = new java.awt.Color(255, 215, 0); // gold
    private static final java.awt.Color HIGHLIGHTED_FILL = new java.awt.Color(255, 165, 0); // orange highlight

    private NodeRenderer() {
        // Utility class — not instantiable
    }

    /**
     * Draws a node circle with the given center (cx, cy) and fills it with the appropriate color.
     * Draws the node's key as centered text inside the circle.
     *
     * @param g2d      the Graphics2D context
     * @param cx       the x-coordinate of the center
     * @param cy       the y-coordinate of the center
     * @param key      the key to display inside the node
     * @param color    the RB-Tree color of the node (RED or BLACK)
     * @param selected if true, draws a golden highlight border (e.g., for animation)
     */
    public static void drawNode(Graphics2D g2d, int cx, int cy, String key,
                                Color color, boolean selected) {
        // Enable antialiasing for smooth circles
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = cx - NODE_RADIUS;
        int y = cy - NODE_RADIUS;
        int diameter = NODE_RADIUS * 2;

        // Fill color based on RB color
        java.awt.Color fillColor;
        if (selected) {
            fillColor = HIGHLIGHTED_FILL;
        } else if (color == Color.RED) {
            fillColor = NODE_RED_FILL;
        } else {
            fillColor = NODE_BLACK_FILL;
        }

        // Draw filled circle
        g2d.setColor(fillColor);
        g2d.fillOval(x, y, diameter, diameter);

        // Draw border
        if (selected) {
            g2d.setColor(SELECTED_BORDER_COLOR);
            g2d.setStroke(new BasicStroke(3.0f));
        } else {
            g2d.setColor(NODE_BORDER_COLOR);
            g2d.setStroke(new BasicStroke(1.5f));
        }
        g2d.drawOval(x, y, diameter, diameter);
        g2d.setStroke(new BasicStroke(1.0f));

        // Draw key text centered in the circle
        g2d.setColor(NODE_TEXT_COLOR);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g2d.getFontMetrics();

        // Truncate long keys
        String displayKey = key;
        if (displayKey.length() > 6) {
            displayKey = displayKey.substring(0, 5) + "..";
        }

        int textWidth = fm.stringWidth(displayKey);
        int textHeight = fm.getAscent();
        g2d.drawString(displayKey, cx - textWidth / 2, cy + textHeight / 2 - 2);
    }

    /**
     * Draws a node using a {@link Node} object instead of raw parameters.
     *
     * @param g2d      the Graphics2D context
     * @param cx       center x
     * @param cy       center y
     * @param node     the tree node to render
     * @param selected if true, highlights the node
     */
    public static <K extends Comparable<K>, V> void drawNode(
            Graphics2D g2d, int cx, int cy, Node<K, V> node, boolean selected) {
        drawNode(g2d, cx, cy, String.valueOf(node.getKey()), node.getColor(), selected);
    }

    /**
     * Draws a node using separate key and color parameters from a Node object.
     * Convenience overload for callers with Node reference.
     *
     * @param g2d      the Graphics2D context
     * @param cx       center x
     * @param cy       center y
     * @param node     the tree node to render (uses getKey() and getColor())
     */
    public static <K extends Comparable<K>, V> void drawNodeSimple(
            Graphics2D g2d, int cx, int cy, Node<K, V> node) {
        drawNode(g2d, cx, cy, String.valueOf(node.getKey()), node.getColor(), false);
    }

    /**
     * Draws an edge (line) from one node to another.
     *
     * @param g2d the Graphics2D context
     * @param x1  the x-coordinate of the parent center
     * @param y1  the y-coordinate of the parent center
     * @param x2  the x-coordinate of the child center
     * @param y2  the y-coordinate of the child center
     */
    public static void drawEdge(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new java.awt.Color(120, 120, 120));
        g2d.setStroke(new BasicStroke(1.5f));

        // Compute direction vector to draw edge from circle boundary rather than center
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1) return;

        int startX = (int) (x1 + (dx / dist) * NODE_RADIUS);
        int startY = (int) (y1 + (dy / dist) * NODE_RADIUS);
        int endX = (int) (x2 - (dx / dist) * NODE_RADIUS);
        int endY = (int) (y2 - (dy / dist) * NODE_RADIUS);

        g2d.drawLine(startX, startY, endX, endY);
        g2d.setStroke(new BasicStroke(1.0f));
    }
}
