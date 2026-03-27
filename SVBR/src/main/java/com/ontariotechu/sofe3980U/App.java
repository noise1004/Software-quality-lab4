package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Binary Classification Model
 * Metrics: BCE, Confusion Matrix, Accuracy, Precision, Recall, F1 Score, AUC-ROC
 */
public class App
{
    public static void main(String[] args)
    {
        String filePath = "model_1.csv";
        FileReader filereader;
        List<String[]> allData;
        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        List<Integer> yTrueList      = new ArrayList<>();
        List<Float>   yPredList      = new ArrayList<>();

        // ── 1. Parse CSV ──────────────────────────────────────────────────────
        for (String[] row : allData) {
            int   y_true      = Integer.parseInt(row[0].trim());
            float y_predicted = Float.parseFloat(row[1].trim());
            yTrueList.add(y_true);
            yPredList.add(y_predicted);
        }

        int n = yTrueList.size();

        // ── 2. Binary Cross-Entropy (BCE) ─────────────────────────────────────
        // BCE = -1/N * Σ [ y*log(p) + (1-y)*log(1-p) ]
        double bce = 0.0;
        for (int i = 0; i < n; i++) {
            double y = yTrueList.get(i);
            double p = yPredList.get(i);
            // Clamp to avoid log(0)
            p = Math.max(1e-15, Math.min(1 - 1e-15, p));
            bce += y * Math.log(p) + (1 - y) * Math.log(1 - p);
        }
        bce = -bce / n;

        // ── 3. Confusion Matrix (threshold = 0.5) ─────────────────────────────
        int TP = 0, TN = 0, FP = 0, FN = 0;
        for (int i = 0; i < n; i++) {
            int y     = yTrueList.get(i);
            int yHat  = yPredList.get(i) >= 0.5f ? 1 : 0;

            if      (y == 1 && yHat == 1) TP++;
            else if (y == 0 && yHat == 0) TN++;
            else if (y == 0 && yHat == 1) FP++;
            else                           FN++;
        }

        // ── 4. Derived Classification Metrics ────────────────────────────────
        double accuracy  = (double)(TP + TN) / n;
        double precision = (TP + FP) == 0 ? 0.0 : (double) TP / (TP + FP);
        double recall    = (TP + FN) == 0 ? 0.0 : (double) TP / (TP + FN);
        double f1        = (precision + recall) == 0 ? 0.0
                           : 2.0 * precision * recall / (precision + recall);

        // ── 5. AUC-ROC (trapezoidal rule over all unique thresholds) ──────────
        // Build list of (threshold, y_true) sorted by threshold descending
        List<float[]> pairs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            pairs.add(new float[]{ yPredList.get(i), yTrueList.get(i) });
        }
        // Sort by predicted probability descending
        Collections.sort(pairs, (a, b) -> Float.compare(b[0], a[0]));

        int totalPos = TP + FN;   // total actual positives
        int totalNeg = TN + FP;   // total actual negatives

        double auc   = 0.0;
        double tpCum = 0.0;
        double fpCum = 0.0;
        double prevTpr = 0.0;
        double prevFpr = 0.0;

        for (float[] pair : pairs) {
            if (pair[1] == 1) {
                tpCum++;
            } else {
                fpCum++;
            }
            double tpr = totalPos > 0 ? tpCum / totalPos : 0.0;
            double fpr = totalNeg > 0 ? fpCum / totalNeg : 0.0;

            // Trapezoidal area
            auc += (fpr - prevFpr) * (tpr + prevTpr) / 2.0;
            prevTpr = tpr;
            prevFpr = fpr;
        }

        // ── 6. Print Results ──────────────────────────────────────────────────
        System.out.println("=========================================");
        System.out.println("  Binary Classification Model Evaluation");
        System.out.println("=========================================");
        System.out.printf("  Total samples : %d%n%n", n);

        System.out.printf("  BCE (Binary Cross-Entropy) : %.4f%n%n", bce);

        System.out.println("  Confusion Matrix (threshold = 0.5):");
        System.out.println("               Predicted 0   Predicted 1");
        System.out.printf("  Actual 0   :     %6d        %6d%n", TN, FP);
        System.out.printf("  Actual 1   :     %6d        %6d%n%n", FN, TP);

        System.out.printf("  Accuracy   : %.4f%n", accuracy);
        System.out.printf("  Precision  : %.4f%n", precision);
        System.out.printf("  Recall     : %.4f%n", recall);
        System.out.printf("  F1 Score   : %.4f%n", f1);
        System.out.printf("  AUC-ROC    : %.4f%n", auc);
        System.out.println("=========================================");
    }
}

