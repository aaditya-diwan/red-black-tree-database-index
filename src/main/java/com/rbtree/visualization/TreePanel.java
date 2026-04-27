package com.rbtree.visualization;

import com.rbtree.core.Node;
import com.rbtree.core.RedBlackTree;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * A Swing JPanel that draws a Red-Black Tree using Graphics2D.
 *
 * Features:
 *   - RED nodes drawn as filled red circles with white text
 *   - BLACK nodes drawn as filled dark circles with white text
 *   - NIL nodes are NOT drawn
 *   - Edges drawn as gray lines between parent and child nodes
 *   - Level-based layout algorithm positions nodes to avoid overlap
 *   - Dynamically adjusts preferred size for scrolling
 *   - Handles empty tree gracefully
 */
public class TreePanel extends JPanel {

    static final int NODE_RADIUS = NodeRenderer.NODE_RADIUS;
    static final int VERTICAL_GAP = 70;
    private static final int HORIZONTAL_MARGIN = 50;
    private static final int VERTICAL_MARGIN = 50;

    private RedBlackTree<Integer, ?> tree;

    /** Maps node key -> (x, y) position for rendering. */
    private final Map<Integer, int[]> nodePositions = new HashMap<>();

    /** Key of the currently highlighted node (for animation). */
    private Integer highlightedKey = null;

    /**
     * Constructs a TreePanel for the given tree.
     *
     * @param tree the Red-Black Tree to visualize (keyed by Integer)
     */
    public TreePanel(RedBlackTree<Integer, ?> tree) {
        this.tree = tree;
        setBackground(new Color(245, 245, 245));
        setPreferredSize(new Dimension(800, 600));
    }

    /**
     * Updates the tree to display and triggers a repaint.
     *
     * @param tree the new tree state to visualize
     */
    public void setTree(RedBlackTree<Integer, ?> tree) {
        this.tree = tree;
        repaint();
    }

    /**
     * Sets the key of the node to highlight (for animation purposes).
     *
     * @param key the key to highlight, or null to clear highlighting
     */
    public void setHighlightedKey(Integer key) {
        this.highlightedKey = key;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        nodePositions.clear();

        if (tree == null || tree.isEmpty()) {
            drawEmptyMessage(g2d);
            g2d.dispose();
            return;
        }

        // Calculate positions
        int treeHeight = tree.height();
        int treeWidth = calculateTreeWidth(treeHeight);
        int panelWidth = Math.max(getWidth(), treeWidth + HORIZONTAL_MARGIN * 2);
        int panelHeight = Math.max(getHeight(), (treeHeight + 2) * VERTICAL_GAP + VERTICAL_MARGIN * 2);
        setPreferredSize(new Dimension(panelWidth, panelHeight));

        // Assign x positions using in-order traversal counter
        int[] xCounter = {HORIZONTAL_MARGIN};
        assignPositions(tree.getRoot(), tree.getNIL(), 0, xCounter);

        // Draw edges first (so they appear behind nodes)
        drawEdges(g2d, tree.getRoot(), tree.getNIL());

        // Draw nodes
        drawNodes(g2d, tree.getRoot(), tree.getNIL());

        g2d.dispose();
        revalidate();
    }

    /**
     * Draws a centered message when the tree is empty.
     */
    private void drawEmptyMessage(Graphics2D g2d) {
        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 16));
        String msg = "Tree is empty. Use the controls to insert nodes.";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(msg)) / 2;
        int y = getHeight() / 2;
        g2d.drawString(msg, x, y);
    }

    /**
     * Assigns (x, y) positions to each node using in-order traversal.
     * In-order traversal gives a natural left-to-right layout.
     */
    private void assignPositions(Node<Integer, ?> node, Node<Integer, ?> NIL,
                                  int depth, int[] xCounter) {
        if (node == NIL) return;

        // Visit left subtree first
        assignPositions(node.getLeft(), NIL, depth + 1, xCounter);

        // Assign position to current node
        int x = xCounter[0] + NODE_RADIUS;
        int y = VERTICAL_MARGIN + depth * VERTICAL_GAP;
        nodePositions.put(node.getKey(), new int[]{x, y});
        xCounter[0] += NODE_RADIUS * 2 + 10;

        // Visit right subtree
        assignPositions(node.getRight(), NIL, depth + 1, xCounter);
    }

    /**
     * Draws edges (lines) between all parent-child pairs in the tree.
     */
    private void drawEdges(Graphics2D g2d, Node<Integer, ?> node, Node<Integer, ?> NIL) {
        if (node == NIL) return;

        int[] parentPos = nodePositions.get(node.getKey());
        if (parentPos == null) return;

        if (node.getLeft() != NIL) {
            int[] childPos = nodePositions.get(node.getLeft().getKey());
            if (childPos != null) {
                NodeRenderer.drawEdge(g2d, parentPos[0], parentPos[1], childPos[0], childPos[1]);
            }
            drawEdges(g2d, node.getLeft(), NIL);
        }

        if (node.getRight() != NIL) {
            int[] childPos = nodePositions.get(node.getRight().getKey());
            if (childPos != null) {
                NodeRenderer.drawEdge(g2d, parentPos[0], parentPos[1], childPos[0], childPos[1]);
            }
            drawEdges(g2d, node.getRight(), NIL);
        }
    }

    /**
     * Draws all nodes in the tree.
     */
    private void drawNodes(Graphics2D g2d, Node<Integer, ?> node, Node<Integer, ?> NIL) {
        if (node == NIL) return;

        int[] pos = nodePositions.get(node.getKey());
        if (pos != null) {
            boolean isHighlighted = highlightedKey != null && highlightedKey.equals(node.getKey());
            NodeRenderer.drawNode(g2d, pos[0], pos[1], node, isHighlighted);
        }

        drawNodes(g2d, node.getLeft(), NIL);
        drawNodes(g2d, node.getRight(), NIL);
    }

    /**
     * Estimates the required width for the tree.
     */
    private int calculateTreeWidth(int height) {
        if (height < 0) return 200;
        int nodeCount = (int) Math.pow(2, height + 1);
        return nodeCount * (NODE_RADIUS * 2 + 10) + HORIZONTAL_MARGIN * 2;
    }
}
