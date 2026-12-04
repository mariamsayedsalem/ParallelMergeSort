
package parallelmergesort;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;

public class SortBenchmark {

    private static final int WARMUP_RUNS = 3;

    private static final int MEASURED_RUNS = 5;

    private static final int[] SIZES = {
        10_000,
        100_000,
        1_000_000
    };

    private static final String[] PATTERNS = {
        "Random",
        "Sorted",
        "Reverse",
        "HeavyDuplicates"
    };

    public static void main(String[] args) {

        SortAlgorithm sequential =
                new SequentialMergeSort();

        ParallelMergeSort parallelSorter =
                new ParallelMergeSort();

        SortAlgorithm parallel = parallelSorter;

        SortAlgorithm javaSort =
                Arrays::sort;

        SortAlgorithm javaParallelSort =
                Arrays::parallelSort;

        try (PrintWriter writer =
             new PrintWriter(new FileWriter("results.csv"))) {

            writer.println(
                "Size,Pattern,Algorithm,Run,Time_ms"
            );

         
            for (int size : SIZES) {
              
                for (String pattern : PATTERNS) {

                    System.out.println("\n================================");
                    System.out.println("Array Size: " + size);
                    System.out.println("Pattern: " + pattern);
                    System.out.println("================================");

                    int[] original =
                            generateArray(size, pattern);

                    benchmark(
                        "SequentialMergeSort",
                        sequential,
                        original,
                        pattern,
                        writer
                    );

               
                    benchmark(
                        "ParallelMergeSort",
                        parallel,
                        original,
                        pattern,
                        writer
                    );

                    benchmark(
                        "Arrays.sort",
                        javaSort,
                        original,
                        pattern,
                        writer
                    );

               
                    benchmark(
                        "Arrays.parallelSort",
                        javaParallelSort,
                        original,
                        pattern,
                        writer
                    );
                }
            }

            System.out.println("\nBenchmark completed successfully!");
            System.out.println("Results saved in results.csv");

        } catch (IOException e) {

            System.err.println(
                "Error writing CSV file: " + e.getMessage()
            );

        } finally {

        
            parallelSorter.shutdown();
        }
    }

  
    private static int[] generateArray(
            int size, String pattern) {

        switch (pattern) {

            case "Random":
                return ArrayGenerator.random(size, 42);

            case "Sorted":
                return ArrayGenerator.sorted(size);

            case "Reverse":
                return ArrayGenerator.reverse(size);

            case "HeavyDuplicates":
                return ArrayGenerator.duplicates(
                    size, 10, 42
                );

            default:
                throw new IllegalArgumentException(
                    "Unknown pattern: " + pattern
                );
        }
    }


    private static void benchmark(
            String algorithmName,
            SortAlgorithm algorithm,
            int[] original,
            String pattern,
            PrintWriter writer) {

        int[] expected = original.clone();
        Arrays.sort(expected);

      

        for (int i = 0; i < WARMUP_RUNS; i++) {

            int[] copy = original.clone();

            algorithm.sort(copy);
        }

      

        double totalTime = 0;

        for (int run = 1; run <= MEASURED_RUNS; run++) {

        
            int[] copy = original.clone();

            long start = System.nanoTime();

            algorithm.sort(copy);

        
            long end = System.nanoTime();

         
            double elapsedMs =
                (end - start) / 1_000_000.0;

          
            if (!Arrays.equals(copy, expected)) {

                throw new RuntimeException(
                    algorithmName + " failed validation!"
                );
            }

            totalTime += elapsedMs;

            writer.println(
                original.length + "," +
                pattern + "," +
                algorithmName + "," +
                run + "," +
                elapsedMs
            );

            System.out.printf(
                "%s | Run %d | %.4f ms%n",
                algorithmName,
                run,
                elapsedMs
            );
        }


        double averageTime =
                totalTime / MEASURED_RUNS;

        writer.println(
            original.length + "," +
            pattern + "," +
            algorithmName + "," +
            "AVG," +
            averageTime
        );

        writer.flush();

        System.out.printf(
            "%s | Average: %.4f ms%n",
            algorithmName,
            averageTime
        );
    }
}
