package com.rbtree.core;

/**
 * Represents a node in a Red-Black Tree.
 * Each node stores a key-value pair, a color, and references to its left child,
 * right child, and parent. Fields are package-private to allow access from
 * TreeValidator and other core classes.
 *
 * @param <K> the key type, must be Comparable
 * @param <V> the value type
 */
public class Node<K extends Comparable<K>, V> {

    K key;
    V value;
    Color color;
    Node<K, V> left;
    Node<K, V> right;
    Node<K, V> parent;

    /**
     * Constructs a new node with the given key, value, and color.
     *
     * @param key   the key
     * @param value the value
     * @param color the color (RED or BLACK)
     */
    public Node(K key, V value, Color color) {
        this.key = key;
        this.value = value;
        this.color = color;
        this.left = null;
        this.right = null;
        this.parent = null;
    }

    /**
     * Returns true if this node is RED.
     */
    public boolean isRed() {
        return this.color == Color.RED;
    }

    /**
     * Returns true if this node is BLACK.
     */
    public boolean isBlack() {
        return this.color == Color.BLACK;
    }

    /**
     * Returns the grandparent of this node (parent's parent), or null if it doesn't exist.
     */
    public Node<K, V> grandparent() {
        if (parent == null) {
            return null;
        }
        return parent.parent;
    }

    /**
     * Returns the uncle of this node (parent's sibling), or null if it doesn't exist.
     */
    public Node<K, V> uncle() {
        Node<K, V> gp = grandparent();
        if (gp == null) {
            return null;
        }
        if (parent == gp.left) {
            return gp.right;
        } else {
            return gp.left;
        }
    }

    /**
     * Returns the sibling of this node (parent's other child), or null if parent is null.
     */
    public Node<K, V> sibling() {
        if (parent == null) {
            return null;
        }
        if (this == parent.left) {
            return parent.right;
        } else {
            return parent.left;
        }
    }

    /**
     * Returns the key stored in this node.
     */
    public K getKey() {
        return key;
    }

    /**
     * Returns the value stored in this node.
     */
    public V getValue() {
        return value;
    }

    /**
     * Returns the color of this node.
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the left child of this node.
     */
    public Node<K, V> getLeft() {
        return left;
    }

    /**
     * Returns the right child of this node.
     */
    public Node<K, V> getRight() {
        return right;
    }

    /**
     * Returns the parent of this node.
     */
    public Node<K, V> getParent() {
        return parent;
    }

    @Override
    public String toString() {
        return "Node{key=" + key + ", color=" + color + "}";
    }
}
