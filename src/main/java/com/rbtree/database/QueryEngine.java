package com.rbtree.database;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple SQL-like query parser and executor for the in-memory database.
 *
 * Supported query formats:
 *   INSERT INTO employees VALUES (id, name, age, dept)
 *   SELECT * FROM employees WHERE id = X
 *   SELECT * FROM employees WHERE id BETWEEN X AND Y
 *   DELETE FROM employees WHERE id = X
 *   UPDATE employees SET name=N, age=A, dept=D WHERE id = X
 *
 * Queries are case-insensitive for keywords. Values are trimmed but otherwise taken as-is.
 */
public class QueryEngine {

    private final SimpleDatabase database;

    /**
     * Constructs a QueryEngine backed by a new empty SimpleDatabase.
     */
    public QueryEngine() {
        this.database = new SimpleDatabase();
    }

    /**
     * Constructs a QueryEngine backed by the given SimpleDatabase.
     *
     * @param database the database to operate on
     */
    public QueryEngine(SimpleDatabase database) {
        this.database = database;
    }

    /**
     * Executes a SQL-like query string and returns the result.
     *
     * @param query the query string
     * @return a QueryResult containing success status, message, records, and timing
     */
    public QueryResult execute(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new QueryResult(false, "Empty query", 0L);
        }

        long startTime = System.nanoTime();
        String trimmed = query.trim();
        String upper = trimmed.toUpperCase();

