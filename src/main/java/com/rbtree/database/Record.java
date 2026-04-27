package com.rbtree.database;

import java.util.Objects;

/**
 * Represents a single employee record in the database.
 * The id field is the primary key.
 */
public class Record {

    private int id;
    private String name;
    private int age;
    private String department;

    /**
     * Constructs a new Record with all fields.
     *
     * @param id         the unique identifier (primary key)
     * @param name       the employee's name
     * @param age        the employee's age
     * @param department the employee's department
     */
    public Record(int id, String name, int age, String department) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.department = department;
    }

    // --- Getters ---

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getDepartment() {
        return department;
    }

    // --- Setters ---

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    // --- Object methods ---

    @Override
    public String toString() {
        return "Record{id=" + id +
               ", name='" + name + "'" +
               ", age=" + age +
               ", department='" + department + "'" +
               "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Record record = (Record) o;
        return id == record.id &&
               age == record.age &&
               Objects.equals(name, record.name) &&
               Objects.equals(department, record.department);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, age, department);
    }
}
