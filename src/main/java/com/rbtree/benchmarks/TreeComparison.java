package com.rbtree.benchmarks;

import com.rbtree.comparison.AVLTree;
import com.rbtree.comparison.SimpleBST;
import com.rbtree.core.RedBlackTree;
import com.rbtree.utils.DataGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * Compares Red-Black Tree performance against AVL Tree, Simple BST, and Java TreeMap.
 *
 * Each comparison method runs the specified operation on all four data structures
 * with identical data and returns timing results.
 */
public class TreeComparison {

    private static final int WARMUP_RUNS = 3;
    private static final int MEASURE_RUNS = 5;

    private TreeComparison() {
        // Utility class
    }

    /**
     * Compares insertion performance for all four data structures.
     *
     * @param size the number of elements to insert
     * @return list of BenchmarkResults for the insert operation
     */
    public static List<ResultsExporter.BenchmarkResult> compareInsertion(int size) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        // RedBlackTree
        double rbTime = benchmarkStructureInsert("RedBlackTree", data,
                () -> {
                    RedBlackTree<Integer, Integer> t = new RedBlackTree<>();
                    data.forEach(k -> t.insert(k, k));
                });
        results.add(new ResultsExporter.BenchmarkResult("RedBlackTree", "insert", size, rbTime,
                MemoryBenchmark.bytesToMB(MemoryBenchmark.measureRBTreeMemory(size))));

        // AVLTree
        double avlTime = benchmarkStructureInsert("AVLTree", data,
                () -> {
                    AVLTree<Integer, Integer> t = new AVLTree<>();
                    data.forEach(k -> t.insert(k, k));
                });
        results.add(new ResultsExporter.BenchmarkResult("AVLTree", "insert", size, avlTime,
                MemoryBenchmark.bytesToMB(MemoryBenchmark.measureAVLTreeMemory(size))));

        // SimpleBST
        double bstTime = benchmarkStructureInsert("SimpleBST", data,
                () -> {
                    SimpleBST<Integer, Integer> t = new SimpleBST<>();
                    data.forEach(k -> t.insert(k, k));
                });
        results.add(new ResultsExporter.BenchmarkResult("SimpleBST", "insert", size, bstTime,
                MemoryBenchmark.bytesToMB(MemoryBenchmark.measureBSTMemory(size))));

        // Java TreeMap
        double tmTime = benchmarkStructureInsert("TreeMap", data,
                () -> {
                    TreeMap<Integer, Integer> t = new TreeMap<>();
                    data.forEach(k -> t.put(k, k));
                });
        results.add(new ResultsExporter.BenchmarkResult("TreeMap", "insert", size, tmTime,
                MemoryBenchmark.bytesToMB(MemoryBenchmark.measureTreeMapMemory(size))));

