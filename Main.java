import java.util.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.math.BigInteger;


public class Main {
    public static void main(String[] args) {
        String filename = args.length > 0 ? args[0] : "input.json";
        try {
            String content = Files.readString(Paths.get(filename));
            Pattern entryP = Pattern.compile("\\s*\"(\\d+)\"\\s*:\\s*\\{");
            Pattern baseP = Pattern.compile(".*\"base\"\\s*:\\s*\"(\\d+)\".*");
            Pattern valP = Pattern.compile(".*\"value\"\\s*:\\s*\"([^\"]+)\".*");
            List<String> objects = new ArrayList<>();
            int level = 0, start = 0;
            for (int i = 0; i < content.length(); i++) {
                char c = content.charAt(i);
                if (c == '{') {
                    if (level == 0) start = i;
                    level++;
                } else if (c == '}') {
                    level--;
                    if (level == 0) {
                        objects.add(content.substring(start, i + 1));
                    }
                }
            }
            int caseNum = 1;
            for (String obj : objects) {
                List<String> lines = Arrays.asList(obj.split("\\r?\\n"));
                List<double[]> points = new ArrayList<>();
                for (int i = 0; i < lines.size(); i++) {
                    Matcher m = entryP.matcher(lines.get(i));
                    if (m.matches()) {
                        int x = Integer.parseInt(m.group(1));
                        Matcher mb = baseP.matcher(lines.get(i+1));
                        int base = mb.matches() ? Integer.parseInt(mb.group(1)) : 10;
                        Matcher mv = valP.matcher(lines.get(i+2));
                        String str = mv.matches() ? mv.group(1) : "0";
                        BigInteger yBI = new BigInteger(str, base);
                        double y = yBI.doubleValue();
                        points.add(new double[]{x, y});
                    }
                }
                if (points.size() < 3) {
                    System.err.printf("Test case %d: Not enough points to determine coefficients.\n", caseNum);
                } else {
                    // Compute coefficients via Lagrange interpolation
                    double[] coeffs = lagrange(points);
                    System.out.printf("Test case %d: a = %f, b = %f, c = %f%n", caseNum, coeffs[0], coeffs[1], coeffs[2]);
                }
                caseNum++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static double[] lagrange(List<double[]> points) {
        double x0 = points.get(0)[0], y0 = points.get(0)[1];
        double x1 = points.get(1)[0], y1 = points.get(1)[1];
        double x2 = points.get(2)[0], y2 = points.get(2)[1];
        double d0 = (x0 - x1) * (x0 - x2);
        double d1 = (x1 - x0) * (x1 - x2);
        double d2 = (x2 - x0) * (x2 - x1);
        double a = y0 / d0 + y1 / d1 + y2 / d2;
        double b = -y0 * (x1 + x2) / d0 - y1 * (x0 + x2) / d1 - y2 * (x0 + x1) / d2;
        double c = y0 * (x1 * x2) / d0 + y1 * (x0 * x2) / d1 + y2 * (x0 * x1) / d2;
        return new double[]{a, b, c};
    }
}
