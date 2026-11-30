/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parallelmergesort;

import java.util.Arrays;

/**
 * Unified CLI runner.
 *
 * Usage:
 *   java parallelmergesort.Main [--size N] [--pattern random|sorted|reverse|duplicates|equal|nearly|extremes]
 *                               [--threshold T] [--threads P] [--seed S] [--runs R]
 */
public class Main {

    public static void main(String[] args) {
        int size = 5_000_000;
        String pattern = "random";
        int threshold = ParallelMergeSort.DEFAULT_THRESHOLD;
        int threads = Runtime.getRuntime().availableProcessors();
        long seed = 42;
        int runs = 5;

        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--size":      size = Integer.parseInt(args[++i]); break;
                    case "--pattern":   pattern = args[++i]; break;
                    case "--threshold": threshold = Integer.parseInt(args[++i]); break;
                    case "--threads":   threads = Integer.parseInt(args[++i]); break;
                    case "--seed":      seed = Long.parseLong(args[++i]); break;
                    case "--runs":      runs = Integer.parseInt(args[++i]); break;
                    case "--help":      printUsage(); return;
                    default:
                        System.err.println("Unknown option: " + args[i]);
                        printUsage();
                        System.exit(2);
                }
            }
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            System.err.println("Invalid arguments: " + e.getMessage());
            printUsage();
            System.exit(2);
        }

        int[] original = generate(pattern, size, seed);

        SortAlgorithm sequential = new SequentialMergeSort();
        ParallelMergeSort parallel = new ParallelMergeSort(threshold, threads);

        System.out.printf("Pattern=%s  n=%d  threshold=%d  threads=%d  runs=%d%n",
                pattern, size, threshold, threads, runs);

        int[] expected = original.clone();
        Arrays.sort(expected);

        for (int w = 0; w < 2; w++) {
            sequential.sort(original.clone());
            parallel.sort(original.clone());
        }

        double seqTotal = 0;
        double parTotal = 0;
        boolean allOk = true;

        for (int r = 1; r <= runs; r++) {
            int[] a = original.clone();
            long t0 = System.nanoTime();
            sequential.sort(a);
            double seqMs = (System.nanoTime() - t0) / 1e6;
            boolean okSeq = Arrays.equals(a, expected);

            int[] b = original.clone();
            t0 = System.nanoTime();
            parallel.sort(b);
            double parMs = (System.nanoTime() - t0) / 1e6;
            boolean okPar = Arrays.equals(b, expected);

            allOk &= okSeq && okPar;
            seqTotal += seqMs;
            parTotal += parMs;
            System.out.printf("Run %d: sequential=%.2f ms  parallel=%.2f ms  valid=%s%n",
                    r, seqMs, parMs, (okSeq && okPar) ? "yes" : "NO");
        }

        double seqAvg = seqTotal / runs;
        double parAvg = parTotal / runs;
        System.out.printf("%nAverage: sequential=%.2f ms  parallel=%.2f ms  speedup=%.2fx%n",
                seqAvg, parAvg, seqAvg / parAvg);
        System.out.println("Results match Arrays.sort(): " + (allOk ? "YES" : "NO"));

        parallel.shutdown();
        if (!allOk) {
            System.exit(1);
        }
    }

    private static int[] generate(String pattern, int n, long seed) {
        switch (pattern) {
            case "random":     return ArrayGenerator.random(n, seed);
            case "sorted":     return ArrayGenerator.sorted(n);
            case "reverse":    return ArrayGenerator.reverse(n);
            case "duplicates": return ArrayGenerator.duplicates(n, 10, seed);
            case "equal":      return ArrayGenerator.allEqual(n, 7);
            case "nearly":     return ArrayGenerator.nearlySorted(n, Math.max(1, n / 100), seed);
            case "extremes":   return ArrayGenerator.extremes(n, seed);
            default:
                throw new IllegalArgumentException("Unknown pattern: " + pattern);
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java parallelmergesort.Main [--size N] "
                + "[--pattern random|sorted|reverse|duplicates|equal|nearly|extremes] "
                + "[--threshold T] [--threads P] [--seed S] [--runs R]");
    }
}