        return results;
    }

    /**
     * Compares search performance for all four data structures.
     *
     * @param size the number of elements in the pre-filled structures
     * @return list of BenchmarkResults for the search operation
     */
    public static List<ResultsExporter.BenchmarkResult> compareSearch(int size) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        // Pre-fill all structures
        RedBlackTree<Integer, Integer> rb = new RedBlackTree<>();
        AVLTree<Integer, Integer> avl = new AVLTree<>();
        SimpleBST<Integer, Integer> bst = new SimpleBST<>();
        TreeMap<Integer, Integer> tm = new TreeMap<>();

        for (int key : data) {
            rb.insert(key, key);
            avl.insert(key, key);
            bst.insert(key, key);
            tm.put(key, key);
        }

        // Benchmark searches
        double rbTime = benchmarkOp("RedBlackTree", () -> data.forEach(rb::search));
        results.add(new ResultsExporter.BenchmarkResult("RedBlackTree", "search", size, rbTime, 0));

        double avlTime = benchmarkOp("AVLTree", () -> data.forEach(avl::search));
        results.add(new ResultsExporter.BenchmarkResult("AVLTree", "search", size, avlTime, 0));

        double bstTime = benchmarkOp("SimpleBST", () -> data.forEach(bst::search));
        results.add(new ResultsExporter.BenchmarkResult("SimpleBST", "search", size, bstTime, 0));

        double tmTime = benchmarkOp("TreeMap", () -> data.forEach(tm::get));
        results.add(new ResultsExporter.BenchmarkResult("TreeMap", "search", size, tmTime, 0));

        return results;
    }

    /**
     * Compares deletion performance for all four data structures.
     *
     * @param size the number of elements to delete
     * @return list of BenchmarkResults for the delete operation
     */
    public static List<ResultsExporter.BenchmarkResult> compareDeletion(int size) {
        List<Integer> data = DataGenerator.generateRandom(size, 42L);
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        double rbTime = benchmarkStructureInsert("RedBlackTree", data,
                () -> {
                    RedBlackTree<Integer, Integer> t = new RedBlackTree<>();
                    data.forEach(k -> t.insert(k, k));
                    data.forEach(t::delete);
                });
        results.add(new ResultsExporter.BenchmarkResult("RedBlackTree", "delete", size, rbTime, 0));

        double avlTime = benchmarkStructureInsert("AVLTree", data,
                () -> {
                    AVLTree<Integer, Integer> t = new AVLTree<>();
                    data.forEach(k -> t.insert(k, k));
                    data.forEach(t::delete);
                });
        results.add(new ResultsExporter.BenchmarkResult("AVLTree", "delete", size, avlTime, 0));

        double bstTime = benchmarkStructureInsert("SimpleBST", data,
                () -> {
                    SimpleBST<Integer, Integer> t = new SimpleBST<>();
                    data.forEach(k -> t.insert(k, k));
                    data.forEach(t::delete);
                });
        results.add(new ResultsExporter.BenchmarkResult("SimpleBST", "delete", size, bstTime, 0));

        double tmTime = benchmarkStructureInsert("TreeMap", data,
                () -> {
                    TreeMap<Integer, Integer> t = new TreeMap<>();
                    data.forEach(k -> t.put(k, k));
                    data.forEach(t::remove);
                });
        results.add(new ResultsExporter.BenchmarkResult("TreeMap", "delete", size, tmTime, 0));

        return results;
    }

    /**
     * Prints a comparison table for all operations at the given size.
     *
     * @param size the dataset size to compare
     */
    public static void printComparison(int size) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("COMPARISON: size = " + String.format("%,d", size));
        System.out.println("=".repeat(70));

        List<ResultsExporter.BenchmarkResult> insertResults = compareInsertion(size);
        List<ResultsExporter.BenchmarkResult> searchResults = compareSearch(size);
        List<ResultsExporter.BenchmarkResult> deleteResults = compareDeletion(size);

        System.out.printf("%-20s %15s %15s %15s%n", "Structure", "Insert (ns/op)", "Search (ns/op)", "Delete (ns/op)");
        System.out.println("-".repeat(70));

        String[] structures = {"RedBlackTree", "AVLTree", "SimpleBST", "TreeMap"};
        for (String struct : structures) {
            double ins = findTime(insertResults, struct);
            double srch = findTime(searchResults, struct);
            double del = findTime(deleteResults, struct);
            System.out.printf("%-20s %15.2f %15.2f %15.2f%n", struct, ins, srch, del);
        }
        System.out.println("=".repeat(70));
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static double benchmarkStructureInsert(String name, List<Integer> data, Runnable op) {
        // Warmup
        for (int w = 0; w < WARMUP_RUNS; w++) op.run();

        // Measure
        long total = 0;
        for (int m = 0; m < MEASURE_RUNS; m++) {
            long start = System.nanoTime();
            op.run();
            total += System.nanoTime() - start;
        }
        return (double) total / (MEASURE_RUNS * data.size());
    }

    private static double benchmarkOp(String name, Runnable op) {
        // Warmup
        for (int w = 0; w < WARMUP_RUNS; w++) op.run();

        // Measure
        long total = 0;
        for (int m = 0; m < MEASURE_RUNS; m++) {
            long start = System.nanoTime();
            op.run();
            total += System.nanoTime() - start;
        }
        return (double) total / MEASURE_RUNS;
    }

    private static double findTime(List<ResultsExporter.BenchmarkResult> results, String structure) {
        return results.stream()
                .filter(r -> r.dataStructure.equals(structure))
                .findFirst()
                .map(r -> r.timeNs)
                .orElse(0.0);
    }
}
