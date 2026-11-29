package parallelmergesort;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;


public class SortValidationTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Map<String, SortAlgorithm> sorters = new LinkedHashMap<>();
        sorters.put("Sequential", new SequentialMergeSort());
        // sorters.put("Parallel", new ParallelMergeSort());

        check("empty", ArrayGenerator.empty(), sorters);
        check("single", ArrayGenerator.single(42), sorters);

        int[] sizes = {2, 3, 10, 101, 1_000, 100_000, 1_000_000};
        for (int n : sizes) {
            check("random", ArrayGenerator.random(n, 42), sorters);
            check("sorted", ArrayGenerator.sorted(n), sorters);
            check("reverse", ArrayGenerator.reverse(n), sorters);
            check("duplicates", ArrayGenerator.duplicates(n, 10, 42), sorters);
            check("allEqual", ArrayGenerator.allEqual(n, 7), sorters);
            check("nearlySorted", ArrayGenerator.nearlySorted(n, Math.max(1, n / 100), 42), sorters);
            check("extremes", ArrayGenerator.extremes(n, 42), sorters);
        }

        System.out.printf("%nTotal: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String pattern, int[] original, Map<String, SortAlgorithm> sorters) {
        int[] expected = original.clone();
        Arrays.sort(expected); 

        for (Map.Entry<String, SortAlgorithm> entry : sorters.entrySet()) {
            int[] copy = original.clone(); 
            boolean ok;
            String reason = "";
            try {
                entry.getValue().sort(copy);
                ok = Arrays.equals(expected, copy);
                if (!ok) {
                    reason = " (output differs from Arrays.sort)";
                }
            } catch (Exception | StackOverflowError ex) {
                ok = false;
                reason = " (threw " + ex + ")";
            }

            if (ok) {
                passed++;
            } else {
                failed++;
            }
            System.out.printf("[%s] %-10s %-12s n=%-8d%s%n",
                    ok ? "PASS" : "FAIL", entry.getKey(), pattern, original.length, reason);
        }
    }
}
