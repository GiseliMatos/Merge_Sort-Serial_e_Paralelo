import java.util.Random;

public class ParallelMergeSort {

    public static void main(String[] args) throws InterruptedException {

        int size = 50_000_000; 
        int numThreads = 2; 
        int[] array = new int[size];
        Random rand = new Random();

        for (int i = 0; i < size; i++) {
            array[i] = rand.nextInt();
        }

        System.out.println("Array gerado com " + size + " elementos.");

        double start = System.currentTimeMillis();

        ParallelWorker[] threads = new ParallelWorker[numThreads];
        int chunk = size / numThreads;

        for (int i = 0; i < numThreads; i++) {
            int startIndex = i * chunk;
            int endIndex = (i == numThreads - 1) ? size - 1 : (startIndex + chunk - 1);
            threads[i] = new ParallelWorker(array, startIndex, endIndex);
            threads[i].start();
        }

        for (ParallelWorker thread : threads) {
            thread.join();
        }

        for (int i = 1; i < numThreads; i++) {
            int mid = (i * chunk) - 1;
            int right = (i == numThreads - 1) ? size - 1 : ((i + 1) * chunk) - 1;
            merge(array, 0, mid, right);
        }

        double end = System.currentTimeMillis();
        float time_t = (float) (end - start) / 1000;

        System.out.println("Merge Sort Paralelo concluído (" + numThreads + " threads).");
        System.out.println("Tempo decorrido: " + time_t + " segundos");

        // printArray(array);
    }

    public static void merge(int[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        int[] L = new int[n1];
        int[] R = new int[n2];

        for (int i = 0; i < n1; i++)
            L[i] = arr[left + i];
        for (int i = 0; i < n2; i++)
            R[i] = arr[mid + 1 + i];

        int i = 0, j = 0, k = left;

        while (i < n1 && j < n2) {
            if (L[i] <= R[j])
                arr[k++] = L[i++];
            else
                arr[k++] = R[j++];
        }

        while (i < n1)
            arr[k++] = L[i++];
        while (j < n2)
            arr[k++] = R[j++];
    }

    public static void printArray(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1)
                sb.append(", ");
        }
        System.out.println(sb.toString());
    }
}

class ParallelWorker extends Thread {
    private int[] arr;
    private int left, right;

    public ParallelWorker(int[] arr, int left, int right) {
        this.arr = arr;
        this.left = left;
        this.right = right;
    }

    public void run() {
        mergeSort(arr, left, right);
    }

    private void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            ParallelMergeSort.merge(arr, left, mid, right);
        }
    }
}