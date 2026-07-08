
public class SortStats {
    public final String algorithm;
    public final long comparisons;
    public final long operations; // trocas (bubble) ou operações de merge
    public final long elapsedNanos;
    public final int threadsUsed;

    public SortStats(String algorithm, long comparisons, long operations,
                      long elapsedNanos, int threadsUsed) {
        this.algorithm = algorithm;
        this.comparisons = comparisons;
        this.operations = operations;
        this.elapsedNanos = elapsedNanos;
        this.threadsUsed = threadsUsed;
    }

    public double elapsedMillis() {
        return elapsedNanos / 1_000_000.0;
    }

    @Override
    public String toString() {
        return String.format(
                "%-32s | threads: %2d | comparacoes: %,10d | operacoes: %,10d | tempo: %8.2f ms",
                algorithm, threadsUsed, comparisons, operations, elapsedMillis());
    }
}
