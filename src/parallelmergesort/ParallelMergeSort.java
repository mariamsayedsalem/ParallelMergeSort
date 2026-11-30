/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package parallelmergesort;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

/**
 * Parallel merge sort using the Fork/Join framework.
 *
 * Design:
 *  - One shared auxiliary array (allocated once) -> no per-call copying/allocation.
 *  - Each task works on a disjoint range [left, right], so there are no races.
 *  - Below THRESHOLD we fall back to the sequential merge sort to avoid
 *    task-creation overhead (task explosion).
 */
public class ParallelMergeSort implements SortAlgorithm {

    public static final int DEFAULT_THRESHOLD = 8_192;

    private final int threshold;
    private final ForkJoinPool pool;

    public ParallelMergeSort() {
        this(DEFAULT_THRESHOLD, Runtime.getRuntime().availableProcessors());
    }

    public ParallelMergeSort(int threshold, int parallelism) {
        if (threshold < 1) {
            throw new IllegalArgumentException("threshold must be >= 1");
        }
        if (parallelism < 1) {
            throw new IllegalArgumentException("parallelism must be >= 1");
        }
        this.threshold = threshold;
        this.pool = new ForkJoinPool(parallelism);
    }

    @Override
    public void sort(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }
        int[] aux = new int[array.length];
        pool.invoke(new SortTask(array, aux, 0, array.length - 1, threshold));
    }

    public int getThreshold() {
        return threshold;
    }

    public int getParallelism() {
        return pool.getParallelism();
    }

    public void shutdown() {
        pool.shutdown();
    }

    private static final class SortTask extends RecursiveAction {

        private final int[] array;
        private final int[] aux;
        private final int left;
        private final int right;
        private final int threshold;

        SortTask(int[] array, int[] aux, int left, int right, int threshold) {
            this.array = array;
            this.aux = aux;
            this.left = left;
            this.right = right;
            this.threshold = threshold;
        }

        @Override
        protected void compute() {
            int size = right - left + 1;
            if (size <= threshold) {
                sequentialSort(array, aux, left, right);
                return;
            }

            int mid = left + (right - left) / 2;
            SortTask leftTask = new SortTask(array, aux, left, mid, threshold);
            SortTask rightTask = new SortTask(array, aux, mid + 1, right, threshold);

            leftTask.fork();
            rightTask.compute();
            leftTask.join();

            if (array[mid] <= array[mid + 1]) {
                return;
            }
            merge(array, aux, left, mid, right);
        }
    }

    private static void sequentialSort(int[] array, int[] aux, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        sequentialSort(array, aux, left, mid);
        sequentialSort(array, aux, mid + 1, right);
        if (array[mid] <= array[mid + 1]) {
            return;
        }
        merge(array, aux, left, mid, right);
    }

    private static void merge(int[] array, int[] aux, int left, int mid, int right) {
        System.arraycopy(array, left, aux, left, right - left + 1);
        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            if (aux[i] <= aux[j]) {
                array[k++] = aux[i++];
            } else {
                array[k++] = aux[j++];
            }
        }
        while (i <= mid) {
            array[k++] = aux[i++];
        }
    }
}
