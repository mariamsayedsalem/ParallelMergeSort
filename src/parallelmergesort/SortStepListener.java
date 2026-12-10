package parallelmergesort;

public interface SortStepListener {
    void onStep(int[] array, int left, int mid, int right,
                int position, String type);
}
