package com.rbtree.core;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A full Red-Black Tree implementation supporting generic key-value pairs.
 * Maintains all five Red-Black Tree invariants:
 * 1. Every node is RED or BLACK.
 * 2. The root is BLACK.
 * 3. Every NIL leaf is BLACK (sentinel node).
 * 4. If a node is RED, both its children are BLACK.
 * 5. For each node, all simple paths to descendant NIL leaves have the same number of BLACK nodes.
 *
 * @param <K> the key type, must be Comparable
 * @param <V> the value type
 */
public class RedBlackTree<K extends Comparable<K>, V> {

    /** The sentinel NIL node. Always BLACK. Used instead of null for cleaner code. */
    final Node<K, V> NIL;

    /** The root of the tree. */
    Node<K, V> root;

    /** Number of elements in the tree (excluding NIL). */
    private int size;

    /**
     * Constructs an empty Red-Black Tree.
     */
    public RedBlackTree() {
        NIL = new Node<>(null, null, Color.BLACK);
        NIL.left = NIL;
        NIL.right = NIL;
        NIL.parent = NIL;
        root = NIL;
        size = 0;
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Inserts a key-value pair. If the key already exists, updates its value.
     *
     * @param key   the key (must not be null)
     * @param value the value
     */
    public void insert(K key, V value) {
        if (key == null) throw new IllegalArgumentException("Key must not be null");

        // Check if key already exists; if so, update value
        Node<K, V> existing = searchNode(key);
        if (existing != NIL) {
            existing.value = value;
            return;
        }

        Node<K, V> z = new Node<>(key, value, Color.RED);
        z.left = NIL;
        z.right = NIL;
        z.parent = NIL;

        Node<K, V> y = NIL;
        Node<K, V> x = root;

        while (x != NIL) {
            y = x;
            int cmp = key.compareTo(x.key);
            if (cmp < 0) {
                x = x.left;
            } else {
                x = x.right;
            }
        }

        z.parent = y;
        if (y == NIL) {
            root = z;
        } else if (key.compareTo(y.key) < 0) {
            y.left = z;
        } else {
            y.right = z;
        }

        size++;
        insertFixup(z);
    }

    /**
     * Deletes the node with the given key.
     *
     * @param key the key to delete
     * @return true if the key was found and deleted, false otherwise
     */
    public boolean delete(K key) {
        if (key == null) return false;
        Node<K, V> z = searchNode(key);
        if (z == NIL) return false;

        deleteNode(z);
        size--;
        return true;
    }

    /**
     * Searches for a key and returns its associated value, or null if not found.
     *
     * @param key the key to search for
     * @return the value, or null if not found
     */
    public V search(K key) {
        Node<K, V> node = searchNode(key);
        if (node == NIL) return null;
        return node.value;
    }

    /**
     * Returns true if the tree contains the given key.
     *
     * @param key the key to check
     * @return true if present, false otherwise
     */
    public boolean contains(K key) {
        return searchNode(key) != NIL;
    }

    /**
     * Returns the minimum key in the tree, or null if empty.
     */
    public K getMin() {
        if (root == NIL) return null;
        return minimum(root).key;
    }

    /**
     * Returns the maximum key in the tree, or null if empty.
     */
    public K getMax() {
        if (root == NIL) return null;
        return maximum(root).key;
    }

    /**
     * Returns the node with the minimum key (package-private for internal use).
     */
    Node<K, V> getMinNode() {
        if (root == NIL) return NIL;
        return minimum(root);
    }

    /**
     * Returns the node with the maximum key (package-private for internal use).
     */
    Node<K, V> getMaxNode() {
        if (root == NIL) return NIL;
        return maximum(root);
    }

    /**
     * Returns the successor key of the given key (the smallest key greater than key).
     *
     * @param key the key
     * @return the successor key, or null if no successor exists
     */
    public K successor(K key) {
        Node<K, V> node = searchNode(key);
        if (node == NIL) return null;

        if (node.right != NIL) {
            return minimum(node.right).key;
        }

        Node<K, V> y = node.parent;
        while (y != NIL && node == y.right) {
            node = y;
            y = y.parent;
        }
        if (y == NIL) return null;
        return y.key;
    }

    /**
     * Returns the predecessor key of the given key (the largest key less than key).
     *
     * @param key the key
     * @return the predecessor key, or null if no predecessor exists
     */
    public K predecessor(K key) {
        Node<K, V> node = searchNode(key);
        if (node == NIL) return null;

        if (node.left != NIL) {
            return maximum(node.left).key;
        }

        Node<K, V> y = node.parent;
        while (y != NIL && node == y.left) {
            node = y;
            y = y.parent;
        }
        if (y == NIL) return null;
        return y.key;
    }

    /**
     * Returns the number of elements in the tree. O(1).
     */
    public int size() {
        return size;
    }

    /**
     * Returns true if the tree contains no elements.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns all key-value pairs in sorted order (in-order traversal).
     *
     * @return a list of Map.Entry objects in ascending key order
     */
    public List<Map.Entry<K, V>> inOrderTraversal() {
        List<Map.Entry<K, V>> result = new ArrayList<>();
        inOrderHelper(root, result);
        return result;
    }

    /**
     * Performs a range query, adding all values with keys in [from, to] to the result list.
     *
     * @param from    the lower bound (inclusive)
     * @param to      the upper bound (inclusive)
     * @param results the list to add matching values to
     */
    public void rangeQuery(K from, K to, List<V> results) {
        rangeQueryHelper(root, from, to, results);
    }

    /**
     * Returns the height of the tree (number of edges on the longest path from root to a leaf).
     * Returns -1 for an empty tree. O(n).
     */
    public int height() {
        return heightHelper(root);
    }

    /**
     * Returns the root node. Package-private for core classes; also exposed publicly
     * for utilities like TreePrinter and visualization that need tree structure access.
     */
    public Node<K, V> getRoot() {
        return root;
    }

    /**
     * Returns the NIL sentinel node. Package-private for core classes; also exposed publicly
     * for utilities that need to distinguish NIL from real nodes.
     */
    public Node<K, V> getNIL() {
        return NIL;
    }

    // -------------------------------------------------------------------------
    // Private / package-private helpers
    // -------------------------------------------------------------------------

    /**
     * Searches for a node by key. Returns NIL if not found.
     */
    Node<K, V> searchNode(K key) {
        Node<K, V> current = root;
        while (current != NIL) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                return current;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return NIL;
    }

    /**
     * Performs a left rotation around node x.
     *
     * Before:         After:
     *   x               y
     *    \             / \
     *     y           x   yr
     *    / \           \
     *   yl  yr          yl
     */
    private void rotateLeft(Node<K, V> x) {
        Node<K, V> y = x.right;
        x.right = y.left;

        if (y.left != NIL) {
            y.left.parent = x;
        }

        y.parent = x.parent;

        if (x.parent == NIL) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        y.left = x;
        x.parent = y;
    }

    /**
     * Performs a right rotation around node y.
     *
     * Before:        After:
     *     y             x
     *    /             / \
     *   x            xl   y
     *  / \               /
     * xl  xr            xr
     */
    private void rotateRight(Node<K, V> y) {
        Node<K, V> x = y.left;
        y.left = x.right;

        if (x.right != NIL) {
            x.right.parent = y;
        }

        x.parent = y.parent;

        if (y.parent == NIL) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }

        x.right = y;
        y.parent = x;
    }

