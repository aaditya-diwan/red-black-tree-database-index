package com.rbtree.database;

import com.rbtree.core.RedBlackTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A simple in-memory database backed by Red-Black Trees.
 *
 * Maintains:
 *   - A primary index: RedBlackTree keyed by employee id
 *   - A secondary index: RedBlackTree keyed by department name, storing lists of Records
 *
 * Supports insert, select, select range, select by department, delete, update, and bulk retrieval.
 */
public class SimpleDatabase {

    /** Primary index: id -> Record */
    private final RedBlackTree<Integer, Record> primaryIndex;

    /** Secondary index: department -> List<Record> */
    private final RedBlackTree<String, List<Record>> nameIndex;

    /**
     * Constructs a new empty SimpleDatabase.
     */
    public SimpleDatabase() {
        this.primaryIndex = new RedBlackTree<>();
        this.nameIndex = new RedBlackTree<>();
    }

    /**
     * Inserts a new employee record into the database.
     *
     * @param id   the unique employee id (primary key)
     * @param name the employee's name
     * @param age  the employee's age
     * @param dept the employee's department
     * @throws IllegalArgumentException if an employee with the given id already exists
     */
    public void insert(int id, String name, int age, String dept) {
        if (primaryIndex.contains(id)) {
            throw new IllegalArgumentException("Duplicate id: " + id + ". Employee already exists.");
        }

        Record record = new Record(id, name, age, dept);
        primaryIndex.insert(id, record);

        // Update secondary (department) index
        List<Record> deptList = nameIndex.search(dept);
        if (deptList == null) {
            deptList = new ArrayList<>();
            nameIndex.insert(dept, deptList);
        }
        deptList.add(record);
    }

    /**
     * Retrieves a record by its id.
     *
     * @param id the id to look up
     * @return the Record, or null if not found
     */
    public Record select(int id) {
        return primaryIndex.search(id);
    }

    /**
     * Retrieves all records with ids in the range [startId, endId] (inclusive).
     *
     * @param startId the lower bound id (inclusive)
     * @param endId   the upper bound id (inclusive)
     * @return list of matching records in ascending id order
     */
    public List<Record> selectRange(int startId, int endId) {
        List<Record> results = new ArrayList<>();
        primaryIndex.rangeQuery(startId, endId, results);
        return results;
    }

    /**
     * Retrieves all records belonging to the given department using the secondary index.
     *
     * @param dept the department name
     * @return list of matching records (may be empty if department not found)
     */
    public List<Record> selectByDepartment(String dept) {
        List<Record> records = nameIndex.search(dept);
        if (records == null) return new ArrayList<>();
        return new ArrayList<>(records);
    }

    /**
     * Deletes the record with the given id.
     *
     * @param id the id to delete
     * @return true if the record was found and deleted, false if not found
     */
    public boolean delete(int id) {
        Record record = primaryIndex.search(id);
        if (record == null) return false;

        // Remove from primary index
        primaryIndex.delete(id);

        // Remove from secondary index
        String dept = record.getDepartment();
        List<Record> deptList = nameIndex.search(dept);
        if (deptList != null) {
            deptList.removeIf(r -> r.getId() == id);
            if (deptList.isEmpty()) {
                nameIndex.delete(dept);
            }
        }

        return true;
    }

    /**
     * Updates the record with the given id with new field values.
     *
     * @param id   the id of the record to update
     * @param name the new name
     * @param age  the new age
     * @param dept the new department
     * @return true if the record was found and updated, false if not found
     */
    public boolean update(int id, String name, int age, String dept) {
        Record existing = primaryIndex.search(id);
        if (existing == null) return false;

        String oldDept = existing.getDepartment();

        // Remove from old department in secondary index
        List<Record> oldDeptList = nameIndex.search(oldDept);
        if (oldDeptList != null) {
            oldDeptList.removeIf(r -> r.getId() == id);
            if (oldDeptList.isEmpty()) {
                nameIndex.delete(oldDept);
            }
        }

        // Update primary record fields
        existing.setName(name);
        existing.setAge(age);
        existing.setDepartment(dept);

        // Add to new department in secondary index
        List<Record> newDeptList = nameIndex.search(dept);
        if (newDeptList == null) {
            newDeptList = new ArrayList<>();
            nameIndex.insert(dept, newDeptList);
        }
        newDeptList.add(existing);

        return true;
    }

    /**
     * Returns the total number of records in the database.
     */
    public int size() {
        return primaryIndex.size();
    }

    /**
     * Returns all records in the database in ascending id order.
     */
    public List<Record> getAllRecords() {
        List<Record> records = new ArrayList<>();
        for (Map.Entry<Integer, Record> entry : primaryIndex.inOrderTraversal()) {
            records.add(entry.getValue());
        }
        return records;
    }

    /**
     * Returns true if the database is empty.
     */
    public boolean isEmpty() {
        return primaryIndex.isEmpty();
    }

    /**
     * Returns the primary index tree (for advanced use or benchmarking).
     */
    public RedBlackTree<Integer, Record> getPrimaryIndex() {
        return primaryIndex;
    }

    /**
     * Returns the secondary (department) index tree.
     */
    public RedBlackTree<String, List<Record>> getNameIndex() {
        return nameIndex;
    }
}
