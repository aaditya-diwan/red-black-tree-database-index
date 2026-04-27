package com.rbtree.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the core RedBlackTree functionality.
 */
class RedBlackTreeTest {

    private RedBlackTree<Integer, String> tree;

    @BeforeEach
    void setUp() {
        tree = new RedBlackTree<>();
    }

    @Test
    void testEmptyTree() {
        assertEquals(0, tree.size());
        assertTrue(tree.isEmpty());
        assertNull(tree.getMin());
        assertNull(tree.getMax());
        assertNull(tree.search(42));
        assertFalse(tree.contains(42));
    }

    @Test
    void testSingleInsert() {
        tree.insert(10, "ten");
        assertEquals(1, tree.size());
        assertFalse(tree.isEmpty());
        assertEquals("ten", tree.search(10));
        assertTrue(tree.contains(10));
        assertEquals(10, tree.getMin());
        assertEquals(10, tree.getMax());
    }

    @Test
    void testMultipleInserts() {
        int[] keys = {5, 3, 7, 1, 4, 6, 8, 2};
        for (int k : keys) {
            tree.insert(k, "val-" + k);
        }
        assertEquals(keys.length, tree.size());
        for (int k : keys) {
            assertTrue(tree.contains(k), "Should contain: " + k);
            assertEquals("val-" + k, tree.search(k), "Value for key: " + k);
        }
    }

    @Test
    void testSearchMissing() {
        tree.insert(1, "one");
        tree.insert(2, "two");
        tree.insert(3, "three");
        assertNull(tree.search(99));
        assertNull(tree.search(0));
        assertNull(tree.search(-5));
    }

    @Test
    void testContains() {
        tree.insert(10, "ten");
        tree.insert(20, "twenty");
        assertTrue(tree.contains(10));
        assertTrue(tree.contains(20));
        assertFalse(tree.contains(15));
        assertFalse(tree.contains(0));
    }

    @Test
    void testGetMinMax() {
        int[] keys = {50, 20, 80, 10, 30, 70, 90};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }
        assertEquals(10, tree.getMin());
        assertEquals(90, tree.getMax());
    }

    @Test
    void testGetMinMaxAfterDelete() {
        tree.insert(10, "a");
        tree.insert(5, "b");
        tree.insert(15, "c");
        assertEquals(5, tree.getMin());
        assertEquals(15, tree.getMax());

        tree.delete(5);
        assertEquals(10, tree.getMin());

        tree.delete(15);
        assertEquals(10, tree.getMax());
    }

    @Test
    void testInOrderTraversal() {
        int[] keys = {5, 3, 7, 1, 4, 6, 8};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        List<Map.Entry<Integer, String>> entries = tree.inOrderTraversal();
        assertEquals(keys.length, entries.size());

        // Verify sorted order
        for (int i = 1; i < entries.size(); i++) {
            assertTrue(entries.get(i - 1).getKey() < entries.get(i).getKey(),
                    "In-order traversal should be sorted");
        }
        assertEquals(1, entries.get(0).getKey());
        assertEquals(8, entries.get(entries.size() - 1).getKey());
    }

    @Test
    void testHeight() {
        // Empty tree height = -1
        assertEquals(-1, tree.height());

        // Single node = 0
        tree.insert(10, "ten");
        assertEquals(0, tree.height());

        // Insert more nodes; height should be bounded by 2*log2(n)
        for (int i = 1; i <= 100; i++) {
            tree.insert(i, "v" + i);
        }

        int h = tree.height();
        double maxHeight = 2.0 * Math.log(100) / Math.log(2);
        assertTrue(h <= maxHeight + 1,
                "Height " + h + " should be <= 2*log2(100) = " + maxHeight);
    }

    @Test
    void testSuccessorPredecessor() {
        int[] keys = {10, 20, 5, 15, 30};
        for (int k : keys) {
            tree.insert(k, "v" + k);
        }

        assertEquals(15, tree.successor(10));
        assertEquals(20, tree.successor(15));
        assertEquals(30, tree.successor(20));
        assertNull(tree.successor(30)); // no successor for max

        assertEquals(10, tree.predecessor(15));
        assertEquals(5, tree.predecessor(10));
        assertNull(tree.predecessor(5)); // no predecessor for min
    }

    @Test
    void testSuccessorPredecessorMissing() {
        tree.insert(1, "one");
        tree.insert(3, "three");
        // Key 2 doesn't exist
        assertNull(tree.successor(2));
        assertNull(tree.predecessor(2));
    }

    @Test
    void testUpdateValue() {
        tree.insert(10, "original");
        assertEquals("original", tree.search(10));
        assertEquals(1, tree.size());

        // Inserting same key should update the value
        tree.insert(10, "updated");
        assertEquals("updated", tree.search(10));
        assertEquals(1, tree.size()); // size should not increase
    }

    @Test
    void testRangeQuery() {
        for (int i = 1; i <= 20; i++) {
            tree.insert(i, "v" + i);
        }

        List<String> results = new java.util.ArrayList<>();
        tree.rangeQuery(5, 10, results);

        assertEquals(6, results.size());
        // Results should contain v5, v6, v7, v8, v9, v10
        for (int i = 5; i <= 10; i++) {
            assertTrue(results.contains("v" + i), "Should contain v" + i);
        }
    }

    @Test
    void testRangeQueryEdgeCases() {
        tree.insert(1, "one");
        tree.insert(3, "three");
        tree.insert(5, "five");

        // Range that exactly matches single element
        List<String> results = new java.util.ArrayList<>();
        tree.rangeQuery(3, 3, results);
        assertEquals(1, results.size());

        // Range with no matches
        results.clear();
        tree.rangeQuery(10, 20, results);
        assertTrue(results.isEmpty());

        // Range covering all elements
        results.clear();
        tree.rangeQuery(1, 5, results);
        assertEquals(3, results.size());
    }

    @Test
    void testDeleteNonExistent() {
        tree.insert(1, "one");
        tree.insert(2, "two");

        assertFalse(tree.delete(99));
        assertEquals(2, tree.size());
    }

    @Test
    void testNullKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> tree.insert(null, "value"));
    }

    @Test
    void testValidAfterOperations() {
        for (int i = 1; i <= 50; i++) {
            tree.insert(i, "v" + i);
        }
        assertTrue(TreeValidator.isValid(tree));

        for (int i = 1; i <= 25; i++) {
            tree.delete(i);
        }
        assertTrue(TreeValidator.isValid(tree));
    }
}
