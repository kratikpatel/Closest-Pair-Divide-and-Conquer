import java.util.*;
import java.io.*;

class Point {
    double x, y;
    Point(double x, double y) {
        this.x = x;
        this.y = y;
    }
}

public class ClosestPair {

    // ---------------------- Utility Methods ----------------------

    // Generate random points
    static Point[] generatePoints(int n) {
        Random rand = new Random();
        Point[] pts = new Point[n];
        for (int i = 0; i < n; i++) {
            pts[i] = new Point(rand.nextDouble() * 10000,
                               rand.nextDouble() * 10000);
        }
        return pts;
    }

    // Euclidean distance
    static double distance(Point a, Point b) {
        double dx = a.x - b.x, dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Brute-force closest pair (O(n^2))
    static double bruteForce(Point[] pts) {
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < pts.length; i++) {
            for (int j = i + 1; j < pts.length; j++) {
                double d = distance(pts[i], pts[j]);
                if (d < min) min = d;
            }
        }
        return min;
    }

    // Helper to compute min distance in strip (points sorted by y)
    static double stripClosest(Point[] strip, int size, double d) {
        double min = d;
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size && (strip[j].y - strip[i].y) < min; j++) {
                double dist = distance(strip[i], strip[j]);
                if (dist < min) min = dist;
            }
        }
        return min;
    }

    // Recursive helper
    static double closestUtil(Point[] Px, Point[] Py, int n) {
    if (n <= 3)
        return bruteForce(Px);

    int mid = n / 2;
    Point midPoint = Px[mid];

    // Divide Py into two halves properly
    ArrayList<Point> Pyl = new ArrayList<>();
    ArrayList<Point> Pyr = new ArrayList<>();
    for (int i = 0; i < n; i++) {
        // Use < instead of <= to keep balance even with duplicate x
        if (Py[i].x < midPoint.x)
            Pyl.add(Py[i]);
        else
            Pyr.add(Py[i]);
    }

    Point[] leftPx = Arrays.copyOfRange(Px, 0, mid);
    Point[] rightPx = Arrays.copyOfRange(Px, mid, n);

    // Guard against empty halves
    if (leftPx.length == 0 || rightPx.length == 0)
        return bruteForce(Px);

    double dl = closestUtil(leftPx, Pyl.toArray(new Point[0]), leftPx.length);
    double dr = closestUtil(rightPx, Pyr.toArray(new Point[0]), rightPx.length);

    double d = Math.min(dl, dr);

    // Build strip of points within d of the midpoint line
    Point[] strip = new Point[n];
    int j = 0;
    for (int i = 0; i < n; i++) {
        if (Math.abs(Py[i].x - midPoint.x) < d)
            strip[j++] = Py[i];
    }

    return Math.min(d, stripClosest(strip, j, d));
}

    // Main Divide and Conquer wrapper
    static double closestPair(Point[] pts) {
        Point[] Px = pts.clone();
        Point[] Py = pts.clone();
        Arrays.sort(Px, Comparator.comparingDouble(p -> p.x));
        Arrays.sort(Py, Comparator.comparingDouble(p -> p.y));
        return closestUtil(Px, Py, pts.length);
    }

    // ---------------------- Experiment ----------------------

    public static void main(String[] args) throws Exception {
        int[] sizes = {100, 200, 400, 800, 1600, 3200, 6400};
        int trials = 5;

        System.out.println("n,DivideConquer(ms),BruteForce(ms)");
        for (int n : sizes) {
            double totalDC = 0, totalBF = 0;

            for (int t = 0; t < trials; t++) {
                Point[] pts = generatePoints(n);

                // Divide and Conquer
                long start = System.nanoTime();
                closestPair(pts);
                long end = System.nanoTime();
                totalDC += (end - start) / 1e6; // ms

                // Brute Force
                start = System.nanoTime();
                bruteForce(pts);
                end = System.nanoTime();
                totalBF += (end - start) / 1e6;

            }

            double avgDC = totalDC / trials;
            double avgBF = totalBF / trials;

            System.out.printf("%d,%.3f,%.3f%n", n, avgDC, avgBF);
        }
    }
}