    /**
     * Replaces subtree rooted at u with subtree rooted at v.
     */
    private void transplant(Node<K, V> u, Node<K, V> v) {
        if (u.parent == NIL) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    /**
     * Returns the node with the minimum key in the subtree rooted at node.
     */
    private Node<K, V> minimum(Node<K, V> node) {
        while (node.left != NIL) {
            node = node.left;
        }
        return node;
    }

    /**
     * Returns the node with the maximum key in the subtree rooted at node.
     */
    private Node<K, V> maximum(Node<K, V> node) {
        while (node.right != NIL) {
            node = node.right;
        }
        return node;
    }

    /**
     * Fixes Red-Black Tree violations after insertion.
     * Handles all 6 cases (3 + 3 symmetric).
     *
     * @param z the newly inserted node
     */
    private void insertFixup(Node<K, V> z) {
        while (z.parent.color == Color.RED) {
            if (z.parent == z.parent.parent.left) {
                // Parent is left child of grandparent
                Node<K, V> y = z.parent.parent.right; // uncle

                if (y.color == Color.RED) {
                    // Case 1: Uncle is RED -> recolor and move up
                    z.parent.color = Color.BLACK;
                    y.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // Case 2: Uncle is BLACK, z is right child (zig-zag)
                        // -> left rotate parent, then fall into case 3
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // Case 3: Uncle is BLACK, z is left child (straight line)
                    // -> recolor + right rotate grandparent
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // Parent is right child of grandparent (symmetric cases)
                Node<K, V> y = z.parent.parent.left; // uncle

                if (y.color == Color.RED) {
                    // Case 4: Uncle is RED -> recolor and move up (symmetric to case 1)
                    z.parent.color = Color.BLACK;
                    y.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        // Case 5: Uncle is BLACK, z is left child (zig-zag, symmetric to case 2)
                        // -> right rotate parent, then fall into case 6
                        z = z.parent;
                        rotateRight(z);
                    }
                    // Case 6: Uncle is BLACK, z is right child (straight line, symmetric to case 3)
                    // -> recolor + left rotate grandparent
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = Color.BLACK;
    }

    /**
     * Deletes the given node from the tree and calls deleteFixup if needed.
     */
    private void deleteNode(Node<K, V> z) {
        Node<K, V> y = z;
        Node<K, V> x;
        Color yOriginalColor = y.color;

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            // Node has two children: find in-order successor (minimum of right subtree)
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;

            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }

            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == Color.BLACK) {
            deleteFixup(x);
        }
    }

    /**
     * Fixes Red-Black Tree violations after deletion.
     * Handles all 4 cases and their 4 symmetric cases (8 total).
     *
     * @param x the node that may violate RB-Tree properties
     */
    private void deleteFixup(Node<K, V> x) {
        while (x != root && x.color == Color.BLACK) {
            if (x == x.parent.left) {
                // x is left child
                Node<K, V> w = x.parent.right; // sibling

                if (w.color == Color.RED) {
                    // Case 1: Sibling is RED
                    // -> recolor sibling and parent, left rotate parent, update sibling
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }

                if (w.left.color == Color.BLACK && w.right.color == Color.BLACK) {
                    // Case 2: Sibling is BLACK, both sibling's children are BLACK
                    // -> recolor sibling RED, move x up
                    w.color = Color.RED;
                    x = x.parent;
                } else {
                    if (w.right.color == Color.BLACK) {
                        // Case 3: Sibling is BLACK, sibling's left child is RED, right is BLACK
                        // -> recolor sibling and its left child, right rotate sibling, update sibling
                        w.left.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    // Case 4: Sibling is BLACK, sibling's right child is RED
                    // -> recolor, left rotate parent, done
                    w.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    w.right.color = Color.BLACK;
                    rotateLeft(x.parent);
                    x = root; // terminate loop
                }
            } else {
                // x is right child (symmetric cases)
                Node<K, V> w = x.parent.left; // sibling

                if (w.color == Color.RED) {
                    // Case 5 (symmetric to case 1): Sibling is RED
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }

                if (w.right.color == Color.BLACK && w.left.color == Color.BLACK) {
                    // Case 6 (symmetric to case 2): Both sibling's children are BLACK
                    w.color = Color.RED;
                    x = x.parent;
                } else {
                    if (w.left.color == Color.BLACK) {
                        // Case 7 (symmetric to case 3): Sibling's right child RED, left BLACK
                        w.right.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    // Case 8 (symmetric to case 4): Sibling's left child is RED
                    w.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    w.left.color = Color.BLACK;
                    rotateRight(x.parent);
                    x = root; // terminate loop
                }
            }
        }
        x.color = Color.BLACK;
    }

    /**
     * In-order traversal helper.
     */
    private void inOrderHelper(Node<K, V> node, List<Map.Entry<K, V>> result) {
        if (node == NIL) return;
        inOrderHelper(node.left, result);
        result.add(new AbstractMap.SimpleEntry<>(node.key, node.value));
        inOrderHelper(node.right, result);
    }

    /**
     * Range query helper: adds values with keys in [from, to] to results.
     */
    private void rangeQueryHelper(Node<K, V> node, K from, K to, List<V> results) {
        if (node == NIL) return;

        int cmpFrom = from.compareTo(node.key);
        int cmpTo = to.compareTo(node.key);

        if (cmpFrom < 0) {
            // node.key > from, explore left subtree
            rangeQueryHelper(node.left, from, to, results);
        }

        if (cmpFrom <= 0 && cmpTo >= 0) {
            // node.key is in [from, to]
            results.add(node.value);
        }

        if (cmpTo > 0) {
            // node.key < to, explore right subtree
            rangeQueryHelper(node.right, from, to, results);
        }
    }

    /**
     * Height helper: returns the height of the subtree rooted at node.
     */
    private int heightHelper(Node<K, V> node) {
        if (node == NIL) return -1;
        int leftHeight = heightHelper(node.left);
        int rightHeight = heightHelper(node.right);
        return 1 + Math.max(leftHeight, rightHeight);
    }
}
