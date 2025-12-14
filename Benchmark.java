import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.Random;

public class Benchmark {

    static final int ARRAY_SIZE = 1_000_000;
    static final int ITERATIONS = 1000;

    public static void main(String[] args) throws Throwable {
        System.out.println("Preparing Benchmark...");
        
        double[] data = new double[ARRAY_SIZE];
        Random rand = new Random();
        for (int i = 0; i < ARRAY_SIZE; i++) {
            data[i] = rand.nextDouble();
        }

        AppJNI appJNI = new AppJNI(); 

        System.loadLibrary("mylib");
        Linker linker = Linker.nativeLinker();
        SymbolLookup lookup = SymbolLookup.loaderLookup();
        MethodHandle meanMH = linker.downcallHandle(
            lookup.find("mean").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        );

        System.out.println("Starting Benchmark (Array Size: " + ARRAY_SIZE + ", Iterations: " + ITERATIONS + ")");

        System.out.println("Warming up...");
        for (int i = 0; i < 100; i++) {
            appJNI.mean(data);
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, data);
                meanMH.invoke(seg, data.length);
            }
        }

        System.out.println("Benchmarking JNI...");
        long startJNI = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            appJNI.mean(data);
        }
        long endJNI = System.nanoTime();
        double timeJNI = (endJNI - startJNI) / 1e9;
        System.out.println("JNI Time: " + timeJNI + " s");

        System.out.println("Benchmarking FFM...");
        long startFFM = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, data);
                meanMH.invoke(seg, data.length);
            }
        }
        long endFFM = System.nanoTime();
        double timeFFM = (endFFM - startFFM) / 1e9;
        System.out.println("FFM Time: " + timeFFM + " s");
        
        System.out.println("Benchmarking FFM (Off-heap reuse)...");
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment seg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, data);
            long startFFM2 = System.nanoTime();
            for (int i = 0; i < ITERATIONS; i++) {
                meanMH.invoke(seg, data.length);
            }
            long endFFM2 = System.nanoTime();
            double timeFFM2 = (endFFM2 - startFFM2) / 1e9;
            System.out.println("FFM (Reuse) Time: " + timeFFM2 + " s");
        }
    }
}
