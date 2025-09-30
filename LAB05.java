// Manuela Edmundo Moss - LAB05 - Comparativo Ordenação

import java.util.Arrays;
import java.util.Random;

public class LAB05 {

    static void swap(int[] a, int i, int j) {
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i-1] > a[i]) return false;
        }
        return true;
    }

    // Pivô = primeiro elemento
    static void quicksortFirst(int[] a, int left, int right) {
        if (left >= right) return; 
        int pivot = a[left]; 
        int i = left, j = right;
        while (i <= j) {
            while (i <= right && a[i] < pivot) i++; 
            while (j >= left && a[j] > pivot) j--; 
            if (i <= j) {
                swap(a, i, j);
                i++; j--;
            }
        }
        if (left < j) quicksortFirst(a, left, j);
        if (i < right) quicksortFirst(a, i, right);
    }

    // Pivô = último elemento
    static void quicksortLast(int[] a, int left, int right) {
        if (left >= right) return;
        int pivot = a[right]; 
        int i = left, j = right;
        while (i <= j) {
            while (i <= right && a[i] < pivot) i++;
            while (j >= left && a[j] > pivot) j--;
            if (i <= j) {
                swap(a, i, j);
                i++; j--;
            }
        }
        if (left < j) quicksortLast(a, left, j);
        if (i < right) quicksortLast(a, i, right);
    }

    // Pivô = elemento aleatório
    static Random rnd = new Random();
    static void quicksortRandom(int[] a, int left, int right) {
        if (left >= right) return;
        int pivot = a[left + rnd.nextInt(right - left + 1)]; 
        int i = left, j = right;
        while (i <= j) {
            while (i <= right && a[i] < pivot) i++;
            while (j >= left && a[j] > pivot) j--;
            if (i <= j) {
                swap(a, i, j);
                i++; j--;
            }
        }
        if (left < j) quicksortRandom(a, left, j);
        if (i < right) quicksortRandom(a, i, right);
    }

    // Pivô = mediana de três 
    static int medianOfThreeValue(int[] a, int left, int right) {
        int mid = (left + right) / 2;
        int x = a[left], y = a[mid], z = a[right];
        if ((x <= y && y <= z) || (z <= y && y <= x)) return y;
        if ((y <= x && x <= z) || (z <= x && x <= y)) return x;
        return z;
    }

    static void quicksortMedian3(int[] a, int left, int right) {
        if (left >= right) return;
        int pivot = medianOfThreeValue(a, left, right);
        int i = left, j = right;
        while (i <= j) {
            while (i <= right && a[i] < pivot) i++;
            while (j >= left && a[j] > pivot) j--;
            if (i <= j) {
                swap(a, i, j);
                i++; j--;
            }
        }
        if (left < j) quicksortMedian3(a, left, j);
        if (i < right) quicksortMedian3(a, i, right);
    }

    // medir tempo em milissegundos 
    static double measureMillis(Runnable task) {
        long t0 = System.nanoTime();
        task.run();
        long t1 = System.nanoTime();
        return (t1 - t0) / 1_000_000.0; 
    }

    static int[] generateOrdered(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        return a;
    }

    static int[] generateNearlyOrdered(int n) {
        int[] a = generateOrdered(n);
        int swaps = Math.max(1, n / 100);
        for (int k = 0; k < swaps; k++) {
            int i = rnd.nextInt(n);
            int j = rnd.nextInt(n);
            swap(a, i, j);
        }
        return a;
    }

    static int[] generateRandom(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = rnd.nextInt(n * 10); 
        return a;
    }

    public static void main(String[] args) {
        int[] sizes = {100, 1000, 10000}; 
        String[] scenarios = {"Ordered", "NearlyOrdered", "Random"};
        int repeats = 5; 

        System.out.println("QuickSort - comparação de estratégias de pivô");
        System.out.println("Repetições por caso: " + repeats);
        System.out.println("Formato: Tamanho | Cenario | Estrategia | AvgTime(ms)");

        for (int n : sizes) {
            for (String scenario : scenarios) {
                for (String strategy : new String[] {"First", "Last", "Random", "Median3"}) {
                    double sum = 0.0;
                    for (int r = 0; r < repeats; r++) {
                        int[] arr;
                        if (scenario.equals("Ordered")) arr = generateOrdered(n);
                        else if (scenario.equals("NearlyOrdered")) arr = generateNearlyOrdered(n);
                        else arr = generateRandom(n);

                        int[] arrCopy = Arrays.copyOf(arr, arr.length);

                        double timeMs = 0.0;
                        if (strategy.equals("First")) {
                            timeMs = measureMillis(() -> quicksortFirst(arrCopy, 0, arrCopy.length - 1));
                        } else if (strategy.equals("Last")) {
                            timeMs = measureMillis(() -> quicksortLast(arrCopy, 0, arrCopy.length - 1));
                        } else if (strategy.equals("Random")) {
                            timeMs = measureMillis(() -> quicksortRandom(arrCopy, 0, arrCopy.length - 1));
                        } else if (strategy.equals("Median3")) {
                            timeMs = measureMillis(() -> quicksortMedian3(arrCopy, 0, arrCopy.length - 1));
                        }

                        if (!isSorted(arrCopy)) {
                            System.err.println("ERRO: vetor não ordenado. Strategy=" + strategy + " n=" + n + " scenario=" + scenario);
                        }

                        sum += timeMs;
                    }
                    double avg = sum / repeats;
                    System.out.printf("%6d | %11s | %7s | %10.3f ms%n", n, scenario, strategy, avg);
                }
            }
        }
        System.out.println("Fim dos experimentos.");
    }
}
