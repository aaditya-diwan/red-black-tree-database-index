package com.rbtree.core;

/**
 * RotationHelper documents and exposes the rotation operations used in Red-Black Trees.
 *
 * Rotations are the fundamental structural transformations that maintain the shape of
 * the tree while preserving the BST ordering property. There are two types of rotations:
 * left rotation and right rotation. Both execute in O(1) time.
 *
 * LEFT ROTATION around node x:
 *
 *       x                  y
 *      / \                / \
 *     A   y     →        x   C
 *        / \            / \
 *       B   C          A   B
 *
 * Steps:
 *   1. Set y = x.right
 *   2. Set x.right = y.left (B becomes x's right child)
 *   3. If y.left != NIL, set y.left.parent = x
 *   4. Set y.parent = x.parent (y takes x's place)
 *   5. Update x's parent to point to y instead of x
 *   6. Set y.left = x, x.parent = y
 *
 * RIGHT ROTATION around node y (mirror of left rotation):
 *
 *         y              x
 *        / \            / \
 *       x   C    →     A   y
 *      / \                / \
 *     A   B              B   C
 *
 * Steps:
 *   1. Set x = y.left
 *   2. Set y.left = x.right (B becomes y's left child)
 *   3. If x.right != NIL, set x.right.parent = y
 *   4. Set x.parent = y.parent (x takes y's place)
 *   5. Update y's parent to point to x instead of y
 *   6. Set x.right = y, y.parent = x
 *
 * This class provides static utility methods that perform rotations on a given
 * RedBlackTree by delegating to the tree itself via a package-private accessor.
 * In practice, the rotation logic lives inside RedBlackTree for encapsulation,
 * but this class serves as a reference and utility layer for external tools
 * (like benchmarks or visualizers) that need to understand or trigger rotations.
 */
public class RotationHelper {

    private RotationHelper() {
        // Utility class, not instantiable
    }

    /**
     * Performs a left rotation on the node with the given key in the provided tree.
     * Returns true if the rotation was performed, false if the key was not found
     * or the node has no right child to rotate with.
     *
     * This method is primarily intended for testing and visualization purposes.
     * Normal insertions and deletions call rotations internally via RedBlackTree's
     * private methods.
     *
     * @param tree the Red-Black Tree to operate on
     * @param key  the key of the node to rotate left around
     * @param <K>  the key type
     * @param <V>  the value type
     * @return true if rotation was performed, false otherwise
     */
    public static <K extends Comparable<K>, V> boolean leftRotate(RedBlackTree<K, V> tree, K key) {
        Node<K, V> node = tree.searchNode(key);
        if (node == tree.getNIL()) return false;
        if (node.right == tree.getNIL()) return false;

        // Use the rotation logic mirrored here for direct utility access
        Node<K, V> NIL = tree.getNIL();
        Node<K, V> x = node;
        Node<K, V> y = x.right;

        x.right = y.left;
        if (y.left != NIL) {
            y.left.parent = x;
        }

        y.parent = x.parent;

        if (x.parent == NIL) {
            tree.root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        y.left = x;
        x.parent = y;
        return true;
    }

    /**
     * Performs a right rotation on the node with the given key in the provided tree.
     * Returns true if the rotation was performed, false if the key was not found
     * or the node has no left child to rotate with.
     *
     * @param tree the Red-Black Tree to operate on
     * @param key  the key of the node to rotate right around
     * @param <K>  the key type
     * @param <V>  the value type
     * @return true if rotation was performed, false otherwise
     */
    public static <K extends Comparable<K>, V> boolean rightRotate(RedBlackTree<K, V> tree, K key) {
        Node<K, V> node = tree.searchNode(key);
        if (node == tree.getNIL()) return false;
        if (node.left == tree.getNIL()) return false;

        Node<K, V> NIL = tree.getNIL();
        Node<K, V> y = node;
        Node<K, V> x = y.left;

        y.left = x.right;
        if (x.right != NIL) {
            x.right.parent = y;
        }

        x.parent = y.parent;

        if (y.parent == NIL) {
            tree.root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }

        x.right = y;
        y.parent = x;
        return true;
    }

    /**
     * Describes the left rotation algorithm in textual form.
     *
     * @return a multi-line string explaining left rotation
     */
    public static String describeLeftRotation() {
        return "LEFT ROTATION around x:\n" +
               "  Before: x is a node, y = x.right\n" +
               "  1. x.right = y.left\n" +
               "  2. If y.left != NIL, y.left.parent = x\n" +
               "  3. y.parent = x.parent\n" +
               "  4. Update x's parent to point to y\n" +
               "  5. y.left = x, x.parent = y\n" +
               "  Result: y is now where x was, x is y's left child.";
    }

    /**
     * Describes the right rotation algorithm in textual form.
     *
     * @return a multi-line string explaining right rotation
     */
    public static String describeRightRotation() {
        return "RIGHT ROTATION around y:\n" +
               "  Before: y is a node, x = y.left\n" +
               "  1. y.left = x.right\n" +
               "  2. If x.right != NIL, x.right.parent = y\n" +
               "  3. x.parent = y.parent\n" +
               "  4. Update y's parent to point to x\n" +
               "  5. x.right = y, y.parent = x\n" +
               "  Result: x is now where y was, y is x's right child.";
    }
}
