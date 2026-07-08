import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReentrantLock;


public class Main {

    private static final Map<String, SortStats> results = new LinkedHashMap<>();
    private static final ReentrantLock resultsLock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        int size = args.length > 0 ? Integer.parseInt(args[0]) : 6000;
        int threads = args.length > 1 ? Integer.parseInt(args[1]) : Runtime.getRuntime().availableProcessors();

        Utils.log("======================================================================");
        Utils.log(" Ordenacao Paralela: Bubble Sort (Odd-Even) x Merge Sort");
        Utils.log(" Tamanho do array: " + size + " | Threads por algoritmo: " + threads);
        Utils.log(" Processadores logicos disponiveis na JVM: " + Runtime.getRuntime().availableProcessors());
        Utils.log("======================================================================");

        int[] baseArray = Utils.generateArray(size, 42L);
        int[] arrBubble = Utils.copyOf(baseArray);
        int[] arrMerge = Utils.copyOf(baseArray);

        Utils.log("Array original (previa): " + Utils.preview(baseArray, 12));

        // Todas as threads driver esperam neste latch e são liberadas
        // juntas -- garante que os dois algoritmos comecem no mesmo
        // instante, para uma comparação de tempo justa.
        CountDownLatch startLatch = new CountDownLatch(1);

        Thread bubbleDriver = new Thread(() -> {
            try {
                startLatch.await();
                Utils.log("[Bubble Sort] iniciado.");
                long t0 = System.nanoTime();
                ParallelBubbleSort.Result r = ParallelBubbleSort.sort(arrBubble, threads);
                long elapsed = System.nanoTime() - t0;
                Utils.log("[Bubble Sort] finalizado em " + (elapsed / 1_000_000.0) + " ms.");
                publish("bubble", new SortStats("Bubble Sort Paralelo (Odd-Even)",
                        r.comparisons, r.swaps, elapsed, threads));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "BubbleDriver");

        Thread mergeDriver = new Thread(() -> {
            try {
                startLatch.await();
                Utils.log("[Merge Sort]  iniciado.");
                long t0 = System.nanoTime();
                ParallelMergeSort.Result r = ParallelMergeSort.sort(arrMerge, threads);
                long elapsed = System.nanoTime() - t0;
                Utils.log("[Merge Sort]  finalizado em " + (elapsed / 1_000_000.0) + " ms.");
                publish("merge", new SortStats("Merge Sort Paralelo",
                        r.comparisons, r.merges, elapsed, threads));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "MergeDriver");

        bubbleDriver.start();
        mergeDriver.start();

        Utils.log("Disparando os dois algoritmos simultaneamente...\n");
        startLatch.countDown();

        bubbleDriver.join();
        mergeDriver.join();

        Utils.log("\n---------------------- Verificacao de corretude ----------------------");
        Utils.log("Bubble Sort ordenado corretamente? " + Utils.isSorted(arrBubble));
        Utils.log("Merge Sort ordenado corretamente?  " + Utils.isSorted(arrMerge));
        Utils.log("Previa bubble ordenado: " + Utils.preview(arrBubble, 12));
        Utils.log("Previa merge ordenado:  " + Utils.preview(arrMerge, 12));

        Utils.log("\n---------------------- Resultados (execucao PARALELA e simultanea) ----------------------");
        resultsLock.lock();
        try {
            for (SortStats s : results.values()) Utils.log("  " + s);
        } finally {
            resultsLock.unlock();
        }

        Utils.log("\n---------------------- Linha de base sequencial (para calcular speedup) ----------------------");
        int[] arrBubbleSeq = Utils.copyOf(baseArray);
        int[] arrMergeSeq = Utils.copyOf(baseArray);

        long t0b = System.nanoTime();
        SequentialSorts.Result rb = SequentialSorts.bubbleSort(arrBubbleSeq);
        long bubbleSeqNanos = System.nanoTime() - t0b;
        Utils.log("  Bubble Sort sequencial: " + (bubbleSeqNanos / 1_000_000.0) + " ms | ordenado: "
                + Utils.isSorted(arrBubbleSeq) + " | comparacoes: " + rb.comparisons);

        long t0m = System.nanoTime();
        SequentialSorts.Result rm = SequentialSorts.mergeSort(arrMergeSeq);
        long mergeSeqNanos = System.nanoTime() - t0m;
        Utils.log("  Merge Sort sequencial:  " + (mergeSeqNanos / 1_000_000.0) + " ms | ordenado: "
                + Utils.isSorted(arrMergeSeq) + " | comparacoes: " + rm.comparisons);

        SortStats bubbleParallel = results.get("bubble");
        SortStats mergeParallel = results.get("merge");

        Utils.log("\n---------------------- Speedup (sequencial / paralelo) ----------------------");
        Utils.log(String.format("  Bubble Sort: %.2fx mais rapido com %d threads",
                bubbleSeqNanos / (double) bubbleParallel.elapsedNanos, threads));
        Utils.log(String.format("  Merge Sort:  %.2fx mais rapido com %d threads",
                mergeSeqNanos / (double) mergeParallel.elapsedNanos, threads));

        Utils.log("======================================================================");
    }

    private static void publish(String key, SortStats stats) {
        resultsLock.lock();
        try {
            results.put(key, stats);
        } finally {
            resultsLock.unlock();
        }
    }
}
