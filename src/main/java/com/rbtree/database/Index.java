package com.rbtree.database;

import com.rbtree.core.RedBlackTree;

import java.util.ArrayList;
import java.util.List;

/**
 * A typed index wrapper around {@link RedBlackTree} keyed by integer IDs and holding {@link Record} values.
 * Provides a convenient, domain-specific API for database index operations.
 */
public class Index {

    private final RedBlackTree<Integer, Record> tree;

    /**
     * Constructs a new empty Index.
     */
    public Index() {
        this.tree = new RedBlackTree<>();
    }

    /**
     * Inserts a record into the index. If a record with the same id already exists,
     * its value is updated.
     *
     * @param record the record to insert
     */
    public void insert(Record record) {
        if (record == null) throw new IllegalArgumentException("Record must not be null");
        tree.insert(record.getId(), record);
    }

    /**
     * Searches for a record by its id.
     *
     * @param id the id to search for
     * @return the Record with the given id, or null if not found
     */
    public Record search(int id) {
        return tree.search(id);
    }

    /**
     * Deletes the record with the given id from the index.
     *
     * @param id the id to delete
     * @return true if the record was found and deleted, false if not found
     */
    public boolean delete(int id) {
        return tree.delete(id);
    }

    /**
     * Returns true if the index contains a record with the given id.
     *
     * @param id the id to check
     * @return true if present
     */
    public boolean contains(int id) {
        return tree.contains(id);
    }

    /**
     * Performs a range query, returning all records with ids in [startId, endId].
     *
     * @param startId the lower bound (inclusive)
     * @param endId   the upper bound (inclusive)
     * @return list of matching records in ascending id order
     */
    public List<Record> rangeQuery(int startId, int endId) {
        List<Record> results = new ArrayList<>();
        tree.rangeQuery(startId, endId, results);
        return results;
    }

    /**
     * Returns all records in the index in ascending id order.
     *
     * @return list of all records
     */
    public List<Record> getAllRecords() {
        List<Record> records = new ArrayList<>();
        tree.inOrderTraversal().forEach(entry -> records.add(entry.getValue()));
        return records;
    }

    /**
     * Returns the number of records in the index.
     */
    public int size() {
        return tree.size();
    }

    /**
     * Returns true if the index is empty.
     */
    public boolean isEmpty() {
        return tree.isEmpty();
    }

    /**
     * Returns the minimum id in the index, or null if empty.
     */
    public Integer getMinId() {
        return tree.getMin();
    }

    /**
     * Returns the maximum id in the index, or null if empty.
     */
    public Integer getMaxId() {
        return tree.getMax();
    }

    /**
     * Returns the underlying RedBlackTree (for advanced use).
     */
    public RedBlackTree<Integer, Record> getTree() {
        return tree;
    }
}
