import java.util.Arrays;
import java.util.Random;


public class Utils {

    private static final Object PRINT_LOCK = new Object();

    public static void log(String msg) {
        synchronized (PRINT_LOCK) {
            System.out.println(msg);
        }
    }

    public static int[] generateArray(int size, long seed) {
        Random rng = new Random(seed);
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = rng.nextInt(1_000_000);
        }
        return arr;
    }

    public static int[] copyOf(int[] arr) {
        return Arrays.copyOf(arr, arr.length);
    }

    public static boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) return false;
        }
        return true;
    }

    public static String preview(int[] arr, int n) {
        StringBuilder sb = new StringBuilder("[");
        int limit = Math.min(n, arr.length);
        for (int i = 0; i < limit; i++) {
            sb.append(arr[i]);
            if (i < limit - 1) sb.append(", ");
        }
        if (arr.length > limit) sb.append(", ...");
        sb.append("]");
        return sb.toString();
    }
}
