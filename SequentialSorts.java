
public class SequentialSorts {

    public static class Result {
        public final long comparisons;
        public final long operations;
        public Result(long comparisons, long operations) {
            this.comparisons = comparisons;
            this.operations = operations;
        }
    }

    public static Result bubbleSort(int[] arr) {
        long comparisons = 0, swaps = 0;
        int n = arr.length;
        for (int phase = 0; phase < n; phase++) {
            boolean trocou = false;
            for (int i = 0; i + 1 < n - phase; i++) {
                comparisons++;
                if (arr[i] > arr[i + 1]) {
                    int tmp = arr[i];
                    arr[i] = arr[i + 1];
                    arr[i + 1] = tmp;
                    swaps++;
                    trocou = true;
                }
            }
            if (!trocou) break;
        }
        return new Result(comparisons, swaps);
    }

    public static Result mergeSort(int[] arr) {
        int[] temp = new int[arr.length];
        long[] counters = new long[2]; // [comparisons, merges]
        mergeSortRec(arr, temp, 0, arr.length - 1, counters);
        return new Result(counters[0], counters[1]);
    }

    private static void mergeSortRec(int[] arr, int[] temp, int lo, int hi, long[] counters) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSortRec(arr, temp, lo, mid, counters);
        mergeSortRec(arr, temp, mid + 1, hi, counters);

        System.arraycopy(arr, lo, temp, lo, hi - lo + 1);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            counters[0]++;
            if (temp[i] <= temp[j]) arr[k++] = temp[i++];
            else arr[k++] = temp[j++];
        }
        while (i <= mid) arr[k++] = temp[i++];
        while (j <= hi) arr[k++] = temp[j++];
        counters[1]++;
    }
}
