package com.rbtree.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Utility class for generating test data for benchmarks and unit tests.
 *
 * Provides methods to generate sequential, random, reversed, and employee data sets.
 */
public class DataGenerator {

    private static final String[] FIRST_NAMES = {
        "Alice", "Bob", "Charlie", "Diana", "Eve", "Frank", "Grace", "Henry",
        "Iris", "Jack", "Karen", "Leo", "Maya", "Nathan", "Olivia", "Peter",
        "Quinn", "Rachel", "Sam", "Tina", "Uma", "Victor", "Wendy", "Xander",
        "Yara", "Zoe"
    };

    private static final String[] DEPARTMENTS = {
        "Engineering", "Sales", "Marketing", "HR", "Finance",
        "Operations", "Legal", "Research", "Product", "Design"
    };

    private DataGenerator() {
        // Utility class
    }

    /**
     * Generates a list of sequential integers from 1 to n (inclusive).
     *
     * @param n the count of integers to generate
     * @return list [1, 2, 3, ..., n]
     */
    public static List<Integer> generateSequential(int n) {
        List<Integer> list = new ArrayList<>(n);
        for (int i = 1; i <= n; i++) {
            list.add(i);
        }
        return list;
    }

    /**
     * Generates a list of n random unique integers using the given seed.
     * The range of values is [1, n * 3] to allow for some gaps.
     *
     * @param n    the count of unique integers to generate
     * @param seed the random seed for reproducibility
     * @return list of n unique random integers
     */
    public static List<Integer> generateRandom(int n, long seed) {
        Random random = new Random(seed);
        List<Integer> pool = new ArrayList<>(n * 3);
        for (int i = 1; i <= n * 3; i++) {
            pool.add(i);
        }
        Collections.shuffle(pool, random);
        return new ArrayList<>(pool.subList(0, Math.min(n, pool.size())));
    }

    /**
     * Generates a list of integers from n down to 1 (reversed order).
     *
     * @param n the count of integers to generate
     * @return list [n, n-1, n-2, ..., 1]
     */
    public static List<Integer> generateReversed(int n) {
        List<Integer> list = new ArrayList<>(n);
        for (int i = n; i >= 1; i--) {
            list.add(i);
        }
        return list;
    }

    /**
     * Generates n employee data rows, each as an int[] of {id, age}.
     * IDs start from 1 and are sequential. Ages are random in [22, 65].
     *
     * @param n    the number of employee records
     * @return list of int[] arrays where [0]=id, [1]=age
     */
    public static List<int[]> generateEmployeeData(int n) {
        Random random = new Random(12345);
        List<int[]> employees = new ArrayList<>(n);
        for (int i = 1; i <= n; i++) {
            int age = 22 + random.nextInt(44); // age in [22, 65]
            employees.add(new int[]{i, age});
        }
        return employees;
    }

    /**
     * Generates a random employee name.
     *
     * @param seed a seed value to influence name selection
     * @return a name string
     */
    public static String generateName(int seed) {
        return FIRST_NAMES[Math.abs(seed) % FIRST_NAMES.length];
    }

    /**
     * Generates a random department name.
     *
     * @param seed a seed value to influence department selection
     * @return a department name
     */
    public static String generateDepartment(int seed) {
        return DEPARTMENTS[Math.abs(seed) % DEPARTMENTS.length];
    }

    /**
     * Generates a shuffled list of integers from 1 to n.
     * Useful for creating nearly-random insertion orders.
     *
     * @param n    the count
     * @param seed the random seed
     * @return shuffled list of [1..n]
     */
    public static List<Integer> generateShuffled(int n, long seed) {
        List<Integer> list = generateSequential(n);
        Collections.shuffle(list, new Random(seed));
        return list;
    }
}
