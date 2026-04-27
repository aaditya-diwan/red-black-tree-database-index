package com.rbtree;

import com.rbtree.core.RedBlackTree;
import com.rbtree.core.TreeValidator;
import com.rbtree.database.QueryEngine;
import com.rbtree.database.QueryResult;
import com.rbtree.database.Record;
import com.rbtree.database.SimpleDatabase;
import com.rbtree.utils.DataGenerator;
import com.rbtree.utils.PerformanceTimer;
import com.rbtree.utils.TreePrinter;

import java.util.List;

/**
 * Main demonstration program for the Red-Black Tree Database Index project.
 *
 * Demonstrates:
 *   1. Core Red-Black Tree operations
 *   2. Inserting 10,000 employee records with timing
 *   3. Single record lookup
 *   4. Range queries
 *   5. SQL-like query engine
 *   6. Update and delete operations
 *   7. Tree invariant validation
 *
 * Run via: mvn exec:java
 */
public class DatabaseDemo {

    public static void main(String[] args) {
        printBanner();

        demoCoreRBTree();
        demoDatabase();
        demoQueryEngine();
        demoLargeDataset();

        System.out.println("\n" + "=".repeat(65));
        System.out.println("Demo complete. All operations executed successfully.");
        System.out.println("=".repeat(65));
    }

    // -------------------------------------------------------------------------
    // Demo 1: Core Red-Black Tree Operations
    // -------------------------------------------------------------------------

    private static void demoCoreRBTree() {
        section("1. CORE RED-BLACK TREE OPERATIONS");

        RedBlackTree<Integer, String> tree = new RedBlackTree<>();

        // Insert some values
        int[] keys = {10, 20, 5, 15, 30, 3, 7, 25, 35, 1};
        System.out.print("  Inserting keys: ");
        for (int k : keys) {
            tree.insert(k, "value-" + k);
            System.out.print(k + " ");
        }
        System.out.println();

        System.out.println("  Tree size: " + tree.size());
        System.out.println("  Tree height: " + tree.height());
        System.out.println("  Min key: " + tree.getMin());
        System.out.println("  Max key: " + tree.getMax());

        // Search
        System.out.println("  Search for 15: " + tree.search(15));
        System.out.println("  Search for 99: " + tree.search(99));
        System.out.println("  Contains 20: " + tree.contains(20));

        // Successor / Predecessor
        System.out.println("  Successor of 10: " + tree.successor(10));
        System.out.println("  Predecessor of 15: " + tree.predecessor(15));

        // Range query
        List<String> rangeResults = new java.util.ArrayList<>();
        tree.rangeQuery(5, 20, rangeResults);
        System.out.println("  Range query [5, 20]: " + rangeResults);

        // In-order traversal
        System.out.print("  In-order keys: ");
        tree.inOrderTraversal().forEach(e -> System.out.print(e.getKey() + " "));
        System.out.println();

        // Validate
        TreeValidator validator = new TreeValidator();
        boolean valid = validator.validate(tree);
        System.out.println("  Tree valid (all 5 RB invariants): " + valid);

        // Print tree structure
        System.out.println("\n  Tree structure:");
        System.out.print("  ");
        TreePrinter.print(tree);

        // Delete a node
        System.out.println("  Deleting key 10...");
        tree.delete(10);
        System.out.println("  Size after deletion: " + tree.size());
        System.out.println("  Tree valid after deletion: " + TreeValidator.isValid(tree));
    }

    // -------------------------------------------------------------------------
    // Demo 2: SimpleDatabase Operations
    // -------------------------------------------------------------------------

