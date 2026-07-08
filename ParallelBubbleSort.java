import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicLong;


public class ParallelBubbleSort {

    public static class Result {
        public final long comparisons;
        public final long swaps;
        public Result(long comparisons, long swaps) {
            this.comparisons = comparisons;
            this.swaps = swaps;
        }
    }

    public static Result sort(int[] arr, int numThreads) throws InterruptedException {
        int n = arr.length;
        if (n < 2) return new Result(0, 0);

        // Não faz sentido ter mais threads do que pares a comparar
        int maxUsefulThreads = Math.max(1, n / 2);
        int threadCount = Math.max(1, Math.min(numThreads, maxUsefulThreads));

        AtomicLong comparisons = new AtomicLong(0);
        AtomicLong swaps = new AtomicLong(0);

        // Barreira: sincroniza a passagem de uma fase para a outra
        // entre todas as worker threads.
        CyclicBarrier barrier = new CyclicBarrier(threadCount);

        Thread[] workers = new Thread[threadCount];
        for (int t = 0; t < threadCount; t++) {
            final int tid = t;
            workers[t] = new Thread(() -> {
                for (int phase = 0; phase < n; phase++) {
                    int start = (phase % 2 == 0) ? 0 : 1;

                    
                    for (int i = start + tid * 2; i + 1 < n; i += threadCount * 2) {
                        comparisons.incrementAndGet();
                        if (arr[i] > arr[i + 1]) {
                            int tmp = arr[i];
                            arr[i] = arr[i + 1];
                            arr[i + 1] = tmp;
                            swaps.incrementAndGet();
                        }
                    }

                    try {
                        barrier.await(); // espera todas as threads terminarem a fase
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    } catch (BrokenBarrierException e) {
                        return;
                    }
                }
            }, "BubbleWorker-" + t);
        }

        for (Thread w : workers) w.start();
        for (Thread w : workers) w.join();

        return new Result(comparisons.get(), swaps.get());
    }
}
