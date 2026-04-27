package com.rbtree.benchmarks;

import com.rbtree.utils.DataGenerator;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main benchmark runner for the Red-Black Tree Database Index project.
 *
 * Runs comprehensive benchmarks comparing RedBlackTree against AVLTree, SimpleBST,
 * and Java's TreeMap across various dataset sizes. Results are exported to CSV files
 * in the results/benchmarks/ directory.
 *
 * Run via: mvn exec:java -Dexec.mainClass="com.rbtree.benchmarks.BenchmarkRunner"
 * Or: mvn exec:java (configured in pom.xml to run DatabaseDemo; change mainClass for benchmarks)
 */
public class BenchmarkRunner {

    private static final int[] BENCHMARK_SIZES = {1_000, 10_000, 100_000, 500_000};
    private static final String RESULTS_DIR = "results/benchmarks/";

    /**
     * Entry point for running all benchmarks.
     *
     * @param args command-line arguments (ignored)
     */
    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("RED-BLACK TREE BENCHMARK SUITE");
        System.out.println("=".repeat(70));

        // Ensure output directory exists
        ensureResultsDir();

        try {
            runInsertionBenchmark();
            runSearchBenchmark();
            runDeletionBenchmark();
            runMemoryBenchmark();
            runComparisonBenchmark();

            System.out.println("\n" + "=".repeat(70));
            System.out.println("All benchmarks complete. Results in: " + RESULTS_DIR);
            System.out.println("=".repeat(70));
        } catch (Exception e) {
            System.err.println("Benchmark failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Benchmarks insertion performance at multiple dataset sizes.
     */
    public static void runInsertionBenchmark() throws IOException {
        System.out.println("\n--- INSERTION BENCHMARK ---");
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        for (int size : BENCHMARK_SIZES) {
            System.out.printf("  Testing insert at size %,d... ", size);
            double nsPerOp = OperationBenchmark.benchmarkInsert(size, 3, 5);
            System.out.printf("%.2f ns/op%n", nsPerOp);

            results.add(new ResultsExporter.BenchmarkResult(
                    "RedBlackTree", "insert", size, nsPerOp, 0));
        }

        ResultsExporter.exportToCSV(RESULTS_DIR + "insertion_benchmark.csv", results);
        ResultsExporter.printTable(results, "INSERTION BENCHMARK RESULTS");
    }

    /**
     * Benchmarks search performance at multiple dataset sizes.
     */
    public static void runSearchBenchmark() throws IOException {
        System.out.println("\n--- SEARCH BENCHMARK ---");
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        for (int size : BENCHMARK_SIZES) {
            System.out.printf("  Testing search at size %,d... ", size);
            double nsPerOp = OperationBenchmark.benchmarkSearch(size, 3, 5);
            System.out.printf("%.2f ns/op%n", nsPerOp);

            results.add(new ResultsExporter.BenchmarkResult(
                    "RedBlackTree", "search", size, nsPerOp, 0));
        }

        ResultsExporter.exportToCSV(RESULTS_DIR + "search_benchmark.csv", results);
        ResultsExporter.printTable(results, "SEARCH BENCHMARK RESULTS");
    }

    /**
     * Benchmarks deletion performance at multiple dataset sizes.
     */
    public static void runDeletionBenchmark() throws IOException {
        System.out.println("\n--- DELETION BENCHMARK ---");
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        for (int size : BENCHMARK_SIZES) {
            System.out.printf("  Testing delete at size %,d... ", size);
            double nsPerOp = OperationBenchmark.benchmarkDelete(size, 3, 5);
            System.out.printf("%.2f ns/op%n", nsPerOp);

            results.add(new ResultsExporter.BenchmarkResult(
                    "RedBlackTree", "delete", size, nsPerOp, 0));
        }

        ResultsExporter.exportToCSV(RESULTS_DIR + "deletion_benchmark.csv", results);
        ResultsExporter.printTable(results, "DELETION BENCHMARK RESULTS");
    }

    /**
     * Benchmarks memory usage at multiple dataset sizes.
     */
    public static void runMemoryBenchmark() throws IOException {
        System.out.println("\n--- MEMORY BENCHMARK ---");
        List<ResultsExporter.BenchmarkResult> results = new ArrayList<>();

        int[] memorySizes = {1_000, 10_000, 100_000};

        for (int size : memorySizes) {
            System.out.printf("  Measuring memory at size %,d...%n", size);

            long rbMem = MemoryBenchmark.measureRBTreeMemory(size);
            long avlMem = MemoryBenchmark.measureAVLTreeMemory(size);
            long bstMem = MemoryBenchmark.measureBSTMemory(size);
            long tmMem = MemoryBenchmark.measureTreeMapMemory(size);

            results.add(new ResultsExporter.BenchmarkResult(
                    "RedBlackTree", "memory", size, 0, MemoryBenchmark.bytesToMB(rbMem)));
            results.add(new ResultsExporter.BenchmarkResult(
                    "AVLTree", "memory", size, 0, MemoryBenchmark.bytesToMB(avlMem)));
            results.add(new ResultsExporter.BenchmarkResult(
                    "SimpleBST", "memory", size, 0, MemoryBenchmark.bytesToMB(bstMem)));
            results.add(new ResultsExporter.BenchmarkResult(
                    "TreeMap", "memory", size, 0, MemoryBenchmark.bytesToMB(tmMem)));
        }

        ResultsExporter.exportToCSV(RESULTS_DIR + "memory_benchmark.csv", results);
        ResultsExporter.printTable(results, "MEMORY BENCHMARK RESULTS");
    }

    /**
     * Runs a comprehensive comparison of all data structures.
     */
    public static void runComparisonBenchmark() throws IOException {
        System.out.println("\n--- FULL COMPARISON BENCHMARK ---");
        List<ResultsExporter.BenchmarkResult> allResults = new ArrayList<>();

        int[] compSizes = {1_000, 10_000, 100_000};

        for (int size : compSizes) {
            System.out.printf("  Comparing at size %,d...%n", size);

            allResults.addAll(TreeComparison.compareInsertion(size));
            allResults.addAll(TreeComparison.compareSearch(size));
            allResults.addAll(TreeComparison.compareDeletion(size));
        }

        ResultsExporter.exportToCSVWithSummary(
                RESULTS_DIR + "comparison_benchmark.csv",
                allResults,
                "Red-Black Tree vs AVL Tree vs BST vs TreeMap Comparison");
        ResultsExporter.printTable(allResults, "FULL COMPARISON BENCHMARK RESULTS");

        // Print compact comparison table
        for (int size : compSizes) {
            TreeComparison.printComparison(size);
        }
    }

    /**
     * Creates the results/benchmarks/ directory if it doesn't exist.
     */
    private static void ensureResultsDir() {
        File dir = new File(RESULTS_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("Created results directory: " + RESULTS_DIR);
            } else {
                System.err.println("Warning: Could not create results directory: " + RESULTS_DIR);
            }
        }
    }
}