    private static void demoDatabase() {
        section("2. SIMPLE DATABASE OPERATIONS");

        SimpleDatabase db = new SimpleDatabase();

        // Insert some employees
        System.out.println("  Inserting employee records...");
        db.insert(1, "Alice Smith", 30, "Engineering");
        db.insert(2, "Bob Johnson", 35, "Sales");
        db.insert(3, "Charlie Brown", 28, "Marketing");
        db.insert(4, "Diana Prince", 42, "HR");
        db.insert(5, "Eve Davis", 31, "Engineering");
        db.insert(6, "Frank Miller", 29, "Finance");
        db.insert(7, "Grace Lee", 38, "Engineering");
        db.insert(8, "Henry Wang", 45, "Operations");

        System.out.println("  Database size: " + db.size());

        // Select by id
        Record r = db.select(3);
        System.out.println("  Select id=3: " + r);

        // Range query
        List<Record> rangeRecords = db.selectRange(2, 5);
        System.out.println("  Range query [2, 5]: " + rangeRecords.size() + " records");
        rangeRecords.forEach(rec -> System.out.println("    " + rec));

        // Select by department
        List<Record> engineers = db.selectByDepartment("Engineering");
        System.out.println("  Engineering department (" + engineers.size() + " employees):");
        engineers.forEach(rec -> System.out.println("    " + rec));

        // Update
        System.out.println("  Updating id=2 (Bob -> Robert, age 36)...");
        db.update(2, "Robert Johnson", 36, "Sales");
        System.out.println("  After update: " + db.select(2));

        // Delete
        System.out.println("  Deleting id=4 (Diana)...");
        boolean deleted = db.delete(4);
        System.out.println("  Delete successful: " + deleted);
        System.out.println("  Size after delete: " + db.size());
        System.out.println("  Select deleted id=4: " + db.select(4));

        // Duplicate insert
        System.out.print("  Attempting duplicate insert (id=1)... ");
        try {
            db.insert(1, "Duplicate", 25, "Test");
            System.out.println("ERROR: should have thrown exception");
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly threw: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Demo 3: Query Engine
    // -------------------------------------------------------------------------

    private static void demoQueryEngine() {
        section("3. SQL-LIKE QUERY ENGINE");

        QueryEngine engine = new QueryEngine();

        // INSERT
        executeQuery(engine, "INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        executeQuery(engine, "INSERT INTO employees VALUES (2, Bob, 25, Sales)");
        executeQuery(engine, "INSERT INTO employees VALUES (3, Charlie, 35, Marketing)");
        executeQuery(engine, "INSERT INTO employees VALUES (4, Diana, 28, Engineering)");
        executeQuery(engine, "INSERT INTO employees VALUES (5, Eve, 40, HR)");

        // SELECT by id
        executeQuery(engine, "SELECT * FROM employees WHERE id = 3");

        // SELECT range
        executeQuery(engine, "SELECT * FROM employees WHERE id BETWEEN 1 AND 4");

        // UPDATE
        executeQuery(engine, "UPDATE employees SET name=Robert, age=26, dept=Sales WHERE id = 2");
        executeQuery(engine, "SELECT * FROM employees WHERE id = 2");

        // DELETE
        executeQuery(engine, "DELETE FROM employees WHERE id = 5");
        executeQuery(engine, "SELECT * FROM employees WHERE id = 5");

        // Invalid query
        executeQuery(engine, "INVALID QUERY HERE");
    }

    // -------------------------------------------------------------------------
    // Demo 4: Large Dataset with Timing
    // -------------------------------------------------------------------------

    private static void demoLargeDataset() {
        section("4. LARGE DATASET PERFORMANCE (10,000 records)");

        SimpleDatabase db = new SimpleDatabase();
        int n = 10_000;

        // Insert 10,000 records with timing
        List<int[]> employees = DataGenerator.generateEmployeeData(n);

        System.out.printf("  Inserting %,d employee records...%n", n);
        long insertTime = PerformanceTimer.time(() -> {
            for (int[] emp : employees) {
                int id = emp[0];
                int age = emp[1];
                String name = DataGenerator.generateName(id);
                String dept = DataGenerator.generateDepartment(id);
                db.insert(id, name, age, dept);
            }
        });

        System.out.printf("  Insert time: %.2f ms (%.2f ns/op)%n",
                insertTime / 1_000_000.0,
                (double) insertTime / n);
        System.out.println("  Database size: " + db.size());

        // Single record lookup
        System.out.println("\n  Single record lookups:");
        int[] lookupIds = {1, 5000, 9999, 10000, 9876};
        for (int id : lookupIds) {
            long lookupTime = PerformanceTimer.time(() -> db.select(id));
            Record found = db.select(id);
            System.out.printf("    id=%5d: %s (%.0f ns)%n",
                    id, found != null ? found.getName() : "not found", (double) lookupTime);
        }

        // Range query
        System.out.println("\n  Range query [1000, 2000]:");
        long[] rangeTime = {0};
        long[] rangeCount = {0};
        rangeTime[0] = PerformanceTimer.time(() -> {
            List<Record> range = db.selectRange(1000, 2000);
            rangeCount[0] = range.size();
        });
        System.out.printf("    Found %d records in %.2f ms%n",
                rangeCount[0], rangeTime[0] / 1_000_000.0);

        // Show some sample records
        System.out.println("\n  Sample records (first 5 by id):");
        List<Record> all = db.getAllRecords();
        all.stream().limit(5).forEach(r -> System.out.println("    " + r));

        System.out.println("\n  Sample records (records 4998-5002):");
        db.selectRange(4998, 5002).forEach(r -> System.out.println("    " + r));

        // Update a record
        System.out.println("\n  Updating id=5000...");
        db.update(5000, "Updated Employee", 99, "Special");
        System.out.println("  After update: " + db.select(5000));

        // Delete a record
        System.out.println("  Deleting id=1000...");
        db.delete(1000);
        System.out.println("  Size after delete: " + db.size());
        System.out.println("  Select deleted id=1000: " + db.select(1000));

        // Validate the underlying tree
        System.out.println("\n  Validating RB-Tree invariants on primary index...");
        boolean valid = TreeValidator.isValid(db.getPrimaryIndex());
        System.out.println("  Primary index valid: " + valid);

        // Final stats
        System.out.println("\n  Final statistics:");
        System.out.println("    Size: " + db.size());
        System.out.println("    Tree height: " + db.getPrimaryIndex().height());
        System.out.printf("    Max theoretical height (2 log2(n)): %.1f%n",
                2 * Math.log(db.size()) / Math.log(2));
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private static void executeQuery(QueryEngine engine, String query) {
        System.out.println("  Query: " + query);
        QueryResult result = engine.execute(query);
        System.out.printf("  Result: %s | %s (%.3f ms)%n",
                result.isSuccess() ? "OK" : "FAIL",
                result.getMessage(),
                result.getExecutionTimeMs());
        if (!result.getRecords().isEmpty()) {
            result.getRecords().forEach(r -> System.out.println("    -> " + r));
        }
        System.out.println();
    }

    private static void section(String title) {
        System.out.println("\n" + "=".repeat(65));
        System.out.println(title);
        System.out.println("=".repeat(65));
    }

    private static void printBanner() {
        System.out.println("=".repeat(65));
        System.out.println("  RED-BLACK TREE DATABASE INDEX");
        System.out.println("  Assignment 6 - Advanced Data Structures");
        System.out.println("  Demonstrating: Core RBTree, Database, Query Engine, Performance");
        System.out.println("=".repeat(65));
    }
}
