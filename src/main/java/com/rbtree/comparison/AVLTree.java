package com.rbtree.comparison;

/**
 * A self-balancing AVL Tree implementation for benchmarking comparison with Red-Black Tree.
 *
 * An AVL Tree maintains the invariant that for every node, the heights of the left and
 * right subtrees differ by at most 1 (the balance factor). This gives it strictly
 * O(log n) height, which is typically better than RB-Trees but requires more rotations.
 *
 * @param <K> the key type, must be Comparable
 * @param <V> the value type
 */
public class AVLTree<K extends Comparable<K>, V> {

    /**
     * AVL Tree node with a height field for balance maintenance.
     */
    private static class AVLNode<K, V> {
        K key;
        V value;
        AVLNode<K, V> left;
        AVLNode<K, V> right;
        int height;

        AVLNode(K key, V value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private AVLNode<K, V> root;
    private int size;

    /**
     * Constructs an empty AVL Tree.
     */
    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Inserts a key-value pair. Updates the value if the key already exists.
     *
     * @param key   the key (must not be null)
     * @param value the value
     */
    public void insert(K key, V value) {
        if (key == null) throw new IllegalArgumentException("Key must not be null");
        boolean[] inserted = {false};
        root = insertHelper(root, key, value, inserted);
        if (inserted[0]) size++;
    }

    /**
     * Searches for the value associated with the given key.
     *
     * @param key the key to search for
     * @return the associated value, or null if not found
     */
    public V search(K key) {
        AVLNode<K, V> node = searchNode(root, key);
        return node == null ? null : node.value;
    }

    /**
     * Deletes the node with the given key.
     *
     * @param key the key to delete
     * @return true if deleted, false if key not found
     */
    public boolean delete(K key) {
        if (key == null) return false;
        if (!contains(key)) return false;
        root = deleteHelper(root, key);
        size--;
        return true;
    }

    /**
     * Returns true if the tree contains the given key.
     */
    public boolean contains(K key) {
        return searchNode(root, key) != null;
    }

    /**
     * Returns the number of elements in the tree. O(1).
     */
    public int size() {
        return size;
    }

    /**
     * Returns true if the tree is empty.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the height of the tree.
     */
    public int height() {
        return height(root) - 1; // subtract 1 for 0-indexed height
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private AVLNode<K, V> searchNode(AVLNode<K, V> node, K key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp == 0) return node;
        if (cmp < 0) return searchNode(node.left, key);
        return searchNode(node.right, key);
    }

    private AVLNode<K, V> insertHelper(AVLNode<K, V> node, K key, V value, boolean[] inserted) {
        if (node == null) {
            inserted[0] = true;
            return new AVLNode<>(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insertHelper(node.left, key, value, inserted);
        } else if (cmp > 0) {
            node.right = insertHelper(node.right, key, value, inserted);
        } else {
            // Key exists: update value
            node.value = value;
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));
        return rebalance(node);
    }

    private AVLNode<K, V> deleteHelper(AVLNode<K, V> node, K key) {
        if (node == null) return null;

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = deleteHelper(node.left, key);
        } else if (cmp > 0) {
            node.right = deleteHelper(node.right, key);
        } else {
            // Found the node to delete
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // Node has two children: replace with in-order successor
            AVLNode<K, V> successor = minimum(node.right);
            node.key = successor.key;
            node.value = successor.value;
            node.right = deleteHelper(node.right, successor.key);
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));
        return rebalance(node);
    }

    /**
     * Rebalances the tree at the given node if the balance factor is out of range.
     */
    private AVLNode<K, V> rebalance(AVLNode<K, V> node) {
        int balance = getBalance(node);

        // Left-heavy cases
        if (balance > 1) {
            if (getBalance(node.left) >= 0) {
                // Left-Left case: single right rotation
                return rotateRight(node);
            } else {
                // Left-Right case: left rotate left child, then right rotate
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
        }

        // Right-heavy cases
        if (balance < -1) {
            if (getBalance(node.right) <= 0) {
                // Right-Right case: single left rotation
                return rotateLeft(node);
            } else {
                // Right-Left case: right rotate right child, then left rotate
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
        }

        return node; // balanced
    }

    /**
     * Returns the balance factor of a node (leftHeight - rightHeight).
     */
    private int getBalance(AVLNode<K, V> node) {
        if (node == null) return 0;
        return height(node.left) - height(node.right);
    }

    /**
     * Performs a left rotation around x.
     */
    private AVLNode<K, V> rotateLeft(AVLNode<K, V> x) {
        AVLNode<K, V> y = x.right;
        AVLNode<K, V> T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = 1 + Math.max(height(x.left), height(x.right));
        y.height = 1 + Math.max(height(y.left), height(y.right));

        return y;
    }

    /**
     * Performs a right rotation around y.
     */
    private AVLNode<K, V> rotateRight(AVLNode<K, V> y) {
        AVLNode<K, V> x = y.left;
        AVLNode<K, V> T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = 1 + Math.max(height(y.left), height(y.right));
        x.height = 1 + Math.max(height(x.left), height(x.right));

        return x;
    }

    /**
     * Returns the height of a node (0 for null).
     */
    private int height(AVLNode<K, V> node) {
        return node == null ? 0 : node.height;
    }

    /**
     * Returns the node with the minimum key in the subtree.
     */
    private AVLNode<K, V> minimum(AVLNode<K, V> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }
}
