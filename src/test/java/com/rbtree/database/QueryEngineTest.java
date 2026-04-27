package com.rbtree.database;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SQL-like QueryEngine.
 */
class QueryEngineTest {

    private QueryEngine engine;

    @BeforeEach
    void setUp() {
        engine = new QueryEngine();
    }

    @Test
    void testInsertQuery() {
        QueryResult result = engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");

        assertTrue(result.isSuccess(), "INSERT should succeed: " + result.getMessage());
        assertTrue(result.getMessage().contains("1"), "Message should mention id=1");
        assertTrue(result.getExecutionTimeNs() >= 0);

        // Verify the record was actually inserted
        QueryResult selectResult = engine.execute("SELECT * FROM employees WHERE id = 1");
        assertTrue(selectResult.isSuccess());
        assertEquals(1, selectResult.getRecords().size());
        assertEquals("Alice", selectResult.getRecords().get(0).getName());
    }

    @Test
    void testInsertMultiple() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        engine.execute("INSERT INTO employees VALUES (2, Bob, 25, Sales)");
        engine.execute("INSERT INTO employees VALUES (3, Charlie, 35, Marketing)");

        assertEquals(3, engine.getDatabase().size());
    }

    @Test
    void testSelectQuery() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        engine.execute("INSERT INTO employees VALUES (2, Bob, 25, Sales)");

        QueryResult result = engine.execute("SELECT * FROM employees WHERE id = 1");
        assertTrue(result.isSuccess());
        assertEquals(1, result.getRecords().size());

        Record r = result.getRecords().get(0);
        assertEquals(1, r.getId());
        assertEquals("Alice", r.getName());
        assertEquals(30, r.getAge());
        assertEquals("Engineering", r.getDepartment());
    }

    @Test
    void testSelectNonExistent() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");

        QueryResult result = engine.execute("SELECT * FROM employees WHERE id = 999");
        assertTrue(result.isSuccess()); // query succeeded, but no records found
        assertEquals(0, result.getRecords().size());
    }

    @Test
    void testSelectRangeQuery() {
        for (int i = 1; i <= 10; i++) {
            engine.execute("INSERT INTO employees VALUES (" + i + ", Emp" + i + ", " + (20 + i) + ", Dept)");
        }

        QueryResult result = engine.execute("SELECT * FROM employees WHERE id BETWEEN 3 AND 7");
        assertTrue(result.isSuccess(), "Range query should succeed");
        assertEquals(5, result.getRecords().size(), "Should return 5 records in [3,7]");

        List<Record> records = result.getRecords();
        for (Record r : records) {
            assertTrue(r.getId() >= 3 && r.getId() <= 7,
                    "Record id " + r.getId() + " out of range");
        }
    }

    @Test
    void testSelectRangeQueryOrdering() {
        for (int i = 1; i <= 5; i++) {
            engine.execute("INSERT INTO employees VALUES (" + i + ", Emp" + i + ", " + (20 + i) + ", Dept)");
        }

        QueryResult result = engine.execute("SELECT * FROM employees WHERE id BETWEEN 1 AND 5");
        List<Record> records = result.getRecords();

        // Verify sorted order
        for (int i = 1; i < records.size(); i++) {
            assertTrue(records.get(i - 1).getId() < records.get(i).getId(),
                    "Range query results should be in ascending id order");
        }
    }

    @Test
    void testDeleteQuery() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        engine.execute("INSERT INTO employees VALUES (2, Bob, 25, Sales)");

        QueryResult deleteResult = engine.execute("DELETE FROM employees WHERE id = 1");
        assertTrue(deleteResult.isSuccess(), "DELETE should succeed");
        assertTrue(deleteResult.getMessage().contains("1"));

        // Verify deleted
        QueryResult selectResult = engine.execute("SELECT * FROM employees WHERE id = 1");
        assertEquals(0, selectResult.getRecords().size());
        assertEquals(1, engine.getDatabase().size());
    }

    @Test
    void testDeleteNonExistent() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        QueryResult result = engine.execute("DELETE FROM employees WHERE id = 999");
        assertFalse(result.isSuccess(), "DELETE of non-existent id should fail");
    }

    @Test
    void testUpdateQuery() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");

        QueryResult updateResult = engine.execute("UPDATE employees SET name=Robert, age=31, dept=Sales WHERE id = 1");
        assertTrue(updateResult.isSuccess(), "UPDATE should succeed: " + updateResult.getMessage());

        // Verify update
        QueryResult selectResult = engine.execute("SELECT * FROM employees WHERE id = 1");
        assertTrue(selectResult.isSuccess());
        assertEquals(1, selectResult.getRecords().size());

        Record r = selectResult.getRecords().get(0);
        assertEquals("Robert", r.getName());
        assertEquals(31, r.getAge());
        assertEquals("Sales", r.getDepartment());
    }

    @Test
    void testUpdateNonExistent() {
        QueryResult result = engine.execute("UPDATE employees SET name=Ghost, age=0, dept=Nowhere WHERE id = 999");
        assertFalse(result.isSuccess(), "UPDATE of non-existent id should fail");
    }

    @Test
    void testInvalidQuery() {
        QueryResult result = engine.execute("INVALID QUERY HERE");
        assertFalse(result.isSuccess(), "Invalid query should fail");
        assertNotNull(result.getMessage());
        assertTrue(result.getMessage().length() > 0);
    }

    @Test
    void testNullQuery() {
        QueryResult result = engine.execute(null);
        assertFalse(result.isSuccess());
    }

    @Test
    void testEmptyQuery() {
        QueryResult result = engine.execute("");
        assertFalse(result.isSuccess());
        result = engine.execute("   ");
        assertFalse(result.isSuccess());
    }

    @Test
    void testInsertInvalidSyntax() {
        QueryResult result = engine.execute("INSERT INTO employees VALUES (abc, Alice, notAnAge, Dept)");
        assertFalse(result.isSuccess(), "INSERT with non-integer id should fail");
    }

    @Test
    void testSelectMissingWhereClause() {
        QueryResult result = engine.execute("SELECT * FROM employees");
        assertFalse(result.isSuccess(), "SELECT without WHERE should fail");
    }

    @Test
    void testDeleteMissingWhereClause() {
        QueryResult result = engine.execute("DELETE FROM employees");
        assertFalse(result.isSuccess(), "DELETE without WHERE should fail");
    }

    @Test
    void testExecutionTimingIsPositive() {
        engine.execute("INSERT INTO employees VALUES (1, Alice, 30, Engineering)");
        QueryResult result = engine.execute("SELECT * FROM employees WHERE id = 1");

        assertTrue(result.getExecutionTimeNs() >= 0, "Execution time should be non-negative");
        assertTrue(result.getExecutionTimeMs() >= 0);
    }

    @Test
    void testQueryResultRecordCount() {
        for (int i = 1; i <= 5; i++) {
            engine.execute("INSERT INTO employees VALUES (" + i + ", Emp" + i + ", 25, Dept)");
        }

        QueryResult rangeResult = engine.execute("SELECT * FROM employees WHERE id BETWEEN 1 AND 5");
        assertEquals(5, rangeResult.getRecordCount());
        assertEquals(rangeResult.getRecords().size(), rangeResult.getRecordCount());
    }

    @Test
    void testCaseInsensitiveKeywords() {
        // Keywords should be case-insensitive
        QueryResult insert = engine.execute("insert into employees values (1, Alice, 30, Engineering)");
        assertTrue(insert.isSuccess(), "Lowercase INSERT should work");

        QueryResult select = engine.execute("select * from employees where id = 1");
        assertTrue(select.isSuccess(), "Lowercase SELECT should work");
    }
}
