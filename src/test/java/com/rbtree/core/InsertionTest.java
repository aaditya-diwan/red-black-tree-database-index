package com.rbtree.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests each of the 6 insertion fixup cases explicitly.
 *
 * The 6 cases arise from: parent is left/right child of grandparent (2 sides),
 * combined with uncle being RED (recolor), uncle BLACK + zig-zag (rotate parent),
 * and uncle BLACK + straight line (recolor + rotate grandparent).
 *
 * Cases 1-3: parent is left child of grandparent
 *   Case 1: Uncle is RED -> recolor, move up
 *   Case 2: Uncle is BLACK, z is RIGHT child (zig-zag) -> left rotate parent
 *   Case 3: Uncle is BLACK, z is LEFT child (straight) -> recolor + right rotate grandparent
 *
 * Cases 4-6: parent is RIGHT child of grandparent (symmetric)
 *   Case 4: Uncle is RED -> recolor, move up
 *   Case 5: Uncle is BLACK, z is LEFT child (zig-zag) -> right rotate parent
 *   Case 6: Uncle is BLACK, z is RIGHT child (straight) -> recolor + left rotate grandparent
 */
class InsertionTest {

    /**
     * Case 1: Uncle is RED.
     *
     * Setup:     10(B)
     *           /     \
     *         5(R)   15(R)   <- uncle is RED
     *        /
     *      2(R)   <- z
     *
     * Fix: recolor parent(5) and uncle(15) to BLACK, grandparent(10) to RED, move z up to 10.
     * Then since 10 is root, recolor root to BLACK.
     */
    @Test
    void testCase1_UncleRed() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen"); // uncle for next insert

        // This insert triggers Case 1: uncle (15) is RED
        tree.insert(2, "two");

        assertEquals(4, tree.size());
        assertEquals("two", tree.search(2));
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 1 insert");

