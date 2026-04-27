#!/bin/bash
# run-benchmarks.sh
# Compiles and runs the Red-Black Tree benchmark suite.
# Results are exported to results/benchmarks/

set -e  # Exit on any error

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "======================================================"
echo "  Red-Black Tree Benchmark Suite"
echo "======================================================"
echo "  Project: $PROJECT_DIR"
echo "  Date: $(date)"
echo "======================================================"

# Change to project directory
cd "$PROJECT_DIR"

# Create results directory if it doesn't exist
mkdir -p results/benchmarks

# Compile the project
echo ""
echo "Compiling project..."
mvn -q compile
echo "Compilation successful."

# Run the benchmarks
echo ""
echo "Running benchmarks..."
echo "(This may take several minutes for large sizes)"
echo ""

mvn -q exec:java -Dexec.mainClass="com.rbtree.benchmarks.BenchmarkRunner" \
    -Dexec.args="" \
    -Dfile.encoding=UTF-8

echo ""
echo "======================================================"
echo "Benchmarks complete!"
echo "Results saved in: $PROJECT_DIR/results/benchmarks/"
echo ""
echo "CSV files generated:"
ls -la "$PROJECT_DIR/results/benchmarks/" 2>/dev/null || echo "  (no CSV files found yet)"
echo "======================================================"
