package parallelmergesort;

import java.util.Arrays;
import java.util.Random;


public final class ArrayGenerator {

    private ArrayGenerator() {
    }

    public static int[] random(int n, long seed) {
        checkSize(n);
        Random rnd = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = rnd.nextInt();
        }
        return a;
    }

    public static int[] sorted(int n) {
        checkSize(n);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = i;
        }
        return a;
    }

    public static int[] reverse(int n) {
        checkSize(n);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = n - i;
        }
        return a;
    }

    public static int[] duplicates(int n, int distinctValues, long seed) {
        checkSize(n);
        if (distinctValues <= 0) {
            throw new IllegalArgumentException("distinctValues must be > 0");
        }
        Random rnd = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = rnd.nextInt(distinctValues);
        }
        return a;
    }

    public static int[] allEqual(int n, int value) {
        checkSize(n);
        int[] a = new int[n];
        Arrays.fill(a, value);
        return a;
    }

    public static int[] nearlySorted(int n, int swaps, long seed) {
        int[] a = sorted(n);
        if (n < 2) {
            return a;
        }
        Random rnd = new Random(seed);
        for (int s = 0; s < swaps; s++) {
            int i = rnd.nextInt(n);
            int j = rnd.nextInt(n);
            int tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
        return a;
    }

    public static int[] extremes(int n, long seed) {
        checkSize(n);
        int[] pool = {Integer.MIN_VALUE, Integer.MAX_VALUE, 0, -1, 1};
        Random rnd = new Random(seed);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = pool[rnd.nextInt(pool.length)];
        }
        return a;
    }

    public static int[] empty() {
        return new int[0];
    }

    public static int[] single(int value) {
        return new int[]{value};
    }

    private static void checkSize(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be >= 0, got " + n);
        }
    }
}
