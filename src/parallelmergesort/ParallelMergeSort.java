/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package parallelmergesort;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

 // Parallel merge sort using the Fork/Join framework.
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

        pool.invoke(new SortTask(
                array, aux, 0, array.length - 1, threshold, null
        ));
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

        // VISUALIZER: receives sorting steps
        private final SortStepListener listener;

        SortTask(int[] array, int[] aux, int left, int right,
                 int threshold, SortStepListener listener) {
            this.array = array;
            this.aux = aux;
            this.left = left;
            this.right = right;
            this.threshold = threshold;
            this.listener = listener;
        }

        @Override
        protected void compute() {
            int size = right - left + 1;

            if (size <= threshold) {
                sequentialSort(array, aux, left, right, listener);
                return;
            }

            int mid = left + (right - left) / 2;

            // VISUALIZER: show division
            if (listener != null) {
                listener.onStep(
                        array.clone(), left, mid, right, -1, "DIVIDE"
                );
            }

            SortTask leftTask = new SortTask(
                    array, aux, left, mid, threshold, listener
            );

            SortTask rightTask = new SortTask(
                    array, aux, mid + 1, right, threshold, listener
            );

            leftTask.fork();
            rightTask.compute();
            leftTask.join();

            if (array[mid] <= array[mid + 1]) {
                return;
            }

            merge(array, aux, left, mid, right, listener);
        }
    }

    // Original sequential sorting method
    private static void sequentialSort(
            int[] array, int[] aux, int left, int right) {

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

    // Original merge method
    private static void merge(
            int[] array, int[] aux, int left, int mid, int right) {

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

    //visualizer sec
    public void sortWithSteps(int[] array, SortStepListener listener) {
        if (array == null || array.length <= 1) {
            return;
        }

        int[] aux = new int[array.length];

        pool.invoke(new SortTask(
                array, aux, 0, array.length - 1, threshold, listener
        ));
    }

    private static void sequentialSort(
            int[] array, int[] aux,
            int left, int right, SortStepListener listener) {

        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;

        if (listener != null) {
            listener.onStep(
                    array.clone(), left, mid, right, -1, "DIVIDE"
            );
        }

        sequentialSort(array, aux, left, mid, listener);
        sequentialSort(array, aux, mid + 1, right, listener);

        if (array[mid] <= array[mid + 1]) {
            return;
        }

        merge(array, aux, left, mid, right, listener);
    }

    private static void merge(
            int[] array, int[] aux,
            int left, int mid, int right, SortStepListener listener) {

        System.arraycopy(array, left, aux, left, right - left + 1);

        if (listener != null) {
            listener.onStep(
                    array.clone(), left, mid, right, -1, "MERGE"
            );
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (aux[i] <= aux[j]) {
                array[k] = aux[i++];
            } else {
                array[k] = aux[j++];
            }

            if (listener != null) {
                listener.onStep(
                        array.clone(), left, mid, right, k, "WRITE"
                );
            }

            k++;
        }

        while (i <= mid) {
            array[k] = aux[i++];

            if (listener != null) {
                listener.onStep(
                        array.clone(), left, mid, right, k, "WRITE"
                );
            }

            k++;
        }
    }
}

