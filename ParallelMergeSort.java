import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicLong;


public class ParallelMergeSort {

    public static class Result {
        public final long comparisons;
        public final long merges;
        public Result(long comparisons, long merges) {
            this.comparisons = comparisons;
            this.merges = merges;
        }
    }

    private final int[] arr;
    private final int[] temp;
    private final int maxDepth;
    private final Semaphore threadPermits;
    private final AtomicLong comparisons = new AtomicLong(0);
    private final AtomicLong merges = new AtomicLong(0);

    private ParallelMergeSort(int[] arr, int numThreads) {
        this.arr = arr;
        this.temp = new int[arr.length];
        // profundidade máxima em que ainda vale a pena criar thread nova
        this.maxDepth = numThreads <= 1 ? 0 : (int) Math.ceil(Math.log(numThreads) / Math.log(2));
        this.threadPermits = new Semaphore(Math.max(1, numThreads));
    }

    public static Result sort(int[] arr, int numThreads) throws InterruptedException {
        if (arr.length < 2) return new Result(0, 0);
        ParallelMergeSort sorter = new ParallelMergeSort(arr, numThreads);
        sorter.sortRange(0, arr.length - 1, 0);
        return new Result(sorter.comparisons.get(), sorter.merges.get());
    }

    private void sortRange(int lo, int hi, int depth) throws InterruptedException {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;

        boolean spawnedThread = false;
        Thread leftWorker = null;

       
        if (depth < maxDepth && threadPermits.tryAcquire()) {
            spawnedThread = true;
            leftWorker = new Thread(() -> {
                try {
                    sortRange(lo, mid, depth + 1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    threadPermits.release();
                }
            }, "MergeWorker-d" + depth);
            leftWorker.start();
        } else {
            sortRange(lo, mid, depth + 1);
        }

        
        sortRange(mid + 1, hi, depth + 1);

        if (spawnedThread) {
            leftWorker.join(); // sincronização: espera a metade esquerda terminar
        }

        merge(lo, mid, hi);
    }

    private void merge(int lo, int mid, int hi) {
        System.arraycopy(arr, lo, temp, lo, hi - lo + 1);

        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            comparisons.incrementAndGet();
            if (temp[i] <= temp[j]) {
                arr[k++] = temp[i++];
            } else {
                arr[k++] = temp[j++];
            }
        }
        while (i <= mid) arr[k++] = temp[i++];
        while (j <= hi) arr[k++] = temp[j++];

        merges.incrementAndGet();
    }
}