        try {
            QueryResult result;
            if (upper.startsWith("INSERT")) {
                result = executeInsert(trimmed, startTime);
            } else if (upper.startsWith("SELECT")) {
                result = executeSelect(trimmed, upper, startTime);
            } else if (upper.startsWith("DELETE")) {
                result = executeDelete(trimmed, upper, startTime);
            } else if (upper.startsWith("UPDATE")) {
                result = executeUpdate(trimmed, upper, startTime);
            } else {
                result = new QueryResult(false, "Unknown query type: " + trimmed, System.nanoTime() - startTime);
            }
            return result;
        } catch (Exception e) {
            long elapsed = System.nanoTime() - startTime;
            return new QueryResult(false, "Query failed: " + e.getMessage(), elapsed);
        }
    }

    /**
     * Executes: INSERT INTO employees VALUES (id, name, age, dept)
     */
    private QueryResult executeInsert(String query, long startTime) {
        // Find the VALUES ( ... ) portion
        int valuesStart = query.toUpperCase().indexOf("VALUES");
        if (valuesStart == -1) {
            return new QueryResult(false, "Invalid INSERT syntax: missing VALUES keyword",
                                   System.nanoTime() - startTime);
        }

        String valuesPart = query.substring(valuesStart + "VALUES".length()).trim();
        if (!valuesPart.startsWith("(") || !valuesPart.endsWith(")")) {
            return new QueryResult(false, "Invalid INSERT syntax: values must be enclosed in parentheses",
                                   System.nanoTime() - startTime);
        }

        String inner = valuesPart.substring(1, valuesPart.length() - 1);
        // Split on commas, but only 4 parts (dept may contain commas — limit to 4)
        String[] parts = inner.split(",", 4);
        if (parts.length != 4) {
            return new QueryResult(false, "Invalid INSERT: expected (id, name, age, dept) but got " +
                                   parts.length + " values", System.nanoTime() - startTime);
        }

        int id;
        int age;
        try {
            id = Integer.parseInt(parts[0].trim());
            age = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            return new QueryResult(false, "Invalid INSERT: id and age must be integers",
                                   System.nanoTime() - startTime);
        }

        String name = parts[1].trim();
        String dept = parts[3].trim();

        database.insert(id, name, age, dept);
        long elapsed = System.nanoTime() - startTime;
        return new QueryResult(true, "Inserted record with id=" + id, elapsed);
    }

    /**
     * Executes SELECT queries:
     *   SELECT * FROM employees WHERE id = X
     *   SELECT * FROM employees WHERE id BETWEEN X AND Y
     */
    private QueryResult executeSelect(String query, String upper, long startTime) {
        if (!upper.contains("WHERE")) {
            return new QueryResult(false, "Invalid SELECT syntax: missing WHERE clause",
                                   System.nanoTime() - startTime);
        }

        String wherePart = query.substring(upper.indexOf("WHERE") + "WHERE".length()).trim();
        String whereUpper = wherePart.toUpperCase();

        if (whereUpper.startsWith("ID BETWEEN")) {
            // SELECT * FROM employees WHERE id BETWEEN X AND Y
            String rangePart = wherePart.substring("ID BETWEEN".length()).trim();
            String[] rangeParts = rangePart.toUpperCase().split("AND");
            if (rangeParts.length != 2) {
                return new QueryResult(false, "Invalid BETWEEN syntax: expected id BETWEEN X AND Y",
                                       System.nanoTime() - startTime);
            }
            int startId;
            int endId;
            try {
                startId = Integer.parseInt(rangeParts[0].trim());
                endId = Integer.parseInt(rangeParts[1].trim());
            } catch (NumberFormatException e) {
                return new QueryResult(false, "Invalid BETWEEN: bounds must be integers",
                                       System.nanoTime() - startTime);
            }

            List<Record> records = database.selectRange(startId, endId);
            long elapsed = System.nanoTime() - startTime;
            return new QueryResult(true, "Found " + records.size() + " record(s) in range [" +
                                   startId + ", " + endId + "]", records, elapsed);

        } else if (whereUpper.startsWith("ID =")) {
            // SELECT * FROM employees WHERE id = X
            String idPart = wherePart.substring("ID =".length()).trim();
            int id;
            try {
                id = Integer.parseInt(idPart);
            } catch (NumberFormatException e) {
                return new QueryResult(false, "Invalid SELECT: id must be an integer",
                                       System.nanoTime() - startTime);
            }

            Record record = database.select(id);
            long elapsed = System.nanoTime() - startTime;
            if (record == null) {
                return new QueryResult(true, "No record found with id=" + id, new ArrayList<>(), elapsed);
            }
            List<Record> result = new ArrayList<>();
            result.add(record);
            return new QueryResult(true, "Found record with id=" + id, result, elapsed);

        } else {
            return new QueryResult(false, "Unsupported WHERE clause: " + wherePart,
                                   System.nanoTime() - startTime);
        }
    }

    /**
     * Executes: DELETE FROM employees WHERE id = X
     */
    private QueryResult executeDelete(String query, String upper, long startTime) {
        if (!upper.contains("WHERE")) {
            return new QueryResult(false, "Invalid DELETE syntax: missing WHERE clause",
                                   System.nanoTime() - startTime);
        }

        String wherePart = query.substring(upper.indexOf("WHERE") + "WHERE".length()).trim();
        String whereUpper = wherePart.toUpperCase();

        if (!whereUpper.startsWith("ID =")) {
            return new QueryResult(false, "Invalid DELETE: only WHERE id = X is supported",
                                   System.nanoTime() - startTime);
        }

        String idPart = wherePart.substring("ID =".length()).trim();
        int id;
        try {
            id = Integer.parseInt(idPart);
        } catch (NumberFormatException e) {
            return new QueryResult(false, "Invalid DELETE: id must be an integer",
                                   System.nanoTime() - startTime);
        }

        boolean deleted = database.delete(id);
        long elapsed = System.nanoTime() - startTime;
        if (deleted) {
            return new QueryResult(true, "Deleted record with id=" + id, elapsed);
        } else {
            return new QueryResult(false, "No record found with id=" + id, elapsed);
        }
    }

    /**
     * Executes: UPDATE employees SET name=N, age=A, dept=D WHERE id = X
     */
    private QueryResult executeUpdate(String query, String upper, long startTime) {
        int setIdx = upper.indexOf(" SET ");
        int whereIdx = upper.indexOf(" WHERE ");

        if (setIdx == -1) {
            return new QueryResult(false, "Invalid UPDATE syntax: missing SET clause",
                                   System.nanoTime() - startTime);
        }
        if (whereIdx == -1) {
            return new QueryResult(false, "Invalid UPDATE syntax: missing WHERE clause",
                                   System.nanoTime() - startTime);
        }

        String setPart = query.substring(setIdx + " SET ".length(), whereIdx).trim();
        String wherePart = query.substring(whereIdx + " WHERE ".length()).trim();
        String whereUpper = wherePart.toUpperCase();

        // Parse WHERE id = X
        if (!whereUpper.startsWith("ID =")) {
            return new QueryResult(false, "Invalid UPDATE: only WHERE id = X is supported",
                                   System.nanoTime() - startTime);
        }
        String idPart = wherePart.substring("ID =".length()).trim();
        int id;
        try {
            id = Integer.parseInt(idPart);
        } catch (NumberFormatException e) {
            return new QueryResult(false, "Invalid UPDATE: id must be an integer",
                                   System.nanoTime() - startTime);
        }

        // Parse SET name=N, age=A, dept=D
        String name = null;
        int age = -1;
        String dept = null;

        String[] setItems = setPart.split(",");
        for (String item : setItems) {
            String trimmed = item.trim();
            String trimmedUpper = trimmed.toUpperCase();
            if (trimmedUpper.startsWith("NAME=")) {
                name = trimmed.substring("NAME=".length()).trim();
            } else if (trimmedUpper.startsWith("AGE=")) {
                try {
                    age = Integer.parseInt(trimmed.substring("AGE=".length()).trim());
                } catch (NumberFormatException e) {
                    return new QueryResult(false, "Invalid UPDATE: age must be an integer",
                                           System.nanoTime() - startTime);
                }
            } else if (trimmedUpper.startsWith("DEPT=")) {
                dept = trimmed.substring("DEPT=".length()).trim();
            }
        }

        // Use existing values for missing fields
        Record existing = database.select(id);
        if (existing == null) {
            return new QueryResult(false, "No record found with id=" + id,
                                   System.nanoTime() - startTime);
        }
        if (name == null) name = existing.getName();
        if (age == -1) age = existing.getAge();
        if (dept == null) dept = existing.getDepartment();

        boolean updated = database.update(id, name, age, dept);
        long elapsed = System.nanoTime() - startTime;
        if (updated) {
            return new QueryResult(true, "Updated record with id=" + id, elapsed);
        } else {
            return new QueryResult(false, "Failed to update record with id=" + id, elapsed);
        }
    }

    /**
     * Returns the underlying database.
     */
    public SimpleDatabase getDatabase() {
        return database;
    }
}
