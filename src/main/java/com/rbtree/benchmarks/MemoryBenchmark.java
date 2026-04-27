package com.rbtree.benchmarks;

import com.rbtree.comparison.AVLTree;
import com.rbtree.comparison.SimpleBST;
import com.rbtree.core.RedBlackTree;

import java.util.TreeMap;

/**
 * Measures memory usage of different data structures at various sizes.
 *
 * Uses Runtime.getRuntime() to measure heap consumption before and after
 * inserting n elements. Note: JVM GC behavior can make these measurements
 * approximate; multiple GC calls are made to increase accuracy.
 */
public class MemoryBenchmark {

    private MemoryBenchmark() {
        // Utility class
    }

    /**
     * Measures the approximate memory used by inserting n elements into
     * a RedBlackTree.
     *
     * @param size the number of elements to insert
     * @return approximate bytes used
     */
    public static long measureRBTreeMemory(int size) {
        System.gc();
        System.gc();
        long before = getUsedMemory();

        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        for (int i = 0; i < size; i++) {
            tree.insert(i, i);
        }

        System.gc();
        long after = getUsedMemory();
        long delta = after - before;

        // Keep reference alive to prevent GC during measurement
        if (tree.size() > 0) {
            // referenced
        }

        return Math.max(0, delta);
    }

    /**
     * Measures the approximate memory used by inserting n elements into
     * an AVLTree.
     *
     * @param size the number of elements to insert
     * @return approximate bytes used
     */
    public static long measureAVLTreeMemory(int size) {
        System.gc();
        System.gc();
        long before = getUsedMemory();

        AVLTree<Integer, Integer> tree = new AVLTree<>();
        for (int i = 0; i < size; i++) {
            tree.insert(i, i);
        }

        System.gc();
        long after = getUsedMemory();
        long delta = after - before;

        if (tree.size() > 0) {
            // referenced
        }

        return Math.max(0, delta);
    }

    /**
     * Measures the approximate memory used by inserting n elements into
     * a SimpleBST.
     *
     * @param size the number of elements to insert
     * @return approximate bytes used
     */
    public static long measureBSTMemory(int size) {
        System.gc();
        System.gc();
        long before = getUsedMemory();

        SimpleBST<Integer, Integer> tree = new SimpleBST<>();
        for (int i = 0; i < size; i++) {
            tree.insert(i, i);
        }

        System.gc();
        long after = getUsedMemory();
        long delta = after - before;

        if (tree.size() > 0) {
            // referenced
        }

        return Math.max(0, delta);
    }

    /**
     * Measures the approximate memory used by inserting n elements into
     * Java's built-in TreeMap (Red-Black Tree backed).
     *
     * @param size the number of elements to insert
     * @return approximate bytes used
     */
    public static long measureTreeMapMemory(int size) {
        System.gc();
        System.gc();
        long before = getUsedMemory();

        TreeMap<Integer, Integer> map = new TreeMap<>();
        for (int i = 0; i < size; i++) {
            map.put(i, i);
        }

        System.gc();
        long after = getUsedMemory();
        long delta = after - before;

        if (!map.isEmpty()) {
            // referenced
        }

        return Math.max(0, delta);
    }

    /**
     * Measures memory for all four structures at the given size and prints comparison.
     *
     * @param size the dataset size
     */
    public static void compareMemoryUsage(int size) {
        System.out.println("\nMemory comparison for size = " + size + ":");
        System.out.println("-".repeat(50));

        long rbMem = measureRBTreeMemory(size);
        long avlMem = measureAVLTreeMemory(size);
        long bstMem = measureBSTMemory(size);
        long tmMem = measureTreeMapMemory(size);

        System.out.printf("  RedBlackTree:  %8.2f KB  (~%.1f bytes/node)%n",
                rbMem / 1024.0, (double) rbMem / size);
        System.out.printf("  AVLTree:       %8.2f KB  (~%.1f bytes/node)%n",
                avlMem / 1024.0, (double) avlMem / size);
        System.out.printf("  SimpleBST:     %8.2f KB  (~%.1f bytes/node)%n",
                bstMem / 1024.0, (double) bstMem / size);
        System.out.printf("  TreeMap:       %8.2f KB  (~%.1f bytes/node)%n",
                tmMem / 1024.0, (double) tmMem / size);
    }

    /**
     * Returns the currently used heap memory in bytes.
     */
    public static long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    /**
     * Converts bytes to megabytes.
     */
    public static double bytesToMB(long bytes) {
        return bytes / (1024.0 * 1024.0);
    }
}
