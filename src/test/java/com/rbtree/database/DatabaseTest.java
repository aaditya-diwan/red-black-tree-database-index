package com.rbtree.database;

import com.rbtree.utils.DataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SimpleDatabase operations.
 */
class DatabaseTest {

    private SimpleDatabase db;

    @BeforeEach
    void setUp() {
        db = new SimpleDatabase();
    }

    @Test
    void testInsert() {
        db.insert(1, "Alice", 30, "Engineering");
        assertEquals(1, db.size());
        Record r = db.select(1);
        assertNotNull(r);
        assertEquals(1, r.getId());
        assertEquals("Alice", r.getName());
        assertEquals(30, r.getAge());
        assertEquals("Engineering", r.getDepartment());
    }

    @Test
    void testInsertDuplicate() {
        db.insert(1, "Alice", 30, "Engineering");
        assertThrows(IllegalArgumentException.class,
                () -> db.insert(1, "Another Alice", 25, "Sales"),
                "Duplicate id should throw IllegalArgumentException");
        assertEquals(1, db.size());
    }

    @Test
    void testSelectNonExistent() {
        db.insert(1, "Alice", 30, "Engineering");
        assertNull(db.select(99));
        assertNull(db.select(0));
        assertNull(db.select(-1));
    }

    @Test
    void testSelectRange() {
        for (int i = 1; i <= 10; i++) {
            db.insert(i, "Employee" + i, 20 + i, "Dept" + (i % 3));
        }

        List<Record> range = db.selectRange(3, 7);
        assertEquals(5, range.size());

        // Verify correct ids
        for (Record r : range) {
            assertTrue(r.getId() >= 3 && r.getId() <= 7,
                    "Record id " + r.getId() + " out of range [3,7]");
        }

        // Verify sorted order
        for (int i = 1; i < range.size(); i++) {
            assertTrue(range.get(i - 1).getId() < range.get(i).getId());
        }
    }

    @Test
    void testSelectRangeEmpty() {
        db.insert(1, "Alice", 30, "Engineering");
        db.insert(10, "Bob", 25, "Sales");
        // Range with no matching records
        List<Record> range = db.selectRange(3, 7);
        assertTrue(range.isEmpty());
    }

    @Test
    void testDelete() {
        db.insert(1, "Alice", 30, "Engineering");
        db.insert(2, "Bob", 25, "Sales");

        assertTrue(db.delete(1));
        assertEquals(1, db.size());
        assertNull(db.select(1));
        assertNotNull(db.select(2));
    }

    @Test
    void testDeleteNonExistent() {
        db.insert(1, "Alice", 30, "Engineering");
        assertFalse(db.delete(99));
        assertEquals(1, db.size());
    }

    @Test
    void testUpdate() {
        db.insert(1, "Alice", 30, "Engineering");
        boolean updated = db.update(1, "Alice Smith", 31, "Engineering");
        assertTrue(updated);

        Record r = db.select(1);
        assertNotNull(r);
        assertEquals("Alice Smith", r.getName());
        assertEquals(31, r.getAge());
        assertEquals("Engineering", r.getDepartment());
    }

    @Test
    void testUpdateDepartment() {
        db.insert(1, "Alice", 30, "Engineering");
        db.insert(2, "Bob", 25, "Engineering");

        // Move Alice to Sales
        assertTrue(db.update(1, "Alice", 30, "Sales"));

        List<Record> engineers = db.selectByDepartment("Engineering");
        assertEquals(1, engineers.size());
        assertEquals("Bob", engineers.get(0).getName());

        List<Record> sales = db.selectByDepartment("Sales");
        assertEquals(1, sales.size());
        assertEquals("Alice", sales.get(0).getName());
    }

    @Test
    void testUpdateNonExistent() {
        assertFalse(db.update(99, "Ghost", 0, "Nowhere"));
    }

    @Test
    void testSelectByDepartment() {
        db.insert(1, "Alice", 30, "Engineering");
        db.insert(2, "Bob", 25, "Sales");
        db.insert(3, "Charlie", 35, "Engineering");
        db.insert(4, "Diana", 28, "Marketing");
        db.insert(5, "Eve", 31, "Engineering");

        List<Record> engineers = db.selectByDepartment("Engineering");
        assertEquals(3, engineers.size());

        List<Record> sales = db.selectByDepartment("Sales");
        assertEquals(1, sales.size());
        assertEquals("Bob", sales.get(0).getName());

        List<Record> hr = db.selectByDepartment("HR");
        assertTrue(hr.isEmpty());
    }

    @Test
    void testSelectByDepartmentAfterDelete() {
        db.insert(1, "Alice", 30, "Engineering");
        db.insert(2, "Bob", 25, "Engineering");

        db.delete(1);

        List<Record> engineers = db.selectByDepartment("Engineering");
        assertEquals(1, engineers.size());
        assertEquals("Bob", engineers.get(0).getName());
    }

    @Test
    void testGetAllRecords() {
        int[] ids = {5, 3, 8, 1, 7};
        for (int id : ids) {
            db.insert(id, "Emp" + id, 20 + id, "Dept");
        }

        List<Record> all = db.getAllRecords();
        assertEquals(ids.length, all.size());

        // Should be in ascending id order
        for (int i = 1; i < all.size(); i++) {
            assertTrue(all.get(i - 1).getId() < all.get(i).getId(),
                    "getAllRecords should return records in ascending id order");
        }
    }

    @Test
    void testLargeDataset() {
        int n = 10_000;
        List<int[]> employees = DataGenerator.generateEmployeeData(n);

        // Insert all
        for (int[] emp : employees) {
            db.insert(emp[0], DataGenerator.generateName(emp[0]),
                    emp[1], DataGenerator.generateDepartment(emp[0]));
        }

        assertEquals(n, db.size());

        // Spot-check lookups
        assertNotNull(db.select(1));
        assertNotNull(db.select(5000));
        assertNotNull(db.select(10000));
        assertNull(db.select(99999));

        // Range query
        List<Record> range = db.selectRange(1000, 2000);
        assertEquals(1001, range.size());

        // All records in order
        List<Record> all = db.getAllRecords();
        assertEquals(n, all.size());
        for (int i = 1; i < all.size(); i++) {
            assertTrue(all.get(i - 1).getId() < all.get(i).getId());
        }
    }

    @Test
    void testSizeTracking() {
        assertEquals(0, db.size());
        db.insert(1, "A", 20, "X");
        assertEquals(1, db.size());
        db.insert(2, "B", 21, "X");
        assertEquals(2, db.size());
        db.delete(1);
        assertEquals(1, db.size());
        db.delete(1); // already deleted
        assertEquals(1, db.size());
    }

    @Test
    void testIsEmpty() {
        assertTrue(db.isEmpty());
        db.insert(1, "A", 20, "X");
        assertFalse(db.isEmpty());
        db.delete(1);
        assertTrue(db.isEmpty());
    }
}
