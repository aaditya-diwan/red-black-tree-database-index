package com.rbtree.benchmarks;

import com.rbtree.core.RedBlackTree;
import com.rbtree.utils.DataGenerator;

import java.util.List;

/**
 * Times individual Red-Black Tree operations with configurable warmup and measurement runs.
 *
 * Provides benchmarkInsert, benchmarkSearch, and benchmarkDelete methods
 * that return average nanoseconds per operation.
 */
public class OperationBenchmark {

    private OperationBenchmark() {
        // Utility class
    }

    /**
     * Benchmarks the insert operation on a RedBlackTree of the given size.
     *
     * @param size        the number of elements to insert per run
     * @param warmupRuns  number of warmup runs (discarded)
     * @param measureRuns number of measurement runs (averaged)
     * @return average nanoseconds per single insert operation
     */
    public static double benchmarkInsert(int size, int warmupRuns, int measureRuns) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);

        // Warmup
        for (int w = 0; w < warmupRuns; w++) {
            RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
            for (int key : data) {
                tree.insert(key, key);
            }
        }

        // Measure
        long totalNs = 0;
        for (int m = 0; m < measureRuns; m++) {
            RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
            long start = System.nanoTime();
            for (int key : data) {
                tree.insert(key, key);
            }
            totalNs += System.nanoTime() - start;
        }

        return (double) totalNs / (measureRuns * size);
    }

    /**
     * Benchmarks the search operation on a pre-filled RedBlackTree.
     *
     * @param size        the number of elements in the tree
     * @param warmupRuns  number of warmup runs
     * @param measureRuns number of measurement runs
     * @return average nanoseconds per single search operation
     */
    public static double benchmarkSearch(int size, int warmupRuns, int measureRuns) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);

        // Pre-fill tree
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        for (int key : data) {
            tree.insert(key, key);
        }

        // Warmup
        for (int w = 0; w < warmupRuns; w++) {
            for (int key : data) {
                tree.search(key);
            }
        }

        // Measure
        long totalNs = 0;
        for (int m = 0; m < measureRuns; m++) {
            long start = System.nanoTime();
            for (int key : data) {
                tree.search(key);
            }
            totalNs += System.nanoTime() - start;
        }

        return (double) totalNs / (measureRuns * size);
    }

    /**
     * Benchmarks the delete operation on a pre-filled RedBlackTree.
     *
     * @param size        the number of elements to delete
     * @param warmupRuns  number of warmup runs
     * @param measureRuns number of measurement runs
     * @return average nanoseconds per single delete operation
     */
    public static double benchmarkDelete(int size, int warmupRuns, int measureRuns) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);

        // Warmup
        for (int w = 0; w < warmupRuns; w++) {
            RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
            for (int key : data) {
                tree.insert(key, key);
            }
            for (int key : data) {
                tree.delete(key);
            }
        }

        // Measure
        long totalNs = 0;
        for (int m = 0; m < measureRuns; m++) {
            // Re-fill tree for each measurement run
            RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
            for (int key : data) {
                tree.insert(key, key);
            }
            long start = System.nanoTime();
            for (int key : data) {
                tree.delete(key);
            }
            totalNs += System.nanoTime() - start;
        }

        return (double) totalNs / (measureRuns * size);
    }

    /**
     * Runs a mixed workload benchmark: alternating insert and search operations.
     *
     * @param size        the dataset size
     * @param warmupRuns  number of warmup runs
     * @param measureRuns number of measurement runs
     * @return average nanoseconds per operation (mixed insert+search)
     */
    public static double benchmarkMixed(int size, int warmupRuns, int measureRuns) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);

        // Warmup
        for (int w = 0; w < warmupRuns; w++) {
            runMixedWorkload(data);
        }

        // Measure
        long totalNs = 0;
        for (int m = 0; m < measureRuns; m++) {
            long start = System.nanoTime();
            runMixedWorkload(data);
            totalNs += System.nanoTime() - start;
        }

        return (double) totalNs / (measureRuns * size * 2); // *2 for insert + search
    }

    /**
     * Runs one iteration of the mixed workload.
     */
    private static void runMixedWorkload(List<Integer> data) {
        RedBlackTree<Integer, Integer> tree = new RedBlackTree<>();
        int half = data.size() / 2;
        for (int i = 0; i < data.size(); i++) {
            tree.insert(data.get(i), data.get(i));
            if (i >= half) {
                tree.search(data.get(i - half));
            }
        }
    }

    /**
     * Prints a benchmark report for the given size.
     *
     * @param size the dataset size to benchmark
     */
    public static void printReport(int size) {
        System.out.printf("%nBenchmark Report for size = %,d:%n", size);
        System.out.println("-".repeat(50));

        int warmup = 3;
        int measure = 5;

        double insertNs = benchmarkInsert(size, warmup, measure);
        double searchNs = benchmarkSearch(size, warmup, measure);
        double deleteNs = benchmarkDelete(size, warmup, measure);

        System.out.printf("  Insert: %.2f ns/op%n", insertNs);
        System.out.printf("  Search: %.2f ns/op%n", searchNs);
        System.out.printf("  Delete: %.2f ns/op%n", deleteNs);
        System.out.printf("  Average: %.2f ns/op%n", (insertNs + searchNs + deleteNs) / 3);
    }
}