        // Root must be BLACK
        assertEquals(Color.BLACK, tree.getRoot().color);
    }

    /**
     * Case 2: Uncle is BLACK, z is RIGHT child of left parent (zig-zag).
     *
     * This is created by a specific sequence. After case 2's left rotation,
     * it converts into case 3.
     *
     * Setup that forces this: insert 10, 5, then 7 (z is right child of 5, uncle 10.right=NIL=BLACK)
     *
     * Actually the structure that forces Case 2 directly:
     *   10(B)
     *   /
     *  5(R)
     *    \
     *    7(R) <- z, uncle is NIL (BLACK), parent 5 is left child, z is right child
     */
    @Test
    void testCase2_UncleBlackZigZag_Left() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(10, "ten");   // root (BLACK)
        tree.insert(5, "five");   // left child (RED)
        // At this point: insert 7 -> parent=5 (left of 10), z=7 is RIGHT child, uncle=NIL (BLACK)
        // This triggers Case 2 (zig-zag): rotate left on parent(5) -> becomes Case 3
        tree.insert(7, "seven");

        assertEquals(3, tree.size());
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 2 (zig-zag) insert");

        // After fix: 7 should be root or parent, 5 and 10 should be its children
        // The new root should be 7(B) with 5(R) left and 10(R) right
        Node<Integer, String> root = tree.getRoot();
        assertEquals(7, root.key);
        assertEquals(Color.BLACK, root.color);
        assertEquals(5, root.left.key);
        assertEquals(10, root.right.key);
    }

    /**
     * Case 3: Uncle is BLACK, z is LEFT child of left parent (straight line).
     *
     * Setup:
     *      10(B)
     *      /
     *    5(R)
     *   /
     *  2(R)  <- z, straight line
     *
     * Fix: recolor parent(5) BLACK, grandparent(10) RED, right rotate on 10.
     * Result: 5 becomes root, 2 and 10 become its children.
     */
    @Test
    void testCase3_UncleBlackStraight_Left() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(10, "ten");   // root
        tree.insert(5, "five");   // left child

        // Now 2 triggers Case 3: parent=5 (left of 10), z=2 is LEFT child, uncle=NIL
        tree.insert(2, "two");

        assertEquals(3, tree.size());
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 3 insert");

        Node<Integer, String> root = tree.getRoot();
        assertEquals(5, root.key);
        assertEquals(Color.BLACK, root.color);
        assertEquals(2, root.left.key);
        assertEquals(10, root.right.key);
    }

    /**
     * Case 4: Uncle is RED (right parent symmetric to Case 1).
     *
     * Setup:     10(B)
     *           /     \
     *         5(R)   15(R)   <- parent (right child of 10)
     *                    \
     *                    20(R)   <- z
     *
     * Fix: recolor parent(15) and uncle(5) to BLACK, grandparent(10) to RED, move up.
     */
    @Test
    void testCase4_UncleRed_RightParent() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(10, "ten");
        tree.insert(15, "fifteen");
        tree.insert(5, "five"); // uncle for next insert

        // This triggers Case 4: parent(15) is right child, uncle(5) is RED
        tree.insert(20, "twenty");

        assertEquals(4, tree.size());
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 4 insert");
        assertEquals(Color.BLACK, tree.getRoot().color);
    }

    /**
     * Case 5: Uncle is BLACK, z is LEFT child of right parent (zig-zag, symmetric to Case 2).
     *
     * Setup:
     *   5(B)
     *      \
     *      10(R)
     *      /
     *    8(R)  <- z, parent=10 (right of 5), z=8 is LEFT child, uncle=NIL
     */
    @Test
    void testCase5_UncleBlackZigZag_Right() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(5, "five");    // root
        tree.insert(10, "ten");    // right child
        // Insert 8: parent=10 (right child), z=8 is LEFT child, uncle=NIL -> Case 5
        tree.insert(8, "eight");

        assertEquals(3, tree.size());
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 5 (zig-zag right) insert");

        // After fix: 8 is root with 5 and 10 as children
        Node<Integer, String> root = tree.getRoot();
        assertEquals(8, root.key);
        assertEquals(Color.BLACK, root.color);
        assertEquals(5, root.left.key);
        assertEquals(10, root.right.key);
    }

    /**
     * Case 6: Uncle is BLACK, z is RIGHT child of right parent (straight line, symmetric to Case 3).
     *
     * Setup:
     *   5(B)
     *      \
     *      10(R)
     *          \
     *          15(R)  <- z, straight right line
     *
     * Fix: recolor parent(10) BLACK, grandparent(5) RED, left rotate on 5.
     * Result: 10 becomes root, 5 and 15 are its children.
     */
    @Test
    void testCase6_UncleBlackStraight_Right() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        tree.insert(5, "five");    // root
        tree.insert(10, "ten");    // right child
        // Insert 15: parent=10 (right of 5), z=15 is RIGHT child, uncle=NIL -> Case 6
        tree.insert(15, "fifteen");

        assertEquals(3, tree.size());
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after Case 6 insert");

        Node<Integer, String> root = tree.getRoot();
        assertEquals(10, root.key);
        assertEquals(Color.BLACK, root.color);
        assertEquals(5, root.left.key);
        assertEquals(15, root.right.key);
    }

    /**
     * Tests a sequence requiring multiple fixup iterations (case 1 propagating up multiple levels).
     */
    @Test
    void testMultipleFixupIterations() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        // This sequence triggers case 1 multiple levels
        for (int k : new int[]{10, 5, 15, 3, 7, 12, 17, 1}) {
            tree.insert(k, "v" + k);
        }
        assertTrue(TreeValidator.isValid(tree), "Tree must be valid after complex insertions");
        assertEquals(8, tree.size());
    }

    @Test
    void testInsertAllValidAfterEachStep() {
        RedBlackTree<Integer, String> tree = new RedBlackTree<>();
        int[] keys = {10, 5, 15, 3, 7, 12, 17, 1, 4, 6, 8, 11, 13, 16, 20};
        for (int k : keys) {
            tree.insert(k, "v" + k);
            assertTrue(TreeValidator.isValid(tree), "Tree must be valid after inserting " + k);
        }
    }
}
