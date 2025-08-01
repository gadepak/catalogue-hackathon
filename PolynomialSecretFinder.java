import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class PolynomialSecretFinder {

    static class Point {
        BigInteger x;
        BigInteger y;
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {
        // Read entire JSON file into a string
        String content = new String(Files.readAllBytes(Paths.get("input.json"))).trim();

        // Remove outer { }
        content = content.substring(1, content.length() - 1).trim();

        // Store base/value pairs keyed by x
        Map<Integer, String[]> data = new LinkedHashMap<>();

        int n = 0, k = 0;
        Integer currentKey = null;

        // Split into lines
        String[] lines = content.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("\"n\"")) {
                n = Integer.parseInt(line.split(":")[1].replace(",", "").trim());
            } else if (line.startsWith("\"k\"")) {
                k = Integer.parseInt(line.split(":")[1].replace(",", "").trim());
            } else if (line.matches("\"\\d+\"\\s*:\\s*\\{")) {
                currentKey = Integer.parseInt(line.replaceAll("\"", "").replace(":", "").replace("{", "").trim());
            } else if (line.startsWith("\"base\"")) {
                String base = line.split(":")[1].replace(",", "").replace("\"", "").trim();
                data.put(currentKey, new String[]{base, null});
            } else if (line.startsWith("\"value\"")) {
                String value = line.split(":")[1].replace("\"", "").replace(",", "").trim();
                data.get(currentKey)[1] = value;
            }
        }

        // Convert to Point list
        List<Point> points = new ArrayList<>();
        for (Map.Entry<Integer, String[]> entry : data.entrySet()) {
            int x = entry.getKey();
            int base = Integer.parseInt(entry.getValue()[0]);
            String valueStr = entry.getValue()[1];
            BigInteger y = new BigInteger(valueStr, base);
            points.add(new Point(BigInteger.valueOf(x), y));
        }

        // ✅ Sort by x before picking first k points
        points.sort(Comparator.comparing(p -> p.x));

        // Take first k points
        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            xs.add(points.get(i).x);
            ys.add(points.get(i).y);
        }

        // Lagrange interpolation at x = 0
        BigInteger secret = lagrangeInterpolationAtZero(xs, ys);
        System.out.println("Secret (c) = " + secret);
    }

    private static BigInteger lagrangeInterpolationAtZero(List<BigInteger> xs, List<BigInteger> ys) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < xs.size(); i++) {
            BigInteger xi = xs.get(i);
            BigInteger yi = ys.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < xs.size(); j++) {
                if (i != j) {
                    BigInteger xj = xs.get(j);
                    numerator = numerator.multiply(xj.negate()); // (0 - xj)
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }
            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
}
