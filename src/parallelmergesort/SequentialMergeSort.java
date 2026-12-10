/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package parallelmergesort;

/**
 *
 * @author marie
 */

public class SequentialMergeSort implements SortAlgorithm {

    @Override
    public void sort(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }
        int[] aux = new int[array.length];
        mergeSort(array, aux, 0, array.length - 1);
    }

    private void mergeSort(int[] array, int[] aux, int left, int right) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;

        mergeSort(array, aux, left, mid);
        mergeSort(array, aux, mid + 1, right);

        if (array[mid] <= array[mid + 1]) {
            return;
        }

        merge(array, aux, left, mid, right);
    }

    private void merge(int[] array, int[] aux, int left, int mid, int right) {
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
        if (array == null || array.length <= 1) return;

        int[] aux = new int[array.length];
        mergeSortWithSteps(array, aux, 0, array.length - 1, listener);
    }

    private void mergeSortWithSteps(int[] array, int[] aux,
            int left, int right, SortStepListener listener) {

        if (left >= right) return;

        int mid = left + (right - left) / 2;

        listener.onStep(array.clone(), left, mid, right, -1, "DIVIDE");

        mergeSortWithSteps(array, aux, left, mid, listener);
        mergeSortWithSteps(array, aux, mid + 1, right, listener);

        if (array[mid] <= array[mid + 1]) return;

        System.arraycopy(array, left, aux, left, right - left + 1);

        listener.onStep(array.clone(), left, mid, right, -1, "MERGE");

        int i = left, j = mid + 1, k = left;

        while (i <= mid && j <= right) {
            if (aux[i] <= aux[j]) {
                array[k] = aux[i++];
            } else {
                array[k] = aux[j++];
            }

            listener.onStep(array.clone(), left, mid, right, k, "WRITE");
            k++;
        }

        while (i <= mid) {
            array[k] = aux[i++];

            listener.onStep(array.clone(), left, mid, right, k, "WRITE");
            k++;
        }
    }
}
