package com.rbtree.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates all five Red-Black Tree invariants and the BST ordering property.
 *
 * The five RB-Tree invariants:
 * 1. Every node is RED or BLACK (enforced by the Color enum).
 * 2. The root is BLACK.
 * 3. Every NIL leaf is BLACK (enforced by the sentinel node).
 * 4. If a node is RED, both its children are BLACK (no red-red violations).
 * 5. For each node, all paths to descendant NIL leaves have the same number of BLACK nodes.
 *
 * BST Property: For every node x, all keys in x's left subtree are < x.key,
 * and all keys in x's right subtree are > x.key.
 */
public class TreeValidator {

    private final List<String> violations = new ArrayList<>();

    /**
     * Validates all invariants for the given Red-Black Tree.
     *
     * @param tree the tree to validate
     * @param <K>  the key type
     * @param <V>  the value type
     * @return true if all invariants hold, false if any violations are found
     */
    public <K extends Comparable<K>, V> boolean validate(RedBlackTree<K, V> tree) {
        violations.clear();

        Node<K, V> root = tree.getRoot();
        Node<K, V> NIL = tree.getNIL();

        // Invariant 1: Enum enforces RED/BLACK — trivially satisfied

        // Invariant 2: Root is BLACK
        if (root != NIL && root.color != Color.BLACK) {
            violations.add("VIOLATION [Invariant 2]: Root is not BLACK (root.color = " + root.color + ")");
        }

        // Invariant 3: NIL sentinel is BLACK (verify sentinel integrity)
        if (NIL.color != Color.BLACK) {
            violations.add("VIOLATION [Invariant 3]: NIL sentinel is not BLACK");
        }

        if (root != NIL) {
            // Invariant 4: No red node has a red child
            checkNoRedRed(root, NIL);

            // Invariant 5: All paths from root to NIL have the same black height
            checkBlackHeight(root, NIL);

            // BST Property
            checkBSTProperty(root, null, null, NIL);

            // Size check: count real nodes and compare
            int[] counted = {0};
            countNodes(root, NIL, counted);
            if (counted[0] != tree.size()) {
                violations.add("VIOLATION [Size]: tree.size()=" + tree.size() +
                               " but actual node count=" + counted[0]);
            }
        }

        return violations.isEmpty();
    }

    /**
     * Returns the list of violation messages from the last validate() call.
     */
    public List<String> getViolations() {
        return new ArrayList<>(violations);
    }

    /**
     * Prints all violations to stdout.
     */
    public void printViolations() {
        if (violations.isEmpty()) {
            System.out.println("No violations found. Tree is a valid Red-Black Tree.");
        } else {
            System.out.println("Found " + violations.size() + " violation(s):");
            for (String v : violations) {
                System.out.println("  " + v);
            }
        }
    }

    /**
     * Checks Invariant 4: No RED node has a RED child (red-red violation).
     */
    private <K extends Comparable<K>, V> void checkNoRedRed(Node<K, V> node, Node<K, V> NIL) {
        if (node == NIL) return;

        if (node.color == Color.RED) {
            if (node.left != NIL && node.left.color == Color.RED) {
                violations.add("VIOLATION [Invariant 4]: RED node (key=" + node.key +
                               ") has RED left child (key=" + node.left.key + ")");
            }
            if (node.right != NIL && node.right.color == Color.RED) {
                violations.add("VIOLATION [Invariant 4]: RED node (key=" + node.key +
                               ") has RED right child (key=" + node.right.key + ")");
            }
        }

        checkNoRedRed(node.left, NIL);
        checkNoRedRed(node.right, NIL);
    }

    /**
     * Checks Invariant 5: All paths from this node to NIL leaves have the same black height.
     * Returns the black height of the subtree, or -1 if a violation is found.
     */
    private <K extends Comparable<K>, V> int checkBlackHeight(Node<K, V> node, Node<K, V> NIL) {
        if (node == NIL) return 1; // NIL counts as 1 (it's BLACK)

        int leftBlackHeight = checkBlackHeight(node.left, NIL);
        int rightBlackHeight = checkBlackHeight(node.right, NIL);

        if (leftBlackHeight != -1 && rightBlackHeight != -1 &&
            leftBlackHeight != rightBlackHeight) {
            violations.add("VIOLATION [Invariant 5]: Black height mismatch at node (key=" +
                           node.key + "): left black height=" + leftBlackHeight +
                           ", right black height=" + rightBlackHeight);
            return -1;
        }

        if (leftBlackHeight == -1 || rightBlackHeight == -1) {
            return -1; // propagate violation marker
        }

        return leftBlackHeight + (node.color == Color.BLACK ? 1 : 0);
    }

    /**
     * Checks the BST ordering property: left subtree keys < node.key < right subtree keys.
     *
     * @param node the current node
     * @param min  the minimum allowed key (exclusive lower bound), null if no lower bound
     * @param max  the maximum allowed key (exclusive upper bound), null if no upper bound
     * @param NIL  the sentinel NIL node
     */
    private <K extends Comparable<K>, V> void checkBSTProperty(
            Node<K, V> node, K min, K max, Node<K, V> NIL) {
        if (node == NIL) return;

        if (min != null && node.key.compareTo(min) <= 0) {
            violations.add("VIOLATION [BST Property]: Node (key=" + node.key +
                           ") is not greater than lower bound (" + min + ")");
        }
        if (max != null && node.key.compareTo(max) >= 0) {
            violations.add("VIOLATION [BST Property]: Node (key=" + node.key +
                           ") is not less than upper bound (" + max + ")");
        }

        checkBSTProperty(node.left, min, node.key, NIL);
        checkBSTProperty(node.right, node.key, max, NIL);
    }

    /**
     * Counts real (non-NIL) nodes in the subtree.
     */
    private <K extends Comparable<K>, V> void countNodes(
            Node<K, V> node, Node<K, V> NIL, int[] count) {
        if (node == NIL) return;
        count[0]++;
        countNodes(node.left, NIL, count);
        countNodes(node.right, NIL, count);
    }

    /**
     * Convenience method: validates and returns true if the tree is valid.
     *
     * @param tree the tree to validate
     * @return true if valid
     */
    public static <K extends Comparable<K>, V> boolean isValid(RedBlackTree<K, V> tree) {
        TreeValidator validator = new TreeValidator();
        return validator.validate(tree);
    }

    /**
     * Convenience method: validates and prints any violations found.
     *
     * @param tree the tree to validate
     */
    public static <K extends Comparable<K>, V> void validateAndReport(RedBlackTree<K, V> tree) {
        TreeValidator validator = new TreeValidator();
        validator.validate(tree);
        validator.printViolations();
    }
}
