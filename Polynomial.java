import java.io.*;
import java.util.*;

public class Polynomial {
    private double[] coeffs;
    private int[] exps;

    public Polynomial() {
        this.coeffs = new double[0];
        this.exps = new int[0];
    }

    public Polynomial(double[] inputCoeffs) {
        this.coeffs = new double[inputCoeffs.length];
        this.exps = new int[inputCoeffs.length];
        for (int idx = 0; idx < inputCoeffs.length; idx++) {
            this.coeffs[idx] = inputCoeffs[idx];
            this.exps[idx] = idx;
        }
        simplifyTerms();
    }

    public Polynomial(double[] inputCoeffs, int[] inputExps) {
        if (inputCoeffs.length != inputExps.length) {
            throw new IllegalArgumentException("Mismatched lengths.");
        }
        this.coeffs = Arrays.copyOf(inputCoeffs, inputCoeffs.length);
        this.exps = Arrays.copyOf(inputExps, inputExps.length);
        simplifyTerms();
    }

    public Polynomial(File inputFile) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(inputFile));
        String line = br.readLine();
        br.close();
        parsePolyString(line);
    }

    private void parsePolyString(String expr) {
        List<Double> parsedCoeffs = new ArrayList<>();
        List<Integer> parsedExps = new ArrayList<>();
        expr = expr.replace("-", "+-");
        if (expr.startsWith("+")) expr = expr.substring(1);
        String[] parts = expr.split("\\+");
        for (String t : parts) {
            if (t.isEmpty()) continue;
            double c;
            int e;
            if (!t.contains("x")) {
                c = Double.parseDouble(t);
                e = 0;
            } else {
                String[] segs = t.split("x");
                if (segs[0].equals("") || segs[0].equals("+")) c = 1;
                else if (segs[0].equals("-")) c = -1;
                else c = Double.parseDouble(segs[0]);
                if (segs.length == 1 || segs[1].equals("")) e = 1;
                else e = Integer.parseInt(segs[1]);
            }
            parsedCoeffs.add(c);
            parsedExps.add(e);
        }
        coeffs = new double[parsedCoeffs.size()];
        exps = new int[parsedExps.size()];
        for (int i = 0; i < parsedCoeffs.size(); i++) {
            coeffs[i] = parsedCoeffs.get(i);
            exps[i] = parsedExps.get(i);
        }
        simplifyTerms();
    }

    private void simplifyTerms() {
        Map<Integer, Double> merged = new HashMap<>();
        for (int i = 0; i < coeffs.length; i++) {
            merged.put(exps[i], merged.getOrDefault(exps[i], 0.0) + coeffs[i]);
        }
        merged.entrySet().removeIf(e -> Math.abs(e.getValue()) < 1e-10);
        List<Integer> sorted = new ArrayList<>(merged.keySet());
        Collections.sort(sorted);
        coeffs = new double[sorted.size()];
        exps = new int[sorted.size()];
        for (int i = 0; i < sorted.size(); i++) {
            exps[i] = sorted.get(i);
            coeffs[i] = merged.get(sorted.get(i));
        }
    }

    public Polynomial add(Polynomial otherPoly) {
        Map<Integer, Double> combined = new HashMap<>();
        for (int i = 0; i < coeffs.length; i++) {
            combined.put(exps[i], combined.getOrDefault(exps[i], 0.0) + coeffs[i]);
        }
        for (int j = 0; j < otherPoly.coeffs.length; j++) {
            combined.put(otherPoly.exps[j], combined.getOrDefault(otherPoly.exps[j], 0.0) + otherPoly.coeffs[j]);
        }
        return new Polynomial(
            combined.values().stream().mapToDouble(Double::doubleValue).toArray(),
            combined.keySet().stream().mapToInt(Integer::intValue).toArray()
        );
    }

    public double evaluate(double x) {
        double result = 0.0;
        for (int idx = 0; idx < coeffs.length; idx++) {
            result += coeffs[idx] * Math.pow(x, exps[idx]);
        }
        return result;
    }

    public boolean hasRoot(double x) {
        return evaluate(x) == 0.0;
    }

    public Polynomial multiply(Polynomial other) {
        Map<Integer, Double> multiplied = new HashMap<>();
        for (int i = 0; i < coeffs.length; i++) {
            for (int j = 0; j < other.coeffs.length; j++) {
                int newExp = exps[i] + other.exps[j];
                double newCoeff = coeffs[i] * other.coeffs[j];
                multiplied.put(newExp, multiplied.getOrDefault(newExp, 0.0) + newCoeff);
            }
        }
        return new Polynomial(
            multiplied.values().stream().mapToDouble(Double::doubleValue).toArray(),
            multiplied.keySet().stream().mapToInt(Integer::intValue).toArray()
        );
    }

    public void saveToFile(String fileName) throws IOException {
        FileWriter fw = new FileWriter(fileName);
        fw.write(this.toString());
        fw.close();
    }

    @Override
    public String toString() {
        if (coeffs.length == 0) return "0";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coeffs.length; i++) {
            double c = coeffs[i];
            int e = exps[i];
            if (i > 0 && c >= 0) sb.append("+");
            if (e == 0) sb.append(c);
            else if (e == 1) {
                if (c == 1) sb.append("x");
                else if (c == -1) sb.append("-x");
                else sb.append(c).append("x");
            } else {
                if (c == 1) sb.append("x").append(e);
                else if (c == -1) sb.append("-x").append(e);
                else sb.append(c).append("x").append(e);
            }
        }
        return sb.toString();
    }
}
