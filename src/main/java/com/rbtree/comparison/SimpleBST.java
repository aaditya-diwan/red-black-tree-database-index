package com.rbtree.comparison;

/**
 * An unbalanced Binary Search Tree (BST) for benchmarking comparison.
 *
 * A plain BST offers O(log n) average-case performance but degrades to O(n)
 * in the worst case (e.g., inserting sorted data). It serves as a baseline
 * to show why balanced trees like Red-Black Trees and AVL Trees are important.
 *
 * @param <K> the key type, must be Comparable
 * @param <V> the value type
 */
public class SimpleBST<K extends Comparable<K>, V> {

    /**
     * A node in the BST.
     */
    private static class BSTNode<K, V> {
        K key;
        V value;
        BSTNode<K, V> left;
        BSTNode<K, V> right;

        BSTNode(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private BSTNode<K, V> root;
    private int size;

    /**
     * Constructs an empty BST.
     */
    public SimpleBST() {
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
     * @param key the key
     * @return the associated value, or null if not found
     */
    public V search(K key) {
        BSTNode<K, V> node = searchNode(root, key);
        return node == null ? null : node.value;
    }

    /**
     * Deletes the node with the given key.
     *
     * @param key the key to delete
     * @return true if deleted, false if not found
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
     * Returns the number of elements in the tree.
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
     * Returns the minimum key in the tree, or null if empty.
     */
    public K getMin() {
        if (root == null) return null;
        return minimum(root).key;
    }

    /**
     * Returns the maximum key in the tree, or null if empty.
     */
    public K getMax() {
        if (root == null) return null;
        return maximum(root).key;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private BSTNode<K, V> searchNode(BSTNode<K, V> node, K key) {
        while (node != null) {
            int cmp = key.compareTo(node.key);
            if (cmp == 0) return node;
            if (cmp < 0) node = node.left;
            else node = node.right;
        }
        return null;
    }

    private BSTNode<K, V> insertHelper(BSTNode<K, V> node, K key, V value, boolean[] inserted) {
        if (node == null) {
            inserted[0] = true;
            return new BSTNode<>(key, value);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insertHelper(node.left, key, value, inserted);
        } else if (cmp > 0) {
            node.right = insertHelper(node.right, key, value, inserted);
        } else {
            node.value = value; // update existing
        }
        return node;
    }

    private BSTNode<K, V> deleteHelper(BSTNode<K, V> node, K key) {
        if (node == null) return null;

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = deleteHelper(node.left, key);
        } else if (cmp > 0) {
            node.right = deleteHelper(node.right, key);
        } else {
            // Found node to delete
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // Node has two children: replace with in-order successor
            BSTNode<K, V> successor = minimum(node.right);
            node.key = successor.key;
            node.value = successor.value;
            node.right = deleteHelper(node.right, successor.key);
        }
        return node;
    }

    private BSTNode<K, V> minimum(BSTNode<K, V> node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private BSTNode<K, V> maximum(BSTNode<K, V> node) {
        while (node.right != null) node = node.right;
        return node;
    }
}
