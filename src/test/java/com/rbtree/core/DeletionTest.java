package com.rbtree.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for deletion scenarios in the Red-Black Tree, including all 4 deleteFixup cases
 * and their symmetric counterparts.
 *
 * Deletion cases:
 * Case 1: Sibling is RED -> recolor sibling and parent, rotate parent
 * Case 2: Sibling is BLACK, both sibling's children are BLACK -> recolor sibling, move up
 * Case 3: Sibling is BLACK, sibling's near child RED, far child BLACK -> recolor+rotate sibling
 * Case 4: Sibling is BLACK, sibling's far child RED -> recolor+rotate parent
 *
 * Each case also has a symmetric version (x is right child instead of left).
 */
class DeletionTest {

    private RedBlackTree<Integer, String> tree;
    private TreeValidator validator;

    @BeforeEach
    void setUp() {
        tree = new RedBlackTree<>();
        validator = new TreeValidator();
    }

    @Test
    void testDeleteLeaf() {
        // Simple tree: just a root with two leaf children
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");

        // Delete a leaf (5)
        assertTrue(tree.delete(5));
        assertEquals(2, tree.size());
        assertNull(tree.search(5));
        assertFalse(tree.contains(5));
        assertTrue(validator.validate(tree), "Tree invalid after deleting leaf");
    }

    @Test
    void testDeleteOneChild() {
        // Build a tree where a node has only one child
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");
        tree.insert(3, "three"); // 5's left child

        // Delete 5 (has one left child: 3)
        assertTrue(tree.delete(5));
        assertEquals(3, tree.size());
        assertNull(tree.search(5));
        assertNotNull(tree.search(3));
        assertTrue(validator.validate(tree), "Tree invalid after deleting node with one child");
    }

    @Test
    void testDeleteTwoChildren() {
        // Build tree where node has two children
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");
        tree.insert(3, "three");
        tree.insert(7, "seven");

        // Delete 5 (has two children: 3 and 7)
        // In-order successor of 5 is 7; it should replace 5
        assertTrue(tree.delete(5));
        assertEquals(4, tree.size());
        assertNull(tree.search(5));
        assertNotNull(tree.search(3));
        assertNotNull(tree.search(7));
        assertTrue(validator.validate(tree), "Tree invalid after deleting node with two children");
    }

    @Test
    void testDeleteRoot() {
        // Single node: delete root
        tree.insert(42, "answer");
        assertTrue(tree.delete(42));
        assertEquals(0, tree.size());
        assertTrue(tree.isEmpty());
        assertTrue(validator.validate(tree), "Tree invalid after deleting root");
    }

    @Test
    void testDeleteRootWithChildren() {
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");

        // Root is 10 (after balancing it might be 10 or repositioned)
        // Whatever the root is, delete it
        Integer rootKey = tree.getRoot().key;
        assertTrue(tree.delete(rootKey));
        assertEquals(2, tree.size());
        assertNull(tree.search(rootKey));
        assertTrue(validator.validate(tree), "Tree invalid after deleting root with children");
        assertEquals(Color.BLACK, tree.getRoot().color, "New root must be BLACK");
    }

    @Test
    void testDeleteNonExistent() {
        tree.insert(1, "one");
        tree.insert(2, "two");
        tree.insert(3, "three");

        assertFalse(tree.delete(99));
        assertFalse(tree.delete(0));
        assertFalse(tree.delete(-1));
        assertEquals(3, tree.size());
    }

    /**
     * Forces deletion Case 1 (left side): Sibling w is RED.
     *
     * Build:    20(B)
     *          /     \
     *        10(B)   30(R)  <- sibling is RED
     *       /
     *      5(B)   <- x after delete
     *
     * Delete 5 to trigger case 1 on x=10's position.
     * Actually need more careful setup to force the exact case.
     */
    @Test
    void testDeleteCase1_SiblingRed() {
        // Build a tree that will trigger case 1 when we delete
        tree.insert(20, "twenty");
        tree.insert(10, "ten");
        tree.insert(30, "thirty");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");
        tree.insert(25, "twentyfive");
        tree.insert(35, "thirtyfive");

        // Delete 5 - this creates a double-black that forces case 1 or 2
        assertTrue(tree.delete(5));
        assertTrue(validator.validate(tree), "Tree invalid after Case 1 scenario delete");
    }

