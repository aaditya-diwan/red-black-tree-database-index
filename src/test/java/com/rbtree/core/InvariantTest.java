package com.rbtree.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that all five Red-Black Tree invariants are maintained after operations.
 *
 * Invariants:
 * 1. Every node is RED or BLACK (trivially enforced by enum)
 * 2. Root is always BLACK
 * 3. NIL leaves are BLACK (sentinel enforces this)
 * 4. RED nodes have only BLACK children (no red-red)
 * 5. All paths from any node to its leaf NILs have the same black count
 *
 * Plus: BST ordering property and size consistency.
 */
class InvariantTest {

    private RedBlackTree<Integer, String> tree;
    private TreeValidator validator;

    @BeforeEach
    void setUp() {
        tree = new RedBlackTree<>();
        validator = new TreeValidator();
    }

    @Test
    void testRootIsBlackAfterSingleInsert() {
        tree.insert(42, "answer");
        assertEquals(Color.BLACK, tree.getRoot().color, "Root must be BLACK");
    }

    @Test
    void testRootIsBlackAfterMultipleInserts() {
        int[] keys = {5, 3, 7, 1, 4, 6, 8, 2};
        for (int k : keys) {
            tree.insert(k, "v" + k);
            assertEquals(Color.BLACK, tree.getRoot().color,
                    "Root must be BLACK after inserting " + k);
        }
    }

    @Test
    void testRootIsBlackAfterInsertionsAndDeletions() {
        for (int i = 1; i <= 20; i++) {
            tree.insert(i, "v" + i);
        }
        for (int i = 1; i <= 10; i++) {
            tree.delete(i);
            if (!tree.isEmpty()) {
                assertEquals(Color.BLACK, tree.getRoot().color,
                        "Root must be BLACK after deleting " + i);
            }
        }
    }

    @Test
    void testNoRedRedViolation_SimpleInsert() {
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");
        tree.insert(3, "three");

        assertTrue(validator.validate(tree));
        List<String> violations = validator.getViolations();
        for (String v : violations) {
            assertFalse(v.contains("Invariant 4"),
                    "Should have no red-red violations: " + v);
        }
    }

    @Test
    void testNoRedRedViolation_SequentialInsert() {
        // Sequential insert is worst case for unbalanced trees and triggers many fixups
        for (int i = 1; i <= 30; i++) {
            tree.insert(i, "v" + i);
            assertTrue(validator.validate(tree),
                    "Invariant 4 (no red-red) violated after inserting " + i);
        }
    }

    @Test
    void testNoRedRedViolation_ReverseInsert() {
        for (int i = 30; i >= 1; i--) {
            tree.insert(i, "v" + i);
            assertTrue(validator.validate(tree),
                    "Invariant 4 violated after inserting " + i);
        }
    }

    @Test
    void testBlackHeightConsistency_Simple() {
        tree.insert(10, "ten");
        tree.insert(5, "five");
        tree.insert(15, "fifteen");

        assertTrue(validator.validate(tree));
        List<String> violations = validator.getViolations();
        for (String v : violations) {
            assertFalse(v.contains("Invariant 5"),
                    "Should have no black-height violations: " + v);
        }
    }

    @Test
    void testBlackHeightConsistency_AfterInsertions() {
        int[] keys = {10, 20, 5, 15, 30, 3, 7, 25, 35, 1, 4, 6, 8, 12, 17};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        TreeValidator v = new TreeValidator();
        assertTrue(v.validate(tree), "Black height should be consistent");
        List<String> violations = v.getViolations();
        for (String violation : violations) {
            assertFalse(violation.contains("Invariant 5"), violation);
        }
    }

    @Test
    void testBlackHeightConsistency_AfterDeletions() {
        for (int i = 1; i <= 20; i++) {
            tree.insert(i, "v" + i);
        }

        // Delete half the nodes
        for (int i = 1; i <= 10; i++) {
            tree.delete(i);
        }

        assertTrue(validator.validate(tree), "Black height violated after deletions");
    }

    @Test
    void testBSTProperty_AfterInserts() {
        int[] keys = {50, 25, 75, 12, 37, 62, 87, 6, 18, 31};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        // Verify BST property via in-order traversal (must be sorted)
        List<Map.Entry<Integer, String>> inOrder = tree.inOrderTraversal();
        for (int i = 1; i < inOrder.size(); i++) {
            assertTrue(inOrder.get(i - 1).getKey() < inOrder.get(i).getKey(),
                    "BST property violated: " + inOrder.get(i - 1).getKey() +
                    " >= " + inOrder.get(i).getKey());
        }

        TreeValidator v = new TreeValidator();
        assertTrue(v.validate(tree));
        for (String violation : v.getViolations()) {
            assertFalse(violation.contains("BST Property"), violation);
        }
    }

    @Test
    void testBSTProperty_AfterDeletions() {
        for (int i = 1; i <= 30; i++) {
            tree.insert(i, "v" + i);
        }
        // Delete odd numbers
        for (int i = 1; i <= 30; i += 2) {
            tree.delete(i);
        }

        List<Map.Entry<Integer, String>> inOrder = tree.inOrderTraversal();
        for (int i = 1; i < inOrder.size(); i++) {
            assertTrue(inOrder.get(i - 1).getKey() < inOrder.get(i).getKey(),
                    "BST property violated after deletion");
        }
    }

    @Test
    void testSizeConsistency_AfterInserts() {
        for (int i = 1; i <= 50; i++) {
            tree.insert(i, "v" + i);
            assertEquals(i, tree.size(), "Size should be " + i + " after " + i + " inserts");
        }
        assertTrue(validator.validate(tree)); // includes size check
    }

    @Test
    void testSizeConsistency_AfterDuplicates() {
        tree.insert(10, "original");
        tree.insert(10, "updated"); // duplicate key: updates, not inserts
        assertEquals(1, tree.size(), "Size should remain 1 after duplicate insert");
    }

    @Test
    void testSizeConsistency_AfterDeletes() {
        int n = 20;
        for (int i = 1; i <= n; i++) {
            tree.insert(i, "v" + i);
        }
        for (int i = 1; i <= n; i++) {
            tree.delete(i);
            assertEquals(n - i, tree.size(), "Size should be " + (n - i) + " after " + i + " deletes");
        }
        assertTrue(validator.validate(tree));
    }

    @Test
    void testNilSentinelIsBlack() {
        Node<Integer, String> nil = tree.getNIL();
        assertEquals(Color.BLACK, nil.color, "NIL sentinel must always be BLACK");
    }

    @Test
    void testNilSentinelUnchangedAfterOperations() {
        Node<Integer, String> nil = tree.getNIL();

        for (int i = 1; i <= 10; i++) {
            tree.insert(i, "v" + i);
        }
        assertEquals(Color.BLACK, nil.color, "NIL must remain BLACK after inserts");

        for (int i = 1; i <= 5; i++) {
            tree.delete(i);
        }
        assertEquals(Color.BLACK, nil.color, "NIL must remain BLACK after deletes");
    }

    @Test
    void testAllInvariantsWithValidator() {
        int[] keys = {10, 5, 15, 3, 7, 12, 17, 1, 4, 6, 8, 11, 13, 16, 20};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        TreeValidator v = new TreeValidator();
        boolean valid = v.validate(tree);
        if (!valid) {
            v.printViolations();
        }
        assertTrue(valid, "All 5 RB-Tree invariants must hold");
    }
}
