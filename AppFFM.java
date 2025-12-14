import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.Arrays;

public class AppFFM {
    
    public static void main(String[] args) throws Throwable {
        System.loadLibrary("mylib"); 
        
        Linker linker = Linker.nativeLinker();
        SymbolLookup lookup = SymbolLookup.loaderLookup();

        MethodHandle meanMH = linker.downcallHandle(
            lookup.find("mean").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        );
        
        MethodHandle varianceMH = linker.downcallHandle(
            lookup.find("variance").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        );

        MethodHandle medianMH = linker.downcallHandle(
            lookup.find("median").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        );

        double[] data = {1.0, 5.0, 3.0, 4.0, 2.0};
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment dataSeg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, data);
            
            double mean = (double) meanMH.invoke(dataSeg, data.length);
            System.out.println("Mean: " + mean);
            
            double variance = (double) varianceMH.invoke(dataSeg, data.length);
            System.out.println("Variance: " + variance);
            
            double median = (double) medianMH.invoke(dataSeg, data.length);
            System.out.println("Median: " + median);
        }

        MethodHandle convolveMH = linker.downcallHandle(
            lookup.find("convolve1D").orElseThrow(),
            FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
        );

        MethodHandle movingAverageMH = linker.downcallHandle(
            lookup.find("moving_average").orElseThrow(),
            FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
        );

        double[] signal = {1, 2, 3, 4, 5};
        double[] kernel = {0.5, 0.5};
        
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment sSeg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, signal);
            MemorySegment kSeg = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, kernel);
            
            int resLenConv = signal.length + kernel.length - 1;
            MemorySegment outConv = arena.allocate(ValueLayout.JAVA_DOUBLE, resLenConv);
            
            convolveMH.invoke(sSeg, signal.length, kSeg, kernel.length, outConv);
            System.out.println("Convolve: " + Arrays.toString(outConv.toArray(ValueLayout.JAVA_DOUBLE)));
            
            int windowSize = 3;
            int resLenAvg = signal.length - windowSize + 1;
            MemorySegment outAvg = arena.allocate(ValueLayout.JAVA_DOUBLE, resLenAvg);
            
            movingAverageMH.invoke(sSeg, signal.length, windowSize, outAvg);
            System.out.println("Moving Average (w=3): " + Arrays.toString(outAvg.toArray(ValueLayout.JAVA_DOUBLE)));
        }

        GroupLayout pointLayout = MemoryLayout.structLayout(
            ValueLayout.JAVA_DOUBLE.withName("x"),
            ValueLayout.JAVA_DOUBLE.withName("y")
        );

        MethodHandle distanceMH = linker.downcallHandle(
            lookup.find("distance").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, pointLayout, pointLayout)
        );
        
        MethodHandle angleMH = linker.downcallHandle(
            lookup.find("angle").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, pointLayout, pointLayout)
        );
        
        MethodHandle dotProductMH = linker.downcallHandle(
            lookup.find("dot_product").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_DOUBLE, pointLayout, pointLayout)
        );

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment p1 = arena.allocate(pointLayout);
            p1.set(ValueLayout.JAVA_DOUBLE, 0, 1.0); 
            p1.set(ValueLayout.JAVA_DOUBLE, 8, 0.0); 
            
            MemorySegment p2 = arena.allocate(pointLayout);
            p2.set(ValueLayout.JAVA_DOUBLE, 0, 0.0); 
            p2.set(ValueLayout.JAVA_DOUBLE, 8, 1.0); 
            
            System.out.println("Point 1: (1.0, 0.0)");
            System.out.println("Point 2: (0.0, 1.0)");
            
            double dist = (double) distanceMH.invoke(p1, p2);
            System.out.println("Distance: " + dist);
            
            double ang = (double) angleMH.invoke(p1, p2);
            System.out.println("Angle: " + ang);
            
            double dot = (double) dotProductMH.invoke(p1, p2);
            System.out.println("Dot Product: " + dot);
        }
    }
}
