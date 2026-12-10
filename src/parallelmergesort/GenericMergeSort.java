package parallelmergesort;
import java.util.Arrays;
import java.util.Comparator;
//bonus: merge sort any type of object,by comparator
public class GenericMergeSort<T> {

    private final Comparator<T> comparator;
    private long comparisons = 0;

    public GenericMergeSort(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    public long getComparisons() {
        return comparisons;
    }

    public void sort(T[] array) {
        comparisons = 0;
        if (array.length > 1) {
            mergeSort(array, array.clone(), 0, array.length - 1);
        }
    }

    private void mergeSort(T[] array, T[] aux, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(array, aux, left, mid);
        mergeSort(array, aux, mid + 1, right);

        System.arraycopy(array, left, aux, left, right - left + 1);
        int i = left, j = mid + 1, k = left;
        while (i <= mid && j <= right) {
            comparisons++;                                   // count one comparison
            if (comparator.compare(aux[i], aux[j]) <= 0) {   // <= keeps equal items in order
                array[k++] = aux[i++];
            } else {
                array[k++] = aux[j++];
            }
        }
        while (i <= mid) {
            array[k++] = aux[i++];
        }
    }

    //test object to sort 
    public static class Student {
        final String name;
        final int grade;

        Student(String name, int grade) {
            this.name = name;
            this.grade = grade;
        }

        @Override
        public String toString() {
            return name + "(" + grade + ")";
        }
    }

    // demo:run class  
    public static void main(String[] args) {
        Student[] students = {
            new Student("Mariam", 85), new Student("Omar", 92), new Student("Salma", 85),
            new Student("Ali", 70), new Student("Nour", 92), new Student("Hana", 60)
        };
        System.out.println("Original:  " + Arrays.toString(students));

        // by grade
        GenericMergeSort<Student> byGrade =
                new GenericMergeSort<>((a, b) -> Integer.compare(a.grade, b.grade));
        Student[] copy1 = students.clone();
        byGrade.sort(copy1);
        System.out.println("By grade:  " + Arrays.toString(copy1) + "  comparisons = " + byGrade.getComparisons());

        //by name
        GenericMergeSort<Student> byName =
                new GenericMergeSort<>((a, b) -> a.name.compareTo(b.name));
        Student[] copy2 = students.clone();
        byName.sort(copy2);
        System.out.println("By name:   " + Arrays.toString(copy2) + "  comparisons = " + byName.getComparisons());
    }
}