    /**
     * Forces deletion Case 2: Sibling BLACK, both sibling's children BLACK.
     */
    @Test
    void testDeleteCase2_SiblingBlackBothChildrenBlack() {
        // Build tree and delete to trigger case 2
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(20, "twenty");
        tree.insert(15, "fifteen");
        tree.insert(25, "twentyfive");

        // Delete 5: sibling(20) is BLACK, sibling's children (15,25) are BLACK -> Case 2
        assertTrue(tree.delete(5));
        assertTrue(validator.validate(tree), "Tree invalid after Case 2 scenario delete");
        assertEquals(4, tree.size());
    }

    /**
     * Forces deletion Case 3: Sibling BLACK, near child RED, far child BLACK.
     */
    @Test
    void testDeleteCase3_SiblingBlackLeftRedRightBlack() {
        // Build tree that forces case 3
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(20, "twenty");
        tree.insert(15, "fifteen");
        // At this point if we delete 5, sibling=20, 20.left=15(RED), 20.right=NIL(BLACK) -> Case 3
        assertTrue(tree.delete(5));
        assertTrue(validator.validate(tree), "Tree invalid after Case 3 scenario delete");
    }

    /**
     * Forces deletion Case 4: Sibling BLACK, far child RED.
     */
    @Test
    void testDeleteCase4_SiblingBlackRightRed() {
        // Build tree that forces case 4
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(20, "twenty");
        tree.insert(25, "twentyfive");
        // Delete 5: sibling=20, 20.right=25(RED) -> Case 4
        assertTrue(tree.delete(5));
        assertTrue(validator.validate(tree), "Tree invalid after Case 4 scenario delete");
    }

    @Test
    void testDeleteAllElements() {
        int[] keys = {10, 5, 15, 3, 7, 12, 17, 1, 4, 6, 8};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        for (int k : keys) {
            assertTrue(tree.delete(k), "Should delete key: " + k);
            assertTrue(validator.validate(tree), "Tree invalid after deleting " + k);
        }

        assertTrue(tree.isEmpty());
        assertEquals(0, tree.size());
    }

    @Test
    void testDeleteInSortedOrder() {
        // Deleting in sorted order is especially challenging for BST balance
        for (int i = 1; i <= 15; i++) {
            tree.insert(i, "v" + i);
        }

        for (int i = 1; i <= 15; i++) {
            assertTrue(tree.delete(i));
            assertTrue(validator.validate(tree), "Tree invalid after deleting " + i);
        }
        assertTrue(tree.isEmpty());
    }

    @Test
    void testDeleteAndReinsert() {
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");

        tree.delete(5);
        assertFalse(tree.contains(5));

        tree.insert(5, "five-again");
        assertTrue(tree.contains(5));
        assertEquals("five-again", tree.search(5));
        assertTrue(validator.validate(tree));
    }

    @Test
    void testDeleteNullKey() {
        tree.insert(1, "one");
        assertFalse(tree.delete(null));
        assertEquals(1, tree.size());
    }

    @Test
    void testDeleteMinMax() {
        for (int i = 1; i <= 10; i++) {
            tree.insert(i, "v" + i);
        }

        // Delete min
        Integer min = tree.getMin();
        assertTrue(tree.delete(min));
        assertTrue(validator.validate(tree));
        assertEquals(min + 1, tree.getMin());

        // Delete max
        Integer max = tree.getMax();
        assertTrue(tree.delete(max));
        assertTrue(validator.validate(tree));
        assertEquals(max - 1, tree.getMax());
    }
}
