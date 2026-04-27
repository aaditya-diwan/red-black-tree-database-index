package com.rbtree.utils;

import com.rbtree.core.Color;
import com.rbtree.core.Node;
import com.rbtree.core.RedBlackTree;

/**
 * ASCII-based tree printer for Red-Black Trees.
 *
 * Prints the tree in a readable indented format to stdout.
 * Format: key(R) for RED nodes, key(B) for BLACK nodes.
 *
 * Example output for a small tree:
 *   Tree (size=5, height=3):
 *   └── 10(B)
 *       ├── 5(R)
 *       │   ├── 2(B)
 *       │   └── 7(B)
 *       └── 15(R)
 *           └── 20(B)
 */
public class TreePrinter {

    private static final String BRANCH = "├── ";
    private static final String LAST_BRANCH = "└── ";
    private static final String PIPE = "│   ";
    private static final String SPACE = "    ";

    private TreePrinter() {
        // Utility class
    }

    /**
     * Prints the Red-Black Tree to stdout.
     *
     * @param tree the tree to print
     * @param <K>  key type
     * @param <V>  value type
     */
    public static <K extends Comparable<K>, V> void print(RedBlackTree<K, V> tree) {
        System.out.println("Tree (size=" + tree.size() + ", height=" + tree.height() + "):");
        if (tree.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        printNode(tree.getRoot(), tree.getNIL(), "", true);
    }

    /**
     * Returns the tree as a formatted string.
     *
     * @param tree the tree to convert to string
     * @param <K>  key type
     * @param <V>  value type
     * @return the formatted string representation
     */
    public static <K extends Comparable<K>, V> String toString(RedBlackTree<K, V> tree) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tree (size=").append(tree.size())
          .append(", height=").append(tree.height()).append("):\n");

        if (tree.isEmpty()) {
            sb.append("  (empty)\n");
            return sb.toString();
        }

        appendNode(tree.getRoot(), tree.getNIL(), "", true, sb);
        return sb.toString();
    }

    /**
     * Prints a horizontal level-by-level representation.
     *
     * @param tree the tree to print
     * @param <K>  key type
     * @param <V>  value type
     */
    public static <K extends Comparable<K>, V> void printHorizontal(RedBlackTree<K, V> tree) {
        if (tree.isEmpty()) {
            System.out.println("(empty tree)");
            return;
        }
        printLevel(tree.getRoot(), tree.getNIL(), 0);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Recursively prints nodes in an indented tree style.
     */
    private static <K extends Comparable<K>, V> void printNode(
            Node<K, V> node, Node<K, V> NIL, String prefix, boolean isLast) {
        if (node == NIL) return;

        String connector = isLast ? LAST_BRANCH : BRANCH;
        String colorTag = node.getColor() == Color.RED ? "(R)" : "(B)";
        System.out.println(prefix + connector + node.getKey() + colorTag);

        String childPrefix = prefix + (isLast ? SPACE : PIPE);

        boolean hasLeft = node.getLeft() != NIL;
        boolean hasRight = node.getRight() != NIL;

        if (hasLeft || hasRight) {
            if (hasLeft) {
                printNode(node.getLeft(), NIL, childPrefix, !hasRight);
            }
            if (hasRight) {
                printNode(node.getRight(), NIL, childPrefix, true);
            }
        }
    }

    /**
     * Recursively builds the indented tree string.
     */
    private static <K extends Comparable<K>, V> void appendNode(
            Node<K, V> node, Node<K, V> NIL, String prefix, boolean isLast, StringBuilder sb) {
        if (node == NIL) return;

        String connector = isLast ? LAST_BRANCH : BRANCH;
        String colorTag = node.getColor() == Color.RED ? "(R)" : "(B)";
        sb.append(prefix).append(connector).append(node.getKey()).append(colorTag).append("\n");

        String childPrefix = prefix + (isLast ? SPACE : PIPE);

        boolean hasLeft = node.getLeft() != NIL;
        boolean hasRight = node.getRight() != NIL;

        if (hasLeft || hasRight) {
            if (hasLeft) {
                appendNode(node.getLeft(), NIL, childPrefix, !hasRight, sb);
            }
            if (hasRight) {
                appendNode(node.getRight(), NIL, childPrefix, true, sb);
            }
        }
    }

    /**
     * Prints nodes at a given depth level (helper for horizontal view).
     */
    private static <K extends Comparable<K>, V> void printLevel(
            Node<K, V> node, Node<K, V> NIL, int depth) {
        if (node == NIL) return;

        String indent = "  ".repeat(depth);
        String colorTag = node.getColor() == Color.RED ? "(R)" : "(B)";
        System.out.println(indent + node.getKey() + colorTag);

        printLevel(node.getLeft(), NIL, depth + 1);
        printLevel(node.getRight(), NIL, depth + 1);
    }
}
