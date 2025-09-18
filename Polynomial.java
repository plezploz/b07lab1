public class Polynomial {
    private double[] coeffs;

    public Polynomial() {
        this.coeffs = new double[]{0.0};
    }

    public Polynomial(double[] inputCoeffs) {
        this.coeffs = new double[inputCoeffs.length];
        for (int idx = 0; idx < inputCoeffs.length; idx++) {
            this.coeffs[idx] = inputCoeffs[idx];
        }
    }

    public Polynomial add(Polynomial otherPoly) {
        int maxSize = Math.max(this.coeffs.length, otherPoly.coeffs.length);
        double[] combined = new double[maxSize];

        for (int idx = 0; idx < maxSize; idx++) {
            double first = (idx < this.coeffs.length) ? this.coeffs[idx] : 0.0;
            double second = (idx < otherPoly.coeffs.length) ? otherPoly.coeffs[idx] : 0.0;
            combined[idx] = first + second;
        }
        return new Polynomial(combined);
    }

    public double evaluate(double xVal) {
        double result = 0.0;
        for (int idx = coeffs.length - 1; idx >= 0; idx--) {
            result = result * xVal + coeffs[idx];
        }
        return result;
    }

    public boolean hasRoot(double xVal) {
        return Math.abs(evaluate(xVal)) < 1e-9;
    }
}

