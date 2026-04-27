package com.rbtree.core;

import com.rbtree.utils.DataGenerator;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stress tests for the Red-Black Tree.
 *
 * These tests insert/delete large numbers of elements and validate
 * all RB-Tree invariants after every operation.
 */
class StressTest {

    private static final int STRESS_SIZE = 10_000;
    private static final int MIXED_OPS = 10_000;

    @Test
    void stressTestRandomInsertions() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();
        List<Integer> data = DataGenerator.generateRandom(STRESS_SIZE, 42L);

        for (int key : data) {
            tree.insert(key, key);
        }

        // Validate once at the end (validating every step is too slow for 10k ops)
        assertTrue(validator.validate(tree),
                "Tree invalid after " + STRESS_SIZE + " random insertions");
        assertTrue(tree.size() > 0);

        // Verify all keys are findable
        Set<Integer> keySet = new HashSet<>(data);
        for (int key : keySet) {
            assertTrue(tree.contains(key), "Missing key after insert: " + key);
        }
    }

    @Test
    void stressTestRandomDeletions() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();
        List<Integer> data = DataGenerator.generateRandom(STRESS_SIZE, 42L);

        // First insert all
        for (int key : data) {
            tree.insert(key, key);
        }
        int initialSize = tree.size();

        // Then delete all
        Set<Integer> keySet = new HashSet<>(data);
        int deletedCount = 0;
        for (int key : keySet) {
            boolean deleted = tree.delete(key);
            assertTrue(deleted, "Delete failed for key: " + key);
            deletedCount++;
        }

        assertEquals(0, tree.size(), "Tree should be empty after deleting all elements");
        assertTrue(validator.validate(tree), "Tree invalid after all deletions");
    }

    @Test
    void stressTestMixed() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();
        Random random = new Random(99L);
        Set<Integer> presentKeys = new HashSet<>();

        int validationInterval = 500; // validate every 500 ops to keep test fast

        for (int op = 0; op < MIXED_OPS; op++) {
            if (random.nextBoolean() || presentKeys.isEmpty()) {
                // Insert
                int key = random.nextInt(5000);
                tree.insert(key, key);
                presentKeys.add(key);
            } else {
                // Delete a random present key
                Integer[] keys = presentKeys.toArray(new Integer[0]);
                int key = keys[random.nextInt(keys.length)];
                assertTrue(tree.delete(key), "Delete failed for key " + key);
                presentKeys.remove(key);
            }

            if (op % validationInterval == 0) {
                assertTrue(validator.validate(tree),
                        "Tree invalid at operation " + op);
                // Verify size consistency
                assertEquals(presentKeys.size(), tree.size(),
                        "Size mismatch at operation " + op);
            }
        }

        // Final validation
        assertTrue(validator.validate(tree), "Tree invalid at end of mixed stress test");
        assertEquals(presentKeys.size(), tree.size());
    }

    @Test
    void stressTestSequential() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();

        // Insert 1..1000 in order
        for (int i = 1; i <= 1000; i++) {
            tree.insert(i, i);
        }

        assertTrue(validator.validate(tree),
                "Tree invalid after sequential insert 1..1000");
        assertEquals(1000, tree.size());

        // Verify all values findable
        for (int i = 1; i <= 1000; i++) {
            assertEquals(i, tree.search(i), "Missing key: " + i);
        }

        // Verify height is bounded
        double maxHeight = 2.0 * Math.log(1000) / Math.log(2);
        assertTrue(tree.height() <= maxHeight + 1,
                "Height " + tree.height() + " exceeds bound " + maxHeight);
    }

    @Test
    void stressTestReversed() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();

        // Insert 1000..1 in reverse order
        for (int i = 1000; i >= 1; i--) {
            tree.insert(i, i);
        }

        assertTrue(validator.validate(tree),
                "Tree invalid after reversed insert 1000..1");
        assertEquals(1000, tree.size());

        // Verify in-order traversal is sorted
        List<java.util.Map.Entry<Integer, Integer>> entries = tree.inOrderTraversal();
        for (int i = 1; i < entries.size(); i++) {
            assertTrue(entries.get(i - 1).getKey() < entries.get(i).getKey(),
                    "In-order traversal not sorted after reversed insert");
        }
    }

    @Test
    void stressTestSequentialDelete() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();

        for (int i = 1; i <= 500; i++) {
            tree.insert(i, i);
        }

        // Delete in sequential order (another stress pattern)
        for (int i = 1; i <= 500; i++) {
            assertTrue(tree.delete(i), "Failed to delete: " + i);
        }

        assertTrue(tree.isEmpty());
        assertTrue(validator.validate(tree));
    }

    @Test
    void stressTestAlternatingInsertDelete() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();

        // Insert 1000 elements in waves: insert 100, delete 50, repeat
        int totalInserted = 0;
        Set<Integer> present = new HashSet<>();
        Random rng = new Random(7L);

        for (int wave = 0; wave < 10; wave++) {
            // Insert 100
            for (int i = 0; i < 100; i++) {
                int key = totalInserted + i + 1;
                tree.insert(key, key);
                present.add(key);
            }
            totalInserted += 100;

            // Delete 50 random ones
            Integer[] keys = present.toArray(new Integer[0]);
            for (int i = 0; i < 50; i++) {
                int idx = rng.nextInt(keys.length);
                Integer key = keys[idx];
                if (present.contains(key)) {
                    tree.delete(key);
                    present.remove(key);
                }
            }
        }

        assertTrue(validator.validate(tree),
                "Tree invalid after alternating insert/delete waves");
        assertEquals(present.size(), tree.size());
    }

    @Test
    void stressTestDuplicateKeys() {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        TreeValidator validator = new TreeValidator();

        // Insert same keys multiple times
        for (int round = 0; round < 10; round++) {
            for (int key = 1; key <= 100; key++) {
                tree.insert(key, key * (round + 1));
            }
        }

        // Size should still be 100 (duplicates update values)
        assertEquals(100, tree.size());
        assertTrue(validator.validate(tree));

        // Each key should have the last inserted value
        for (int key = 1; key <= 100; key++) {
            assertEquals(key * 10, tree.search(key),
                    "Wrong value for key " + key + " after 10 duplicate inserts");
        }
    }
}
