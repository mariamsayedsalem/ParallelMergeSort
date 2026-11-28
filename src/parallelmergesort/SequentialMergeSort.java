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
}