import java.util.Arrays;

public class AppJNI {
    static {
        System.loadLibrary("appjni"); 
    }

    public native double mean(double[] data);
    public native double variance(double[] data);
    public native double median(double[] data);

    public native double[] convolve1D(double[] signal, double[] kernel);
    public native double[] movingAverage(double[] signal, int windowSize);

    public native double distance(double x1, double y1, double x2, double y2);
    public native double angle(double x1, double y1, double x2, double y2);
    public native double dotProduct(double x1, double y1, double x2, double y2);

    public static void main(String[] args) {
        AppJNI app = new AppJNI();

        double[] data = {1.0, 5.0, 3.0, 4.0, 2.0};
        System.out.println("Data: " + Arrays.toString(data));
        System.out.println("Mean: " + app.mean(data));
        System.out.println("Variance: " + app.variance(data));
        System.out.println("Median: " + app.median(data.clone())); 

        double[] signal = {1, 2, 3, 4, 5};
        double[] kernel = {0.5, 0.5};
        System.out.println("Signal: " + Arrays.toString(signal));
        System.out.println("Kernel: " + Arrays.toString(kernel));
        System.out.println("Convolve: " + Arrays.toString(app.convolve1D(signal, kernel)));
        System.out.println("Moving Average (w=3): " + Arrays.toString(app.movingAverage(signal, 3)));

        double x1 = 1, y1 = 0;
        double x2 = 0, y2 = 1;
        System.out.println("Point 1: (" + x1 + ", " + y1 + ")");
        System.out.println("Point 2: (" + x2 + ", " + y2 + ")");
        System.out.println("Distance: " + app.distance(x1, y1, x2, y2));
        System.out.println("Angle: " + app.angle(x1, y1, x2, y2));
        System.out.println("Dot Product: " + app.dotProduct(x1, y1, x2, y2));
    }
}
