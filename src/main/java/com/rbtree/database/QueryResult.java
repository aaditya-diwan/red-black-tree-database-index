package com.rbtree.database;

import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates the result of a query execution.
 * Contains a success flag, a message, a list of matching records, and the execution time.
 */
public class QueryResult {

    private final boolean success;
    private final String message;
    private final List<Record> records;
    private final long executionTimeNs;

    /**
     * Constructs a QueryResult with a list of records.
     *
     * @param success         true if the query succeeded
     * @param message         a human-readable message describing the result
     * @param records         the list of returned records (may be empty)
     * @param executionTimeNs the execution time in nanoseconds
     */
    public QueryResult(boolean success, String message, List<Record> records, long executionTimeNs) {
        this.success = success;
        this.message = message;
        this.records = records != null ? new ArrayList<>(records) : new ArrayList<>();
        this.executionTimeNs = executionTimeNs;
    }

    /**
     * Constructs a QueryResult without records (for non-SELECT queries).
     *
     * @param success         true if the query succeeded
     * @param message         a human-readable message
     * @param executionTimeNs the execution time in nanoseconds
     */
    public QueryResult(boolean success, String message, long executionTimeNs) {
        this(success, message, new ArrayList<>(), executionTimeNs);
    }

    /**
     * Returns true if the query succeeded.
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the result message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the list of records returned by the query. May be empty for non-SELECT queries.
     */
    public List<Record> getRecords() {
        return new ArrayList<>(records);
    }

    /**
     * Returns the execution time in nanoseconds.
     */
    public long getExecutionTimeNs() {
        return executionTimeNs;
    }

    /**
     * Returns the execution time in milliseconds.
     */
    public double getExecutionTimeMs() {
        return executionTimeNs / 1_000_000.0;
    }

    /**
     * Returns the number of records in the result.
     */
    public int getRecordCount() {
        return records.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("QueryResult{success=").append(success);
        sb.append(", message='").append(message).append("'");
        sb.append(", recordCount=").append(records.size());
        sb.append(", executionTime=").append(String.format("%.3f ms", getExecutionTimeMs()));
        sb.append("}");

        if (!records.isEmpty()) {
            sb.append("\nRecords:");
            for (Record r : records) {
                sb.append("\n  ").append(r);
            }
        }
        return sb.toString();
    }
}
