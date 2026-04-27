package com.rbtree.utils;

/**
 * High-precision performance timer using System.nanoTime().
 *
 * Provides start/stop functionality and static convenience methods for timing Runnables.
 *
 * Usage:
 *   PerformanceTimer timer = new PerformanceTimer();
 *   timer.start();
 *   // ... do work ...
 *   timer.stop();
 *   System.out.println("Elapsed: " + timer.getElapsedMs() + " ms");
 *
 * Or:
 *   long ns = PerformanceTimer.time(() -> { ... });
 */
public class PerformanceTimer {

    private long startNs;
    private long endNs;
    private boolean running;

    /**
     * Constructs a new stopped PerformanceTimer.
     */
    public PerformanceTimer() {
        this.startNs = 0;
        this.endNs = 0;
        this.running = false;
    }

    /**
     * Starts the timer. If the timer is already running, resets and restarts it.
     */
    public void start() {
        startNs = System.nanoTime();
        running = true;
    }

    /**
     * Stops the timer. Must call start() before stop().
     *
     * @throws IllegalStateException if the timer was not started
     */
    public void stop() {
        if (!running) {
            throw new IllegalStateException("Timer was not started. Call start() first.");
        }
        endNs = System.nanoTime();
        running = false;
    }

    /**
     * Returns the elapsed time in nanoseconds.
     * If the timer is still running, returns the elapsed time since start.
     *
     * @return elapsed nanoseconds
     */
    public long getElapsedNs() {
        if (running) {
            return System.nanoTime() - startNs;
        }
        return endNs - startNs;
    }

    /**
     * Returns the elapsed time in milliseconds (as a double for sub-millisecond precision).
     *
     * @return elapsed milliseconds
     */
    public double getElapsedMs() {
        return getElapsedNs() / 1_000_000.0;
    }

    /**
     * Returns the elapsed time in seconds.
     *
     * @return elapsed seconds
     */
    public double getElapsedSeconds() {
        return getElapsedNs() / 1_000_000_000.0;
    }

    /**
     * Returns true if the timer is currently running.
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Resets the timer to its initial state.
     */
    public void reset() {
        startNs = 0;
        endNs = 0;
        running = false;
    }

    /**
     * Returns a formatted string showing the elapsed time in appropriate units.
     */
    public String formatElapsed() {
        long ns = getElapsedNs();
        if (ns < 1_000) {
            return ns + " ns";
        } else if (ns < 1_000_000) {
            return String.format("%.2f µs", ns / 1_000.0);
        } else if (ns < 1_000_000_000) {
            return String.format("%.2f ms", ns / 1_000_000.0);
        } else {
            return String.format("%.3f s", ns / 1_000_000_000.0);
        }
    }

    // -------------------------------------------------------------------------
    // Static convenience methods
    // -------------------------------------------------------------------------

    /**
     * Times a Runnable task and returns the elapsed time in nanoseconds.
     *
     * @param task the task to time
     * @return elapsed nanoseconds
     */
    public static long time(Runnable task) {
        long start = System.nanoTime();
        task.run();
        return System.nanoTime() - start;
    }

    /**
     * Times a Runnable and returns the elapsed time in milliseconds.
     *
     * @param task the task to time
     * @return elapsed milliseconds
     */
    public static double timeMs(Runnable task) {
        return time(task) / 1_000_000.0;
    }

    /**
     * Runs a task multiple times and returns the average time in nanoseconds.
     *
     * @param task       the task to benchmark
     * @param iterations the number of iterations
     * @return average nanoseconds per run
     */
    public static double averageTimeNs(Runnable task, int iterations) {
        if (iterations <= 0) throw new IllegalArgumentException("Iterations must be positive");
        long total = 0;
        for (int i = 0; i < iterations; i++) {
            total += time(task);
        }
        return (double) total / iterations;
    }

    /**
     * Runs warmup iterations (discarded), then measures timing.
     *
     * @param task        the task to benchmark
     * @param warmupRuns  number of warmup iterations (not counted)
     * @param measureRuns number of measured iterations
     * @return average nanoseconds per measured run
     */
    public static double benchmarkWithWarmup(Runnable task, int warmupRuns, int measureRuns) {
        // Warmup
        for (int i = 0; i < warmupRuns; i++) {
            task.run();
        }
        // Measurement
        return averageTimeNs(task, measureRuns);
    }
}
