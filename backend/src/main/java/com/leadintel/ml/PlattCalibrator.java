package com.leadintel.ml;

/**
 * Platt Scaling probability calibrator fitted on the held-out validation split.
 * Maps raw classifier scores p_raw -> logit(p_raw) -> sigmoid(a * logit + b)
 * so probabilities remain well-calibrated after training-set class balancing.
 */
public class PlattCalibrator {
    private double a = 1.0;
    private double b = 0.0;

    public void fit(double[] rawProbs, boolean[] actualLabels) {
        if (rawProbs.length == 0 || rawProbs.length != actualLabels.length) {
            return;
        }

        double[] logits = new double[rawProbs.length];
        for (int i = 0; i < rawProbs.length; i++) {
            double p = clampProb(rawProbs[i]);
            logits[i] = Math.log(p / (1.0 - p));
        }

        double curA = 1.0;
        double curB = 0.0;
        double lr = 0.05;
        double l2 = 0.001;

        for (int iter = 0; iter < 600; iter++) {
            double gradA = 0.0;
            double gradB = 0.0;
            for (int i = 0; i < logits.length; i++) {
                double z = curA * logits[i] + curB;
                double pred = sigmoid(z);
                double y = actualLabels[i] ? 1.0 : 0.0;
                double err = pred - y;
                gradA += err * logits[i];
                gradB += err;
            }
            gradA = gradA / logits.length + l2 * (curA - 1.0);
            gradB = gradB / logits.length + l2 * curB;

            curA -= lr * gradA;
            curB -= lr * gradB;
            if (Math.abs(gradA) < 1e-6 && Math.abs(gradB) < 1e-6) {
                break;
            }
        }

        this.a = Math.max(0.2, Math.min(3.5, curA));
        this.b = Math.max(-4.0, Math.min(4.0, curB));
    }

    public double calibrate(double rawProb) {
        double p = clampProb(rawProb);
        double logit = Math.log(p / (1.0 - p));
        return clampProb(sigmoid(a * logit + b));
    }

    private double sigmoid(double z) {
        if (z >= 0) {
            double ez = Math.exp(-z);
            return 1.0 / (1.0 + ez);
        } else {
            double ez = Math.exp(z);
            return ez / (1.0 + ez);
        }
    }

    private double clampProb(double p) {
        if (Double.isNaN(p)) return 0.5;
        return Math.max(1e-5, Math.min(1.0 - 1e-5, p));
    }

    public double getA() { return a; }
    public double getB() { return b; }
}
